package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;

public class MeshCollector implements VertexConsumer {
   private final List<float[]> output;
   private final int bone;
   private float x;
   private float y;
   private float z;
   private float u;
   private float v;

   protected MeshCollector(List<float[]> output, int bone) {
      this.output = output;
      this.bone = bone;
   }

   public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
      this.output.add(new float[]{x, y, z, u, v, nx, ny, nz, this.bone});
   }

   public VertexConsumer addVertex(float x, float y, float z) {
      this.x = x;
      this.y = y;
      this.z = z;
      return this;
   }

   public VertexConsumer setColor(int r, int g, int b, int a) {
      return this;
   }

   public VertexConsumer setUv(float u, float v) {
      this.u = u;
      this.v = v;
      return this;
   }

   public VertexConsumer setUv1(int u, int v) {
      return this;
   }

   public VertexConsumer setUv2(int u, int v) {
      return this;
   }

   public VertexConsumer setNormal(float nx, float ny, float nz) {
      this.output.add(new float[]{this.x, this.y, this.z, this.u, this.v, nx, ny, nz, this.bone});
      return this;
   }
}
