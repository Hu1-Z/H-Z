package com.ordana.immersive_weathering.blocks.soil_types;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class PermafrostBlock extends FallingBlock {
   public static final MapCodec<PermafrostBlock> CODEC = simpleCodec(PermafrostBlock::new);

   protected MapCodec<? extends FallingBlock> codec() {
      return CODEC;
   }

   public PermafrostBlock(Properties properties) {
      super(properties);
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (random.nextInt(25) == 1) {
         BlockPos blockpos = pos.below();
         BlockState blockstate = level.getBlockState(blockpos);
         if (!blockstate.canOcclude() || !blockstate.isFaceSturdy(level, blockpos, Direction.UP)) {
            double d0 = pos.getX() + random.nextDouble();
            double d1 = pos.getY() - 0.05;
            double d2 = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.DRIPPING_WATER, d0, d1, d2, 0.0, 0.0, 0.0);
         }
      }
   }

   public boolean isRandomlyTicking(BlockState state) {
      return true;
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (isFree(level.getBlockState(pos.below())) && pos.getY() >= level.getMinBuildHeight()) {
         FallingBlockEntity fallingBlockEntity = FallingBlockEntity.fall(level, pos, state);
         this.falling(fallingBlockEntity);
      }
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (this.canMelt(level, pos)) {
         level.scheduleTick(pos, this, this.getDelayAfterPlace());
      }
   }

   public boolean canMelt(Level level, BlockPos pos) {
      boolean melt = false;

      for (Direction dir : Direction.values()) {
         int brightness = level.getBrightness(LightLayer.BLOCK, pos.relative(dir));
         boolean water = level.getFluidState(pos.relative(dir)).is(FluidTags.WATER);
         if (brightness > 11 || water) {
            melt = true;
         }
      }

      return melt;
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      return state;
   }

   public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaceableState, FallingBlockEntity fallingBlock) {
      if (level.random.nextBoolean()) {
         level.destroyBlock(pos, false);
      }
   }
}
