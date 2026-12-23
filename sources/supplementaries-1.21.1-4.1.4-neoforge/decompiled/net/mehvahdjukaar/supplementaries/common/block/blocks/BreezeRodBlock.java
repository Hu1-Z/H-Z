package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class BreezeRodBlock extends StickBlock {
   public BreezeRodBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, Boolean.FALSE))
                  .setValue(AXIS_Y, true))
               .setValue(AXIS_X, false))
            .setValue(AXIS_Z, false)
      );
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (!(random.nextFloat() > 0.2F)) {
         List<Axis> axes = new ArrayList<>(3);

         for (Entry<Axis, BooleanProperty> e : AXIS2PROPERTY.entrySet()) {
            if ((Boolean)state.getValue((Property)e.getValue())) {
               axes.add(e.getKey());
            }
         }

         if (!axes.isEmpty()) {
            Axis axis = axes.get(random.nextInt(axes.size()));
            double along = random.nextDouble();
            double x = pos.getX() + (axis == Axis.X ? along : 0.5);
            double y = pos.getY() + (axis == Axis.Y ? along : 0.5);
            double z = pos.getZ() + (axis == Axis.Z ? along : 0.5);
            level.addParticle((ParticleOptions)ModParticles.WIND_SWIRL.get(), x, y, z, axis.ordinal(), 0.0, 0.0);
         }
      }
   }
}
