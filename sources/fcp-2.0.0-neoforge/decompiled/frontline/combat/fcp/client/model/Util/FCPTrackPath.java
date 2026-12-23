package frontline.combat.fcp.client.model.Util;

import net.minecraft.util.Mth;

public final class FCPTrackPath {
   private static final int ROT_X = 0;
   private static final int MOVE_Y = 1;
   private static final int MOVE_Z = 2;
   private final float[][] keyframes;
   private final int trackCount;
   private final int animationLength;
   private final int maxIdx;
   private final float startY;
   private final float startZ;
   private final boolean reversed;
   private final float rotationScale;
   private final float rotationOffset;

   public FCPTrackPath(int trackCount, int animationLength, float[][] keyframes) {
      this(keyframes, trackCount, animationLength, false, 1.0F, 0.0F);
   }

   private FCPTrackPath(float[][] keyframes, int trackCount, int animationLength, boolean reversed, float rotationScale, float rotationOffset) {
      if (keyframes.length < 2) {
         throw new IllegalArgumentException("A track path needs at least 2 keyframes");
      }

      if (trackCount > 0 && animationLength > 0) {
         this.keyframes = keyframes;
         this.trackCount = trackCount;
         this.animationLength = animationLength;
         this.maxIdx = keyframes.length - 1;
         this.startY = keyframes[0][1];
         this.startZ = keyframes[0][2];
         this.reversed = reversed;
         this.rotationScale = rotationScale;
         this.rotationOffset = rotationOffset;
      } else {
         throw new IllegalArgumentException("trackCount and animationLength must be positive");
      }
   }

   public FCPTrackPath reversed() {
      return new FCPTrackPath(this.keyframes, this.trackCount, this.animationLength, !this.reversed, this.rotationScale, this.rotationOffset);
   }

   public FCPTrackPath rotationInverted() {
      return new FCPTrackPath(this.keyframes, this.trackCount, this.animationLength, this.reversed, -this.rotationScale, this.rotationOffset);
   }

   public FCPTrackPath rotationOffset(float degrees) {
      return new FCPTrackPath(this.keyframes, this.trackCount, this.animationLength, this.reversed, this.rotationScale, this.rotationOffset + degrees);
   }

   public FCPTrackPath animationLength(int length) {
      return new FCPTrackPath(this.keyframes, this.trackCount, length, this.reversed, this.rotationScale, this.rotationOffset);
   }

   public FCPTrackPath scaled(float k) {
      float[][] frames = new float[this.keyframes.length][];

      for (int i = 0; i < this.keyframes.length; i++) {
         frames[i] = new float[]{this.keyframes[i][0], this.keyframes[i][1] * k, this.keyframes[i][2] * k};
      }

      return new FCPTrackPath(frames, this.trackCount, this.animationLength, this.reversed, this.rotationScale, this.rotationOffset);
   }

   public float rotX(float t) {
      return this.rotationScale * this.sample(t, 0) + this.rotationOffset;
   }

   public float moveY(float t) {
      return this.sample(t, 1) - this.startY;
   }

   public float moveZ(float t) {
      return this.sample(t, 2) - this.startZ;
   }

   public float trackDistance() {
      return (float)this.animationLength / this.trackCount;
   }

   public int trackCount() {
      return this.trackCount;
   }

   public int animationLength() {
      return this.animationLength;
   }

   private float sample(float t, int component) {
      float wrapped = t % this.animationLength;
      if (wrapped < 0.0F) {
         wrapped += this.animationLength;
      }

      if (this.reversed) {
         wrapped = this.animationLength - wrapped;
         if (wrapped >= this.animationLength) {
            wrapped -= this.animationLength;
         }
      }

      float normalized = wrapped / this.animationLength * this.maxIdx;
      int idx1 = Mth.clamp((int)normalized, 0, this.maxIdx - 1);
      float frac = normalized - idx1;
      float p1 = this.keyframes[idx1][component];
      float p2 = this.keyframes[idx1 + 1][component];
      if (component == 0) {
         float diff = p2 - p1;
         if (diff > 180.0F) {
            p2 -= 360.0F;
         } else if (diff < -180.0F) {
            p2 += 360.0F;
         }
      }

      return Mth.lerp(frac, p1, p2);
   }
}
