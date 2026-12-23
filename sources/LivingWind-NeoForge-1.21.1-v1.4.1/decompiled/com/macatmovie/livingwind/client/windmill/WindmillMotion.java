package com.macatmovie.livingwind.client.windmill;

import com.macatmovie.livingwind.block.entity.WindmillBlockEntity;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public final class WindmillMotion {
   private WindmillMotion() {
   }

   public static void update(WindmillBlockEntity mill, double tick) {
      double previous = mill.getLastRenderTick();
      mill.setLastRenderTick(tick);
      if (ClientWindState.hasServerState()) {
         InstrumentSpatialContext.Frame frame = InstrumentSpatialContext.at(mill.getLevel(), mill.getBlockPos(), (float)(tick % 1.0));
         if (frame.moving()) {
            float reference = frame.localBearing(0.0F);
            if (mill.hasSubLevelReference()) {
               float turn = WindMath.shortestDeltaDegrees(mill.getLastSubLevelReference(), reference);
               mill.setYaw(WindMath.normalizeDegrees(mill.getYaw() - turn));
            }

            mill.recordSubLevelReference(reference);
         } else {
            mill.clearSubLevelReference();
         }

         float exposure = frame.moving() ? WindShelter.exposureAt(frame.worldPosition()) : WindShelter.exposureForStaticAnimation(frame.worldPosition());
         BlockPos windPos = frame.worldPosition();
         float strength = Mth.clamp(ClientWindState.strengthAt(windPos.getX(), windPos.getY(), windPos.getZ()) * exposure, 0.0F, 2.0F);
         float targetYaw = WindMath.normalizeDegrees(270.0F - frame.localBearing(ClientWindState.directionDegrees()));
         long seed = mill.getBlockPos().asLong();
         double phase = ((seed ^ seed >>> 17) & 1023L) * 0.006135923151542565;
         if (strength > 0.025F) {
            float sway = (0.4F + 1.8F * strength / 2.0F) * (float)(0.75 * Math.sin(tick * 0.028 + phase) + 0.25 * Math.sin(tick * 0.011 + phase * 1.5));
            targetYaw = WindMath.normalizeDegrees(targetYaw + sway);
         }

         if (mill.isInitialized() && Double.isFinite(previous) && !(tick - previous > 40.0)) {
            float dt = (float)Math.max(0.0, Math.min(2.0, tick - previous));
            if (!(dt <= 0.0F)) {
               if (strength > 0.025F) {
                  float omega = 0.095F + 0.047F * strength / 2.0F;
                  float delta = WindMath.shortestDeltaDegrees(mill.getYaw(), targetYaw);
                  float velocity = mill.getYawVelocity();
                  velocity = Mth.clamp(velocity + (omega * omega * delta - 1.8F * omega * velocity) * dt, -6.0F, 6.0F);
                  mill.setYawVelocity(velocity);
                  mill.setYaw(WindMath.normalizeDegrees(mill.getYaw() + velocity * dt));
               } else {
                  mill.setYawVelocity(0.0F);
               }

               float rpm = strength <= 0.012F ? 0.0F : 2.0F + 44.0F * strength;
               float wanted = rpm * 0.3F;
               float alpha = 1.0F - (float)Math.exp(-dt / (wanted > mill.getRotorSpeed() ? 15.0F : 28.0F));
               float rate = Mth.lerp(alpha, mill.getRotorSpeed(), wanted);
               mill.setRotorSpeed(rate);
               mill.setRotorAngle(WindMath.normalizeDegrees(mill.getRotorAngle() + rate * dt));
            }
         } else {
            mill.setInitialized(true);
            mill.setYaw(targetYaw);
            mill.setYawVelocity(0.0F);
         }
      }
   }
}
