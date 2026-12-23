package com.github.quickhull3d;

public class Point3d extends Vector3d {
   public Point3d() {
   }

   public Point3d(Vector3d v) {
      this.set(v);
   }

   public Point3d(double x, double y, double z) {
      this.set(x, y, z);
   }
}
