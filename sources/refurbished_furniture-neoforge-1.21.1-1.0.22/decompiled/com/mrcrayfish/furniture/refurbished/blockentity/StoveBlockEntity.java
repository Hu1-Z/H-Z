package com.mrcrayfish.furniture.refurbished.blockentity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mrcrayfish.furniture.refurbished.block.StoveBlock;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.inventory.IContainerHolder;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.BlockEntityHelper;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.lang.ref.WeakReference;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.Nameable;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class StoveBlockEntity
   extends ElectricityModuleLootBlockEntity
   implements IProcessingBlock,
   IHeatingSource,
   IPowerSwitch,
   IHomeControlDevice,
   Nameable,
   StackedContentsCompatible {
   public static final int[] INPUT_SLOTS = new int[]{0, 1, 2};
   public static final int[] OUTPUT_SLOTS = new int[]{3, 4, 5};
   public static final int DATA_POWERED = 0;
   public static final int DATA_ENABLED = 1;
   public static final int DATA_PROGRESS_1 = 2;
   public static final int DATA_PROGRESS_2 = 3;
   public static final int DATA_PROGRESS_3 = 4;
   public static final int DATA_TOTAL_PROGRESS_1 = 5;
   public static final int DATA_TOTAL_PROGRESS_2 = 6;
   public static final int DATA_TOTAL_PROGRESS_3 = 7;
   protected final ImmutableList<StoveBlockEntity.CookingSpace> spaces;
   protected boolean enabled;
   protected boolean processing;
   protected int totalProcessingTime;
   protected int processingTime;
   protected WeakReference<ICookingBlock> cookingBlockRef;
   protected boolean sync;
   @Nullable
   protected StoveContainer container;
   protected final ContainerData data = new BuildableContainerData(builder -> {
      builder.add(0, () -> this.isNodePowered() ? 1 : 0, value -> {});
      builder.add(1, () -> this.enabled ? 1 : 0, value -> {});
      builder.add(2, () -> this.getCookingSpaces(0).bakingTime, value -> {});
      builder.add(3, () -> this.getCookingSpaces(1).bakingTime, value -> {});
      builder.add(4, () -> this.getCookingSpaces(2).bakingTime, value -> {});
      builder.add(5, () -> this.getCookingSpaces(0).totalBakingTime, value -> {});
      builder.add(6, () -> this.getCookingSpaces(1).totalBakingTime, value -> {});
      builder.add(7, () -> this.getCookingSpaces(2).totalBakingTime, value -> {});
   });

   public StoveBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)ModBlockEntities.STOVE.get(), pos, state);
   }

   public StoveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state, 6);
      this.spaces = (ImmutableList<StoveBlockEntity.CookingSpace>)Util.make(
         () -> {
            Builder<StoveBlockEntity.CookingSpace> builder = ImmutableList.builderWithExpectedSize(3);
            IntStream.range(0, 3)
               .forEach(i -> builder.add(new StoveBlockEntity.CookingSpace(i, i + 3, (RecipeType<? extends ProcessingRecipe>)ModRecipeTypes.OVEN_BAKING.get())));
            return builder.build();
         }
      );
   }

   private StoveBlockEntity.CookingSpace getCookingSpaces(int index) {
      return (StoveBlockEntity.CookingSpace)this.spaces.get(index);
   }

   @Override
   public int[] getSlotsForFace(Direction direction) {
      return direction == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOTS;
   }

   @Override
   public int getEnergy() {
      return 0;
   }

   @Override
   public void addEnergy(int energy) {
   }

   @Override
   public boolean requiresEnergy() {
      return false;
   }

   @Override
   public int retrieveEnergy(boolean simulate) {
      return 0;
   }

   @Override
   public int updateAndGetTotalProcessingTime() {
      int time = 0;
      ICookingBlock block = this.getCookingBlock();
      if (block != null) {
         time = block.getTimeToCook();
      }

      if (this.totalProcessingTime != time) {
         this.totalProcessingTime = time;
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
      boolean changed = false;
      if (this.processingTime == 0 && time > this.processingTime) {
         ICookingBlock block = this.getCookingBlock();
         if (block != null) {
            block.onStartCooking();
         }

         this.processing = true;
         this.sync();
         changed = true;
      } else if (time == 0 && time < this.processingTime) {
         ICookingBlock block = this.getCookingBlock();
         if (block != null) {
            block.onStopCooking();
         }

         this.processing = false;
         this.sync();
         changed = true;
      }

      if (this.processingTime != time) {
         this.processingTime = time;
         changed = true;
      }

      if (changed) {
         this.setChanged();
      }
   }

   @Override
   public void onCompleteProcess() {
      ICookingBlock block = this.getCookingBlock();
      if (block != null) {
         block.onCompleteCooking();
         this.processing = false;
         this.setChanged();
         this.sync();
      }
   }

   @Override
   public boolean canProcess() {
      if (this.isNodePowered() && this.enabled) {
         ICookingBlock block = this.getCookingBlock();
         return block != null && block.canCook();
      } else {
         return false;
      }
   }

   @Nullable
   public ICookingBlock getCookingBlock() {
      if (this.cookingBlockRef != null) {
         ICookingBlock block = this.cookingBlockRef.get();
         if (block != null && !block.getBlockEntity().isRemoved()) {
            return block;
         }

         this.cookingBlockRef = null;
      }

      if (this.level instanceof ServerLevel serverLevel && serverLevel.getBlockEntity(this.worldPosition.above()) instanceof ICookingBlock cookingBlock) {
         this.cookingBlockRef = new WeakReference<>(cookingBlock);
         return cookingBlock;
      } else {
         return null;
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, StoveBlockEntity stove) {
      stove.processTick();
      stove.spaces.forEach(IProcessingBlock::processTick);
      if (stove.sync) {
         BlockEntityHelper.sendCustomUpdate(stove, BlockEntity::getUpdateTag);
         stove.sync = false;
      }
   }

   protected Component getDefaultName() {
      return Utils.translation("container", "stove");
   }

   protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory) {
      return Services.MENU.createStoveMenu(windowId, playerInventory, this, this.data);
   }

   @Override
   public boolean isMatchingContainerMenu(AbstractContainerMenu menu) {
      return menu instanceof IContainerHolder holder && holder.container() == this;
   }

   @Override
   public void onOpen(Level level, BlockPos pos, BlockState state) {
      Vec3 center = Vec3.atCenterOf(this.worldPosition).relative(((Direction)state.getValue(StoveBlock.DIRECTION)).getOpposite(), 0.5);
      level.playSound(
         null, center.x, center.y, center.z, (SoundEvent)ModSounds.BLOCK_STOVE_OPEN.get(), SoundSource.BLOCKS, 1.0F, 0.9F + 0.1F * level.random.nextFloat()
      );
      this.setDoorState(state, true);
   }

   @Override
   public void onClose(Level level, BlockPos pos, BlockState state) {
      Vec3 center = Vec3.atCenterOf(this.worldPosition).relative(((Direction)state.getValue(StoveBlock.DIRECTION)).getOpposite(), 0.5);
      level.playSound(
         null, center.x, center.y, center.z, (SoundEvent)ModSounds.BLOCK_STOVE_CLOSE.get(), SoundSource.BLOCKS, 1.0F, 0.9F + 0.1F * level.random.nextFloat()
      );
      this.setDoorState(state, false);
   }

   private void setDoorState(BlockState state, boolean open) {
      Level level = this.getLevel();
      if (level != null) {
         level.setBlock(this.getBlockPos(), (BlockState)state.setValue(StoveBlock.OPEN, open), 3);
      }
   }

   @Override
   public boolean isProcessing() {
      return this.processing;
   }

   @Override
   public boolean isHeating() {
      BlockState state = this.getBlockState();
      return state.hasProperty(StoveBlock.LIT) && (Boolean)state.getValue(StoveBlock.LIT);
   }

   public void onDestroyed(BlockPos pos) {
      if (this.isProcessing()) {
         Level level = this.getLevel();
         if (level != null && level.getBlockEntity(pos.above()) instanceof ICookingBlock cooking) {
            cooking.onStopCooking();
         }
      }
   }

   public void onNeighbourChanged() {
      this.container = null;
   }

   public void setBlockState(BlockState state) {
      super.setBlockState(state);
      this.container = null;
   }

   public WorldlyContainer getContainer() {
      if (this.container == null) {
         ICookingBlock cookingBlock = this.getCookingBlock();
         if (cookingBlock != null && cookingBlock.getBlockEntity() instanceof Container cookingContainer) {
            this.container = new StoveContainer(this, cookingBlock, cookingContainer);
         }
      } else if (!this.container.isValid()) {
         this.container = null;
      }

      return (WorldlyContainer)(this.container != null ? this.container : this);
   }

   protected void sync() {
      this.sync = true;
   }

   @Nullable
   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(Provider provider) {
      return (R)this.saveWithoutMetadata(provider);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("Processing", 1)) {
         this.processing = tag.getBoolean("Processing");
      }

      if (tag.contains("TotalProcessingTime", 3)) {
         this.totalProcessingTime = tag.getInt("TotalProcessingTime");
      }

      if (tag.contains("ProcessingTime", 3)) {
         this.processingTime = tag.getInt("ProcessingTime");
      }

      if (tag.contains("Enabled", 1)) {
         this.enabled = tag.getBoolean("Enabled");
      }

      this.readCookingSpaces(tag);
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putBoolean("Processing", this.processing);
      tag.putInt("TotalProcessingTime", this.totalProcessingTime);
      tag.putInt("ProcessingTime", this.processingTime);
      tag.putBoolean("Enabled", this.enabled);
      this.writeCookingSpaces(tag);
   }

   @Override
   public boolean isNodePowered() {
      BlockState state = this.getBlockState();
      return state.hasProperty(StoveBlock.POWERED) && (Boolean)state.getValue(StoveBlock.POWERED);
   }

   @Override
   public void setNodePowered(boolean powered) {
      BlockState state = this.getBlockState();
      if (state.hasProperty(StoveBlock.POWERED)) {
         state = (BlockState)state.setValue(StoveBlock.POWERED, powered);
      }

      if (state.hasProperty(StoveBlock.LIT)) {
         state = (BlockState)state.setValue(StoveBlock.LIT, powered && this.enabled);
      }

      this.level.setBlock(this.worldPosition, state, 3);
   }

   @Override
   public void togglePower() {
      this.enabled = !this.enabled;
      this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(StoveBlock.LIT, this.isNodePowered() && this.enabled), 3);
      this.setChanged();
      this.sync();
   }

   @Override
   public BlockPos getDevicePos() {
      return this.worldPosition;
   }

   @Override
   public boolean isDeviceEnabled() {
      return this.enabled;
   }

   @Override
   public void toggleDeviceState() {
      this.enabled = !this.enabled;
      this.setChanged();
      BlockEntityHelper.sendCustomUpdate(this, BlockEntity::getUpdateTag);
   }

   @Override
   public void setDeviceState(boolean enabled) {
      this.enabled = enabled;
      this.setChanged();
      BlockEntityHelper.sendCustomUpdate(this, BlockEntity::getUpdateTag);
   }

   @Override
   public Component getDeviceName() {
      return this.hasCustomName() ? this.getCustomName() : this.getDefaultName();
   }

   private CompoundTag writeCookingSpaces(CompoundTag compound) {
      ListTag list = new ListTag();

      for (int i = 0; i < this.spaces.size(); i++) {
         CompoundTag tag = new CompoundTag();
         ((StoveBlockEntity.CookingSpace)this.spaces.get(i)).writeToTag(tag);
         tag.putInt("Position", i);
         list.add(tag);
      }

      compound.put("CookingSpaces", list);
      return compound;
   }

   private void readCookingSpaces(CompoundTag compound) {
      if (compound.contains("CookingSpaces", 9)) {
         ListTag list = compound.getList("CookingSpaces", 10);
         list.forEach(nbt -> {
            CompoundTag tag = (CompoundTag)nbt;
            if (tag.contains("Position", 3)) {
               int position = tag.getInt("Position");
               if (position >= 0 && position < this.spaces.size()) {
                  ((StoveBlockEntity.CookingSpace)this.spaces.get(position)).readFromTag(tag);
               }
            }
         });
      }
   }

   public void fillStackedContents(StackedContents contents) {
      for (ItemStack stack : this.items) {
         contents.accountStack(stack);
      }
   }

   protected class CookingSpace implements IProcessingBlock {
      private final int inputIndex;
      private final int outputIndex;
      private final CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe> inputRecipeCache;
      private int totalBakingTime;
      private int bakingTime;

      public CookingSpace(int inputIndex, int outputIndex, RecipeType<? extends ProcessingRecipe> recipeType) {
         this.inputIndex = inputIndex;
         this.outputIndex = outputIndex;
         this.inputRecipeCache = RecipeManager.createCheck(recipeType);
      }

      @Override
      public int getEnergy() {
         return 0;
      }

      @Override
      public void addEnergy(int energy) {
      }

      @Override
      public boolean requiresEnergy() {
         return false;
      }

      @Override
      public int retrieveEnergy(boolean simulate) {
         return 0;
      }

      @Override
      public int updateAndGetTotalProcessingTime() {
         int time = 0;
         Optional<? extends ProcessingRecipe> optional = this.getRecipe();
         if (optional.isPresent()) {
            time = Math.max(time, optional.get().getTime());
         }

         if (this.totalBakingTime != time) {
            this.totalBakingTime = time;
            StoveBlockEntity.this.setChanged();
         }

         return this.totalBakingTime;
      }

      @Override
      public int getTotalProcessingTime() {
         return this.totalBakingTime;
      }

      @Override
      public int getProcessingTime() {
         return this.bakingTime;
      }

      @Override
      public void setProcessingTime(int time) {
         this.bakingTime = time;
         StoveBlockEntity.this.setChanged();
      }

      @Override
      public void onCompleteProcess() {
         ItemStack stack = StoveBlockEntity.this.getItem(this.inputIndex);
         if (!stack.isEmpty()) {
            Item remainingItem = stack.getMaxStackSize() == 1 ? stack.getItem().getCraftingRemainingItem() : null;
            Optional<? extends ProcessingRecipe> optional = this.getRecipe();
            Level level = Objects.requireNonNull(StoveBlockEntity.this.getLevel());
            ItemStack result = optional.<ItemStack>map(recipe -> recipe.getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
            stack.shrink(1);
            if (!result.isEmpty()) {
               ItemStack copy = result.copy();
               ItemStack outputStack = StoveBlockEntity.this.getItem(this.outputIndex);
               if (outputStack.isEmpty()) {
                  StoveBlockEntity.this.setItem(this.outputIndex, copy);
               } else if (ItemStack.isSameItemSameComponents(copy, outputStack) && outputStack.getCount() + copy.getCount() <= outputStack.getMaxStackSize()) {
                  outputStack.grow(copy.getCount());
                  StoveBlockEntity.this.setChanged();
               }

               if (remainingItem != null) {
                  if (stack.isEmpty()) {
                     StoveBlockEntity.this.setItem(this.inputIndex, new ItemStack(remainingItem));
                  } else {
                     Vec3 pos = StoveBlockEntity.this.getBlockPos().getCenter().add(0.0, 0.5, 0.0);
                     Containers.dropItemStack(StoveBlockEntity.this.level, pos.x, pos.y, pos.z, new ItemStack(remainingItem));
                  }
               }
            }
         }
      }

      @Override
      public boolean canProcess() {
         if (StoveBlockEntity.this.isNodePowered() && StoveBlockEntity.this.enabled) {
            ItemStack stack = StoveBlockEntity.this.getItem(this.inputIndex);
            if (!stack.isEmpty()) {
               Optional<? extends ProcessingRecipe> optional = this.getRecipe();
               if (optional.isEmpty()) {
                  return false;
               }

               Level level = Objects.requireNonNull(StoveBlockEntity.this.getLevel());
               ItemStack result = optional.get().getResultItem(level.registryAccess());
               return this.canOutput(result);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      private boolean canOutput(ItemStack result) {
         if (result.isEmpty()) {
            return false;
         }

         ItemStack stack = StoveBlockEntity.this.getItem(this.outputIndex);
         return stack.isEmpty() || ItemStack.isSameItemSameComponents(result, stack) && stack.getCount() + result.getCount() <= stack.getMaxStackSize();
      }

      private Optional<? extends ProcessingRecipe> getRecipe() {
         ItemStack stack = StoveBlockEntity.this.getItem(this.inputIndex);
         if (!stack.isEmpty()) {
            Level level = StoveBlockEntity.this.getLevel();
            return this.inputRecipeCache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(level)).map(RecipeHolder::value);
         } else {
            return Optional.empty();
         }
      }

      public void writeToTag(CompoundTag tag) {
         tag.putInt("CookingTime", this.bakingTime);
         tag.putInt("TotalCookingTime", this.totalBakingTime);
      }

      public void readFromTag(CompoundTag tag) {
         if (tag.contains("CookingTime", 3)) {
            this.bakingTime = tag.getInt("CookingTime");
         }

         if (tag.contains("TotalCookingTime", 3)) {
            this.totalBakingTime = tag.getInt("TotalCookingTime");
         }
      }
   }
}
