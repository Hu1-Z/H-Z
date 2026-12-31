package dev.fieldmed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

final class StoveEntity extends BaseContainerBlockEntity {
   private NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
   private final SimpleContainerData flame = new SimpleContainerData(1);
   private int remaining;
   private int duration;

   StoveEntity(BlockPos var1, BlockState var2) {
      super(StoveBlock.ENTITY.get(), var1, var2);
   }

   static boolean fuel(ItemStack var0) {
      return !var0.isEmpty() && var0.getBurnTime(RecipeType.SMELTING) > 0;
   }

   static void tick(Level var0, BlockPos var1, BlockState var2, StoveEntity var3) {
      if (var3.remaining > 0) {
         var3.remaining--;
      }

      if (var3.remaining == 0 && fuel(var3.getItem(0))) {
         ItemStack var4 = var3.getItem(0);
         var3.duration = var4.getBurnTime(RecipeType.SMELTING);
         var3.remaining = var3.duration;
         ItemStack var5 = var4.getCraftingRemainingItem();
         var4.shrink(1);
         if (var4.isEmpty()) {
            var3.setItem(0, var5);
         } else if (!var5.isEmpty()) {
            Containers.dropItemStack(var0, (double)var1.getX(), (double)(var1.getY() + 1), (double)var1.getZ(), var5);
         }

         var3.setChanged();
      }

      boolean var6 = var3.remaining > 0;
      if (var6 != (Boolean)var2.getValue(StoveBlock.LIT)) {
         var0.setBlock(var1, (BlockState)var2.setValue(StoveBlock.LIT, var6), 3);
         var3.setChanged();
      }

      if (var6) {
         var0.getChunkAt(var1).setUnsaved(true);
      }

      var3.flame.set(0, var6 ? (int)Math.ceil(14.0 * (double)var3.remaining / (double)var3.duration) : 0);
   }

   public int getContainerSize() {
      return 1;
   }

   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   protected void setItems(NonNullList<ItemStack> var1) {
      this.items = var1;
   }

   public boolean canPlaceItem(int var1, ItemStack var2) {
      return var1 == 0 && fuel(var2);
   }

   protected Component getDefaultName() {
      return Component.translatable("block.fieldmed.stove");
   }

   protected AbstractContainerMenu createMenu(int var1, Inventory var2) {
      return new StoveMenu(var1, var2, this, this.flame);
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      ContainerHelper.loadAllItems(var1, this.items, var2);
      this.duration = Math.max(0, var1.getInt("duration"));
      this.remaining = Math.clamp((long)var1.getInt("remaining"), 0, this.duration);
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      ContainerHelper.saveAllItems(var1, this.items, var2);
      var1.putInt("remaining", this.remaining);
      var1.putInt("duration", this.duration);
   }
}
