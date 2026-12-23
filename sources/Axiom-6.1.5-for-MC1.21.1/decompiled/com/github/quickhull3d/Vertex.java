package com.github.quickhull3d;

class Vertex {
   Point3d pnt;
   int index;
   Vertex prev;
   Vertex next;
   Face face;

   public Vertex() {
      this.pnt = new Point3d();
   }

   public Vertex(double x, double y, double z, int idx) {
      this.pnt = new Point3d(x, y, z);
      this.index = idx;
   }
}
