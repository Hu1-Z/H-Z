package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.util.AddonSwingMath;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.LanternConfig;

public final class KinematicDynamics implements PreviewDynamics {
   private static final double LINK_LENGTH = 1.0;
   private final LanternBodyProfile[] profiles = new LanternBodyProfile[6];
   private final int[] links = new int[6];
   private final boolean[] lantern = new boolean[6];
   private final float[] tiltX = new float[6];
   private final float[] tiltZ = new float[6];
   private final float[] segments = new float[288];
   private final float[] direction = new float[3];
   private boolean chainsSwing = true;

   @Override
   public void setBody(int index, LanternBodyProfile profile, int links, boolean lantern) {
      this.profiles[index] = profile;
      this.links[index] = Math.max(0, Math.min(7, links));
      this.lantern[index] = lantern;
      this.layOut(index);
   }

   @Override
   public void clearBody(int index) {
      this.profiles[index] = null;
      this.tiltX[index] = 0.0F;
      this.tiltZ[index] = 0.0F;
   }

   @Override
   public boolean hasBody(int index) {
      return this.profiles[index] != null;
   }

   @Override
   public void setWind(int index, float tiltX, float tiltZ) {
      this.tiltX[index] = Float.isFinite(tiltX) ? tiltX : 0.0F;
      this.tiltZ[index] = Float.isFinite(tiltZ) ? tiltZ : 0.0F;
   }

   @Override
   public int advance(double timeTicks, LanternConfig config) {
      this.chainsSwing = config == null || config.windSwingChains;

      for (int i = 0; i < 6; i++) {
         if (this.profiles[i] != null) {
            this.layOut(i);
         }
      }

      return 0;
   }

   private void layOut(int index) {
      LanternBodyProfile profile = this.profiles[index];
      if (profile != null) {
         int count = this.links[index];
         int segmentsTotal = count + 1;
         float x = 0.0F;
         float y = 0.0F;
         float z = 0.0F;
         boolean bend = !this.lantern[index] || this.chainsSwing;

         for (int s = 0; s < segmentsTotal; s++) {
            boolean body = s == count;
            if (body) {
               AddonSwingMath.windDirection(this.tiltX[index], this.tiltZ[index], profile.hingeX(), profile.hingeZ(), profile.maxAngleRadians(), this.direction);
            } else if (bend) {
               float share = (float)(s + 1) / segmentsTotal;
               AddonSwingMath.windDirection(this.tiltX[index] * share, this.tiltZ[index] * share, 0.0, 0.0, 0.0, this.direction);
            } else {
               this.direction[0] = 0.0F;
               this.direction[1] = -1.0F;
               this.direction[2] = 0.0F;
            }

            int at = (index * 8 + s) * 6;
            this.segments[at] = x;
            this.segments[at + 1] = y;
            this.segments[at + 2] = z;
            this.segments[at + 3] = this.direction[0];
            this.segments[at + 4] = this.direction[1];
            this.segments[at + 5] = this.direction[2];
            double length = body ? suspension(profile) : (s == count - 1 ? 1.0 + Math.max(0.0, profile.hangerLength()) : 1.0);
            x += this.direction[0] * (float)length;
            y += this.direction[1] * (float)length;
            z += this.direction[2] * (float)length;
         }
      }
   }

   private static double suspension(LanternBodyProfile profile) {
      double length = profile.suspensionLength();
      return Double.isFinite(length) ? Math.max(0.05, Math.min(2.0, length)) : 0.5;
   }

   @Override
   public int segmentCount(int index) {
      return this.profiles[index] != null ? this.links[index] + 1 : 0;
   }

   @Override
   public void segment(int index, int segment, float[] out) {
      System.arraycopy(this.segments, (index * 8 + segment) * 6, out, 0, 6);
   }

   @Override
   public boolean simulates() {
      return false;
   }

   @Override
   public boolean hit(int index, double dirX, double dirY, double dirZ, LanternConfig config) {
      return false;
   }

   @Override
   public boolean gust(int index, double dirX, double dirZ, double strength) {
      return false;
   }

   @Override
   public boolean blast(int index, double offsetX, double offsetY, double offsetZ, double reach, double speed) {
      return false;
   }

   @Override
   public float windSuppression(int index) {
      return 0.0F;
   }

   @Override
   public boolean resting(int index) {
      return true;
   }

   @Override
   public void reset() {
      for (int i = 0; i < 6; i++) {
         this.tiltX[i] = 0.0F;
         this.tiltZ[i] = 0.0F;
         this.layOut(i);
      }
   }
}
