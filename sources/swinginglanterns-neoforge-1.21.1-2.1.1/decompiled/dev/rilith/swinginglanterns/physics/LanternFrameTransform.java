package dev.rilith.swinginglanterns.physics;

public interface LanternFrameTransform {
   double[] localPointToWorld(double var1, double var3, double var5);

   double[] worldDirectionToLocal(double var1, double var3, double var5);

   double[] localDirectionToWorld(double var1, double var3, double var5);
}
