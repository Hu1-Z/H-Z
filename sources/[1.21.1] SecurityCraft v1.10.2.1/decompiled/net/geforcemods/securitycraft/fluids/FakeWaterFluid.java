package net.geforcemods.securitycraft.fluids;

import javax.annotation.Nullable;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blocks.FakeWaterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties;

public abstract class FakeWaterFluid extends BaseFlowingFluid {
   protected FakeWaterFluid(Properties properties) {
      super(properties);
   }

   public Fluid getFlowing() {
      return (Fluid)SCContent.FLOWING_FAKE_WATER.get();
   }

   public Fluid getSource() {
      return (Fluid)SCContent.FAKE_WATER.get();
   }

   public Item getBucket() {
      return (Item)SCContent.FAKE_WATER_BUCKET.get();
   }

   public void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
      if (!state.isSource() && !(Boolean)state.getValue(FALLING)) {
         if (random.nextInt(64) == 0) {
            level.playLocalSound(
               pos.getX() + 0.5,
               pos.getY() + 0.5,
               pos.getZ() + 0.5,
               SoundEvents.WATER_AMBIENT,
               SoundSource.BLOCKS,
               random.nextFloat() * 0.25F + 0.75F,
               random.nextFloat() + 0.5F,
               false
            );
         }
      } else if (random.nextInt(10) == 0) {
         level.addParticle(
            ParticleTypes.UNDERWATER, pos.getX() + random.nextFloat(), pos.getY() + random.nextFloat(), pos.getZ() + random.nextFloat(), 0.0, 0.0, 0.0
         );
      }
   }

   @Nullable
   public ParticleOptions getDripParticle() {
      return ParticleTypes.DRIPPING_WATER;
   }

   protected boolean canConvertToSource(Level level) {
      return level.getGameRules().getBoolean(SecurityCraft.RULE_FAKE_WATER_SOURCE_CONVERSION.get());
   }

   public boolean canConvertToSource(FluidState state, Level level, BlockPos pos) {
      return this.canConvertToSource(level);
   }

   protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
      BlockEntity be = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
      Block.dropResources(state, level, pos, be);
   }

   public int getSlopeFindDistance(LevelReader level) {
      return 4;
   }

   public BlockState createLegacyBlock(FluidState state) {
      return (BlockState)((FakeWaterBlock)SCContent.FAKE_WATER_BLOCK.get()).defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
   }

   public boolean isSame(Fluid fluid) {
      return fluid == SCContent.FAKE_WATER.get() || fluid == SCContent.FLOWING_FAKE_WATER.get();
   }

   public int getDropOff(LevelReader level) {
      return 1;
   }

   public int getTickDelay(LevelReader level) {
      return 5;
   }

   protected float getExplosionResistance() {
      return 100.0F;
   }

   public static class Flowing extends FakeWaterFluid {
      public Flowing(Properties properties) {
         super(properties);
      }

      protected void createFluidStateDefinition(Builder<Fluid, FluidState> builder) {
         super.createFluidStateDefinition(builder);
         builder.add(new Property[]{LEVEL});
      }

      public int getAmount(FluidState state) {
         return (Integer)state.getValue(LEVEL);
      }

      public boolean isSource(FluidState state) {
         return false;
      }
   }

   public static class Source extends FakeWaterFluid {
      public Source(Properties properties) {
         super(properties);
      }

      public int getAmount(FluidState state) {
         return 8;
      }

      public boolean isSource(FluidState state) {
         return true;
      }
   }
}
