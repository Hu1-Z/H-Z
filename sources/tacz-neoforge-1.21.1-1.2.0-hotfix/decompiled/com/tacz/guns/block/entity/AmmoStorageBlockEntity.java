package com.tacz.guns.block.entity;

import com.tacz.guns.block.AmmoStorageBlock;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.inventory.AmmoStorageInventory;
import com.tacz.guns.inventory.AmmoStorageMenu;
import com.tacz.guns.util.AmmoStorageHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public class AmmoStorageBlockEntity extends BlockEntity implements MenuProvider {
   public static final BlockEntityType<AmmoStorageBlockEntity> TYPE = Builder.of(
         AmmoStorageBlockEntity::new,
         new Block[]{(Block)ModBlocks.AMMO_STORAGE.get(), (Block)ModBlocks.AMMO_STORAGE_GOLD.get(), (Block)ModBlocks.AMMO_STORAGE_DIAMOND.get()}
      )
      .build(null);
   public static final int MAX_AMMO_TYPES = 27;
   private final AmmoStorageInventory inventory = new AmmoStorageInventory(
      27, this::getCapacityStacks, AmmoStorageHelper::isValidAmmo, AmmoStorageHelper::getStackSize, this::onInventoryChanged
   );

   public AmmoStorageBlockEntity(BlockPos pos, BlockState state) {
      super(TYPE, pos, state);
   }

   public int insertAmmo(ItemStack stack, boolean simulate) {
      return this.inventory.insert(stack, simulate);
   }

   public ItemStack extractAmmo(ItemStack sample, int count, boolean simulate) {
      return this.inventory.extract(sample, count, simulate);
   }

   public ItemStack extractAmmo(ResourceLocation ammoId, int count, boolean simulate) {
      for (AmmoStorageInventory.Content content : this.inventory.getContents()) {
         if (ammoId.equals(AmmoStorageHelper.getAmmoId(content.sample()))) {
            return this.inventory.extract(content.sample(), count, simulate);
         }
      }

      return ItemStack.EMPTY;
   }

   public int moveAmmoToInventory(Container target, int targetSlots, ItemStack sample, int count) {
      return this.inventory.moveToInventory(target, targetSlots, sample, count);
   }

   public List<AmmoStorageInventory.Content> getContents() {
      return this.inventory.getContents();
   }

   public long getInventoryRevision() {
      return this.inventory.getRevision();
   }

   public long getUsedStacks() {
      return this.inventory.getUsedStacks();
   }

   public long getRemainingCapacity(ItemStack sample) {
      return this.inventory.getRemainingCapacity(sample);
   }

   public int getComparatorSignal() {
      return this.inventory.getComparatorSignal();
   }

   public boolean stillValid(Player player) {
      return this.level != null
         && this.level.getBlockEntity(this.worldPosition) == this
         && player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0;
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.inventory.load(tag.getList("Entries", 10), registries);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Entries", this.inventory.save(registries));
   }

   public Component getDisplayName() {
      return Component.translatable("gui.tacz.ammo_storage.title");
   }

   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new AmmoStorageMenu(id, inventory, this);
   }

   public IItemHandler getItemHandler() {
      return this.inventory;
   }

   private void onInventoryChanged() {
      this.setChanged();
      if (this.level != null && !this.level.isClientSide()) {
         this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
      }
   }

   public int getCapacityStacks() {
      return this.getBlockState().getBlock() instanceof AmmoStorageBlock storage ? storage.getCapacityStacks() : 216;
   }
}
