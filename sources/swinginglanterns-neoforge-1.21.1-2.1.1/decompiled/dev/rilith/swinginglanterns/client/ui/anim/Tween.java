package dev.rilith.swinginglanterns.client.ui.anim;

public final class Tween {
   private float from;
   private float to;
   private long startMs;
   private float durationMs;
   private Easing easing = Easing.OUT_CUBIC;
   private boolean running;

   public Tween(float value) {
      this.from = value;
      this.to = value;
   }

   public void start(float from, float to, long nowMs, float durationMs, Easing easing) {
      this.startDelayed(from, to, nowMs, 0.0F, durationMs, easing);
   }

   public void startDelayed(float from, float to, long nowMs, float delayMs, float durationMs, Easing easing) {
      this.from = from;
      this.to = to;
      this.easing = easing == null ? Easing.LINEAR : easing;
      this.durationMs = durationMs;
      this.startMs = nowMs + (long)Math.max(0.0F, delayMs);
      this.running = durationMs > 0.0F && from != to;
      if (!this.running) {
         this.from = to;
      }
   }

   public void retarget(float to, long nowMs, float durationMs, Easing easing) {
      if (to != this.to || !this.running) {
         this.start(this.value(nowMs), to, nowMs, durationMs, easing);
      }
   }

   public void snap(float value) {
      this.from = value;
      this.to = value;
      this.running = false;
   }

   public float value(long nowMs) {
      if (!this.running) {
         return this.to;
      } else {
         long elapsed = nowMs - this.startMs;
         if (elapsed <= 0L) {
            return this.from;
         } else {
            float t = (float)elapsed / this.durationMs;
            if (t >= 1.0F) {
               this.running = false;
               this.from = this.to;
               return this.to;
            } else {
               return this.from + (this.to - this.from) * this.easing.apply(t);
            }
         }
      }
   }

   public float progress(long nowMs) {
      return !this.running ? 1.0F : Easing.clamp01((float)(nowMs - this.startMs) / this.durationMs);
   }

   public boolean running(long nowMs) {
      if (this.running && (float)(nowMs - this.startMs) >= this.durationMs) {
         this.running = false;
         this.from = this.to;
      }

      return this.running;
   }

   public float target() {
      return this.to;
   }
}
