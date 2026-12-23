package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;

public final class AmendmentsWindCompat {
   private static final String WALL_LANTERN_CLASS = "net.mehvahdjukaar.amendments.common.block.WallLanternBlock";

   private AmendmentsWindCompat() {
   }

   public static double windImpulse(Level level, BlockPos pos, BlockState state) {
      if ((Boolean)ClientWindConfig.AMENDMENTS_WIND_COMPAT.get()
         && ClientWindState.hasServerState()
         && level != null
         && pos != null
         && state != null
         && level == Minecraft.getInstance().level
         && level.getFluidState(pos).isEmpty()) {
         double axisX;
         double axisZ;
         if (state.getBlock() instanceof WallHangingSignBlock) {
            Direction axis = ((Direction)state.getValue(WallHangingSignBlock.FACING)).getClockWise();
            axisX = axis.getStepX();
            axisZ = axis.getStepZ();
         } else if (state.getBlock() instanceof CeilingHangingSignBlock) {
            double radians = Math.toRadians(90.0F + RotationSegment.convertToDegrees((Integer)state.getValue(CeilingHangingSignBlock.ROTATION)));
            axisX = Math.sin(radians);
            axisZ = Math.cos(radians);
         } else {
            if (!"net.mehvahdjukaar.amendments.common.block.WallLanternBlock".equals(state.getBlock().getClass().getName())
               || !state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
               return 0.0;
            }

            Direction facing = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            axisX = facing.getStepX();
            axisZ = facing.getStepZ();
         }

         double strength = ClientWindState.strengthAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
         if (strength <= 1.0E-4) {
            return 0.0;
         }

         double exposure = WindShelter.exposureForStaticAnimation(pos);
         if (exposure <= 1.0E-4) {
            return 0.0;
         }

         float degrees = ClientWindState.directionDegrees();
         double projection = AmendmentsWindMath.projection(WindMath.windX(1.0F, degrees), WindMath.windZ(1.0F, degrees), axisX, axisZ);
         double phase = level.getGameTime() * 0.17 + pos.getX() * 0.69 + pos.getY() * 0.22 + pos.getZ() * 0.45;
         return AmendmentsWindMath.impulse(strength, (Double)ClientWindConfig.AMENDMENTS_WIND_MULTIPLIER.get(), exposure, projection, phase);
      } else {
         return 0.0;
      }
   }
}
