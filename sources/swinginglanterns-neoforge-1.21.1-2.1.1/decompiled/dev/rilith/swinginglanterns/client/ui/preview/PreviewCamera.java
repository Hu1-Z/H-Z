package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;

public final class PreviewCamera {
   public static final float DEFAULT_YAW = 30.0F;
   public static final float DEFAULT_PITCH = 15.0F;
   public static final float PITCH_LIMIT = 35.0F;
   public static final float YAW_PER_PX = 0.6F;
   public static final float PITCH_PER_PX = 0.4F;
   public static final float MIN_ZOOM = 0.6F;
   public static final float MAX_ZOOM = 1.8F;
   public static final float ZOOM_PER_NOTCH = 1.1F;
   public static final float FIT_FILL = 0.85F;
   public static final float FIT_FILL_ACROSS = 0.92F;
   public static final float REFRAME_MS = 300.0F;
   public static final float RESET_MS = 300.0F;
   public static final float FOCUS_MS = 300.0F;
   public static final float FOCUS_ZOOM = 1.35F;
   public static final long IDLE_DELAY_MS = 5000L;
   public static final float IDLE_PERIOD_MS = 20000.0F;
   public static final float IDLE_DRIFT_DEGREES = 10.0F;
   static final float FIT_YAW_MIN = 20.0F;
   static final float FIT_YAW_MAX = 40.0F;
   private static final float ZOOM_TAU_MS = 55.0F;
   private static final float DEFAULT_COS_PITCH = (float)Math.cos(Math.toRadians(15.0));
   private static final float DEFAULT_SIN_PITCH = (float)Math.sin(Math.toRadians(15.0));
   private static final double FIT_YAW_MIN_RADIANS = Math.toRadians(20.0);
   private static final double FIT_YAW_MAX_RADIANS = Math.toRadians(40.0);
   private static final float COS_FIT_YAW_MIN = (float)Math.abs(Math.cos(FIT_YAW_MIN_RADIANS));
   private static final float SIN_FIT_YAW_MIN = (float)Math.abs(Math.sin(FIT_YAW_MIN_RADIANS));
   private static final float COS_FIT_YAW_MAX = (float)Math.abs(Math.cos(FIT_YAW_MAX_RADIANS));
   private static final float SIN_FIT_YAW_MAX = (float)Math.abs(Math.sin(FIT_YAW_MAX_RADIANS));
   private float yaw = 30.0F;
   private float pitch = 15.0F;
   private float zoom = 1.0F;
   private float zoomTarget = 1.0F;
   private boolean resetting;
   private long resetStartMs;
   private float resetFromYaw;
   private float resetFromPitch;
   private float resetFromZoom;
   private final Tween centreX = new Tween(0.0F);
   private final Tween centreY = new Tween(0.0F);
   private final Tween centreZ = new Tween(0.0F);
   private final Tween fitWidth = new Tween(1.0F);
   private final Tween fitHeight = new Tween(1.0F);
   private float fitBoxHalfX = 0.25F;
   private boolean fitted;
   private final Tween focus = new Tween(0.0F);
   private float focusX;
   private float focusY;
   private float focusZ;
   private long lastInputMs = Long.MIN_VALUE;
   private float driftPhaseMs;
   private float drift;
   private final float[] view = new float[16];
   private float scale = 1.0F;
   private float originX;
   private float originY;
   private float lookX;
   private float lookY;
   private float lookZ;
   private float cosYaw = 1.0F;
   private float sinYaw;

   public void setFitBox(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, long nowMs, boolean instant) {
      float cx = (minX + maxX) * 0.5F;
      float cy = (minY + maxY) * 0.5F;
      float cz = (minZ + maxZ) * 0.5F;
      float hx = Math.abs(maxX - minX) * 0.5F;
      float hy = Math.abs(maxY - minY) * 0.5F;
      float hz = Math.abs(maxZ - minZ) * 0.5F;
      float width = Math.max(0.5F, 2.0F * mostOverDrift(hx, hz));
      float height = Math.max(0.5F, 2.0F * (hy * DEFAULT_COS_PITCH + mostOverDrift(hz, hx) * DEFAULT_SIN_PITCH));
      this.fitBoxHalfX = hx;
      if (this.fitted && !instant) {
         retarget(this.centreX, cx, nowMs);
         retarget(this.centreY, cy, nowMs);
         retarget(this.centreZ, cz, nowMs);
         retarget(this.fitWidth, width, nowMs);
         retarget(this.fitHeight, height, nowMs);
      } else {
         this.fitted = true;
         this.centreX.snap(cx);
         this.centreY.snap(cy);
         this.centreZ.snap(cz);
         this.fitWidth.snap(width);
         this.fitHeight.snap(height);
      }
   }

