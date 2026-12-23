package net.geforcemods.securitycraft.blockentities;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import net.geforcemods.securitycraft.api.ICustomizable;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.AbstractKeypadFurnaceBlock;
import net.geforcemods.securitycraft.inventory.AbstractKeypadFurnaceMenu;
import net.geforcemods.securitycraft.inventory.InsertOnlySidedInvWrapper;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.PasscodeUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

public abstract class AbstractKeypadFurnaceBlockEntity
   extends AbstractFurnaceBlockEntity
   implements IPasscodeProtected,
   MenuProvider,
   IOwnable,
   IModuleInventory,
   ICustomizable,
   ILockable {
   private Owner owner = new Owner();
   private byte[] passcode;
   private UUID saltKey;
   private boolean saveSalt = false;
   private NonNullList<ItemStack> modules = NonNullList.withSize(this.getMaxNumberOfModules(), ItemStack.EMPTY);
   private Option.BooleanOption sendAllowlistMessage = new Option.SendAllowlistMessageOption(false);
   private Option.BooleanOption sendDenylistMessage = new Option.SendDenylistMessageOption(true);
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.SmartModuleCooldownOption smartModuleCooldown = new Option.SmartModuleCooldownOption();
   private long cooldownEnd = 0L;
   private Map<ModuleType, Boolean> moduleStates = new EnumMap<>(ModuleType.class);
   private ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(AbstractKeypadFurnaceBlock.OPEN, true));
         }
      }

      protected void onClose(Level level, BlockPos pos, BlockState state) {
         if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(AbstractKeypadFurnaceBlock.OPEN, false));
         }
      }

      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int oldCount, int newCount) {
      }

      protected boolean isOwnContainer(Player player) {
         if (player.containerMenu instanceof AbstractKeypadFurnaceMenu menu) {
            Container container = menu.be;
            return container == AbstractKeypadFurnaceBlockEntity.this;
         } else {
            return false;
         }
      }
   };

   protected AbstractKeypadFurnaceBlockEntity(BlockEntityType<?> beType, BlockPos pos, BlockState state, RecipeType<? extends AbstractCookingRecipe> recipeType) {
      super(beType, pos, state, recipeType);
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractKeypadFurnaceBlockEntity be) {
      if (!be.isDisabled()) {
         AbstractFurnaceBlockEntity.serverTick(level, pos, state, be);
      }
   }

   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      this.writeModuleInventory(tag, lookupProvider);
      this.writeModuleStates(tag);
      this.writeOptions(tag);
      long cooldownLeft = this.getCooldownEnd() - System.currentTimeMillis();
      tag.putLong("cooldownLeft", cooldownLeft <= 0L ? -1L : cooldownLeft);
      if (this.owner != null) {
         this.owner.save(tag, this.needsValidation());
      }

      this.savePasscodeAndSalt(tag);
   }

   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.modules = this.readModuleInventory(tag, lookupProvider);
      this.moduleStates = this.readModuleStates(tag);
      this.readOptions(tag);
      this.cooldownEnd = System.currentTimeMillis() + tag.getLong("cooldownLeft");
      this.owner.load(tag);
      this.loadSaltKey(tag);
      this.loadPasscode(tag);
      if (tag.contains("sendMessage") && !tag.getBoolean("sendMessage")) {
         this.sendAllowlistMessage.setValue(false);
         this.sendDenylistMessage.setValue(false);
      }
   }

   public CompoundTag getUpdateTag(Provider lookupProvider) {
      return PasscodeUtils.filterPasscodeAndSaltFromTag(this.saveCustomOnly(lookupProvider));
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet, Provider lookupProvider) {
      super.onDataPacket(net, packet, lookupProvider);
      DisguisableBlockEntity.onHandleUpdateTag(this);
   }

   public void onLoad() {
      super.onLoad();
      DisguisableBlockEntity.onHandleUpdateTag(this);
   }

   @Override
   public Owner getOwner() {
      return this.owner;
   }

   @Override
   public void setOwner(String uuid, String name) {
      this.owner.set(uuid, name);
   }

   public static IItemHandler getCapability(AbstractKeypadFurnaceBlockEntity be, Direction side) {
      if (BlockUtils.isAllowedToExtractFromProtectedObject(side, be)) {
         return (IItemHandler)(side == null ? new InvWrapper(be) : new SidedInvWrapper(be, side));
      } else {
         return new InsertOnlySidedInvWrapper(be, side);
      }
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }

   @Override
   public boolean enableHack() {
      return true;
   }

   public ItemStack getItem(int slot) {
      return slot >= 100 ? this.getModuleInSlot(slot) : (ItemStack)this.items.get(slot);
   }

   @Override
   public boolean shouldAttemptCodebreak(Player player) {
      if (this.isDisabled()) {
         player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         return false;
      } else {
         return IPasscodeProtected.super.shouldAttemptCodebreak(player);
      }
   }

   @Override
   public void activate(Player player) {
      if (!this.level.isClientSide && this.getBlockState().getBlock() instanceof AbstractKeypadFurnaceBlock block) {
         block.activate(this, this.level, this.worldPosition, player);
      }
   }

   public void startOpen(Player player) {
      if (!this.remove && !player.isSpectator()) {
         this.openersCounter.incrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void stopOpen(Player player) {
      if (!this.remove && !player.isSpectator()) {
         this.openersCounter.decrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void recheckOpen() {
      if (!this.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   public byte[] getPasscode() {
      return this.passcode != null && this.passcode.length != 0 ? this.passcode : null;
   }

   @Override
   public void setPasscode(byte[] passcode) {
      this.passcode = passcode;
      this.setChanged();
   }

   @Override
   public UUID getSaltKey() {
      return this.saltKey;
   }

   @Override
   public void setSaltKey(UUID saltKey) {
      this.saltKey = saltKey;
   }

   @Override
   public void setSaveSalt(boolean saveSalt) {
      this.saveSalt = saveSalt;
   }

   @Override
   public boolean shouldSaveSalt() {
      return this.saveSalt;
   }

   public ContainerData getFurnaceData() {
      return this.dataAccess;
   }

   protected Component getDefaultName() {
      return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
   }

   @Override
   public NonNullList<ItemStack> getInventory() {
      return this.modules;
   }

   @Override
   public void startCooldown() {
      if (!this.isOnCooldown()) {
         this.cooldownEnd = System.currentTimeMillis() + (Integer)this.smartModuleCooldown.get() * 50;
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
         this.setChanged();
      }
   }

   @Override
   public long getCooldownEnd() {
      return this.cooldownEnd;
   }

   @Override
   public boolean isOnCooldown() {
      return System.currentTimeMillis() < this.getCooldownEnd();
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.DENYLIST, ModuleType.DISGUISE, ModuleType.SMART, ModuleType.HARMING};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.sendAllowlistMessage, this.sendDenylistMessage, this.disabled, this.smartModuleCooldown};
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      IModuleInventory.super.onModuleInserted(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleInserted(this, stack, toggled);
      }
   }

   public void setRemoved() {
      super.setRemoved();
      DisguisableBlockEntity.onSetRemoved(this);
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      IModuleInventory.super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleRemoved(this, stack, toggled);
      }
   }

   @Override
   public boolean isModuleEnabled(ModuleType module) {
      return this.hasModule(module) && this.moduleStates.get(module) == Boolean.TRUE;
   }

   @Override
   public void toggleModuleState(ModuleType module, boolean shouldBeEnabled) {
      this.moduleStates.put(module, shouldBeEnabled);
   }

   public ModelData getModelData() {
      return DisguisableBlockEntity.getModelData(this);
   }

   public boolean sendsAllowlistMessage() {
      return (Boolean)this.sendAllowlistMessage.get();
   }

   public boolean sendsDenylistMessage() {
      return (Boolean)this.sendDenylistMessage.get();
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   @Override
   public Level myLevel() {
      return this.level;
   }

   @Override
   public BlockPos myPos() {
      return this.worldPosition;
   }
}
