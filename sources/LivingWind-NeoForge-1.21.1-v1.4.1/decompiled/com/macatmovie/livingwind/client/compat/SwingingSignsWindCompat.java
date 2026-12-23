package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;

public final class SwingingSignsWindCompat {
   private SwingingSignsWindCompat() {
   }

   public static float ambientSway(float original, BlockPos pos, BlockState state, float partialTick) {
      if ((Boolean)ClientWindConfig.SWINGING_SIGNS_COMPAT.get() && ClientWindState.hasServerState()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (pos != null && state != null && minecraft.level != null) {
            double strength = ClientWindState.strengthAt(pos.getX(), pos.getY(), pos.getZ()) * (Double)ClientWindConfig.SWINGING_SIGNS_WIND_MULTIPLIER.get();
            if (Double.isFinite(strength) && !(strength <= 1.0E-4)) {
               float exposure = WindShelter.exposureForStaticAnimation(pos);
               strength = Mth.clamp(strength * exposure, 0.0, 2.5);
               if (strength < 1.0E-4) {
                  return 0.0F;
               }

               float yawDegrees;
               if (state.getBlock() instanceof CeilingHangingSignBlock) {
                  yawDegrees = RotationSegment.convertToDegrees((Integer)state.getValue(CeilingHangingSignBlock.ROTATION));
               } else {
                  if (!(state.getBlock() instanceof WallHangingSignBlock)) {
                     return original;
                  }

                  yawDegrees = ((Direction)state.getValue(WallHangingSignBlock.FACING)).toYRot();
               }

               double projection = Math.cos(Math.toRadians(ClientWindState.directionDegrees() - yawDegrees));
               if (Math.abs(projection) < 1.0E-5) {
                  return 0.0F;
               }

               double time = (float)minecraft.level.getGameTime() + partialTick;
               double phase = pos.asLong() * 1.9E-7 % (Math.PI * 2);
               double flutter = 0.69 + 0.23 * Math.sin(time * 0.065 + phase) + 0.08 * Math.sin(time * 0.13 + phase * 0.7);
               return 3.0F * (float)Mth.clamp(projection * strength * 0.13 * flutter, -0.32, 0.32);
            } else {
               return 0.0F;
            }
         } else {
            return original;
         }
      } else {
         return original;
      }
   }
}
