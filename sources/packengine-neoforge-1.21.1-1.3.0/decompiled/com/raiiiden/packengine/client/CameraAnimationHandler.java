package com.raiiiden.packengine.client;

import net.minecraft.client.Camera;

public final class CameraAnimationHandler {
   private static final float RAD_TO_DEG = (float) (180.0 / Math.PI);
   private static final float SCALE = 1.0F;
   private static final float PITCH_SIGN = -1.0F;
   private static final float YAW_SIGN = -1.0F;
   private static final float ROLL_SIGN = -1.0F;

   private CameraAnimationHandler() {
   }

   public static boolean applies(Camera camera) {
      return !camera.isDetached() && (CameraAnimationState.isFresh() || MeleeFeedback.kickActive());
   }

   public static float pitchOffset() {
      float bone = CameraAnimationState.isFresh() ? CameraAnimationState.pitchRad() * (float) (180.0 / Math.PI) * -1.0F * 1.0F : 0.0F;
      return bone + MeleeFeedback.kickPitch();
   }

   public static float yawOffset() {
      float bone = CameraAnimationState.isFresh() ? CameraAnimationState.yawRad() * (float) (180.0 / Math.PI) * -1.0F * 1.0F : 0.0F;
      return bone + MeleeFeedback.kickYaw();
   }

   public static float rollOffset() {
      return CameraAnimationState.isFresh() ? CameraAnimationState.rollRad() * (float) (180.0 / Math.PI) * -1.0F * 1.0F : 0.0F;
   }
}
