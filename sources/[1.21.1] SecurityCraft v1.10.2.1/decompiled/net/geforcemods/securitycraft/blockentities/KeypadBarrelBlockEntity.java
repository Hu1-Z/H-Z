package net.geforcemods.securitycraft.blockentities;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ICustomizable;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.KeypadBarrelBlock;
import net.geforcemods.securitycraft.entity.sentry.ISentryBulletContainer;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.inventory.InsertOnlyInvWrapper;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.PasscodeUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class KeypadBarrelBlockEntity
   extends RandomizableContainerBlockEntity
   implements IPasscodeProtected,
   IOwnable,
   IModuleInventory,
   ICustomizable,
   ILockable,
   ISentryBulletContainer {
   private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         KeypadBarrelBlockEntity.this.playSound(state, state.getValue(KeypadBarrelBlock.FROG) ? SoundEvents.FROG_AMBIENT : SoundEvents.BARREL_OPEN);
         KeypadBarrelBlockEntity.this.updateBlockState(state, true);
      }

      protected void onClose(Level level, BlockPos pos, BlockState state) {
         KeypadBarrelBlockEntity.this.playSound(state, state.getValue(KeypadBarrelBlock.FROG) ? SoundEvents.FROG_DEATH : SoundEvents.BARREL_CLOSE);
         KeypadBarrelBlockEntity.this.updateBlockState(state, false);
      }

      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
      }

      protected boolean isOwnContainer(Player player) {
         return player.containerMenu instanceof ChestMenu menu ? menu.getContainer() == KeypadBarrelBlockEntity.this : false;
      }
   };
   private byte[] passcode;
   private UUID saltKey;
   private boolean saveSalt = false;
   private Owner owner = new Owner();
   private NonNullList<ItemStack> modules = NonNullList.withSize(this.getMaxNumberOfModules(), ItemStack.EMPTY);
   private Option.BooleanOption sendAllowlistMessage = new Option.SendAllowlistMessageOption(false);
   private Option.BooleanOption sendDenylistMessage = new Option.SendDenylistMessageOption(true);
   private Option.SmartModuleCooldownOption smartModuleCooldown = new Option.SmartModuleCooldownOption();
   private long cooldownEnd = 0L;
   private Map<ModuleType, Boolean> moduleStates = new EnumMap<>(ModuleType.class);
   private ResourceLocation previousBarrel;

   public KeypadBarrelBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)SCContent.KEYPAD_BARREL_BLOCK_ENTITY.get(), pos, state);
   }

   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      if (!this.trySaveLootTable(tag)) {
         ContainerHelper.saveAllItems(tag, this.items, lookupProvider);
      }

      this.writeModuleInventory(tag, lookupProvider);
      this.writeModuleStates(tag);
      this.writeOptions(tag);
      long cooldownLeft = this.getCooldownEnd() - System.currentTimeMillis();
      tag.putLong("cooldownLeft", cooldownLeft <= 0L ? -1L : cooldownLeft);
      this.savePasscodeAndSalt(tag);
      if (this.owner != null) {
         this.owner.save(tag, this.needsValidation());
      }

      if (this.previousBarrel != null) {
         tag.putString("previous_barrel", this.previousBarrel.toString());
      }
   }

   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(tag)) {
         ContainerHelper.loadAllItems(tag, this.items, lookupProvider);
      }

      this.modules = this.readModuleInventory(tag, lookupProvider);
      this.moduleStates = this.readModuleStates(tag);
      this.readOptions(tag);
      this.cooldownEnd = System.currentTimeMillis() + tag.getLong("cooldownLeft");
      this.loadSaltKey(tag);
      this.loadPasscode(tag);
      this.owner.load(tag);
      if (tag.contains("previous_barrel")) {
         String savedPreviousBarrel = tag.getString("previous_barrel");
         if (!savedPreviousBarrel.isBlank()) {
            ResourceLocation parsedPreviousBarrel = ResourceLocation.parse(savedPreviousBarrel);
            if (parsedPreviousBarrel.getPath() != null && !parsedPreviousBarrel.getPath().isBlank()) {
               this.previousBarrel = parsedPreviousBarrel;
            }
         }
      }

      if (tag.contains("sendMessage") && !tag.getBoolean("sendMessage")) {
         this.sendAllowlistMessage.setValue(false);
         this.sendDenylistMessage.setValue(false);
      }
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      IModuleInventory.super.onModuleInserted(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleInserted(this, stack, toggled);
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      IModuleInventory.super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleRemoved(this, stack, toggled);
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

   public Component getDefaultName() {
      return Utils.localize(((KeypadBarrelBlock)SCContent.KEYPAD_BARREL.get()).getDescriptionId());
   }

   public static IItemHandler getCapability(KeypadBarrelBlockEntity be, Direction side) {
      return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? new InvWrapper(be) : new InsertOnlyInvWrapper(be);
   }

   @Override
   public IItemHandler getHandlerForSentry(Sentry entity) {
      return entity.getOwner().owns(this) ? new InvWrapper(this) : null;
   }

   public int getContainerSize() {
      return 27;
   }

   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   @Override
   public boolean enableHack() {
      return true;
   }

   public ItemStack getItem(int slot) {
      return slot >= 100 ? this.getModuleInSlot(slot) : super.getItem(slot);
   }

   @Override
   public void activate(Player player) {
      if (!this.level.isClientSide && this.getBlockState().getBlock() instanceof KeypadBarrelBlock block) {
         block.activate(this.getBlockState(), this.level, this.worldPosition, player);
      }
   }

   protected AbstractContainerMenu createMenu(int id, Inventory playerInventory) {
      return ChestMenu.threeRows(id, playerInventory, this);
   }

   @Override
   public void dropAllModules() {
      for (ItemStack module : this.getInventory()) {
         if (module.getItem() instanceof ModuleItem) {
            Block.popResource(this.level, this.worldPosition, module);
         }
      }

      this.getInventory().clear();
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

   @Override
   public Owner getOwner() {
      return this.owner;
   }

   @Override
   public void setOwner(String uuid, String name) {
      this.owner.set(uuid, name);
      this.setChanged();
   }

   @Override
   public NonNullList<ItemStack> getInventory() {
      return this.modules;
   }

   @Override
   public void startCooldown() {
      this.startCooldown(System.currentTimeMillis());
   }

   public void startCooldown(long start) {
      if (!this.isOnCooldown()) {
         this.cooldownEnd = start + (Integer)this.smartModuleCooldown.get() * 50;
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
      return new Option[]{this.sendAllowlistMessage, this.sendDenylistMessage, this.smartModuleCooldown};
   }

   @Override
   public boolean isModuleEnabled(ModuleType module) {
      return this.hasModule(module) && this.moduleStates.get(module) == Boolean.TRUE;
   }

   @Override
   public void toggleModuleState(ModuleType module, boolean shouldBeEnabled) {
      this.moduleStates.put(module, shouldBeEnabled);
   }

   public void setRemoved() {
      super.setRemoved();
      DisguisableBlockEntity.onSetRemoved(this);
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

   public void updateBlockState(BlockState state, boolean open) {
      this.level.setBlock(this.getBlockPos(), (BlockState)state.setValue(KeypadBarrelBlock.OPEN, open), 3);
   }

   public void playSound(BlockState state, SoundEvent sound) {
      Direction normalFacing = switch ((KeypadBarrelBlock.LidFacing)state.getValue(KeypadBarrelBlock.LID_FACING)) {
         case UP -> Direction.UP;
         case SIDEWAYS -> (Direction)state.getValue(KeypadBarrelBlock.HORIZONTAL_FACING);
         case DOWN -> Direction.DOWN;
      };
      Vec3i facingNormal = normalFacing.getNormal();
      double x = this.worldPosition.getX() + 0.5 + facingNormal.getX() / 2.0;
      double y = this.worldPosition.getY() + 0.5 + facingNormal.getY() / 2.0;
      double z = this.worldPosition.getZ() + 0.5 + facingNormal.getZ() / 2.0;
      this.level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
   }

   public void setPreviousBarrel(Block previousBarrel) {
      this.previousBarrel = Utils.getRegistryName(previousBarrel);
   }

   public ResourceLocation getPreviousBarrel() {
      return this.previousBarrel;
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
