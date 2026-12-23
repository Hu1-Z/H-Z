package com.concorddeco.menu;

import com.concorddeco.block.PaintableBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.platform.Recipes;
import com.concorddeco.recipe.AgingRecipe;
import com.concorddeco.recipe.ModRecipes;
import com.concorddeco.recipe.RepaintRecipe;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PaintWorkbenchMenu extends AbstractContainerMenu {
   public static final int INPUT_SLOT = 0;
   public static final int DYE_SLOT = 1;
   public static final int RESULT_SLOT = 2;
   private static final int INVENTORY_START = 3;
   private static final int HOTBAR_START = 30;
   private static final int INVENTORY_END = 39;
   public static final int INPUT_X = 20;
   public static final int INPUT_Y = 26;
   public static final int DYE_X = 20;
   public static final int DYE_Y = 48;
   public static final int RESULT_X = 124;
   public static final int RESULT_Y = 35;
   private final ContainerLevelAccess access;
   private final Level level;
   private final DataSlot part = DataSlot.standalone();
   private final ResultContainer result = new ResultContainer();
   private final Container input = new SimpleContainer(2) {
      public void setChanged() {
         super.setChanged();
         PaintWorkbenchMenu.this.slotsChanged(this);
      }
   };

   public PaintWorkbenchMenu(int containerId, Inventory inventory, BlockPos pos) {
      super(ModMenus.PAINT_WORKBENCH.get(), containerId);
      this.level = inventory.player.level();
      this.access = ContainerLevelAccess.create(this.level, pos);
      this.addSlot(new Slot(this.input, 0, 20, 26));
      this.addSlot(new Slot(this.input, 1, 20, 48) {
         public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof DyeItem;
         }
      });
      this.addSlot(new Slot(this.result, 0, 124, 35) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }

         public void onTake(Player player, ItemStack stack) {
            PaintWorkbenchMenu.this.pay();
            stack.onCraftedBy(player.level(), player, stack.getCount());
            super.onTake(player, stack);
         }
      });

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, 9 + column + row * 9, 8 + column * 18, 84 + row * 18));
         }
      }

      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(inventory, column, 8 + column * 18, 142));
      }

      this.addDataSlot(this.part);
   }

   public PaintWorkbenchMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
      this(containerId, inventory, data.readBlockPos());
   }

   public PaintableBlock.Part part() {
      PaintableBlock.Part part = PaintableBlock.Part.byIndex(this.part.get());
      return part == null ? PaintableBlock.Part.LIGHT : part;
   }

   public boolean isPainting() {
      return isPaintable(this.input.getItem(0));
   }

   private static boolean isPaintable(ItemStack stack) {
      return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof PaintableBlock;
   }

   public boolean clickMenuButton(Player player, int id) {
      if (PaintableBlock.Part.byIndex(id) == null) {
         return false;
      }

      this.part.set(id);
      this.updateResult();
      return true;
   }

   public void slotsChanged(Container container) {
      super.slotsChanged(container);
      if (container == this.input) {
         this.updateResult();
      }
   }

   private Optional<AgingRecipe> aging(ItemStack stack) {
      return stack.isEmpty() ? Optional.empty() : Recipes.find(this.level, ModRecipes.AGING_TYPE.get(), stack);
   }

   private void updateResult() {
      this.result.setItem(0, this.resultFor(this.input.getItem(0), this.input.getItem(1)));
      this.broadcastChanges();
   }

   private ItemStack resultFor(ItemStack item, ItemStack dye) {
      Optional<AgingRecipe> aging = this.aging(item);
      if (aging.isPresent()) {
         return Recipes.assemble(aging.get(), this.level, item);
      } else {
         Optional<RepaintRecipe> repaint = Recipes.find(this.level, ModRecipes.REPAINT_TYPE.get(), item, dye);
         if (repaint.isPresent()) {
            return Recipes.assemble(repaint.get(), this.level, item, dye);
         } else {
            return isPaintable(item) && dye.getItem() instanceof DyeItem dyeItem && PaintableBlock.colorOf(item, this.part()) != dyeItem.getDyeColor()
               ? PaintableBlock.painted(item, this.part(), dyeItem.getDyeColor())
               : ItemStack.EMPTY;
         }
      }
   }

   private void pay() {
      boolean painted = this.aging(this.input.getItem(0)).isEmpty();
      this.input.removeItem(0, 1);
      if (painted) {
         this.input.removeItem(1, 1);
      }

      this.access
         .execute((level, pos) -> level.playSound(null, pos, painted ? SoundEvents.DYE_USE : SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F));
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = slot.getItem();
      ItemStack original = stack.copy();
      if (index == 2) {
         if (!this.moveItemStackTo(stack, 3, 39, true)) {
            return ItemStack.EMPTY;
         }

         slot.onQuickCraft(stack, original);
      } else if (index < 3) {
         if (!this.moveItemStackTo(stack, 3, 39, false)) {
            return ItemStack.EMPTY;
         }
      } else if (stack.getItem() instanceof DyeItem ? !this.moveItemStackTo(stack, 1, 2, false) : !this.moveItemStackTo(stack, 0, 1, false)) {
         boolean main = index < 30;
         if (!this.moveItemStackTo(stack, main ? 30 : 3, main ? 39 : 30, false)) {
            return ItemStack.EMPTY;
         }
      }

      if (stack.isEmpty()) {
         slot.setByPlayer(ItemStack.EMPTY);
      } else {
         slot.setChanged();
      }

      if (stack.getCount() == original.getCount()) {
         return ItemStack.EMPTY;
      }

      slot.onTake(player, stack);
      return original;
   }

   public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
      return slot.container != this.result && super.canTakeItemForPickAll(stack, slot);
   }

   public void removed(Player player) {
      super.removed(player);
      this.access.execute((level, pos) -> this.clearContainer(player, this.input));
   }

   public boolean stillValid(Player player) {
      return stillValid(this.access, player, ModBlocks.VRSTK_PAINT.get());
   }
}
