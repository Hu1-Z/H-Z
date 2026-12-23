package com.concorddeco.block.entity;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.menu.CrateMenu;
import com.concorddeco.platform.Interactions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BoxBlockEntity extends BaseContainerBlockEntity {
   private static final int DEFAULT_ROWS = 3;
   private final int rows;
   private final Component containerName;
   private NonNullList<ItemStack> items;

   public BoxBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.BOX.get(), pos, state);
      DecoBlock definition = DecoBlock.of(state.getBlock());
      this.rows = definition != null && definition.isContainer() ? definition.containerRows() : 3;
      this.containerName = Component.translatable(definition != null ? definition.containerNameKey() : "container.concord_deco.box_2");
      this.items = NonNullList.withSize(this.rows * 9 * maxCount(state), ItemStack.EMPTY);
   }

   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   private static int maxCount(BlockState state) {
      return state.getBlock() instanceof DecoStructureBlock block && block.countProperty() != null ? block.countProperty().getPossibleValues().size() : 1;
   }

   public int openRows() {
      BlockState state = this.getBlockState();
      int count = state.getBlock() instanceof DecoStructureBlock block ? block.countOf(state) : 1;
      return this.rows * count;
   }

   public void openFor(ServerPlayer player) {
      int open = this.openRows();
      if (open > 6) {
         Interactions.openMenu(player, this, data -> data.writeVarInt(open));
      } else {
         player.openMenu(this);
      }
   }

   protected AbstractContainerMenu createMenu(int id, Inventory playerInv) {
      int open = this.openRows();
      return (AbstractContainerMenu)(open > 6 ? new CrateMenu(id, playerInv, this) : new ChestMenu(menuType(open), id, playerInv, this, open));
   }

   private static MenuType<ChestMenu> menuType(int rows) {
      return switch (rows) {
         case 1 -> MenuType.GENERIC_9x1;
         case 2 -> MenuType.GENERIC_9x2;
         default -> MenuType.GENERIC_9x3;
         case 4 -> MenuType.GENERIC_9x4;
         case 5 -> MenuType.GENERIC_9x5;
         case 6 -> MenuType.GENERIC_9x6;
      };
   }

   protected Component getDefaultName() {
      return this.containerName;
   }

   public int getContainerSize() {
      return Math.min(this.openRows() * 9, this.items.size());
   }

   public boolean isEmpty() {
      for (ItemStack stack : this.items) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int index) {
      return (ItemStack)this.items.get(index);
   }

   public ItemStack removeItem(int index, int count) {
      ItemStack stack = ContainerHelper.removeItem(this.items, index, count);
      if (!stack.isEmpty()) {
         this.setChanged();
      }

      return stack;
   }

   public ItemStack removeItemNoUpdate(int index) {
      return ContainerHelper.takeItem(this.items, index);
   }

   public void setItem(int index, ItemStack stack) {
      this.items.set(index, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public boolean stillValid(Player player) {
      return this.level != null && this.level.getBlockEntity(this.worldPosition) == this
         ? player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0
         : false;
   }

   public void clearContent() {
      this.items.clear();
   }

   public void startOpen(Player player) {
      this.playSound(SoundEvents.CHEST_OPEN);
   }

   public void stopOpen(Player player) {
      this.playSound(SoundEvents.CHEST_CLOSE);
   }

   private void playSound(SoundEvent sound) {
      if (this.level != null) {
         this.level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      ContainerHelper.saveAllItems(tag, this.items, registries);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.items = NonNullList.withSize(this.items.size(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(tag, this.items, registries);
   }
}
