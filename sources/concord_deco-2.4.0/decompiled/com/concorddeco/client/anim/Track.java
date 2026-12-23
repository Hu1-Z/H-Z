package com.concorddeco.client.anim;

import java.util.Arrays;

public final class Track {
   public static final Track ZERO = from(0.0F).build();
   private final float[] times;
   private final float[] values;
   private final Ease[] eases;

   private Track(float[] times, float[] values, Ease[] eases) {
      this.times = times;
      this.values = values;
      this.eases = eases;
   }

   public static Track.Builder from(float value) {
      return new Track.Builder(value);
   }

   public float sample(float time) {
      int last = this.times.length - 1;
      if (time <= this.times[0]) {
         return this.values[0];
      }

      if (time >= this.times[last]) {
         return this.values[last];
      }

      int index = Arrays.binarySearch(this.times, time);
      int next = index >= 0 ? index : -index - 1;
      if (index >= 0) {
         return this.values[next];
      }

      float start = this.times[next - 1];
      float progress = (time - start) / (this.times[next] - start);
      return this.eases[next].between(this.values[next - 1], this.values[next], progress);
   }

   public float duration() {
      return this.times[this.times.length - 1];
   }

   public static final class Builder {
      private float[] times = new float[4];
      private float[] values = new float[4];
      private Ease[] eases = new Ease[4];
      private int size;

      private Builder(float value) {
         this.add(0.0F, value, Ease.LINEAR);
      }

      public Track.Builder to(float time, float value, Ease ease) {
         if (time < this.times[this.size - 1]) {
            throw new IllegalArgumentException("Key at " + time + " comes before the last key at " + this.times[this.size - 1]);
         }

         this.add(time, value, ease);
         return this;
      }

      public Track.Builder hold(float time) {
         return this.to(time, this.values[this.size - 1], Ease.LINEAR);
      }

      public Track build() {
         return new Track(Arrays.copyOf(this.times, this.size), Arrays.copyOf(this.values, this.size), Arrays.copyOf(this.eases, this.size));
      }

      private void add(float time, float value, Ease ease) {
         if (this.size == this.times.length) {
            this.times = Arrays.copyOf(this.times, this.size * 2);
            this.values = Arrays.copyOf(this.values, this.size * 2);
            this.eases = Arrays.copyOf(this.eases, this.size * 2);
         }

         if (this.size > 0 && time <= this.times[this.size - 1]) {
            time = Math.nextUp(this.times[this.size - 1]);
         }

         this.times[this.size] = time;
         this.values[this.size] = value;
         this.eases[this.size] = ease;
         this.size++;
      }
   }
}
