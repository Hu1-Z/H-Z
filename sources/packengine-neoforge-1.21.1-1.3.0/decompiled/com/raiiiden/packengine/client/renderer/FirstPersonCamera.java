package com.raiiiden.packengine.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.Locale;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

public final class FirstPersonCamera {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final boolean LOG = Boolean.getBoolean("packengine.fpcam");
   private static final long LOG_EVERY_MS = 2000L;
   private static final Matrix4f TO_MODEL = new Matrix4f();
   private static final Vector3f EYE = new Vector3f();
   private static final Vector3f TARGET = new Vector3f();
   private static final Vector3f UP = new Vector3f();
   private static float fov;
   private static boolean captured;
   private static long lastLog;

   private FirstPersonCamera() {
   }

   static void capture(Matrix4f modelToView) {
      TO_MODEL.set(RenderSystem.getModelViewMatrix()).mul(modelToView).invert();
      if (Float.isFinite(TO_MODEL.m00())) {
         TO_MODEL.transformPosition(EYE.set(0.0F, 0.0F, 0.0F)).mul(16.0F);
         Vector3f ahead = TO_MODEL.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
         TARGET.set(ahead).mul(16.0F).add(EYE);
         TO_MODEL.transformDirection(UP.set(0.0F, 1.0F, 0.0F)).normalize();
         float m11 = RenderSystem.getProjectionMatrix().m11();
         fov = m11 != 0.0F ? (float)Math.toDegrees(2.0 * Math.atan(1.0 / m11)) : 70.0F;
         captured = true;
         if (LOG) {
            long now = System.currentTimeMillis();
            if (now - lastLog >= 2000L) {
               lastLog = now;
               LOGGER.info("[PackEngine] first-person camera for Blockbench: {}", describe());
            }
         }
      }
   }

   public static boolean captured() {
      return captured;
   }

   public static Vector3f eye() {
      return new Vector3f(EYE);
   }

   public static Vector3f target() {
      return new Vector3f(TARGET);
   }

   public static Vector3f up() {
      return new Vector3f(UP);
   }

   public static float fov() {
      return fov;
   }

   public static Vector3f toModel(Vector3f view) {
      return TO_MODEL.transformPosition(new Vector3f(view)).mul(16.0F);
   }

   public static String describe() {
      return String.format(
         Locale.ROOT,
         "position [%.2f, %.2f, %.2f] target [%.2f, %.2f, %.2f] fov %.1f up [%.2f, %.2f, %.2f]",
         EYE.x,
         EYE.y,
         EYE.z,
         TARGET.x,
         TARGET.y,
         TARGET.z,
         fov,
         UP.x,
         UP.y,
         UP.z
      );
   }
}
