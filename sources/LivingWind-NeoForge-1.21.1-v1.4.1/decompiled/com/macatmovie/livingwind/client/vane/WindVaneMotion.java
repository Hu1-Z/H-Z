package com.macatmovie.livingwind.client.vane;

import com.macatmovie.livingwind.block.entity.WindVaneBlockEntity;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public final class WindVaneMotion {
   private WindVaneMotion() {
   }

   public static float angle(WindVaneBlockEntity vane, double frameTick) {
      double previous = vane.getLastRenderTick();
      vane.setLastRenderTick(frameTick);
      if (!ClientWindState.hasServerState()) {
         return vane.getRotationDegrees();
      }

      InstrumentSpatialContext.Frame frame = InstrumentSpatialContext.at(vane.getLevel(), vane.getBlockPos(), (float)(frameTick % 1.0));
      if (frame.moving()) {
         float reference = frame.localBearing(0.0F);
         if (vane.hasSubLevelReference()) {
            float turn = WindMath.shortestDeltaDegrees(vane.getLastSubLevelReference(), reference);
            vane.setRotationDegrees(WindMath.normalizeDegrees(vane.getRotationDegrees() + turn));
         }

         vane.recordSubLevelReference(reference);
      } else {
         vane.clearSubLevelReference();
      }

      float exposure = frame.moving() ? WindShelter.exposureAt(frame.worldPosition()) : WindShelter.exposureForStaticAnimation(frame.worldPosition());
      float strength = Math.max(
         0.0F,
         (
               frame.moving()
                  ? ClientWindState.strengthAtAltitude(frame.worldPosition().getY(), vane.getLevel().dimension() == Level.OVERWORLD)
                  : ClientWindState.altitudeStrength()
            )
            * exposure
      );
      if (strength <= 0.025F) {
         vane.setRotationVelocity(0.0F);
         return vane.getRotationDegrees();
      }

      float base = WindMath.normalizeDegrees(frame.localBearing(ClientWindState.directionDegrees()) + 180.0F);
      float windScale = Mth.clamp(strength / 2.0F, 0.0F, 1.0F);
      long seed = vane.getBlockPos().asLong();
      double phase = ((seed ^ seed >>> 19) & 1023L) * 0.006135923151542565;
      double t = frameTick;
      float amplitude = (0.8F + 4.5F * windScale) * Mth.clamp(strength / 0.22F, 0.0F, 1.0F);
      float sway = amplitude * (float)(0.68 * Math.sin(t * 0.038 + phase) + 0.32 * Math.sin(t * 0.017 + phase * 1.47));
      float target = WindMath.normalizeDegrees(base + sway);
      if (vane.isInitialized() && Double.isFinite(previous) && !(frameTick - previous > 40.0)) {
         float dt = (float)Math.max(0.0, Math.min(2.0, frameTick - previous));
         if (dt <= 0.0F) {
            return vane.getRotationDegrees();
         }

         float omega = 0.105F + 0.052F * windScale;
         float dampingRatio = 0.9F;
         float delta = WindMath.shortestDeltaDegrees(vane.getRotationDegrees(), target);
         float velocity = vane.getRotationVelocity();
         float acceleration = omega * omega * delta - 2.0F * dampingRatio * omega * velocity;
         velocity = Mth.clamp(velocity + acceleration * dt, -7.5F, 7.5F);
         float next = WindMath.normalizeDegrees(vane.getRotationDegrees() + velocity * dt);
         vane.setRotationVelocity(velocity);
         vane.setRotationDegrees(next);
         return next;
      } else {
         vane.setInitialized(true);
         vane.setRotationDegrees(target);
         vane.setRotationVelocity(0.0F);
         return target;
      }
   }
}
