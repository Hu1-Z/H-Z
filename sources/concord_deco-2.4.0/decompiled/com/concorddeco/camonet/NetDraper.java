package com.concorddeco.camonet;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class NetDraper {
   private static final float LIFT = 0.06F;
   private static final int GROUND_REACH = 8;
   private static final int WALL_REACH = 2;
   private static final int PASSES = 60;
   private static final float SAG = 0.01F;
   private static final float STACK = 0.1F;
   private static final float TAUT_SAG = 0.012F;

   private NetDraper() {
   }

   public static float[] drape(BlockGetter level, Direction face, int u0, int v0, int width, int depth, int outer, int inner, List<DrapedNet> under) {
      int sign = face.getAxisDirection().getStep();
      int reach = face == Direction.UP ? 8 : 2;
      int columns = width * 2 + 1;
      int rows = depth * 2 + 1;
      float[] support = new float[columns * rows];

      for (int j = 0; j < rows; j++) {
         for (int i = 0; i < columns; i++) {
            double pu = u0 + i / 2.0;
            double pv = v0 + j / 2.0;
            float out = Float.NaN;

            for (int bu = Mth.floor(pu - 0.01); bu <= Mth.floor(pu + 0.01); bu++) {
               for (int bv = Mth.floor(pv - 0.01); bv <= Mth.floor(pv + 0.01); bv++) {
                  int cu = Mth.clamp(bu, u0, u0 + width - 1);
                  int cv = Mth.clamp(bv, v0, v0 + depth - 1);
                  float found = surface(level, face, cu, cv, outer + sign * reach, inner - sign * reach);
                  if (!Float.isNaN(found) && (Float.isNaN(out) || found > out)) {
                     out = found;
                  }
               }
            }

            for (DrapedNet other : under) {
               if (other.face() == face) {
                  float there = other.heightAt(pu, pv);
                  if (!Float.isNaN(there) && !Float.isNaN(out) && sign * there + 0.1F > out) {
                     out = sign * there + 0.1F;
                  }
               }
            }

            support[j * columns + i] = Float.isNaN(out) ? Float.NaN : out + 0.06F;
         }
      }

      float sag = face == Direction.UP ? 0.01F : 0.0F;
      float[] heights = (float[])support.clone();
      float[] next = new float[heights.length];

      for (int pass = 0; pass < 60; pass++) {
         for (int j = 0; j < rows; j++) {
            for (int i = 0; i < columns; i++) {
               int at = j * columns + i;
               if (Float.isNaN(support[at])) {
                  next[at] = Float.NaN;
               } else if (edge(support, columns, rows, i, j)) {
                  next[at] = support[at];
               } else {
                  float sum = 0.0F;
                  int count = 0;

                  for (int[] step : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                     int ni = i + step[0];
                     int nj = j + step[1];
                     if (ni >= 0 && nj >= 0 && ni < columns && nj < rows && !Float.isNaN(heights[nj * columns + ni])) {
                        sum += heights[nj * columns + ni];
                        count++;
                     }
                  }

                  float smooth = count == 0 ? heights[at] : (heights[at] + sum / count) / 2.0F - sag;
                  next[at] = Math.max(support[at], smooth);
               }
            }
         }

         float[] swap = heights;
         heights = next;
         next = swap;
      }

      for (int at = 0; at < heights.length; at++) {
         heights[at] *= sign;
      }

      return heights;
   }

   private static boolean edge(float[] support, int columns, int rows, int i, int j) {
      return i != 0 && j != 0 && i != columns - 1 && j != rows - 1
         ? Float.isNaN(support[j * columns + i - 1])
            || Float.isNaN(support[j * columns + i + 1])
            || Float.isNaN(support[(j - 1) * columns + i])
            || Float.isNaN(support[(j + 1) * columns + i])
         : true;
   }

   public static float[] stretch(Direction face, int u0, int v0, int width, int depth, double ua, double va, double alongA, double ub, double vb, double alongB) {
      int columns = width * 2 + 1;
      int rows = depth * 2 + 1;
      float[] heights = new float[columns * rows];
      double du = ub - ua;
      double dv = vb - va;
      double span = du * du + dv * dv;
      float sag = face == Direction.UP ? 0.012F * Math.min(width, depth) : 0.0F;

      for (int j = 0; j < rows; j++) {
         for (int i = 0; i < columns; i++) {
            double pu = u0 + i / 2.0;
            double pv = v0 + j / 2.0;
            double t = span < 1.0E-6 ? 0.5 : Mth.clamp(((pu - ua) * du + (pv - va) * dv) / span, 0.0, 1.0);
            double s = (double)i / (columns - 1);
            double r = (double)j / (rows - 1);
            double middle = 16.0 * s * (1.0 - s) * r * (1.0 - r);
            heights[j * columns + i] = (float)(alongA + (alongB - alongA) * t - sag * middle);
         }
      }

      return heights;
   }

   private static float surface(BlockGetter level, Direction face, int u, int v, int from, int to) {
      int sign = face.getAxisDirection().getStep();
      Axis axis = face.getAxis();
      MutableBlockPos pos = new MutableBlockPos();

      for (int along = from; sign > 0 ? along >= to : along <= to; along -= sign) {
         Vec3 point = DrapedNet.point(face, u, v, along);
         pos.set(point.x, point.y, point.z);
         VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
         if (!shape.isEmpty()) {
            return sign > 0 ? (float)(along + shape.max(axis)) : (float)(-(along + shape.min(axis)));
         }
      }

      return Float.NaN;
   }
}
