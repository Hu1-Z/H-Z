package net.mehvahdjukaar.supplementaries.common.block.blocks;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BlazeRodBlock extends StickBlock {
   public BlazeRodBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, Boolean.FALSE))
                  .setValue(AXIS_Y, true))
               .setValue(AXIS_X, false))
            .setValue(AXIS_Z, false)
      );
   }

   public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
      if (entity instanceof LivingEntity le) {
         le.hurt(le.damageSources().inFire(), 0.5F);
      }

      super.stepOn(world, pos, state, entity);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      if (!(random.nextFloat() > 0.3)) {
         IntList list = new IntArrayList();
         if ((Boolean)state.getValue(AXIS_Y)) {
            list.add(0);
         }

         if ((Boolean)state.getValue(AXIS_X)) {
            list.add(1);
         }

         if ((Boolean)state.getValue(AXIS_Z)) {
            list.add(2);
         }

         int s = list.size();
         if (s > 0) {
            ParticleOptions particle = state.getValue(WATERLOGGED) ? ParticleTypes.BUBBLE : ParticleTypes.SMOKE;
            int c = list.getInt(random.nextInt(s));
            double x;
            double y;
            double z;
            switch (c) {
               case 1:
                  y = pos.getY() + 0.5 - 0.125 + random.nextFloat() * 0.25;
                  x = pos.getX() + random.nextFloat();
                  z = pos.getZ() + 0.5 - 0.125 + random.nextFloat() * 0.25;
                  break;
               case 2:
                  y = pos.getY() + 0.5 - 0.125 + random.nextFloat() * 0.25;
                  z = pos.getZ() + random.nextFloat();
                  x = pos.getX() + 0.5 - 0.125 + random.nextFloat() * 0.25;
                  break;
               default:
                  x = pos.getX() + 0.5 - 0.125 + random.nextFloat() * 0.25;
                  y = pos.getY() + random.nextFloat();
                  z = pos.getZ() + 0.5 - 0.125 + random.nextFloat() * 0.25;
            }

            world.addParticle(particle, x, y, z, 0.0, 0.0, 0.0);
         }
      }
   }
}
