package com.concorddeco.block.entity;

import com.concorddeco.block.FieldKitchenBlock;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.menu.FieldKitchenMenu;
import com.concorddeco.platform.Recipes;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FieldKitchenBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
   public static final int PORTIONS = 10;
   public static final int FUEL_SLOT = 10;
   public static final int SLOTS = 11;
   private static final int[] PORTION_SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
   private static final int[] FUEL_SLOTS = new int[]{10};
   public static final int SLOWDOWN = 2;
   private final NonNullList<ItemStack> items = NonNullList.withSize(11, ItemStack.EMPTY);
   private int litTime;
   private int litDuration;
   private int cookTime;
   private int cookTotal;
   private final ContainerData data = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> FieldKitchenBlockEntity.this.litTime;
            case 1 -> FieldKitchenBlockEntity.this.litDuration;
            case 2 -> FieldKitchenBlockEntity.this.cookTime;
            default -> FieldKitchenBlockEntity.this.cookTotal;
         };
      }

      public void set(int index, int value) {
         switch (index) {
            case 0:
               FieldKitchenBlockEntity.this.litTime = value;
               break;
            case 1:
               FieldKitchenBlockEntity.this.litDuration = value;
               break;
            case 2:
               FieldKitchenBlockEntity.this.cookTime = value;
               break;
            default:
               FieldKitchenBlockEntity.this.cookTotal = value;
         }
      }

      public int getCount() {
         return 4;
      }
   };

   public FieldKitchenBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.FIELD_KITCHEN.get(), pos, state);
   }

   private Optional<SmokingRecipe> recipe(ItemStack stack) {
      return !stack.isEmpty() && this.level != null ? Recipes.find(this.level, RecipeType.SMOKING, stack) : Optional.empty();
   }

   public boolean canSmoke(ItemStack stack) {
      return this.recipe(stack).isPresent();
   }

   private int batchTime() {
      int time = 0;

      for (int slot = 0; slot < 10; slot++) {
         Optional<SmokingRecipe> recipe = this.recipe((ItemStack)this.items.get(slot));
         if (recipe.isPresent()) {
            time = Math.max(time, recipe.get().getCookingTime() * 2);
         }
      }

      return time;
   }

   public boolean isLit() {
      return this.litTime > 0;
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, FieldKitchenBlockEntity kitchen) {
      boolean wasLit = kitchen.isLit();
      boolean changed = false;
      if (kitchen.isLit()) {
         kitchen.litTime--;
      }

      int batch = kitchen.batchTime();
      ItemStack fuel = (ItemStack)kitchen.items.get(10);
      if (!kitchen.isLit() && batch > 0) {
         int burn = fuel.getBurnTime(RecipeType.SMOKING);
         if (burn > 0) {
            kitchen.litTime = burn;
            kitchen.litDuration = burn;
            ItemStack remainder = fuel.getCraftingRemainingItem();
            fuel.shrink(1);
            if (fuel.isEmpty()) {
               kitchen.items.set(10, remainder);
            }

            changed = true;
         }
      }

      kitchen.cookTotal = batch;
      if (batch > 0 && kitchen.isLit()) {
         if (++kitchen.cookTime >= batch) {
            kitchen.cookTime = 0;
            kitchen.smokeAll();
         }

         changed = true;
      } else if (kitchen.cookTime > 0) {
         kitchen.cookTime = batch > 0 ? Math.max(0, kitchen.cookTime - 2) : 0;
      }

      if (wasLit != kitchen.isLit() && state.getBlock() instanceof FieldKitchenBlock block) {
         block.setLit(level, pos, state, kitchen.isLit());
         changed = true;
      }

      if (changed) {
         kitchen.setChanged();
      }
   }

   private void smokeAll() {
      for (int slot = 0; slot < 10; slot++) {
         ItemStack stack = (ItemStack)this.items.get(slot);
         Optional<SmokingRecipe> recipe = this.recipe(stack);
         if (recipe.isPresent() && this.level != null) {
            this.items.set(slot, Recipes.assemble((Recipe<?>)recipe.get(), this.level, stack).copyWithCount(1));
         }
      }
   }

   public int getContainerSize() {
      return 11;
   }

   public boolean isEmpty() {
      return this.items.stream().allMatch(ItemStack::isEmpty);
   }

   public ItemStack getItem(int slot) {
      return (ItemStack)this.items.get(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      ItemStack taken = ContainerHelper.removeItem(this.items, slot, amount);
      if (!taken.isEmpty()) {
         this.setChanged();
      }

      return taken;
   }

   public ItemStack removeItemNoUpdate(int slot) {
      return ContainerHelper.takeItem(this.items, slot);
   }

   public void setItem(int slot, ItemStack stack) {
      this.items.set(slot, stack);
      if (slot < 10 && stack.getCount() > 1) {
         stack.setCount(1);
      }

      this.setChanged();
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return slot == 10 ? stack.getBurnTime(RecipeType.SMOKING) > 0 : this.canSmoke(stack);
   }

   public int[] getSlotsForFace(Direction side) {
      return side != Direction.UP && side != Direction.DOWN ? FUEL_SLOTS : PORTION_SLOTS;
   }

   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
      return this.canPlaceItem(slot, stack) && (slot == 10 || ((ItemStack)this.items.get(slot)).isEmpty());
   }

   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return slot == 10 ? stack.getBurnTime(RecipeType.SMOKING) <= 0 : !this.canSmoke(stack);
   }

   public boolean stillValid(Player player) {
      return Container.stillValidBlockEntity(this, player);
   }

   public void clearContent() {
      this.items.clear();
   }

   public Component getDisplayName() {
      return Component.translatable("container.concord_deco.field_kitchen");
   }

   public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
      return new FieldKitchenMenu(containerId, inventory, this, this.data);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.items.clear();
      ContainerHelper.loadAllItems(tag, this.items, registries);
      this.litTime = tag.getInt("LitTime");
      this.litDuration = tag.getInt("LitDuration");
      this.cookTime = tag.getInt("CookTime");
      this.cookTotal = tag.getInt("CookTotal");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      ContainerHelper.saveAllItems(tag, this.items, registries);
      tag.putInt("LitTime", this.litTime);
      tag.putInt("LitDuration", this.litDuration);
      tag.putInt("CookTime", this.cookTime);
      tag.putInt("CookTotal", this.cookTotal);
   }
}