   public float spareAlongX(int width, int height, float halfDepth, float gapPx) {
      float boxW = this.fitWidth.target();
      float boxH = this.fitHeight.target();
      float fit = Math.min(0.92F * Math.max(1, width) / boxW, 0.85F * Math.max(1, height) / boxH);
      if (fit > 0.0F && Float.isFinite(fit)) {
         float room = Math.max(1, width) / fit * 0.5F - gapPx / fit;
         float depth = Math.abs(halfDepth);
         float least = Math.min(reachAt(room, depth, COS_FIT_YAW_MIN, SIN_FIT_YAW_MIN), reachAt(room, depth, COS_FIT_YAW_MAX, SIN_FIT_YAW_MAX));
         if (room > depth && depth > 0.0F) {
            double turning = Math.asin(depth / room);
            if (within(turning) || within(-turning)) {
               float sin = depth / room;
               least = Math.min(least, reachAt(room, depth, (float)Math.sqrt(1.0F - sin * sin), sin));
            }
         }

         return least - this.fitBoxHalfX;
      } else {
         return 0.0F;
      }
   }

   private static float reachAt(float room, float depth, float cos, float sin) {
      return (room - depth * sin) / Math.max(1.0E-4F, cos);
   }

   private static float mostOverDrift(float a, float b) {
      float most = Math.max(a * COS_FIT_YAW_MIN + b * SIN_FIT_YAW_MIN, a * COS_FIT_YAW_MAX + b * SIN_FIT_YAW_MAX);
      double turning = Math.atan2(b, a);
      if (within(turning) || within(-turning)) {
         most = Math.max(most, (float)Math.sqrt(a * a + b * b));
      }

      return most;
   }

   private static boolean within(double yawRadians) {
      return yawRadians >= FIT_YAW_MIN_RADIANS && yawRadians <= FIT_YAW_MAX_RADIANS;
   }

   private static void retarget(Tween tween, float value, long nowMs) {
      if (Math.abs(tween.target() - value) > 1.0E-4F) {
         tween.retarget(value, nowMs, 300.0F, Easing.OUT_CUBIC);
      }
   }

   public void focusOn(float x, float y, float z, long nowMs, boolean instant) {
      this.focusX = x;
      this.focusY = y;
      this.focusZ = z;
      if (instant) {
         this.focus.snap(1.0F);
      } else {
         this.focus.retarget(1.0F, nowMs, 300.0F, Easing.OUT_CUBIC);
      }
   }

   public void clearFocus(long nowMs, boolean instant) {
      if (instant) {
         this.focus.snap(0.0F);
      } else {
         this.focus.retarget(0.0F, nowMs, 300.0F, Easing.OUT_CUBIC);
      }
   }

   public void orbit(double dxPx, double dyPx, long nowMs) {
      this.noteInput(nowMs);
      this.resetting = false;
      this.yaw += (float)(dxPx * 0.6F);
      if (this.yaw > 360.0F || this.yaw < -360.0F) {
         this.yaw %= 360.0F;
      }

      this.pitch = clamp(this.pitch + (float)(dyPx * 0.4F), -35.0F, 35.0F);
   }

   public void zoomBy(double notches, long nowMs) {
      this.noteInput(nowMs);
      this.resetting = false;
      if (Double.isFinite(notches) && notches != 0.0) {
         this.zoomTarget = clamp((float)(this.zoomTarget * Math.pow(1.1F, notches)), 0.6F, 1.8F);
      }
   }

   public void resetView(long nowMs, boolean instant) {
      this.noteInput(nowMs);
      this.yaw = this.yaw + this.drift;
      this.drift = 0.0F;
      this.driftPhaseMs = 0.0F;
      if (instant) {
         this.resetting = false;
         this.yaw = 30.0F;
         this.pitch = 15.0F;
         this.zoom = this.zoomTarget = 1.0F;
      } else {
         this.yaw = this.yaw - 360.0F * Math.round((this.yaw - 30.0F) / 360.0F);
         this.resetting = true;
         this.resetStartMs = nowMs;
         this.resetFromYaw = this.yaw;
         this.resetFromPitch = this.pitch;
         this.resetFromZoom = this.zoom;
      }
   }

