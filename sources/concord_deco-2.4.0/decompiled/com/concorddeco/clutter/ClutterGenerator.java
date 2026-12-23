package com.concorddeco.clutter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ClutterGenerator {
   private static final double[] DENSITY = new double[]{0.55, 1.0, 1.6};
   public static final int DENSITIES = DENSITY.length;
   public static final int MAX_DECALS = 6000;
   private static final Direction[] HORIZONTAL = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

   private ClutterGenerator() {
   }

   public static List<Decal> generate(ClutterGenerator.Space space, Set<BlockPos> cavity, RandomSource random, int density) {
      return new ClutterGenerator.Run(space, cavity, random, DENSITY[Mth.clamp(density, 0, DENSITIES - 1)]).run();
   }

   static Axis uAxis(Axis normal) {
      return normal == Axis.X ? Axis.Z : Axis.X;
   }

   static Axis vAxis(Axis normal) {
      return normal == Axis.Y ? Axis.Z : Axis.Y;
   }

   static Vec3 at(Axis normal, double plane, double u, double v) {
      double[] xyz = new double[3];
      xyz[normal.ordinal()] = plane;
      xyz[uAxis(normal).ordinal()] = u;
      xyz[vAxis(normal).ordinal()] = v;
      return new Vec3(xyz[0], xyz[1], xyz[2]);
   }

   static Vec3 step(Direction direction) {
      return Vec3.atLowerCornerOf(direction.getNormal());
   }

   static double coordinate(BlockPos pos, Axis axis) {
      return axis.choose(pos.getX(), pos.getY(), pos.getZ());
   }

   static double coordinate(Vec3 point, Axis axis) {
      return axis.choose(point.x, point.y, point.z);
   }

   @Nullable
   static ClutterGenerator.Surface surface(ClutterGenerator.Space space, Set<BlockPos> cavity, BlockPos cell, Direction toward) {
      BlockPos block = cell.relative(toward);
      if (cavity.contains(block)) {
         return null;
      }

      VoxelShape shape = space.shape(block);
      if (shape.isEmpty()) {
         return null;
      }

      Axis axis = toward.getAxis();
      boolean positive = toward.getAxisDirection() == AxisDirection.POSITIVE;
      double extreme = positive ? shape.min(axis) : shape.max(axis);
      Axis ua = uAxis(axis);
      Axis va = vAxis(axis);
      double u0 = Double.MAX_VALUE;
      double u1 = -Double.MAX_VALUE;
      double v0 = Double.MAX_VALUE;
      double v1 = -Double.MAX_VALUE;

      for (AABB box : shape.toAabbs()) {
         double face = positive ? box.min(axis) : box.max(axis);
         if (!(Math.abs(face - extreme) > 0.001)) {
            u0 = Math.min(u0, box.min(ua));
            u1 = Math.max(u1, box.max(ua));
            v0 = Math.min(v0, box.min(va));
            v1 = Math.max(v1, box.max(va));
         }
      }

      if (!(u0 > u1) && !((u1 - u0) * (v1 - v0) < 0.02)) {
         BlockState state = space.state(block);
         boolean glassy = state.getBlock() instanceof HalfTransparentBlock || state.getBlock() instanceof IronBarsBlock;
         boolean partial = Math.abs(extreme - (positive ? 0.0 : 1.0)) > 0.001 || u1 - u0 < 0.999 || v1 - v0 < 0.999;
         double bu = coordinate(block, ua);
         double bv = coordinate(block, va);
         return new ClutterGenerator.Surface(cell, toward, coordinate(block, axis) + extreme, bu + u0, bu + u1, bv + v0, bv + v1, glassy, partial);
      } else {
         return null;
      }
   }

   private static final class Run {
      private final ClutterGenerator.Space space;
      private final Set<BlockPos> cavity;
      private final RandomSource random;
      private final double density;
      private final double[] streakMood;
      private final double[] patchMood;
      private final Map<BlockPos, Map<Direction, ClutterGenerator.Surface>> surfaces = new HashMap<>();
      private final Map<ClutterGenerator.Surface, Integer> layers = new HashMap<>();
      private final List<Decal> decals = new ArrayList<>();

      Run(ClutterGenerator.Space space, Set<BlockPos> cavity, RandomSource random, double density) {
         this.space = space;
         this.cavity = cavity;
         this.random = random;
         this.density = density;
         this.streakMood = mood(random, 4);
         this.patchMood = mood(random, 4);
      }

      private static double[] mood(RandomSource random, int kinds) {
         double[] weights = new double[kinds];
         Arrays.fill(weights, 0.08);
         int main = random.nextInt(kinds);
         int second = (main + 1 + random.nextInt(kinds - 1)) % kinds;
         weights[main] = 0.6;
         weights[second] = 0.3;
         return weights;
      }

      private int kind(double[] mood) {
         double total = 0.0;

         for (double weight : mood) {
            total += weight;
         }

         double roll = this.random.nextDouble() * total;

         for (int i = 0; i < mood.length; i++) {
            roll -= mood[i];
            if (roll <= 0.0) {
               return i;
            }
         }

         return mood.length - 1;
      }

      private boolean chance(double probability) {
         return this.random.nextDouble() < Math.min(0.95, probability * this.density);
      }

      private double between(double min, double max) {
         return min + this.random.nextDouble() * (max - min);
      }

      private Map<Direction, ClutterGenerator.Surface> surfaces(BlockPos cell) {
         return this.surfaces.computeIfAbsent(cell, key -> {
            Map<Direction, ClutterGenerator.Surface> found = new EnumMap<>(Direction.class);

            for (Direction direction : Direction.values()) {
               ClutterGenerator.Surface surface = ClutterGenerator.surface(this.space, this.cavity, key, direction);
               if (surface != null) {
                  found.put(direction, surface);
               }
            }

            return found;
         });
      }

      List<Decal> run() {
         List<BlockPos> cells = new ArrayList<>(this.cavity);
         cells.sort(null);

         for (BlockPos cell : cells) {
            if (this.decals.size() >= 6000) {
               break;
            }

            this.dress(cell);
         }

         return this.decals;
      }

      private void dress(BlockPos cell) {
         Map<Direction, ClutterGenerator.Surface> faces = this.surfaces(cell);
         if (!faces.isEmpty()) {
            ClutterGenerator.Surface ceiling = faces.get(Direction.UP);
            ClutterGenerator.Surface floor = faces.get(Direction.DOWN);
            boolean[] webbedEdge = new boolean[6];

            for (Direction a : new Direction[]{Direction.NORTH, Direction.SOUTH}) {
               for (Direction b : new Direction[]{Direction.EAST, Direction.WEST}) {
                  ClutterGenerator.Surface sa = faces.get(a);
                  ClutterGenerator.Surface sb = faces.get(b);
                  if (sa != null && sb != null) {
                     if (ceiling != null && this.chance(0.42)) {
                        this.cornerWeb(cell, sa, sb, ceiling, this.between(0.3, 0.95));
                        webbedEdge[a.get3DDataValue()] = true;
                        webbedEdge[b.get3DDataValue()] = true;
                     } else if (floor != null && this.chance(0.1)) {
                        this.cornerWeb(cell, sa, sb, floor, this.between(0.2, 0.5));
                     } else if (this.chance(0.05)) {
                        this.uprightEdgeWeb(cell, sa, sb);
                     }
                  }
               }
            }

            for (Direction direction : ClutterGenerator.HORIZONTAL) {
               ClutterGenerator.Surface wall = faces.get(direction);
               if (wall != null) {
                  if (ceiling != null && !webbedEdge[direction.get3DDataValue()] && this.chance(0.1)) {
                     this.ceilingEdgeWeb(cell, wall, ceiling);
                  }

                  if (!wall.glassy()) {
                     this.wallStains(cell, wall, faces);
                  }
               }
            }

            if (ceiling != null && !ceiling.glassy()) {
               if (this.chance(0.06)) {
                  this.strand(cell, ceiling);
               }

               if (this.chance(0.07)) {
                  double size = this.between(0.4, 1.1);
                  this.patchOn(
                     ceiling, size, size * this.between(0.7, 1.3), ClutterAtlas.PATCH.pick(this.random, this.random.nextFloat() < 0.7F ? 0 : 1, 4), true
                  );
               }
            }

            if (floor != null && !floor.glassy()) {
               this.floorDust(cell, floor, faces);
            }
         }
      }

      private static double room(BlockPos cell, Vec3 point, Direction direction) {
         Axis axis = direction.getAxis();
         double low = ClutterGenerator.coordinate(cell, axis);
         double here = ClutterGenerator.coordinate(point, axis);
         double reach = direction.getAxisDirection() == AxisDirection.POSITIVE ? low + 1.0 - here : here - low;
         return Mth.clamp(reach * 0.98, 0.05, 1.0);
      }

      private double jitter(double size, BlockPos cell, Vec3 from, Direction direction) {
         return Math.min(size * this.between(0.75, 1.25), room(cell, from, direction));
      }

      private void cornerWeb(BlockPos cell, ClutterGenerator.Surface sa, ClutterGenerator.Surface sb, ClutterGenerator.Surface sv, double size) {
         Vec3 corner = new Vec3(sb.plane(), sv.plane(), sa.plane());
         Direction ra = sa.toward().getOpposite();
         Direction rb = sb.toward().getOpposite();
         Direction rv = sv.toward().getOpposite();
         Vec3[] points = new Vec3[]{
            corner.add(ClutterGenerator.step(ra).scale(this.jitter(size, cell, corner, ra))),
            corner.add(ClutterGenerator.step(rb).scale(this.jitter(size, cell, corner, rb))),
            corner.add(ClutterGenerator.step(rv).scale(this.jitter(size, cell, corner, rv)))
         };
         float[][] tile = new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {0.0F, 1.0F}};

         for (int i = 2; i > 0; i--) {
            int j = this.random.nextInt(i + 1);
            float[] swap = tile[i];
            tile[i] = tile[j];
            tile[j] = swap;
         }

         this.add(
            cell,
            bits(sa.toward(), sb.toward(), sv.toward()),
            true,
            new Vec3[]{points[0], points[1], points[2], points[2]},
            new float[][]{tile[0], tile[1], tile[2], tile[2]},
            ClutterAtlas.CORNER_WEB.pick(this.random),
            this.webColour(),
            null
         );
      }

      private void ceilingEdgeWeb(BlockPos cell, ClutterGenerator.Surface wall, ClutterGenerator.Surface ceiling) {
         Axis along = wall.toward().getAxis() == Axis.X ? Axis.Z : Axis.X;
         double length = this.between(0.35, 1.0);
         double t0 = ClutterGenerator.coordinate(cell, along) + this.random.nextDouble() * (1.0 - length);
         double t1 = t0 + length;
         Direction out = wall.toward().getOpposite();
         Vec3 e0 = edgePoint(wall, ceiling, along, t0);
         Vec3 e1 = edgePoint(wall, ceiling, along, t1);
         double down = Math.max(0.1, ceiling.plane() - cell.getY());
         Vec3[] points = new Vec3[]{
            e0.add(ClutterGenerator.step(out).scale(Math.min(this.between(0.15, 0.55), room(cell, e0, out)))),
            e1.add(ClutterGenerator.step(out).scale(Math.min(this.between(0.15, 0.55), room(cell, e1, out)))),
            e1.add(0.0, -Math.min(this.between(0.15, 0.55), down), 0.0),
            e0.add(0.0, -Math.min(this.between(0.15, 0.55), down), 0.0)
         };
         this.add(cell, bits(wall.toward(), Direction.UP), true, points, this.edgeUvs(), ClutterAtlas.EDGE_WEB.pick(this.random), this.webColour(), null);
      }

      private static Vec3 edgePoint(ClutterGenerator.Surface wall, ClutterGenerator.Surface ceiling, Axis along, double t) {
         double[] xyz = new double[3];
         xyz[wall.toward().getAxis().ordinal()] = wall.plane();
         xyz[Axis.Y.ordinal()] = ceiling.plane();
         xyz[along.ordinal()] = t;
         return new Vec3(xyz[0], xyz[1], xyz[2]);
      }

      private void uprightEdgeWeb(BlockPos cell, ClutterGenerator.Surface sa, ClutterGenerator.Surface sb) {
         double length = this.between(0.4, 0.9);
         double y0 = cell.getY() + this.random.nextDouble() * (1.0 - length);
         double y1 = y0 + length;
         Vec3 k0 = new Vec3(sb.plane(), y0, sa.plane());
         Vec3 k1 = new Vec3(sb.plane(), y1, sa.plane());
         Direction ra = sa.toward().getOpposite();
         Direction rb = sb.toward().getOpposite();
         Vec3[] points = new Vec3[]{
            k1.add(ClutterGenerator.step(ra).scale(Math.min(this.between(0.15, 0.5), room(cell, k1, ra)))),
            k0.add(ClutterGenerator.step(ra).scale(Math.min(this.between(0.15, 0.5), room(cell, k0, ra)))),
            k0.add(ClutterGenerator.step(rb).scale(Math.min(this.between(0.15, 0.5), room(cell, k0, rb)))),
            k1.add(ClutterGenerator.step(rb).scale(Math.min(this.between(0.15, 0.5), room(cell, k1, rb))))
         };
         this.add(cell, bits(sa.toward(), sb.toward()), true, points, this.edgeUvs(), ClutterAtlas.EDGE_WEB.pick(this.random), this.webColour(), null);
      }

      private float[][] edgeUvs() {
         boolean flip = this.random.nextBoolean();
         float a = flip ? 1.0F : 0.0F;
         float b = 1.0F - a;
         return new float[][]{{a, 0.0F}, {b, 0.0F}, {b, 1.0F}, {a, 1.0F}};
      }

      private void strand(BlockPos cell, ClutterGenerator.Surface ceiling) {
         double top = ceiling.plane() - 0.002;
         double room = top - cell.getY() - 0.05 + (this.cavity.contains(cell.below()) ? 0.9 : 0.0);
         double length = Math.min(this.between(0.25, 0.85), room);
         if (!(length < 0.15) && !(ceiling.width() < 0.25) && !(ceiling.height() < 0.25)) {
            double x = this.between(ceiling.u0() + 0.1, ceiling.u1() - 0.1);
            double z = this.between(ceiling.v0() + 0.1, ceiling.v1() - 0.1);
            double yaw = this.random.nextDouble() * Math.PI;
            Vec3 half = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw)).scale(length / 2.0);
            Vec3 centre = new Vec3(x, top, z);
            Vec3 drop = new Vec3(0.0, -length, 0.0);
            this.add(
               cell,
               bits(Direction.UP),
               true,
               new Vec3[]{centre.subtract(half), centre.add(half), centre.add(half).add(drop), centre.subtract(half).add(drop)},
               new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}},
               ClutterAtlas.STRAND.pick(this.random),
               this.webColour(),
               null
            );
         }
      }

      private void wallStains(BlockPos cell, ClutterGenerator.Surface wall, Map<Direction, ClutterGenerator.Surface> faces) {
         double scale = wall.partial() ? 0.5 : 1.0;
         boolean top = faces.containsKey(Direction.UP) || !this.cavity.contains(cell.above());
         if (wall.height() >= 0.4 && (top ? this.chance(0.3 * scale) : this.chance(0.04 * scale))) {
            this.streak(
               cell,
               wall,
               top
                  ? Math.min(wall.v1(), faces.containsKey(Direction.UP) ? faces.get(Direction.UP).plane() : wall.v1())
                  : this.between(wall.v0() + 0.3, wall.v1())
            );
         }

         if (this.chance(0.08 * scale)) {
            double size = this.between(0.3, 1.1);
            this.patchOn(wall, size, size * this.between(0.7, 1.3), ClutterAtlas.PATCH.pick(this.random, this.kind(this.patchMood), 4), true);
         }

         if (faces.containsKey(Direction.DOWN) && !wall.partial() && this.chance(0.18)) {
            double width = Math.min(this.between(0.5, 1.0), wall.width());
            double height = Math.min(this.between(0.25, 0.7), wall.height());
            double u0 = this.between(wall.u0(), wall.u1() - width);
            int damp = this.random.nextFloat() < 0.6F ? 0 : 1;
            this.flat(
               wall,
               u0,
               u0 + width,
               wall.v0(),
               wall.v0() + height,
               ClutterAtlas.PATCH.pick(this.random, damp, 4),
               0,
               this.random.nextBoolean(),
               this.stainColour()
            );
         }
      }

      private void streak(BlockPos cell, ClutterGenerator.Surface wall, double top) {
         double width = Math.min(this.between(0.25, 1.0), wall.width());
         double u0 = this.between(wall.u0(), wall.u1() - width);
         double lowest = wall.v0();

         for (int k = 1; k <= 3; k++) {
            BlockPos below = cell.below(k);
            ClutterGenerator.Surface next = this.cavity.contains(below) ? this.surfaces(below).get(wall.toward()) : null;
            if (next == null
               || Math.abs(next.plane() - wall.plane()) > 0.01
               || next.u0() > u0 + 0.001
               || next.u1() < u0 + width - 0.001
               || next.v1() < lowest - 0.001) {
               break;
            }

            lowest = next.v0();
         }

         double room = top - lowest;
         if (!(room < 0.3)) {
            double height = Math.max(0.3, room * (0.3 + 0.7 * Math.pow(this.random.nextDouble(), 0.7)));
            this.flat(
               wall,
               u0,
               u0 + width,
               top - height,
               top,
               ClutterAtlas.STREAK.pick(this.random, this.kind(this.streakMood), 4),
               0,
               this.random.nextBoolean(),
               this.stainColour()
            );
         }
      }

      private void patchOn(ClutterGenerator.Surface surface, double width, double height, int tile, boolean turn) {
         width = Math.min(width, surface.width());
         height = Math.min(height, surface.height());
         double u0 = this.between(surface.u0(), surface.u1() - width);
         double v0 = this.between(surface.v0(), surface.v1() - height);
         this.flat(surface, u0, u0 + width, v0, v0 + height, tile, turn ? this.random.nextInt(4) : 0, this.random.nextBoolean(), this.stainColour());
      }

      private void floorDust(BlockPos cell, ClutterGenerator.Surface floor, Map<Direction, ClutterGenerator.Surface> faces) {
         if (floor.partial()) {
            if (this.chance(0.65)) {
               double inset = 0.08;
               double du = floor.width() * this.random.nextDouble() * inset;
               double dv = floor.height() * this.random.nextDouble() * inset;
               this.flat(
                  floor,
                  floor.u0() + du,
                  floor.u1() - floor.width() * this.random.nextDouble() * inset,
                  floor.v0() + dv,
                  floor.v1() - floor.height() * this.random.nextDouble() * inset,
                  ClutterAtlas.DUST.pick(this.random),
                  this.random.nextInt(4),
                  this.random.nextBoolean(),
                  this.stainColour()
               );
            }
         } else {
            boolean byWall = false;

            for (Direction direction : ClutterGenerator.HORIZONTAL) {
               byWall |= faces.containsKey(direction);
            }

            if (this.chance(byWall ? 0.3 : 0.08)) {
               double size = this.between(0.45, 1.0);
               this.patchOn(floor, size, size * this.between(0.8, 1.2), ClutterAtlas.DUST.pick(this.random), true);
            }

            if (this.chance(0.03)) {
               double size = this.between(0.4, 0.9);
               this.patchOn(floor, size, size, ClutterAtlas.PATCH.pick(this.random, 2, 4), true);
            }
         }
      }

      private void flat(ClutterGenerator.Surface surface, double u0, double u1, double v0, double v1, int tile, int turns, boolean mirror, int colour) {
         int layer = this.layers.merge(surface, 1, Integer::sum);
         Direction out = surface.toward().getOpposite();
         Axis axis = surface.toward().getAxis();
         double plane = surface.plane() + ClutterGenerator.coordinate(ClutterGenerator.step(out), axis) * (0.0015 + 7.0E-4 * Math.min(layer, 12));
         Vec3[] points = new Vec3[]{
            ClutterGenerator.at(axis, plane, u0, v1),
            ClutterGenerator.at(axis, plane, u1, v1),
            ClutterGenerator.at(axis, plane, u1, v0),
            ClutterGenerator.at(axis, plane, u0, v0)
         };
         float[][] uvs = new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}};
         if (mirror) {
            for (float[] uv : uvs) {
               uv[0] = 1.0F - uv[0];
            }
         }

         float[][] turned = new float[4][];

         for (int i = 0; i < 4; i++) {
            turned[i] = uvs[(i + turns) % 4];
         }

         this.add(surface.cell(), bits(surface.toward()), false, points, turned, tile, colour, ClutterGenerator.step(out));
      }

      private int webColour() {
         return colour(this.between(0.86, 1.0), this.between(0.75, 1.0));
      }

      private int stainColour() {
         return colour(this.between(0.8, 1.0), this.between(0.6, 1.0));
      }

      private static int colour(double brightness, double alpha) {
         int grey = (int)Math.round(255.0 * brightness);
         return (int)Math.round(255.0 * alpha) << 24 | grey << 16 | grey << 8 | grey;
      }

      private static int bits(Direction... directions) {
         int bits = 0;

         for (Direction direction : directions) {
            bits |= 1 << direction.get3DDataValue();
         }

         return bits;
      }

      private void add(BlockPos anchor, int supports, boolean twoSided, Vec3[] points, float[][] uvs, int tile, int colour, @Nullable Vec3 facing) {
         if (facing != null && points[1].subtract(points[0]).cross(points[2].subtract(points[0])).dot(facing) < 0.0) {
            points = new Vec3[]{points[3], points[2], points[1], points[0]};
            uvs = new float[][]{uvs[3], uvs[2], uvs[1], uvs[0]};
         }

         float[] corners = new float[12];
         float[] atlas = new float[8];

         for (int i = 0; i < 4; i++) {
            corners[i * 3] = (float)(points[i].x - anchor.getX());
            corners[i * 3 + 1] = (float)(points[i].y - anchor.getY());
            corners[i * 3 + 2] = (float)(points[i].z - anchor.getZ());
            atlas[i * 2] = ClutterAtlas.u(tile, uvs[i][0]);
            atlas[i * 2 + 1] = ClutterAtlas.v(tile, uvs[i][1]);
         }

         this.decals.add(new Decal(anchor.immutable(), supports, twoSided, corners, atlas, colour));
      }
   }

   public interface Space {
      BlockState state(BlockPos var1);

      VoxelShape shape(BlockPos var1);

      static ClutterGenerator.Space of(final Level level) {
         return new ClutterGenerator.Space() {
            @Override
            public BlockState state(BlockPos pos) {
               return level.getBlockState(pos);
            }

            @Override
            public VoxelShape shape(BlockPos pos) {
               return level.getBlockState(pos).getShape(level, pos);
            }
         };
      }
   }

   record Surface(BlockPos cell, Direction toward, double plane, double u0, double u1, double v0, double v1, boolean glassy, boolean partial) {
      double width() {
         return this.u1 - this.u0;
      }

      double height() {
         return this.v1 - this.v0;
      }
   }
}
