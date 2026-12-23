package net.geforcemods.securitycraft.blockentities;

import java.util.EnumMap;
import java.util.Map;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ICustomizable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLecternBlock;
import net.geforcemods.securitycraft.inventory.ReinforcedLecternMenu;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedLecternBlockEntity extends LecternBlockEntity implements IOwnable, IModuleInventory, ICustomizable {
   private Owner owner = new Owner();
   private NonNullList<ItemStack> modules = NonNullList.withSize(this.getMaxNumberOfModules(), ItemStack.EMPTY);
   private Map<ModuleType, Boolean> moduleStates = new EnumMap<>(ModuleType.class);
   private Option.BooleanOption lockPage = new Option.BooleanOption("lockPage", false);

   public ReinforcedLecternBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
   }

   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.owner.load(tag);
      this.modules = this.readModuleInventory(tag, lookupProvider);
      this.moduleStates = this.readModuleStates(tag);
      this.readOptions(tag);
   }

   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      if (this.owner != null) {
         this.owner.save(tag, this.needsValidation());
      }

      this.writeModuleInventory(tag, lookupProvider);
      this.writeModuleStates(tag);
      this.writeOptions(tag);
   }

   public CompoundTag getUpdateTag(Provider lookupProvider) {
      return this.saveCustomOnly(lookupProvider);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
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

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.lockPage};
   }

   public boolean isPageLocked() {
      return (Boolean)this.lockPage.get();
   }

   @Override
   public NonNullList<ItemStack> getInventory() {
      return this.modules;
   }

   @Override
   public boolean isModuleEnabled(ModuleType module) {
      return this.hasModule(module) && this.moduleStates.get(module) == Boolean.TRUE;
   }

   @Override
   public void toggleModuleState(ModuleType module, boolean shouldBeEnabled) {
      this.moduleStates.put(module, shouldBeEnabled);
   }

   public boolean isValidBlockState(BlockState state) {
      return this.getType().isValid(state);
   }

   public BlockEntityType<?> getType() {
      return (BlockEntityType<?>)SCContent.REINFORCED_LECTERN_BLOCK_ENTITY.get();
   }

   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new ReinforcedLecternMenu(containerId, this);
   }

   public Component getDisplayName() {
      return Component.translatable(((ReinforcedLecternBlock)SCContent.REINFORCED_LECTERN.get()).getDescriptionId());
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
