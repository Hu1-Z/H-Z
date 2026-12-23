package com.github.razorplay01.sway.client.render;

public interface VertexMutator {
   int vertexCount();

   float x(int var1);

   float y(int var1);

   float z(int var1);

   void setX(int var1, float var2);

   void setY(int var1, float var2);

   void setZ(int var1, float var2);

   default void pos(int idx, float x, float y, float z) {
      this.setX(idx, x);
      this.setY(idx, y);
      this.setZ(idx, z);
   }

   default void addOffset(int idx, float dx, float dy, float dz) {
      this.pos(idx, this.x(idx) + dx, this.y(idx) + dy, this.z(idx) + dz);
   }
}
