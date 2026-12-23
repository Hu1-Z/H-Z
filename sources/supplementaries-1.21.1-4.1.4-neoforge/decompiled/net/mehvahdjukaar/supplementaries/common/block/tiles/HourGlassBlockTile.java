package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.stream.IntStream;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.supplementaries.common.block.blocks.HourGlassBlock;
import net.mehvahdjukaar.supplementaries.common.block.hourglass.HourglassTimeData;
import net.mehvahdjukaar.supplementaries.common.block.hourglass.HourglassTimesManager;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class HourGlassBlockTile extends ItemDisplayTile {
   private HourglassTimeData sandData = null;
   private float progress = 0.0F;
   private float prevProgress = 0.0F;
   private int power = 0;
   private ResourceLocation cachedTexture = null;

   public HourGlassBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.HOURGLASS_TILE.get(), pos, state);
   }

   public static void tick(Level pLevel, BlockPos pPos, BlockState pState, HourGlassBlockTile tile) {
      Direction dir = (Direction)pState.getValue(HourGlassBlock.FACING);
      HourglassTimeData data = tile.getSandData();
      if (!data.isEmpty()) {
         tile.prevProgress = tile.progress;
         if (dir == Direction.UP && tile.progress != 1.0F) {
            tile.progress = Math.min(tile.progress + data.getIncrement(), 1.0F);
         } else if (dir == Direction.DOWN && tile.progress != 0.0F) {
            tile.progress = Math.max(tile.progress - data.getIncrement(), 0.0F);
         }
      }

      if (!pLevel.isClientSide) {
         int p;
         if (dir == Direction.DOWN) {
            p = 1 + (int)((1.0F - tile.progress) * 14.0F);
         } else {
            p = 1 + (int)(tile.progress * 14.0F);
         }

         if (p != tile.power) {
            tile.power = p;
            pLevel.updateNeighbourForOutputSignal(pPos, pState.getBlock());
         }
      }
   }

   public void serverSideUpdateWhenChanged(Provider registries) {
      this.sandData = HourglassTimesManager.getInstance(registries).getData(this.getDisplayedItem().getItem());
      int p = this.getDirection() == Direction.DOWN ? 1 : 0;
      int l = this.sandData.light();
      if (l != (Integer)this.getBlockState().getValue(HourGlassBlock.LIGHT_LEVEL) && this.level != null) {
         this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(HourGlassBlock.LIGHT_LEVEL, l), 20);
      }

      this.prevProgress = p;
      this.progress = p;
   }

   public void clientSideUpdateWhenChanged(Provider registries) {
      this.sandData = HourglassTimesManager.getInstance(registries).getData(this.getDisplayedItem().getItem());
      this.cachedTexture = null;
   }

   public HourglassTimeData getSandData() {
      if (this.sandData == null) {
         this.sandData = HourglassTimesManager.getInstance(this.level.registryAccess()).getData(this.getDisplayedItem().getItem());
      }

      return this.sandData;
   }

   public float getProgress(float partialTicks) {
      return Mth.lerp(partialTicks, this.prevProgress, this.progress);
   }

   public ResourceLocation getTexture() {
      if (this.cachedTexture == null) {
         this.cachedTexture = this.getSandData().computeTexture(this.getDisplayedItem(), this.level);
      }

      return this.cachedTexture;
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      this.progress = tag.getFloat("Progress");
      this.prevProgress = tag.getFloat("PrevProgress");
      this.cachedTexture = null;
      this.sandData = null;
      super.loadAdditional(tag, registries);
   }

   public void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putFloat("Progress", this.progress);
      tag.putFloat("PrevProgress", this.prevProgress);
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return this.isEmpty() && !HourglassTimesManager.getInstance(this.level).getData(stack.getItem()).isEmpty();
   }

   public int[] getSlotsForFace(Direction side) {
      return IntStream.range(0, this.getContainerSize()).toArray();
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      return direction == Direction.UP ? this.canPlaceItem(0, stack) : false;
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      Direction dir = (Direction)this.getBlockState().getValue(HourGlassBlock.FACING);
      return dir == Direction.UP && this.progress == 1.0F || dir == Direction.DOWN && this.progress == 0.0F;
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(HourGlassBlock.FACING);
   }

   public int getPower() {
      return this.power;
   }

   public SoundEvent getAddItemSound() {
      return SoundEvents.SAND_PLACE;
   }
}
