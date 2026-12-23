package com.concorddeco.client.model;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.phys.AABB;

final class QuadSlicer {
   private static final int STRIDE = 8;
   private static final int COLOR = 3;
   private static final int U = 4;
   private static final int V = 5;
   private static final int LIGHT = 6;
   private static final int NORMAL = 7;
   private static final float EPSILON = 1.0E-5F;

   private QuadSlicer() {
   }

   static List<BakedQuad> slice(BakedQuad quad, AABB region, float dx, float dy, float dz) {
      int[] data = quad.getVertices();
      List<QuadSlicer.Vertex> polygon = new ArrayList<>(8);

      for (int i = 0; i < 4; i++) {
         int base = i * 8;
         polygon.add(
            new QuadSlicer.Vertex(
               Float.intBitsToFloat(data[base]),
               Float.intBitsToFloat(data[base + 1]),
               Float.intBitsToFloat(data[base + 2]),
               Float.intBitsToFloat(data[base + 4]),
               Float.intBitsToFloat(data[base + 5]),
               unpack(data[base + 3])
            )
         );
      }

      double[] lower = new double[]{region.minX, region.minY, region.minZ};
      double[] upper = new double[]{region.maxX, region.maxY, region.maxZ};

      for (int axis = 0; axis < 3 && polygon.size() >= 3; axis++) {
         if (Double.isFinite(lower[axis])) {
            polygon = clip(polygon, axis, (float)lower[axis], true);
         }

         if (polygon.size() >= 3 && Double.isFinite(upper[axis])) {
            polygon = clip(polygon, axis, (float)upper[axis], false);
         }
      }

      if (polygon.size() < 3) {
         return List.of();
      }

      int light = data[6];
      int normal = data[7];
      List<BakedQuad> result = new ArrayList<>();

      for (int i = 1; i + 1 < polygon.size(); i += 2) {
         QuadSlicer.Vertex[] corners = new QuadSlicer.Vertex[]{
            polygon.get(0), polygon.get(i), polygon.get(i + 1), polygon.get(Math.min(i + 2, polygon.size() - 1))
         };
         int[] vertices = new int[32];

         for (int c = 0; c < 4; c++) {
            QuadSlicer.Vertex vertex = corners[c];
            int base = c * 8;
            vertices[base] = Float.floatToRawIntBits(vertex.x + dx);
            vertices[base + 1] = Float.floatToRawIntBits(vertex.y + dy);
            vertices[base + 2] = Float.floatToRawIntBits(vertex.z + dz);
            vertices[base + 3] = pack(vertex.color);
            vertices[base + 4] = Float.floatToRawIntBits(vertex.u);
            vertices[base + 5] = Float.floatToRawIntBits(vertex.v);
            vertices[base + 6] = light;
            vertices[base + 7] = normal;
         }

         result.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
      }

      return result;
   }

   @Nullable
   static Direction faceOf(BakedQuad quad) {
      Direction direction = quad.getDirection();
      int axis = direction.getAxis().ordinal();
      float plane = direction.getAxisDirection() == AxisDirection.POSITIVE ? 1.0F : 0.0F;
      int[] data = quad.getVertices();

      for (int i = 0; i < 4; i++) {
         if (Math.abs(Float.intBitsToFloat(data[i * 8 + axis]) - plane) > 1.0E-5F) {
            return null;
         }
      }

      return direction;
   }

   private static List<QuadSlicer.Vertex> clip(List<QuadSlicer.Vertex> polygon, int axis, float plane, boolean keepAbove) {
      List<QuadSlicer.Vertex> output = new ArrayList<>(polygon.size() + 2);

      for (int i = 0; i < polygon.size(); i++) {
         QuadSlicer.Vertex current = polygon.get(i);
         QuadSlicer.Vertex next = polygon.get((i + 1) % polygon.size());
         boolean currentIn = inside(current.axis(axis), plane, keepAbove);
         boolean nextIn = inside(next.axis(axis), plane, keepAbove);
         if (currentIn) {
            output.add(current);
         }

         if (currentIn != nextIn) {
            float t = (plane - current.axis(axis)) / (next.axis(axis) - current.axis(axis));
            output.add(current.lerp(next, t));
         }
      }

      return output;
   }

   private static boolean inside(float value, float plane, boolean keepAbove) {
      return keepAbove ? value >= plane - 1.0E-5F : value < plane - 1.0E-5F;
   }

   private static float[] unpack(int color) {
      return new float[]{color & 0xFF, color >> 8 & 0xFF, color >> 16 & 0xFF, color >>> 24 & 0xFF};
   }

   private static int pack(float[] color) {
      int packed = 0;

      for (int i = 0; i < 4; i++) {
         packed |= (Math.round(color[i]) & 0xFF) << 8 * i;
      }

      return packed;
   }

   private record Vertex(float x, float y, float z, float u, float v, float[] color) {
      float axis(int axis) {
         return axis == 0 ? this.x : (axis == 1 ? this.y : this.z);
      }

      QuadSlicer.Vertex lerp(QuadSlicer.Vertex to, float t) {
         float[] mixed = new float[4];

         for (int i = 0; i < 4; i++) {
            mixed[i] = this.color[i] + (to.color[i] - this.color[i]) * t;
         }

         return new QuadSlicer.Vertex(
            this.x + (to.x - this.x) * t,
            this.y + (to.y - this.y) * t,
            this.z + (to.z - this.z) * t,
            this.u + (to.u - this.u) * t,
            this.v + (to.v - this.v) * t,
            mixed
         );
      }
   }
}
