package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class ProcessingContainerBlockEntity extends BasicLootBlockEntity implements IProcessingBlock {
   protected static final int[] NO_SLOTS = new int[0];
   private final CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe> inputRecipeCache;
   private final CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe>[] processRecipeCache;
   private final CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe> outputRecipeCache;
   protected int totalProcessingTime;
   protected int processingTime;
   protected int energy;

   public ProcessingContainerBlockEntity(
      BlockEntityType<?> type, BlockPos pos, BlockState state, int containerSize, RecipeType<? extends ProcessingRecipe> recipeType
   ) {
      super(type, pos, state, containerSize);
      this.inputRecipeCache = RecipeManager.createCheck(recipeType);
      this.processRecipeCache = this.createCacheArray(this.getInputSlots().length, () -> RecipeManager.createCheck(recipeType));
      this.outputRecipeCache = RecipeManager.createCheck(recipeType);
   }

   protected abstract int[] getInputSlots();

   protected abstract int[] getOutputSlots();

   protected abstract int[] getEnergySlots();

   protected boolean shouldProcessAll() {
      return false;
   }

   protected int getEnergyFor(ItemStack stack) {
      return 0;
   }

   protected void onConsumeEnergy(ItemStack stack) {
   }

   protected boolean handleProcessed(ItemStack stack) {
      return false;
   }

   @Override
   public int getEnergy() {
      return this.energy;
   }

   @Override
   public void addEnergy(int energy) {
      this.energy += energy;
      this.setChanged();
   }

   @Override
   public boolean requiresEnergy() {
      return this.getEnergySlots().length > 0;
   }

   @Override
   public int retrieveEnergy(boolean consume) {
      int[] slots = this.getEnergySlots();

      for (int slot : slots) {
         ItemStack stack = this.getItem(slot);
         if (!stack.isEmpty()) {
            int energy = this.getEnergyFor(stack);
            if (energy > 0) {
               if (consume) {
                  this.onConsumeEnergy(stack);
                  stack.shrink(1);
                  this.setChanged();
               }

               return energy;
            }
         }
      }

      return 0;
   }

   @Override
   public int updateAndGetTotalProcessingTime() {
      int time = 0;
      int[] slots = this.getInputSlots();

      for (int i = 0; i < slots.length; i++) {
         int slot = slots[i];
         ItemStack stack = this.getItem(slot);
         if (!stack.isEmpty()) {
            Optional<? extends ProcessingRecipe> optional = this.getRecipe(this.processRecipeCache[i], stack);
            if (optional.isPresent()) {
               time = Math.max(time, optional.get().getTime());
               if (!this.shouldProcessAll()) {
                  break;
               }
            }
         }
      }

      if (this.totalProcessingTime != time) {
         this.totalProcessingTime = time;
         this.setChanged();
      }

      return this.totalProcessingTime;
   }

   @Override
   public int getTotalProcessingTime() {
      return this.totalProcessingTime;
   }

   @Override
   public int getProcessingTime() {
      return this.processingTime;
   }

   @Override
   public void setProcessingTime(int time) {
      if (time != this.processingTime) {
         this.setChanged();
      }

      this.processingTime = time;
   }

   @Override
   public boolean canProcess() {
      return this.canProcessInput();
   }

   protected final boolean canProcessInput() {
      int[] slots = this.getInputSlots();

      for (int i = 0; i < slots.length; i++) {
         int slot = slots[i];
         ItemStack stack = this.getItem(slot);
         if (!stack.isEmpty()) {
            Optional<? extends ProcessingRecipe> optional = this.getRecipe(this.processRecipeCache[i], stack);
            if (optional.isEmpty()) {
               return false;
            }

            ItemStack result = optional.get().getResultItem(this.level.registryAccess());
            if (!this.canOutput(stack, result)) {
               return false;
            }

            if (!this.shouldProcessAll()) {
               return true;
            }
         }
      }

      return !this.isInputEmpty();
   }

   @Override
   public void onCompleteProcess() {
      int[] slots = this.getInputSlots();

      for (int i = 0; i < slots.length; i++) {
         int slot = slots[i];
         ItemStack stack = this.getItem(slot);
         if (!stack.isEmpty()) {
            Item remainingItem = stack.getItem().getCraftingRemainingItem();
            Optional<? extends ProcessingRecipe> optional = this.getRecipe(this.processRecipeCache[i], stack);
            ItemStack result = optional.<ItemStack>map(recipe -> recipe.getResultItem(this.level.registryAccess())).orElse(ItemStack.EMPTY);
            stack.shrink(1);
            if (!result.isEmpty()) {
               ItemStack copy = result.copy();
               if (!this.handleProcessed(copy)) {
                  this.pushOutput(copy);
                  this.setChanged();
               }

               if (remainingItem != null) {
                  if (stack.isEmpty()) {
                     this.setItem(slot, new ItemStack(remainingItem));
                  } else {
                     Vec3 pos = this.getBlockPos().getCenter().add(0.0, 0.5, 0.0);
                     Containers.dropItemStack(this.level, pos.x, pos.y, pos.z, new ItemStack(remainingItem));
                  }
               }
            }

            if (!this.shouldProcessAll()) {
               return;
            }
         }
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, ProcessingContainerBlockEntity processor) {
      processor.processTick();
   }

   protected boolean canOutput(ItemStack input, ItemStack result) {
      if (result.isEmpty()) {
         return false;
      }

      int count = 0;
      int[] slots = this.getOutputSlots();

      for (int slot : slots) {
         ItemStack stack = this.getItem(slot);
         if (stack.isEmpty()) {
            return true;
         }

         if (this.isOutputInput(slot) && input.getItem().getCraftingRemainingItem() == null) {
            return true;
         }

         if (ItemStack.isSameItemSameComponents(result, stack)) {
            count += stack.getMaxStackSize() - stack.getCount();
         }
      }

      return count >= result.getCount();
   }

   protected boolean isOutputInput(int outputSlotIndex) {
      return this.getMaxStackSize() == 1 && this.slotsContains(this.getInputSlots(), outputSlotIndex);
   }

   protected void pushOutput(ItemStack result) {
      int[] slots = this.getOutputSlots();

      for (int slot : slots) {
         ItemStack stack = this.getItem(slot);
         if (stack.isEmpty()) {
            this.setItem(slot, result);
            return;
         }

         if (ItemStack.isSameItemSameComponents(result, stack) && stack.getCount() < stack.getMaxStackSize()) {
            int count = Math.min(result.getCount(), stack.getMaxStackSize() - stack.getCount());
            stack.grow(count);
            result.shrink(count);
            if (result.isEmpty()) {
               return;
            }
         }
      }
   }

   protected boolean isInputEmpty() {
      int[] slots = this.getInputSlots();

      for (int slot : slots) {
         ItemStack stack = this.getItem(slot);
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return slots.length > 0;
   }

   private Optional<? extends ProcessingRecipe> getRecipe(CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe> cache, ItemStack stack) {
      return cache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(this.level)).map(RecipeHolder::value);
   }

   public boolean isRecipe(ItemStack stack) {
      return this.inputRecipeCache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(this.level)).isPresent();
   }

   @Override
   public boolean canPlaceItem(int slotIndex, ItemStack stack) {
      if (this.slotsContains(this.getInputSlots(), slotIndex)) {
         return this.isSlotInsertable(slotIndex);
      } else {
         return !this.slotsContains(this.getEnergySlots(), slotIndex) ? false : this.getEnergyFor(stack) > 0 && this.isSlotInsertable(slotIndex);
      }
   }

   public boolean canTakeItem(Container container, int slotIndex, ItemStack stack) {
      if (this.slotsContains(this.getOutputSlots(), slotIndex)) {
         return this.isOutputInput(slotIndex) ? this.getRecipe(this.outputRecipeCache, stack).isEmpty() : true;
      } else {
         return false;
      }
   }

   protected boolean slotsContains(int[] slots, int slotIndex) {
      for (int slot : slots) {
         if (slot == slotIndex) {
            return true;
         }
      }

      return false;
   }

   protected CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe>[] createCacheArray(
      int size, Supplier<CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe>> fill
   ) {
      CachedCheck<?, ?>[] array = new CachedCheck[size];

      for (int i = 0; i < array.length; i++) {
         array[i] = fill.get();
      }

      return (CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe>[])array;
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("MaxProcessTime", 3)) {
         this.totalProcessingTime = tag.getInt("MaxProcessTime");
      }

      if (tag.contains("ProcessTime", 3)) {
         this.processingTime = tag.getInt("ProcessTime");
      }

      if (tag.contains("Energy", 3)) {
         this.energy = tag.getInt("Energy");
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putInt("MaxProcessTime", this.totalProcessingTime);
      tag.putInt("ProcessTime", this.processingTime);
      tag.putInt("Energy", this.energy);
   }
}
