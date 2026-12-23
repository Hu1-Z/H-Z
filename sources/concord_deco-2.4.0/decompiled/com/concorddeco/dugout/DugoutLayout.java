package com.concorddeco.dugout;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DugoutLayout {
   public static final double FLOOR = 0.0625;
   public static final double PIXEL = 0.0625;
   public static final double POST = 0.09;
   public static final double POST_FRONT = 0.02;
   public static final double PURLIN = 0.1;
   public static final double PURLIN_FRONT = 0.1;
   public static final double SILL = 0.08;
   public static final double SILL_TOP = 0.16;

   private DugoutLayout() {
   }

   public static float random(long seed, long a, long b, long c, long salt) {
      long h = seed * -7046029254386353131L + a * -4417276706812531889L + b * 1609587929392839161L + c * 2870177450012600261L + salt * -7723592293110705685L;
      h ^= h >>> 31;
      h *= -4658895280553007687L;
      h ^= h >>> 27;
      h *= -7723592293110705685L;
      h ^= h >>> 33;
      return (float)(h >>> 40) / 1.6777216E7F;
   }

   public static float random(Lining lining, long salt) {
      BlockPos cell = lining.cell();
      return random(lining.seed(), cell.getX(), cell.getY(), cell.getZ(), salt);
   }

   public static boolean lines(DugoutLayout.View view, BlockPos cell, Direction face) {
      Lining lining = view.at(cell);
      return lining != null && lining.lined(face) && !view.open(cell.relative(face));
   }

   public static double start(DugoutLayout.View view, Lining lining, Direction face) {
      Direction back = face.getCounterClockWise();
      return lines(view, lining.cell(), back) ? lining.depth(back) : 0.0;
   }

   @Nullable
   public static double[] hole(Lining lining, Direction face) {
      if (lining.collapseWall() != face) {
         return null;
      }

      double[] hole = switch (lining.collapseVariant()) {
         case 0 -> new double[]{0.28, 0.72, 0.0, 0.42};
         case 1 -> new double[]{0.12, 0.88, 0.0, 0.78};
         case 2 -> new double[]{0.45, 0.78, 0.5, 0.76};
         default -> new double[]{0.18, 0.58, 0.24, 0.74};
      };
      if (random(lining, 91L) < 0.5F) {
         double s0 = hole[0];
         hole[0] = 1.0 - hole[1];
         hole[1] = 1.0 - s0;
      }

      return hole;
   }

   public static DugoutLayout.Heap heap(Lining lining, double[] hole) {
      double middle = (hole[0] + hole[1]) / 2.0;

      double[] size = switch (lining.collapseVariant()) {
         case 0 -> new double[]{0.62, 0.5, 0.3};
         case 1 -> new double[]{0.92, 0.8, 0.5};
         case 2 -> new double[]{0.46, 0.42, 0.2};
         default -> new double[]{0.52, 0.44, 0.18};
      };
      double s0 = Math.max(0.0625, Math.floor((middle - size[0] / 2.0) * 16.0) / 16.0);
      double s1 = Math.min(0.9375, Math.ceil((middle + size[0] / 2.0) * 16.0) / 16.0);
      int width = (int)Math.round((s1 - s0) * 16.0);
      int depth = (int)Math.round(Math.min(size[1], 0.9) * 16.0);
      int peak = (int)Math.round(size[2] * 16.0);
      int[][] heights = new int[Math.max(0, width)][Math.max(0, depth)];
      double half = Math.max(0.0625, size[0] / 2.0);

      for (int i = 0; i < width; i++) {
         for (int j = 0; j < depth; j++) {
            double s = s0 + (i + 0.5) * 0.0625;
            double k = (j + 0.5) * 0.0625;
            double dome = 1.0 - Math.pow((s - middle) / half, 2.0) - Math.pow(k / size[1], 2.0);
            if (!(dome <= 0.0)) {
               double noise = random(lining, 1000L + i * 31L + j) * 2.0 - 0.8;
               heights[i][j] = Math.max(0, (int)Math.round(peak * Math.pow(dome, 0.6) + noise));
            }
         }
      }

      return new DugoutLayout.Heap(s0, heights);
   }

   public static double hungOffset(DugoutLayout.View view, Iterable<BlockPos> cells, Direction wall, double distance) {
      double clear = 0.0;

      for (BlockPos cell : cells) {
         if (lines(view, cell, wall)) {
            Lining lining = view.at(cell);
            double depth = lining.depth(wall);
            clear = Math.max(clear, depth + 0.02 + 0.01);
            if (lines(view, cell, Direction.UP)) {
               clear = Math.max(clear, depth + 0.1 + 0.01);
            }
         }
      }

      return Math.max(0.0, clear - distance);
   }

   public static boolean sill(DugoutLayout.View view, Lining lining, Direction side) {
      return lining.opensTo(side) && lines(view, lining.cell(), Direction.DOWN) && view.open(lining.cell().relative(side));
   }

   public static void collisions(DugoutLayout.View view, Lining lining, List<AABB> out) {
      BlockPos cell = lining.cell();
      double x = cell.getX();
      double y = cell.getY();
      double z = cell.getZ();
      if (lines(view, cell, Direction.DOWN)) {
         out.add(new AABB(x, y, z, x + 1.0, y + 0.0625, z + 1.0));
      }

      for (Direction face : Plane.HORIZONTAL) {
         if (lines(view, cell, face)) {
            DugoutLayout.Frame frame = DugoutLayout.Frame.of(cell, face);
            out.add(frame.box(0.0, 1.0, 0.0, 1.0, 0.0, lining.depth(face)).move(x, y, z));
            double[] hole = hole(lining, face);
            if (hole != null) {
               DugoutLayout.Heap heap = heap(lining, hole);

               for (int i = 0; i < heap.width(); i += 2) {
                  for (int j = 0; j < heap.depth(); j += 2) {
                     int low = Math.min(Math.min(heap.at(i, j), heap.at(i + 1, j)), Math.min(heap.at(i, j + 1), heap.at(i + 1, j + 1)));
                     if (low > 0) {
                        double s = heap.s0() + i * 0.0625;
                        out.add(frame.box(s, s + 0.125, 0.0625, 0.0625 + low * 0.0625, j * 0.0625, (j + 2) * 0.0625).move(x, y, z));
                     }
                  }
               }
            }
         }
      }

      for (Direction side : Plane.HORIZONTAL) {
         if (sill(view, lining, side)) {
            DugoutLayout.Frame frame = DugoutLayout.Frame.of(cell, side);
            out.add(frame.box(0.0, 1.0, 0.0, 0.16, 0.0, 0.08).move(x, y, z));
         }
      }
   }

   public record Frame(Direction face, Vec3 along, Vec3 out, Vec3 corner, int position) {
      public static DugoutLayout.Frame of(BlockPos cell, Direction face) {
         Vec3 along = Vec3.atLowerCornerOf(face.getClockWise().getNormal());
         Vec3 out = Vec3.atLowerCornerOf(face.getOpposite().getNormal());
         Vec3 corner = new Vec3(0.5, 0.0, 0.5).add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5)).subtract(along.scale(0.5));
         int position = (int)Math.round(cell.getX() * along.x + cell.getZ() * along.z);
         return new DugoutLayout.Frame(face, along, out, corner, position);
      }

      public Vec3 at(double s, double y, double k) {
         return this.corner.add(this.along.scale(s)).add(0.0, y, 0.0).add(this.out.scale(k));
      }

      public AABB box(double s0, double s1, double y0, double y1, double k0, double k1) {
         return new AABB(this.at(s0, y0, k0), this.at(s1, y1, k1));
      }
   }

   public record Heap(double s0, int[][] heights) {
      public int width() {
         return this.heights.length;
      }

      public int depth() {
         return this.heights.length == 0 ? 0 : this.heights[0].length;
      }

      public int at(int i, int j) {
         return i >= 0 && j >= 0 && i < this.width() && j < this.depth() ? this.heights[i][j] : 0;
      }
   }

   public interface View {
      @Nullable
      Lining at(BlockPos var1);

      boolean open(BlockPos var1);
   }
}
