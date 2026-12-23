package com.mrcrayfish.furniture.refurbished.blockentity;

import com.google.common.base.Preconditions;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.crafting.ContainerInput;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardCombiningRecipe;
import com.mrcrayfish.furniture.refurbished.util.BlockEntityHelper;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CuttingBoardBlockEntity extends BasicLootBlockEntity {
   private final CachedCheck<SingleRecipeInput, ? extends SingleItemRecipe> slicingRecipeCache;
   private final CachedCheck<ContainerInput, CuttingBoardCombiningRecipe> combiningRecipeCache;
   private final CachedCheck<SingleRecipeInput, ? extends SingleItemRecipe> outputCache;
   protected final int useableContainerSize;
   protected boolean sync;
   protected boolean canExtract;
   protected boolean placedByPlayer;

   public CuttingBoardBlockEntity(BlockPos pos, BlockState state) {
      this(
         (BlockEntityType<?>)ModBlockEntities.CUTTING_BOARD.get(),
         pos,
         state,
         5,
         (RecipeType<? extends SingleItemRecipe>)ModRecipeTypes.CUTTING_BOARD_SLICING.get(),
         (RecipeType<CuttingBoardCombiningRecipe>)ModRecipeTypes.CUTTING_BOARD_COMBINING.get()
      );
   }

   public CuttingBoardBlockEntity(
      BlockEntityType<?> type,
      BlockPos pos,
      BlockState state,
      int containerSize,
      RecipeType<? extends SingleItemRecipe> slicingRecipeType,
      RecipeType<CuttingBoardCombiningRecipe> combiningRecipeType
   ) {
      super(type, pos, state, containerSize + 1);
      this.useableContainerSize = containerSize;
      this.slicingRecipeCache = RecipeManager.createCheck(slicingRecipeType);
      this.combiningRecipeCache = RecipeManager.createCheck(combiningRecipeType);
      this.outputCache = RecipeManager.createCheck(slicingRecipeType);
   }

   @Override
   public boolean isMatchingContainerMenu(AbstractContainerMenu menu) {
      return false;
   }

   protected Component getDefaultName() {
      return Utils.translation("container", "cutting_board");
   }

   protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory) {
      return null;
   }

   public boolean placeItem(ItemStack heldItem) {
      int placeIndex = this.getPlaceIndex();
      if (this.canPlaceItem(placeIndex, heldItem)) {
         ItemStack copy = heldItem.copy();
         copy.setCount(1);
         heldItem.shrink(1);
         if (!this.level.isClientSide()) {
            this.placedByPlayer = true;
            this.canExtract = false;
            this.playPlaceIngredientSound(1.0F);
         }

         this.setItem(placeIndex, copy);
         return true;
      } else {
         return false;
      }
   }

   public void removeItem() {
      int removeIndex = this.getHeadIndex();
      if (removeIndex >= 0 && !this.getItem(removeIndex).isEmpty()) {
         ItemStack stack = this.getItem(removeIndex);
         this.spawnItemIntoLevel(this.level, stack);
         this.setItem(removeIndex, ItemStack.EMPTY);
         this.canExtract = false;
      }
   }

   public boolean sliceItem(Level level, boolean spawnIntoLevel) {
      int sliceIndex = this.getHeadIndex();
      if (sliceIndex != 0) {
         return false;
      }

      ItemStack input = this.getItem(sliceIndex);
      Optional<? extends SingleItemRecipe> recipe = this.getSlicingRecipe(input);
      if (recipe.isPresent()) {
         if (!this.level.isClientSide()) {
            level.playSound(null, this.worldPosition, (SoundEvent)ModSounds.ITEM_KNIFE_CHOP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            this.spawnSliceParticles(input);
            this.spawnSliceResultFromRecipe(sliceIndex, recipe.get(), spawnIntoLevel);
         }

         return true;
      } else {
         return false;
      }
   }

   private void spawnSliceParticles(ItemStack stack) {
      if (this.level instanceof ServerLevel serverLevel) {
         BlockPos pos = this.worldPosition;
         RandomSource rand = serverLevel.getRandom();

         for (int i = 0; i < 8; i++) {
            serverLevel.sendParticles(
               new ItemParticleOption(ParticleTypes.ITEM, stack),
               pos.getX() + 0.5,
               pos.getY() + 0.1,
               pos.getZ() + 0.5,
               1,
               rand.nextGaussian() * 0.15,
               rand.nextDouble() * 0.2,
               rand.nextGaussian() * 0.15,
               0.0
            );
         }
      }
   }

   private void spawnMagicParticles() {
      if (this.level instanceof ServerLevel serverLevel) {
         BlockPos pos = this.worldPosition;
         RandomSource rand = serverLevel.getRandom();

         for (int i = 0; i < 8; i++) {
            double x = pos.getX() + 0.5 + 0.3 * rand.nextGaussian();
            double y = pos.getY() + 0.1;
            double z = pos.getZ() + 0.5 + 0.3 * rand.nextGaussian();
            serverLevel.sendParticles(
               ParticleTypes.COMPOSTER, x, y, z, 1, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, 0.0
            );
         }
      }
   }

   private void spawnSliceResultFromRecipe(int sliceIndex, SingleItemRecipe recipe, boolean spawnIntoLevel) {
      Preconditions.checkNotNull(this.level);
      ItemStack result = recipe.getResultItem(this.level.registryAccess());
      if (spawnIntoLevel) {
         this.spawnItemIntoLevel(this.level, result);
         this.setItem(sliceIndex, ItemStack.EMPTY);
      } else {
         this.setItem(sliceIndex, result.copy());
         this.canExtract = true;
      }
   }

   private void spawnItemIntoLevel(Level level, ItemStack stack) {
      BlockPos pos = this.worldPosition;
      ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5, stack.copy());
      entity.setDefaultPickUpDelay();
      entity.setDeltaMovement(new Vec3(0.0, 0.15, 0.0));
      level.addFreshEntity(entity);
   }

   private void playPlaceIngredientSound(float pitch) {
      Level level = Objects.requireNonNull(this.level);
      Vec3 vec = Vec3.atBottomCenterOf(this.worldPosition);
      level.playSound(
         null,
         vec.x,
         vec.y,
         vec.z,
         (SoundEvent)ModSounds.BLOCK_CUTTING_BOARD_PLACED_INGREDIENT.get(),
         SoundSource.PLAYERS,
         1.0F,
         pitch + 0.05F * (float)level.random.nextGaussian()
      );
   }

   public int getPlaceIndex() {
      return this.getHeadIndex() + 1;
   }

   public int getHeadIndex() {
      for (int i = this.useableContainerSize - 1; i >= 0; i--) {
         if (!this.getItem(i).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean canPlaceItem(int slotIndex, ItemStack stack) {
      return slotIndex >= 0
         && slotIndex < this.useableContainerSize
         && slotIndex == this.getPlaceIndex()
         && this.isSlotInsertable(slotIndex)
         && this.canPlaceOnTop(stack);
   }

   public boolean canTakeItem(Container container, int slotIndex, ItemStack stack) {
      return slotIndex >= 0 && slotIndex < this.useableContainerSize && slotIndex == this.getHeadIndex() && this.canExtract
         ? this.outputCache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(this.level)).isEmpty()
         : false;
   }

   public void setItem(int slotIndex, ItemStack stack) {
      super.setItem(slotIndex, stack);
      if (!stack.isEmpty() && this.getHeadIndex() >= 0 && !Objects.requireNonNull(this.level).isClientSide()) {
         this.craftCombiningRecipe(this.placedByPlayer);
      }
   }

   public ItemStack removeItem(int slotIndex, int count) {
      ItemStack stack = super.removeItem(slotIndex, count);
      if (this.isEmpty()) {
         this.canExtract = false;
      }

      return stack;
   }

   @Override
   protected boolean isSlotInsertable(int slotIndex) {
      ItemStack target = this.getItem(slotIndex);
      return target.isEmpty() || target.getCount() < target.getMaxStackSize() && target.getCount() < 1;
   }

   public boolean canPlaceOnTop(ItemStack stack) {
      return this.getNextCombiningRecipe(stack).isPresent() || this.getHeadIndex() == -1 && this.getSlicingRecipe(stack).isPresent();
   }

   private Optional<? extends SingleItemRecipe> getSlicingRecipe(ItemStack stack) {
      return this.slicingRecipeCache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(this.level)).map(RecipeHolder::value);
   }

   private Optional<CuttingBoardCombiningRecipe> getCombiningRecipe() {
      return this.combiningRecipeCache.getRecipeFor(new ContainerInput(this), Objects.requireNonNull(this.level)).map(RecipeHolder::value);
   }

   private Optional<CuttingBoardCombiningRecipe> getNextCombiningRecipe(ItemStack stack) {
      int placeIndex = this.getPlaceIndex();
      if (placeIndex >= this.useableContainerSize) {
         return Optional.empty();
      }

      Container container = new SimpleContainer(placeIndex + 1);
      IntStream.range(0, placeIndex + 1).forEach(index -> container.setItem(index, this.getItem(index)));
      container.setItem(container.getContainerSize() - 1, stack);
      return this.combiningRecipeCache.getRecipeFor(new ContainerInput(container), Objects.requireNonNull(this.level)).map(RecipeHolder::value);
   }

   private void craftCombiningRecipe(boolean spawnIntoLevel) {
      this.placedByPlayer = false;
      Optional<CuttingBoardCombiningRecipe> optional = this.getCombiningRecipe();
      if (!optional.isEmpty()) {
         CuttingBoardCombiningRecipe recipe = optional.get();
         if (recipe.completelyMatches(this)) {
            Level level = Objects.requireNonNull(this.level);
            ItemStack stack = recipe.assemble(new ContainerInput(this), level.registryAccess());
            List<ItemStack> remainingItems = this.getCraftingRemainingItems();
            this.clearContent();
            this.setChanged();
            this.spawnSliceParticles(stack);
            this.spawnMagicParticles();
            Vec3 center = Vec3.atBottomCenterOf(this.worldPosition);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (spawnIntoLevel) {
               this.spawnItemIntoLevel(level, stack);
               remainingItems.forEach(item -> this.spawnItemIntoLevel(this.level, item));
            } else {
               this.setItem(0, stack);

               for (int i = 0; i < remainingItems.size() && i < this.useableContainerSize; i++) {
                  this.setItem(i + 1, remainingItems.get(i));
               }

               this.canExtract = true;
            }
         }
      }
   }

   private List<ItemStack> getCraftingRemainingItems() {
      List<ItemStack> remainingItems = new ArrayList<>();

      for (int i = 0; i < this.useableContainerSize; i++) {
         ItemStack stack = this.getItem(i);
         if (!stack.isEmpty() && stack.getItem().hasCraftingRemainingItem()) {
            Item item = stack.getItem().getCraftingRemainingItem();
            if (item != null) {
               remainingItems.add(new ItemStack(item));
            }
         }
      }

      return remainingItems;
   }

   public void setChanged() {
      super.setChanged();
      this.sync();
   }

   protected void sync() {
      this.sync = true;
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, CuttingBoardBlockEntity entity) {
      if (entity.sync) {
         BlockEntityHelper.sendCustomUpdate(entity, BlockEntity::getUpdateTag);
         entity.sync = false;
      }
   }

   @Nullable
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider provider) {
      return (R)this.saveWithoutMetadata(provider);
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putBoolean("CanExtract", this.canExtract);
      tag.putBoolean("PlacedByPlayer", this.placedByPlayer);
   }

   @Override
   public void loadAdditional(CompoundTag compound, Provider provider) {
      super.loadAdditional(compound, provider);
      if (compound.contains("CanExtract", 1)) {
         this.canExtract = compound.getBoolean("CanExtract");
      }

      if (compound.contains("PlacedByPlayer", 1)) {
         this.placedByPlayer = compound.getBoolean("PlacedByPlayer");
      }
   }
}
