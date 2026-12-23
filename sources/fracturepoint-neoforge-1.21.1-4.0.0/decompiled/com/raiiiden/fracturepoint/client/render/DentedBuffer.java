package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.client.armor.PackEngineArmorRenderer;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Matrix4f;

final class DentedBuffer implements VertexConsumer {
   private static final Map<GeoModel, int[]> SLOTS = new WeakHashMap<>();
   private VertexConsumer delegate;
   private float[][] dents;
   private final Matrix4f[] toBone = new Matrix4f[PackEngineArmorRenderer.ARMOR_BONES.length];
   private final Matrix4f[] fromBone = new Matrix4f[PackEngineArmorRenderer.ARMOR_BONES.length];
   private int slot = -1;
   private final float[] pos = new float[12];
   private final float[] uv = new float[8];
   private int count;
   private final Dents.Sink sink = this::emit;
   private int color;
   private int overlay;
   private int light;

   DentedBuffer() {
      for (int i = 0; i < this.toBone.length; i++) {
         this.toBone[i] = new Matrix4f();
         this.fromBone[i] = new Matrix4f();
      }
   }

   DentedBuffer wrap(VertexConsumer delegate, float[][] dents) {
      this.delegate = delegate;
      this.dents = dents;
      this.slot = -1;
      this.count = 0;
      return this;
   }

   void bone(GeoModel model, int index, PoseStack stack) {
      int at = slots(model)[index];
      this.slot = -1;
      if (at >= 0 && this.dents[at] != null && this.dents[at].length != 0) {
         GeoBone bone = model.bone(index);
         if (bone.name.equals(PackEngineArmorRenderer.ARMOR_BONES[at])) {
            this.fromBone[at].set(stack.last().pose());
            this.toBone[at].set(this.fromBone[at]).invert();
         }

         this.slot = at;
         this.count = 0;
      }
   }

   private static int[] slots(GeoModel model) {
      return SLOTS.computeIfAbsent(model, m -> {
         int[] out = new int[m.boneCount()];
         Arrays.fill(out, -1);
         String[] armor = PackEngineArmorRenderer.ARMOR_BONES;

         for (int a = 0; a < armor.length; a++) {
            int index = m.boneIndex(armor[a]);
            if (index >= 0) {
               mark(m, index, a, out);
            }
         }

         return out;
      });
   }

   private static void mark(GeoModel model, int index, int slot, int[] out) {
      out[index] = slot;
      GeoBone bone = model.bone(index);

      for (int i = 0; i < bone.childCount(); i++) {
         mark(model, bone.child(i), slot, out);
      }
   }

   public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
      if (this.slot < 0) {
         this.delegate.addVertex(x, y, z, color, u, v, overlay, light, nx, ny, nz);
      } else {
         this.pos[this.count * 3] = x;
         this.pos[this.count * 3 + 1] = y;
         this.pos[this.count * 3 + 2] = z;
         this.uv[this.count * 2] = u;
         this.uv[this.count * 2 + 1] = v;
         if (++this.count >= 4) {
            this.count = 0;
            this.color = color;
            this.overlay = overlay;
            this.light = light;
            if (!Dents.cut(this.pos, this.uv, nx, ny, nz, this.toBone[this.slot], this.fromBone[this.slot], this.dents[this.slot], this.sink)) {
               for (int c = 0; c < 4; c++) {
                  this.emit(this.pos[c * 3], this.pos[c * 3 + 1], this.pos[c * 3 + 2], this.uv[c * 2], this.uv[c * 2 + 1], nx, ny, nz);
               }
            }
         }
      }
   }

   private void emit(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
      this.delegate.addVertex(x, y, z, this.color, u, v, this.overlay, this.light, nx, ny, nz);
   }

   public VertexConsumer addVertex(float x, float y, float z) {
      this.delegate.addVertex(x, y, z);
      return this;
   }

   public VertexConsumer setColor(int r, int g, int b, int a) {
      this.delegate.setColor(r, g, b, a);
      return this;
   }

   public VertexConsumer setUv(float u, float v) {
      this.delegate.setUv(u, v);
      return this;
   }

   public VertexConsumer setUv1(int u, int v) {
      this.delegate.setUv1(u, v);
      return this;
   }

   public VertexConsumer setUv2(int u, int v) {
      this.delegate.setUv2(u, v);
      return this;
   }

   public VertexConsumer setNormal(float x, float y, float z) {
      this.delegate.setNormal(x, y, z);
      return this;
   }
}
