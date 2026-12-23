package com.raiiiden.packengine.engine.anim;

public final class Channel {
   public static final Channel EMPTY = new Channel(new Keyframe[0], new Keyframe[0], new Keyframe[0]);
   final Keyframe[] x;
   final Keyframe[] y;
   final Keyframe[] z;

   Channel(Keyframe[] x, Keyframe[] y, Keyframe[] z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public boolean isEmpty() {
      return this.x.length == 0;
   }

   double lastKeyframeTime() {
      return Math.max(sum(this.x), Math.max(sum(this.y), sum(this.z)));
   }

   private static double sum(Keyframe[] frames) {
      double time = 0.0;

      for (Keyframe frame : frames) {
         time += frame.length();
      }

      return time;
   }

   void sample(double tick, double[] out, int offset, double[] scratch) {
      out[offset] = sampleAxis(this.x, tick, scratch);
      out[offset + 1] = sampleAxis(this.y, tick, scratch);
      out[offset + 2] = sampleAxis(this.z, tick, scratch);
   }

   void firstStart(double[] out, int offset, double[] scratch) {
      out[offset] = Keyframe.locate(this.x, 0.0, scratch).start();
      out[offset + 1] = Keyframe.locate(this.y, 0.0, scratch).start();
      out[offset + 2] = Keyframe.locate(this.z, 0.0, scratch).start();
   }

   private static double sampleAxis(Keyframe[] frames, double tick, double[] scratch) {
      Keyframe frame = Keyframe.locate(frames, tick, scratch);
      return frame.sample(scratch[0]);
   }
}
