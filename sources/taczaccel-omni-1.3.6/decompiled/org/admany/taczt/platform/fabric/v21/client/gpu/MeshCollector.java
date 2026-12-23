package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.util.List;
import net.minecraft.class_4588;

public class MeshCollector implements class_4588 {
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

   public void method_23919(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
      this.output.add(new float[]{x, y, z, u, v, nx, ny, nz, this.bone});
   }

   public class_4588 method_22912(float x, float y, float z) {
      this.x = x;
      this.y = y;
      this.z = z;
      return this;
   }

   public class_4588 method_1336(int r, int g, int b, int a) {
      return this;
   }

   public class_4588 method_22913(float u, float v) {
      this.u = u;
      this.v = v;
      return this;
   }

   public class_4588 method_60796(int u, int v) {
      return this;
   }

   public class_4588 method_22921(int u, int v) {
      return this;
   }

   public class_4588 method_22914(float nx, float ny, float nz) {
      this.output.add(new float[]{this.x, this.y, this.z, this.u, this.v, nx, ny, nz, this.bone});
      return this;
   }
}
