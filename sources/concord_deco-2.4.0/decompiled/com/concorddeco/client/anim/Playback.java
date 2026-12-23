package com.concorddeco.client.anim;

import javax.annotation.Nullable;

public final class Playback<C extends Enum<C>> {
   @Nullable
   private Clip<C> current;
   private float start;
   @Nullable
   private Clip<C> previous;
   private float previousStart;
   private float blend;

   public void play(Clip<C> clip, float now, float blend) {
      this.previous = this.current;
      this.previousStart = this.start;
      this.current = clip;
      this.start = now;
      this.blend = blend;
   }

   public void stop() {
      this.current = null;
      this.previous = null;
   }

   public float sample(C channel, float now) {
      if (this.current == null) {
         return 0.0F;
      }

      float value = this.current.sample(channel, now - this.start);
      if (this.previous != null && !(this.blend <= 0.0F)) {
         float mix = Ease.SMOOTH.between(0.0F, 1.0F, (now - this.start) / this.blend);
         if (mix >= 1.0F) {
            return value;
         }

         float old = this.previous.sample(channel, now - this.previousStart);
         return old + (value - old) * mix;
      } else {
         return value;
      }
   }

   public float elapsed(float now) {
      return this.current == null ? Float.MAX_VALUE : now - this.start;
   }

   public boolean isPlaying(float now) {
      return this.current != null && now - this.start < this.current.duration();
   }

   @Nullable
   public Clip<C> current() {
      return this.current;
   }
}