   public void noteInput(long nowMs) {
      this.lastInputMs = nowMs;
   }

   public float drift() {
      return this.drift;
   }

   public float userYaw() {
      return this.yaw;
   }

   public boolean moved() {
      return this.resetting || Math.abs(this.yaw - 30.0F) > 0.01F || Math.abs(this.pitch - 15.0F) > 0.01F || Math.abs(this.zoomTarget - 1.0F) > 0.001F;
   }

   public void update(long nowMs, float dtMs, int width, int height, float viewportCentreX, float viewportCentreY, boolean ambient) {
      if (this.lastInputMs == Long.MIN_VALUE) {
         this.lastInputMs = nowMs;
      }

      if (this.resetting) {
         float t = Easing.clamp01((float)(nowMs - this.resetStartMs) / 300.0F);
         float e = Easing.OUT_CUBIC.apply(t);
         this.yaw = this.resetFromYaw + (30.0F - this.resetFromYaw) * e;
         this.pitch = this.resetFromPitch + (15.0F - this.resetFromPitch) * e;
         this.zoom = this.zoomTarget = this.resetFromZoom + (1.0F - this.resetFromZoom) * e;
         if (t >= 1.0F) {
            this.resetting = false;
         }
      } else {
         this.zoom = Easing.approach(this.zoom, this.zoomTarget, dtMs, 55.0F);
      }

      long idle = nowMs - this.lastInputMs - 5000L;
      if (ambient && idle > 0L && !this.resetting) {
         this.driftPhaseMs = (this.driftPhaseMs + Math.min(Math.max(0.0F, dtMs), (float)idle)) % 20000.0F;
         this.drift = 10.0F * (float)Math.sin((Math.PI * 2) * (this.driftPhaseMs / 20000.0F));
      }

      float f = this.focus.value(nowMs);
      this.lookX = lerp(this.centreX.value(nowMs), this.focusX, f);
      this.lookY = lerp(this.centreY.value(nowMs), this.focusY, f);
      this.lookZ = lerp(this.centreZ.value(nowMs), this.focusZ, f);
      float fit = Math.min(0.92F * width / this.fitWidth.value(nowMs), 0.85F * height / this.fitHeight.value(nowMs));
      this.scale = Math.max(1.0F, fit * this.zoom * lerp(1.0F, 1.35F, f));
      this.originX = viewportCentreX;
      this.originY = viewportCentreY;
      float yawRadians = (float)Math.toRadians(this.yaw + this.drift);
      this.cosYaw = (float)Math.cos(yawRadians);
      this.sinYaw = (float)Math.sin(yawRadians);
      PreviewMath.identity(this.view, 0);
      PreviewMath.rotateX(this.view, 0, (float)Math.toRadians(this.pitch));
      PreviewMath.rotateY(this.view, 0, yawRadians);
      PreviewMath.translate(this.view, 0, -this.lookX, -this.lookY, -this.lookZ);
   }

   public float[] view() {
      return this.view;
   }

   public float scale() {
      return this.scale;
   }

   public float originX() {
      return this.originX;
   }

   public float originY() {
      return this.originY;
   }

   public float screenX(float x, float y, float z) {
      return this.originX + this.scale * PreviewMath.transformX(this.view, 0, x, y, z);
   }

   public float screenY(float x, float y, float z) {
      return this.originY - this.scale * PreviewMath.transformY(this.view, 0, x, y, z);
   }

   public float depth(float x, float y, float z) {
      return PreviewMath.transformZ(this.view, 0, x, y, z);
   }

   public float rightX() {
      return this.cosYaw;
   }

   public float rightZ() {
      return this.sinYaw;
   }

   public float forwardX() {
      return -this.sinYaw;
   }

   public float forwardZ() {
      return this.cosYaw;
   }

   public float yaw() {
      return this.yaw + this.drift;
   }

   public float pitch() {
      return this.pitch;
   }

   public float zoom() {
      return this.zoomTarget;
   }

   private static float lerp(float a, float b, float t) {
      return a + (b - a) * t;
   }

   private static float clamp(float v, float lo, float hi) {
      return v < lo ? lo : Math.min(v, hi);
   }
}
