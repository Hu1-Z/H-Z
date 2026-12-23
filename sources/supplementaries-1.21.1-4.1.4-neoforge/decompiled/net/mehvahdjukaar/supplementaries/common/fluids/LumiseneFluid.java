package net.mehvahdjukaar.supplementaries.common.fluids;

import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class LumiseneFluid extends FiniteFluid {
   public LumiseneFluid() {
      super(16, ModFluids.LUMISENE_BLOCK, ModFluids.LUMISENE_BUCKET);
   }

   protected void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
      super.animateTick(level, pos, state, random);
      if (random.nextInt(12) == 0) {
         BlockState above = level.getBlockState(pos.above());
         if (!above.getFluidState().isEmpty()) {
            return;
         }

         BlockState blockState = level.getBlockState(pos);
         if (blockState.getBlock() instanceof FlammableLiquidBlock fb && !fb.isLitUp(blockState, level, pos)) {
            level.addParticle(
               (ParticleOptions)ModParticles.SPARKLE_PARTICLE.get(),
               pos.getX() + random.nextDouble(),
               pos.getY() + this.getOwnHeight(state) + 0.03125F,
               pos.getZ() + random.nextDouble(),
               0.0,
               0.0,
               0.0
            );
         }
      }
   }
}
