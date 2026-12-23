package dev.rilith.swinginglanterns.client.ui.anim;

public final class UiClock {
   public static final float MAX_DT_MS = 50.0F;
   private long lastMillis;
   private boolean started;
   private float dtMs;
   private float rawDtMs;
   private double timeMs;
   private long frames;

   public void beginFrame(long platformMillis) {
      if (!this.started) {
         this.started = true;
         this.rawDtMs = 0.0F;
      } else {
         this.rawDtMs = Math.max(0.0F, (float)(platformMillis - this.lastMillis));
      }

      this.lastMillis = platformMillis;
      this.dtMs = Math.min(this.rawDtMs, 50.0F);
      this.timeMs = this.timeMs + this.dtMs;
      this.frames++;
   }

   public float dtMs() {
      return this.dtMs;
   }

   public float rawDtMs() {
      return this.rawDtMs;
   }

   public long nowMs() {
      return (long)this.timeMs;
   }

   public long frameCount() {
      return this.frames;
   }

   public void reset() {
      this.started = false;
      this.dtMs = 0.0F;
      this.rawDtMs = 0.0F;
      this.timeMs = 0.0;
      this.frames = 0L;
   }
}
