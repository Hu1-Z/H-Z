package com.raiiiden.fracturepoint.workstation;

import com.raiiiden.fracturepoint.init.FPBlocks;
import com.raiiiden.fracturepoint.init.FPRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WorkstationBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
   public static final int DATA_PROGRESS = 0;
   public static final int DATA_MAX_PROGRESS = 1;
   public static final int DATA_BURN = 2;
   public static final int DATA_MAX_BURN = 3;
   public static final int DATA_SIZE = 4;
   private static final int LIT_UPDATE_FLAGS = 3;
   private final WorkstationBlock.WorkstationKind kind;
   private NonNullList<ItemStack> items;
   private int progress;
   private int maxProgress;
   private int burnTime;
   private int maxBurnTime;
   private boolean inputsDirty = true;
   @Nullable
   private WorkstationRecipe cachedRecipe;
   private final ContainerData data = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> WorkstationBlockEntity.this.progress;
            case 1 -> WorkstationBlockEntity.this.maxProgress;
            case 2 -> WorkstationBlockEntity.this.burnTime;
            case 3 -> WorkstationBlockEntity.this.maxBurnTime;
            default -> 0;
         };
      }

      public void set(int index, int value) {
         switch (index) {
            case 0:
               WorkstationBlockEntity.this.progress = value;
               break;
            case 1:
               WorkstationBlockEntity.this.maxProgress = value;
               break;
            case 2:
               WorkstationBlockEntity.this.burnTime = value;
               break;
            case 3:
               WorkstationBlockEntity.this.maxBurnTime = value;
         }
      }

      public int getCount() {
         return 4;
      }
   };

   public WorkstationBlockEntity(WorkstationBlock.WorkstationKind kind, BlockPos pos, BlockState state) {
      super(FPBlocks.typeFor(kind), pos, state);
      this.kind = kind;
      this.items = NonNullList.withSize(kind.totalSlots(), ItemStack.EMPTY);
   }

   public WorkstationBlock.WorkstationKind getKind() {
      return this.kind;
   }

   public ContainerData getData() {
      return this.data;
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, WorkstationBlockEntity station) {
      boolean changed = false;
      boolean wasLit = station.isWorking();
      if (station.burnTime > 0) {
         station.burnTime--;
         changed = true;
      }

      WorkstationRecipe recipe = station.activeRecipe();
      if (recipe != null && station.canOutput(recipe)) {
         station.maxProgress = recipe.processTime();
         if (station.kind.hasFuel() && station.burnTime <= 0) {
            changed |= station.consumeFuel();
         }

         if (!station.kind.hasFuel() || station.burnTime > 0) {
            station.progress++;
            changed = true;
            if (station.progress >= station.maxProgress) {
               station.craft(recipe);
               station.progress = 0;
            }
         }
      } else if (station.progress != 0 || station.maxProgress != 0) {
         station.progress = 0;
         station.maxProgress = 0;
         changed = true;
      }

      boolean lit = station.isWorking();
      if (lit != wasLit) {
         level.setBlock(pos, (BlockState)state.setValue(WorkstationBlock.LIT, lit), 3);
         changed = true;
      }

      if (changed) {
         setChanged(level, pos, state);
      }
   }

   private boolean isWorking() {
      return this.progress > 0 || this.burnTime > 0;
   }

   private boolean consumeFuel() {
      ItemStack fuel = (ItemStack)this.items.get(this.kind.fuelSlot());
      int burn = fuel.getBurnTime(null);
      if (burn <= 0) {
         return false;
      }

      this.burnTime = burn;
      this.maxBurnTime = burn;
      ItemStack remainder = fuel.getCraftingRemainingItem();
      fuel.shrink(1);
      if (fuel.isEmpty()) {
         this.items.set(this.kind.fuelSlot(), remainder.isEmpty() ? ItemStack.EMPTY : remainder);
      }

      this.inputsDirty = true;
      return true;
   }

   @Nullable
   private WorkstationRecipe activeRecipe() {
      if (this.level == null) {
         return null;
      }

      if (!this.inputsDirty) {
         return this.cachedRecipe;
      }

      this.inputsDirty = false;
      this.cachedRecipe = null;

      for (RecipeHolder<WorkstationRecipe> holder : this.level.getRecipeManager().getRecipesFor(FPRecipes.typeFor(this.kind), this.inputView(), this.level)) {
         WorkstationRecipe candidate = (WorkstationRecipe)holder.value();
         if (this.cachedRecipe == null || candidate.totalIngredientCount() > this.cachedRecipe.totalIngredientCount()) {
            this.cachedRecipe = candidate;
         }
      }

      return this.cachedRecipe;
   }

   private WorkstationInput inputView() {
      ItemStack[] inputs = new ItemStack[this.kind.inputSlots()];

      for (int slot = 0; slot < inputs.length; slot++) {
         inputs[slot] = (ItemStack)this.items.get(slot);
      }

      return new WorkstationInput(inputs);
   }

   private boolean canOutput(WorkstationRecipe recipe) {
      ItemStack result = recipe.assemble(this.inputView(), this.level.registryAccess());
      if (result.isEmpty()) {
         return false;
      } else {
         ItemStack output = (ItemStack)this.items.get(this.kind.outputSlot());
         if (output.isEmpty()) {
            return true;
         } else {
            return !ItemStack.isSameItemSameComponents(output, result)
               ? false
               : output.getCount() + result.getCount() <= Math.min(output.getMaxStackSize(), this.getMaxStackSize());
         }
      }
   }

   private void craft(WorkstationRecipe recipe) {
      ItemStack result = recipe.assemble(this.inputView(), this.level.registryAccess()).copy();
      recipe.consume(this.inputView());

      for (int slot = 0; slot < this.kind.inputSlots(); slot++) {
         if (((ItemStack)this.items.get(slot)).isEmpty()) {
            this.items.set(slot, ItemStack.EMPTY);
         }
      }

      ItemStack output = (ItemStack)this.items.get(this.kind.outputSlot());
      if (output.isEmpty()) {
         this.items.set(this.kind.outputSlot(), result);
      } else {
         output.grow(result.getCount());
      }

      this.inputsDirty = true;
   }

   public Component getDisplayName() {
      return this.kind.title();
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
      return new WorkstationMenu(id, inventory, this.kind, this, this.data);
   }

   public void writeScreenOpeningData(FriendlyByteBuf buf) {
      buf.writeBlockPos(this.worldPosition);
      buf.writeByte(this.kind.ordinal());
   }

   protected void saveAdditional(@NotNull CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      ContainerHelper.saveAllItems(tag, this.items, registries);
      tag.putInt("Progress", this.progress);
      tag.putInt("MaxProgress", this.maxProgress);
      tag.putInt("BurnTime", this.burnTime);
      tag.putInt("MaxBurnTime", this.maxBurnTime);
   }

   protected void loadAdditional(@NotNull CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.items = NonNullList.withSize(this.kind.totalSlots(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(tag, this.items, registries);
      this.progress = tag.getInt("Progress");
      this.maxProgress = tag.getInt("MaxProgress");
      this.burnTime = tag.getInt("BurnTime");
      this.maxBurnTime = tag.getInt("MaxBurnTime");
      this.inputsDirty = true;
   }

   public int getContainerSize() {
      return this.items.size();
   }

   public boolean isEmpty() {
      return this.items.stream().allMatch(ItemStack::isEmpty);
   }

   @NotNull
   public ItemStack getItem(int slot) {
      return (ItemStack)this.items.get(slot);
   }

   @NotNull
   public ItemStack removeItem(int slot, int amount) {
      ItemStack stack = ContainerHelper.removeItem(this.items, slot, amount);
      if (!stack.isEmpty()) {
         this.setChanged();
      }

      return stack;
   }

   @NotNull
   public ItemStack removeItemNoUpdate(int slot) {
      ItemStack stack = ContainerHelper.takeItem(this.items, slot);
      if (!stack.isEmpty()) {
         this.setChanged();
      }

      return stack;
   }

   public void setItem(int slot, @NotNull ItemStack stack) {
      this.items.set(slot, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public void setChanged() {
      this.inputsDirty = true;
      super.setChanged();
   }

   public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
      if (slot == this.kind.outputSlot()) {
         return false;
      } else {
         return this.kind.hasFuel() && slot == this.kind.fuelSlot() ? stack.getBurnTime(null) > 0 : true;
      }
   }

   public boolean stillValid(@NotNull Player player) {
      return Container.stillValidBlockEntity(this, player);
   }

   public void clearContent() {
      this.items.clear();
      this.setChanged();
   }

   public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
      if (side == Direction.DOWN) {
         return new int[]{this.kind.outputSlot()};
      } else if (side == Direction.UP) {
         return this.inputSlotIndices();
      } else {
         return this.kind.hasFuel() ? new int[]{this.kind.fuelSlot()} : this.inputSlotIndices();
      }
   }

   private int[] inputSlotIndices() {
      int[] slots = new int[this.kind.inputSlots()];
      int i = 0;

      while (i < slots.length) {
         slots[i] = i++;
      }

      return slots;
   }

   public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, @Nullable Direction side) {
      return this.canPlaceItem(slot, stack);
   }

   public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction side) {
      return slot == this.kind.outputSlot();
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      for (WorkstationBlock.WorkstationKind kind : WorkstationBlock.WorkstationKind.values()) {
         event.registerBlockEntity(ItemHandler.BLOCK, FPBlocks.typeFor(kind), (station, side) -> side == null ? null : new SidedInvWrapper(station, side));
      }
   }
}
