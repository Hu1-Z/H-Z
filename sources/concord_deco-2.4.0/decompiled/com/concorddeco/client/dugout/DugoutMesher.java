package com.concorddeco.client.dugout;

import com.concorddeco.dugout.DugoutLayout;
import com.concorddeco.dugout.Lining;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class DugoutMesher {
   private static final double[][] BOARD_SHADES = new double[][]{
      {1.04, 1.0, 0.94}, {1.0, 1.0, 1.0}, {0.93, 0.9, 0.86}, {0.86, 0.84, 0.82}, {0.97, 0.92, 0.84}, {0.8, 0.76, 0.72}, {0.9, 0.9, 0.9}
   };
   private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
   private static final double PIXEL = 0.0625;
   private static final int BEVEL = 256;
   private static final float[] BEVELLED = new float[]{0.84F, 0.84F, 1.06F, 1.06F};
   private static final double BEAM = 0.12;
   private static final double CANVAS_CLEARANCE = 0.03;
   private static final double[][] CANVAS = new double[][]{{1.0, 1.0, 1.0}, {1.08, 1.06, 0.98}, {1.02, 0.93, 0.8}};

   private DugoutMesher() {
   }

   public static void mesh(Lining lining, DugoutLayout.View view, DugoutMesher.Sprites sprites, BlockPos origin, DugoutMesher.Sink sink) {
      new DugoutMesher.Run(lining, view, sprites, origin, sink).run();
   }

   private static Vec3 step(Direction direction) {
      return Vec3.atLowerCornerOf(direction.getNormal());
   }

   private static int rgb(double r, double g, double b) {
      return Mth.clamp((int)Math.round(255.0 * r), 0, 255) << 16
         | Mth.clamp((int)Math.round(255.0 * g), 0, 255) << 8
         | Mth.clamp((int)Math.round(255.0 * b), 0, 255);
   }

   private static int grey(double brightness) {
      return rgb(brightness, brightness, brightness);
   }

   private static final class Run {
      private final Lining lining;
      private final DugoutLayout.View view;
      private final DugoutMesher.Sprites sprites;
      private final DugoutMesher.Sink sink;
      private final BlockPos cell;
      private final float ox;
      private final float oy;
      private final float oz;
      private final int postEvery;
      private final boolean braced;
      private final double weathered;
      private final double[] canvas;
      private final boolean floorAcross;

      Run(Lining lining, DugoutLayout.View view, DugoutMesher.Sprites sprites, BlockPos origin, DugoutMesher.Sink sink) {
         this.lining = lining;
         this.view = view;
         this.sprites = sprites;
         this.sink = sink;
         this.cell = lining.cell();
         this.ox = this.cell.getX() - origin.getX();
         this.oy = this.cell.getY() - origin.getY();
         this.oz = this.cell.getZ() - origin.getZ();
         int seed = lining.seed();
         this.postEvery = 2 + Math.floorMod(seed, 2);
         this.braced = Math.floorMod(seed >> 1, 2) == 0;
         this.weathered = 0.82 + 0.18 * DugoutLayout.random(seed, 0L, 0L, 0L, 77L);
         this.canvas = DugoutMesher.CANVAS[Math.floorMod(seed >> 2, DugoutMesher.CANVAS.length)];
         this.floorAcross = Math.floorMod(seed >> 4, 3) == 0;
      }

      private float here(long salt) {
         return DugoutLayout.random(this.lining, salt);
      }

      private boolean lines(BlockPos at, Direction face) {
         return DugoutLayout.lines(this.view, at, face);
      }

      private int board(long salt) {
         double[] shade = DugoutMesher.BOARD_SHADES[(int)(this.here(salt) * DugoutMesher.BOARD_SHADES.length) % DugoutMesher.BOARD_SHADES.length];
         double jitter = 0.95 + 0.07 * this.here(salt + 1L);
         double light = this.weathered * jitter;
         return DugoutMesher.rgb(shade[0] * light, shade[1] * light, shade[2] * light);
      }

      private int wood(double variation, long salt) {
         return DugoutMesher.grey(this.weathered * (1.0 - variation + variation * this.here(salt)));
      }

      void run() {
         if (this.lines(this.cell, Direction.DOWN)) {
            this.floor();
         }

         for (Direction face : Plane.HORIZONTAL) {
            if (this.lines(this.cell, face)) {
               this.wall(face);
            }

            if (DugoutLayout.sill(this.view, this.lining, face)) {
               this.sill(face);
            }
         }

         if (this.lines(this.cell, Direction.UP)) {
            this.ceiling();

            for (Direction side : Plane.HORIZONTAL) {
               if (this.lining.opensTo(side) && this.view.open(this.cell.relative(side))) {
                  this.flap(side);
               }
            }
         }
      }

      private void floor() {
         Axis beams = this.lining.beamAxis();
         Axis runs = this.floorAcross ? beams : (beams == Axis.X ? Axis.Z : Axis.X);
         Axis across = runs == Axis.X ? Axis.Z : Axis.X;
         Vec3 along = DugoutMesher.step(Direction.fromAxisAndDirection(runs, AxisDirection.POSITIVE));
         Vec3 side = DugoutMesher.step(Direction.fromAxisAndDirection(across, AxisDirection.POSITIVE));
         double top = 0.0625;

         for (int i = 0; i < 4; i++) {
            if (!(this.here(29 + i) < 0.06F)) {
               double w0 = i * 0.25 + 0.012;
               double w1 = (i + 1) * 0.25 - 0.012;
               List<double[]> spans = new ArrayList<>();
               if (this.here(30 + i) < 0.3F) {
                  double joint = 0.3 + 0.4 * this.here(34 + i);
                  spans.add(new double[]{0.0, joint - 0.01});
                  spans.add(new double[]{joint + 0.01, 1.0});
               } else {
                  spans.add(new double[]{0.0, 1.0});
               }

               int piece = 0;

               for (double[] span : spans) {
                  long salt = 40L + i * 6L + piece++;
                  double from = span[0] + 0.03 * this.here(salt + 4L);
                  double to = span[1] - 0.03 * this.here(salt + 5L);
                  double height = top - 0.008 * this.here(salt);
                  this.box(
                     along.scale(from).add(side.scale(w0)).add(0.0, -0.03, 0.0),
                     along.scale(to - from),
                     side.scale(w1 - w0),
                     DugoutMesher.UP.scale(height + 0.03),
                     this.sprites.planks(),
                     16.0F * this.here(salt + 1L),
                     4.0F * (int)(this.here(salt + 2L) * 4.0F),
                     1.0F,
                     1.0F,
                     this.board(salt + 3L),
                     257
                  );
               }
            }
         }

         int crumbs = this.here(59L) < 0.3F ? 1 + (int)(this.here(60L) * 3.0F) : 0;

         for (int i = 0; i < crumbs; i++) {
            double x = Math.floor(this.here(61L + i * 3L) * 15.0) * 0.0625;
            double z = Math.floor(this.here(62L + i * 3L) * 15.0) * 0.0625;
            this.pixel(new Vec3(x, top, z), DugoutMesher.step(Direction.EAST), DugoutMesher.step(Direction.SOUTH), 1, 63L + i * 3L);
         }
      }

      private void sill(Direction side) {
         DugoutLayout.Frame frame = DugoutLayout.Frame.of(this.cell, side);
         Direction forward = side.getClockWise();
         Direction back = side.getCounterClockWise();
         boolean before = this.lining(this.cell.relative(back)) != null && DugoutLayout.sill(this.view, this.lining(this.cell.relative(back)), side);
         boolean after = this.lining(this.cell.relative(forward)) != null && DugoutLayout.sill(this.view, this.lining(this.cell.relative(forward)), side);
         this.beam(
            frame.at(0.0, 0.08, 0.0),
            frame.along(),
            1.0,
            DugoutMesher.UP,
            frame.out(),
            0.08,
            (int)(this.here(72L) * 4.0F),
            this.wood(0.12, 73L),
            !before,
            !after,
            null
         );
      }

      @Nullable
      private Lining lining(BlockPos at) {
         return this.view.at(at);
      }

      private List<double[]> around(@Nullable double[] hole, double s0, double s1, double y0, double y1, long salt) {
         List<double[]> parts = new ArrayList<>();
         if (hole != null && !(y1 <= hole[2]) && !(y0 >= hole[3]) && !(s1 <= hole[0]) && !(s0 >= hole[1])) {
            double left = hole[0] - 0.08 * this.here(salt);
            double right = hole[1] + 0.08 * this.here(salt + 1L);
            if (left - s0 > 0.04) {
               parts.add(new double[]{s0, left});
            }

            if (s1 - right > 0.04) {
               parts.add(new double[]{right, s1});
            }

            return parts;
         } else {
            parts.add(new double[]{s0, s1});
            return parts;
         }
      }

      private void wall(Direction face) {
         DugoutLayout.Frame frame = DugoutLayout.Frame.of(this.cell, face);
         double[] hole = DugoutLayout.hole(this.lining, face);
         double start = DugoutLayout.start(this.view, this.lining, face);
         switch (this.lining.wallStyle()) {
            case 1:
               this.logWall(frame, hole, start);
               break;
            case 2:
               this.slabWall(frame, hole, start);
               break;
            default:
               this.plankWall(frame, hole, start);
         }

         this.posts(frame);
         if (this.lines(this.cell, Direction.DOWN)) {
            this.seep(frame, hole);
            if (hole == null && face.getAxis() != this.lining.beamAxis() && this.here(80 + face.ordinal()) < 0.05F) {
               this.shelf(frame);
            }
         }

         if (hole != null) {
            this.collapse(frame, hole);
         }
      }

      private void plankWall(DugoutLayout.Frame frame, @Nullable double[] hole, double start) {
         for (int row = 0; row < 4; row++) {
            double y0 = row * 0.25 + 0.02;
            double y1 = (row + 1) * 0.25;
            if (!(this.here(5 + row) < 0.04F)) {
               List<double[]> spans = new ArrayList<>();
               if (this.here(10 + row) < 0.3F) {
                  double joint = Math.max(start + 0.1, 0.25 + 0.5 * this.here(20 + row));
                  spans.add(new double[]{start, joint - 0.012});
                  spans.add(new double[]{joint + 0.012, 1.0});
               } else {
                  spans.add(new double[]{start, 1.0});
               }

               int piece = 0;

               for (double[] span : spans) {
                  for (double[] part : this.around(hole, span[0], span[1], y0, y1, 40 + row * 3)) {
                     long salt = 100 + row * 10 + piece++;
                     double from = part[0] + (part[0] > start + 0.001 ? 0.0 : 0.02 * this.here(salt + 5L));
                     double to = part[1] - 0.025 * this.here(salt + 6L);
                     if (this.here(salt + 7L) < 0.05F) {
                        to = from + (to - from) * (0.35 + 0.4 * this.here(salt + 8L));
                     }

                     double bottom = y0 + 0.008 * this.here(salt + 9L);
                     double front = 0.04 + 0.025 * this.here(salt);
                     this.box(
                        frame.at(from, bottom, -0.04),
                        frame.along().scale(to - from),
                        DugoutMesher.UP.scale(y1 - bottom),
                        frame.out().scale(front + 0.04),
                        this.sprites.planks(),
                        16.0F * this.here(salt + 2L),
                        4.0F * (int)(this.here(salt + 1L) * 4.0F),
                        1.0F,
                        1.0F,
                        this.board(salt + 3L),
                        257
                     );
                  }
               }
            }
         }

         if (hole == null && this.here(130L) < 0.08F) {
            double s = 0.15 + 0.6 * this.here(131L);
            this.box(
               frame.at(s, 0.04, 0.066),
               frame.along().scale(0.16),
               DugoutMesher.UP.scale(0.9),
               frame.out().scale(0.025),
               this.sprites.planks(),
               16.0F * this.here(132L),
               8.0F,
               1.0F,
               1.0F,
               this.board(133L),
               1
            );
         }
      }

      private void logWall(DugoutLayout.Frame frame, @Nullable double[] hole, double start) {
         Direction face = frame.face();
         boolean before = this.lines(this.cell.relative(face.getCounterClockWise()), face);
         boolean after = this.lines(this.cell.relative(face.getClockWise()), face);

         for (int row = 0; row < 4; row++) {
            float thickness = DugoutLayout.random(
               this.lining.seed(), face.ordinal(), face.getAxis() == Axis.X ? this.cell.getX() : this.cell.getZ(), this.cell.getY() * 4L + row, 7L
            );
            double half = 0.12 + 0.005 * thickness;
            double centre = row * 0.25 + 0.125;

            for (double[] part : this.around(hole, start, 1.0, centre - half, centre + half, 60 + row * 3)) {
               boolean capStart = part[0] > 0.001 || !before;
               boolean capEnd = part[1] < 0.999 || !after;
               this.beam(
                  frame.at(part[0], centre, 0.02),
                  frame.along(),
                  part[1] - part[0],
                  DugoutMesher.UP,
                  frame.out(),
                  half,
                  (int)(this.here(200 + row) * 4.0F),
                  this.wood(0.12, 210 + row),
                  capStart,
                  capEnd,
                  frame.out().reverse()
               );
            }
         }
      }

      private void slabWall(DugoutLayout.Frame frame, @Nullable double[] hole, double start) {
         boolean ceiling = this.lines(this.cell, Direction.UP);
         boolean above = this.lines(this.cell.above(), frame.face());

         for (int i = 0; i < 3; i++) {
            double s0 = Math.max(start, i / 3.0 + 0.012);
            double s1 = (i + 1) / 3.0;
            if (!(s1 - s0 < 0.05)) {
               double top = above ? 1.0 : 1.0 - (ceiling ? 0.0 : 0.06 * this.here(330 + i));
               List<double[]> spans = new ArrayList<>();
               if (hole != null && !(s1 <= hole[0]) && !(s0 >= hole[1])) {
                  if (hole[2] > 0.06) {
                     spans.add(new double[]{0.0, hole[2] - 0.05 * this.here(300 + i)});
                  }

                  double from = hole[3] + 0.08 * this.here(310 + i);
                  if (from < top - 0.05) {
                     spans.add(new double[]{from, top});
                  }
               } else {
                  spans.add(new double[]{0.0, top});
               }

               for (double[] span : spans) {
                  long salt = 320L + i * 5L;
                  double front = 0.045 + 0.025 * this.here(salt);
                  this.box(
                     frame.at(s0, span[0], -0.03),
                     frame.along().scale(s1 - s0),
                     DugoutMesher.UP.scale(span[1] - span[0]),
                     frame.out().scale(front + 0.03),
                     this.sprites.bark(),
                     16.0F * this.here(salt + 1L),
                     0.0F,
                     1.0F,
                     1.0F,
                     this.wood(0.2, salt + 2L),
                     1
                  );
               }
            }
         }
      }

      private void posts(DugoutLayout.Frame frame) {
         Direction face = frame.face();
         Direction forward = face.getClockWise();
         Direction back = face.getCounterClockWise();
         double wall = this.lining.depth(face);
         double post = 0.09;
         double inset = wall + 0.02 - post;
         boolean before = this.lines(this.cell.relative(back), face);
         boolean after = this.lines(this.cell.relative(forward), face);
         boolean cornerBefore = this.lines(this.cell, back);
         boolean cornerAfter = this.lines(this.cell, forward);
         boolean ceiling = this.lines(this.cell, Direction.UP);
         boolean above = !ceiling && this.lines(this.cell.above(), face);
         boolean below = this.lines(this.cell.below(), face);
         double foot = below ? 0.0 : -0.02;
         int tint = this.wood(0.15, 400 + face.ordinal());
         List<Double> at = new ArrayList<>();
         boolean joint = false;
         if (cornerAfter) {
            at.add(1.0 - (this.lining.depth(forward) + 0.02 - post));
         } else if (!after) {
            at.add(1.0 - post + 0.03);
         }

         if (!cornerBefore) {
            if (!before) {
               at.add(post - 0.03);
            } else if (Math.floorMod(frame.position(), this.postEvery) == 0 && this.lining.wallStyle() != 1) {
               at.add(0.0);
               joint = true;
            }
         }

         for (double s : at) {
            this.beam(
               frame.at(s, foot, inset),
               DugoutMesher.UP,
               1.0 - foot,
               frame.along(),
               frame.out(),
               post,
               (int)(this.here(410L + Math.round(s * 10.0)) * 4.0F),
               tint,
               false,
               !above && !ceiling,
               null
            );
         }

         double purlinCentre = wall + 0.1 - 0.1;
         if (ceiling) {
            double from = cornerBefore ? this.lining.depth(back) + 0.1 + 0.03 : 0.0;
            this.beam(
               frame.at(from, 0.93, purlinCentre),
               frame.along(),
               1.0 - from,
               DugoutMesher.UP,
               frame.out(),
               0.1,
               (int)(this.here(420 + face.ordinal()) * 4.0F),
               this.wood(0.1, 421 + face.ordinal()),
               cornerBefore || !before,
               !after && !cornerAfter,
               DugoutMesher.UP
            );
            if (joint && this.braced) {
               Vec3 low = frame.at(0.06, 0.5, inset);
               Vec3 high = frame.at(0.42, 0.9, inset);
               Vec3 length = high.subtract(low);
               Vec3 width = frame.out().scale(0.07);
               Vec3 thickness = length.cross(width).normalize().scale(0.07);
               this.box(
                  low.subtract(width.scale(0.5)).subtract(thickness.scale(0.5)),
                  thickness,
                  length,
                  width,
                  this.sprites.beam(),
                  4.0F * (int)(this.here(430L) * 4.0F),
                  0.0F,
                  1.0F,
                  1.0F,
                  this.wood(0.15, 431L),
                  0
               );
            }
         }
      }

      private void shelf(DugoutLayout.Frame frame) {
         double wall = this.lining.depth(frame.face());
         double s = 0.2 + 0.3 * this.here(140L);
         double y = 0.55 + 0.15 * this.here(141L);
         int tint = this.board(142L);
         this.box(
            frame.at(s, y, wall - 0.01),
            frame.along().scale(0.5),
            DugoutMesher.UP.scale(0.05),
            frame.out().scale(0.24),
            this.sprites.planks(),
            16.0F * this.here(143L),
            4.0F,
            1.0F,
            1.0F,
            tint,
            256
         );

         for (double b : new double[]{s + 0.06, s + 0.38}) {
            this.box(
               frame.at(b, y - 0.14, wall - 0.01),
               frame.along().scale(0.06),
               DugoutMesher.UP.scale(0.14),
               frame.out().scale(0.12),
               this.sprites.planks(),
               0.0F,
               0.0F,
               1.0F,
               1.0F,
               tint,
               1
            );
         }
      }

      private void pixel(Vec3 corner, Vec3 u, Vec3 w, int height, long salt) {
         float tu = (float)Math.floor(this.here(salt) * 16.0F);
         float tv = (float)Math.floor(this.here(salt + 1L) * 16.0F);
         this.box(
            corner,
            u.scale(0.0625),
            DugoutMesher.UP.scale(0.0625 * height),
            w.scale(0.0625),
            this.sprites.dirt(),
            tu,
            tv,
            1.0F,
            1.0F,
            DugoutMesher.grey(0.78 + 0.22 * this.here(salt + 2L)),
            4
         );
      }

      private void seep(DugoutLayout.Frame frame, @Nullable double[] hole) {
         if (!(this.here(150 + frame.face().ordinal()) > 0.12F)) {
            double front = this.lining.depth(frame.face());
            int from = 1 + (int)(this.here(151L) * 9.0F);
            int count = 2 + (int)(this.here(152L) * 6.0F);

            for (int i = from; i < Math.min(15, from + count); i++) {
               double s = i * 0.0625;
               if (hole == null || !(s > hole[0] - 0.0625) || !(s < hole[1])) {
                  int reach = 1 + (int)(this.here(153 + i) * 2.0F);

                  for (int j = 0; j < reach; j++) {
                     int height = j == 0 && this.here(170 + i) < 0.4F ? 2 : 1;
                     this.pixel(frame.at(s, 0.0625, front - 0.01 + j * 0.0625), frame.along(), frame.out(), height, 180L + i * 7L + j);
                  }
               }
            }
         }
      }

      private void collapse(DugoutLayout.Frame frame, double[] hole) {
         int variant = this.lining.collapseVariant();
         double middle = (hole[0] + hole[1]) / 2.0;
         double floor = 0.0625;
         double bottom = Math.max(hole[2], floor);
         this.box(
            frame.at(hole[0], bottom, 0.0),
            frame.along().scale(hole[1] - hole[0]),
            DugoutMesher.UP.scale(hole[3] - bottom),
            frame.out().scale(0.03),
            this.sprites.dirt(),
            0.0F,
            0.0F,
            1.0F,
            1.0F,
            DugoutMesher.grey(0.8),
            1
         );
         int bumps = 3 + (int)(this.here(500L) * 4.0F);

         for (int i = 0; i < bumps; i++) {
            double s = Math.floor(Mth.lerp(this.here(510 + i), hole[0], hole[1] - 0.0625) * 16.0) / 16.0;
            double y = Math.floor(Mth.lerp(this.here(520 + i), bottom, hole[3] - 0.0625) * 16.0) / 16.0;
            int out = 1 + (int)(this.here(530 + i) * 2.0F);

            for (int k = 0; k < out; k++) {
               this.pixel(frame.at(s, y, 0.03 + k * 0.0625), frame.along(), frame.out(), 1, 540L + i * 5L + k);
            }
         }

         this.heap(frame, DugoutLayout.heap(this.lining, hole));

         int clods = switch (variant) {
            case 0 -> 3;
            case 1 -> 7;
            case 2 -> 2;
            default -> 9;
         };
         double reach = variant == 1 ? 0.95 : 0.7;

         for (int i = 0; i < clods; i++) {
            double s = Math.floor(Mth.clamp(middle + (this.here(710 + i) - 0.5) * 0.9, 0.0625, 0.875) * 16.0) / 16.0;
            double k = Math.floor((0.15 + (reach - 0.15) * this.here(720 + i)) * 16.0) / 16.0;
            int height = this.here(730 + i) < 0.25F ? 2 : 1;
            this.pixel(frame.at(s, floor, Math.min(k, 0.875)), frame.along(), frame.out(), height, 740L + i * 3L);
         }

         if (variant == 1) {
            this.brokenBoard(frame, middle);
         }

         if (variant == 2) {
            double front = this.lining.depth(frame.face());
            double s = Math.floor(middle * 16.0) / 16.0;

            for (double y = floor; y < hole[2]; y += 0.0625) {
               double wobble = Math.floor((this.here(560L + Math.round(y * 16.0)) - 0.5) * 2.0) * 0.0625;
               this.pixel(frame.at(s + wobble, y, front - 0.005), frame.along(), frame.out(), 1, 570L + Math.round(y * 16.0) * 3L);
            }
         }
      }

      private void heap(DugoutLayout.Frame frame, DugoutLayout.Heap heap) {
         double floor = 0.0625;

         for (int i = 0; i < heap.width(); i++) {
            for (int j = 0; j < heap.depth(); j++) {
               int h = heap.at(i, j);
               if (h > 0) {
                  double s = heap.s0() + i * 0.0625;
                  double k = j * 0.0625;
                  long salt = 2000L + i * 37L + j;
                  float tu = (float)Math.floor(this.here(salt) * 16.0F);
                  float tv = (float)Math.floor(this.here(salt + 1L) * 15.0F);
                  int tint = DugoutMesher.grey(0.78 + 0.22 * this.here(salt + 2L));
                  double top = floor + h * 0.0625;
                  Vec3 a = frame.at(s, top, k);
                  this.face(
                     new Vec3[]{
                        a,
                        a.add(frame.along().scale(0.0625)),
                        a.add(frame.along().scale(0.0625)).add(frame.out().scale(0.0625)),
                        a.add(frame.out().scale(0.0625))
                     },
                     new float[]{tu, tv, tu + 1.0F, tv, tu + 1.0F, tv + 1.0F, tu, tv + 1.0F},
                     this.sprites.dirt(),
                     DugoutMesher.UP,
                     tint,
                     true
                  );
                  int[][] around = new int[][]{{i - 1, j}, {i + 1, j}, {i, j + 1}};

                  for (int[] next : around) {
                     int low = heap.at(next[0], next[1]);
                     if (low < h) {
                        Vec3 normal;
                        Vec3 p0;
                        Vec3 p1;
                        if (next[0] != i) {
                           double edge = next[0] < i ? s : s + 0.0625;
                           normal = next[0] < i ? frame.along().reverse() : frame.along();
                           p0 = frame.at(edge, 0.0, k);
                           p1 = frame.at(edge, 0.0, k + 0.0625);
                        } else {
                           normal = frame.out();
                           p0 = frame.at(s, 0.0, k + 0.0625);
                           p1 = frame.at(s + 0.0625, 0.0, k + 0.0625);
                        }

                        double y0 = floor + low * 0.0625;
                        float span = h - low;
                        float sv = Math.min(tv, 16.0F - span);
                        this.face(
                           new Vec3[]{p0.add(0.0, y0, 0.0), p1.add(0.0, y0, 0.0), p1.add(0.0, top, 0.0), p0.add(0.0, top, 0.0)},
                           new float[]{tu, sv + span, tu + 1.0F, sv + span, tu + 1.0F, sv, tu, sv},
                           this.sprites.dirt(),
                           normal,
                           tint,
                           true
                        );
                     }
                  }
               }
            }
         }
      }

      private void brokenBoard(DugoutLayout.Frame frame, double middle) {
         Vec3 foot = frame.at(middle + 0.12, 0.0625, 0.62);
         Vec3 top = frame.at(middle - 0.08, 0.72, 0.16);
         Vec3 length = top.subtract(foot);
         Vec3 width = frame.along().scale(0.22);
         Vec3 thickness = width.cross(length).normalize().scale(0.05);
         if (thickness.dot(frame.out()) < 0.0) {
            thickness = thickness.reverse();
         }

         this.box(foot.subtract(width.scale(0.5)), length, width, thickness, this.sprites.planks(), 0.0F, 4.0F, 1.0F, 1.0F, this.board(590L), 0);
      }

      private void ceiling() {
         Axis axis = this.lining.beamAxis();
         Direction alongBeam = Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE);
         Direction acrossBeam = Direction.fromAxisAndDirection(axis == Axis.X ? Axis.Z : Axis.X, AxisDirection.POSITIVE);
         Vec3 a = DugoutMesher.step(alongBeam);
         Vec3 q = DugoutMesher.step(acrossBeam);
         boolean before = this.lines(this.cell.relative(alongBeam.getOpposite()), Direction.UP);
         boolean after = this.lines(this.cell.relative(alongBeam), Direction.UP);
         this.beam(
            q.scale(0.5).add(0.0, 0.93, 0.0),
            a,
            1.0,
            DugoutMesher.UP,
            q,
            0.12,
            (int)(this.here(800L) * 4.0F),
            this.wood(0.1, 801L),
            !before,
            !after,
            DugoutMesher.UP
         );
         double cellA = axis == Axis.X ? this.cell.getX() : this.cell.getZ();
         double cellQ = acrossBeam.getAxis() == Axis.X ? this.cell.getX() : this.cell.getZ();
         int strips = 6;
         int pieces = 4;
         float[][] heights = new float[strips + 1][pieces + 1];
         float[][] bows = new float[strips + 1][pieces + 1];

         for (int i = 0; i <= strips; i++) {
            double p = (double)i / strips;
            double boundary = p < 0.5 ? cellQ : cellQ + 1.0;
            double base = 0.08 + 0.06 * DugoutLayout.random(this.lining.seed(), (long)boundary, axis.ordinal(), 0L, 13L);
            double bow = Math.pow(Math.sin(Math.PI * (p - 0.5)), 2.0);

            for (int j = 0; j <= pieces; j++) {
               double worldA = cellA + (double)j / pieces;
               double worldQ = cellQ + p;
               double sag = base * (0.78 + 0.22 * Math.sin(1.3 * worldA + 2.1 * boundary));
               double wrinkle = 0.01 * Math.sin(7.3 * worldA + 3.1 * worldQ);
               heights[i][j] = (float)(0.97 - (sag + wrinkle) * bow);
               bows[i][j] = (float)bow;
            }
         }

         boolean torn = this.here(820L) < 0.08F;
         int tearI = (int)(this.here(821L) * strips);
         int tearJ = (int)(this.here(822L) * pieces);

         for (int i = 0; i < strips; i++) {
            for (int j = 0; j < pieces; j++) {
               if (!torn || Math.abs(i - tearI) + Math.abs(j - tearJ) > (this.here(830L + i * 5L + j) < 0.5F ? 0 : 1)) {
                  double p0 = (double)i / strips;
                  double p1 = (double)(i + 1) / strips;
                  double a0 = (double)j / pieces;
                  double a1 = (double)(j + 1) / pieces;
                  Vec3[] corners = new Vec3[]{
                     q.scale(p0).add(a.scale(a0)).add(0.0, heights[i][j], 0.0),
                     q.scale(p1).add(a.scale(a0)).add(0.0, heights[i + 1][j], 0.0),
                     q.scale(p1).add(a.scale(a1)).add(0.0, heights[i + 1][j + 1], 0.0),
                     q.scale(p0).add(a.scale(a1)).add(0.0, heights[i][j + 1], 0.0)
                  };
                  float[] uv = new float[]{
                     (float)(a0 * 16.0),
                     (float)(p0 * 16.0),
                     (float)(a0 * 16.0),
                     (float)(p1 * 16.0),
                     (float)(a1 * 16.0),
                     (float)(p1 * 16.0),
                     (float)(a1 * 16.0),
                     (float)(p0 * 16.0)
                  };
                  double light = 0.72 + 0.28 * (bows[i][j] + bows[i + 1][j + 1]) / 2.0;
                  this.face(corners, uv, this.sprites.tarp(), new Vec3(0.0, -1.0, 0.0), this.canvas(light), false);
               }
            }
         }
      }

      private int canvas(double light) {
         return DugoutMesher.rgb(light * this.canvas[0], light * this.canvas[1], light * this.canvas[2]);
      }

      private void flap(Direction side) {
         DugoutLayout.Frame frame = DugoutLayout.Frame.of(this.cell, side);
         int strips = 12;
         Vec3[] top = new Vec3[strips + 1];
         Vec3[] bottom = new Vec3[strips + 1];

         for (int i = 0; i <= strips; i++) {
            double s = (double)i / strips;
            double world = frame.position() + s;
            long key = (long)frame.position() * strips + i;
            double tatter = 0.07
               * DugoutLayout.random(this.lining.seed(), key, side.getAxis().ordinal(), side.getAxis() == Axis.X ? this.cell.getX() : this.cell.getZ(), 17L);
            double drop = 0.3 + 0.06 * Math.sin(5.1 * world + this.lining.seed() % 7) + 0.035 * Math.sin(13.7 * world) - tatter;
            double fold = -0.02 - 0.025 * (1.0 + Math.sin(9.0 * world));
            top[i] = frame.at(s, 1.0, -0.01);
            bottom[i] = frame.at(s, 1.0 - drop, fold);
         }

         for (int i = 0; i < strips; i++) {
            float u0 = i * 16.0F / strips;
            float u1 = (i + 1) * 16.0F / strips;
            Vec3[] corners = new Vec3[]{bottom[i], bottom[i + 1], top[i + 1], top[i]};
            float[] uv = new float[]{u0, 6.0F, u1, 6.0F, u1, 0.0F, u0, 0.0F};
            this.face(corners, uv, this.sprites.tarp(), frame.out(), this.canvas(0.9), false);
            this.face(corners, uv, this.sprites.tarp(), frame.out().reverse(), this.canvas(0.72), false);
         }
      }

      private double light(Vec3 point) {
         double light = 1.0;

         for (Direction face : Direction.values()) {
            if (this.lines(this.cell, face)) {
               double distance = switch (face) {
                  case DOWN -> point.y - 0.0625;
                  case UP -> 1.0 - point.y;
                  case NORTH -> point.z - this.lining.depth(face);
                  case SOUTH -> 1.0 - point.z - this.lining.depth(face);
                  case WEST -> point.x - this.lining.depth(face);
                  case EAST -> 1.0 - point.x - this.lining.depth(face);
                  default -> throw new MatchException(null, null);
               };
               if (!(distance < 0.015)) {
                  double near = Mth.clamp(1.0 - distance / 0.45, 0.0, 1.0);
                  double strength = face == Direction.UP ? 0.38 : (face == Direction.DOWN ? 0.2 : 0.3);
                  light *= 1.0 - strength * near * near;
               }
            }
         }

         return light;
      }

      private void box(Vec3 origin, Vec3 a, Vec3 b, Vec3 c, DugoutMesher.Sprite sprite, float u0, float v0, float uScale, float vScale, int rgb, int skip) {
         Vec3 centre = origin.add(a.scale(0.5)).add(b.scale(0.5)).add(c.scale(0.5));
         Vec3[][] faces = new Vec3[][]{{origin, a, b}, {origin.add(c), a, b}, {origin, a, c}, {origin.add(b), a, c}, {origin, c, b}, {origin.add(a), c, b}};

         for (int f = 0; f < 6; f++) {
            if ((skip & 1 << f) == 0) {
               Vec3 p = faces[f][0];
               Vec3 e1 = faces[f][1];
               Vec3 e2 = faces[f][2];
               if (!(e1.lengthSqr() < 1.0E-8) && !(e2.lengthSqr() < 1.0E-8)) {
                  float[] us = span(f < 4 ? u0 : (float)Math.floor(16.0F * this.here(900 + f)), e1.length() * 16.0 * uScale);
                  float[] vs = span(v0, e2.length() * 16.0 * (f < 2 ? vScale : 1.0));
                  Vec3[] corners = new Vec3[]{p, p.add(e1), p.add(e1).add(e2), p.add(e2)};
                  float[] uv = new float[]{us[0], vs[1], us[1], vs[1], us[1], vs[0], us[0], vs[0]};
                  Vec3 middle = p.add(e1.scale(0.5)).add(e2.scale(0.5));
                  Vec3 normal = e1.cross(e2).normalize();
                  if (normal.dot(middle.subtract(centre)) < 0.0) {
                     normal = normal.reverse();
                  }

                  this.face(corners, uv, sprite, normal, rgb, true, (skip & 256) != 0 && f < 2 ? DugoutMesher.BEVELLED : null);
               }
            }
         }
      }

      private static float[] span(float start, double length) {
         if (length >= 16.0) {
            return new float[]{0.0F, 16.0F};
         }

         float from = (float)Math.min(start, 16.0 - length);
         return new float[]{from, (float)(from + length)};
      }

      private void beam(
         Vec3 start, Vec3 axis, double length, Vec3 u, Vec3 v, double half, int turn, int rgb, boolean capStart, boolean capEnd, @Nullable Vec3 hidden
      ) {
         Vec3 end = start.add(axis.scale(length));
         Vec3[] ring = new Vec3[]{
            u.scale(half).add(v.scale(half)), u.scale(-half).add(v.scale(half)), u.scale(-half).add(v.scale(-half)), u.scale(half).add(v.scale(-half))
         };
         Vec3[] normals = new Vec3[]{v, u.reverse(), v.reverse(), u};
         float[] vs = span(0.0F, length * 16.0);

         for (int i = 0; i < 4; i++) {
            if (hidden == null || !(normals[i].dot(hidden) > 0.7)) {
               float u0 = 4.0F * Math.floorMod(turn + i, 4);
               Vec3 r0 = ring[i];
               Vec3 r1 = ring[(i + 1) % 4];
               Vec3[] corners = new Vec3[]{start.add(r0), end.add(r0), end.add(r1), start.add(r1)};
               float[] uv = new float[]{u0, vs[1], u0, vs[0], u0 + 4.0F, vs[0], u0 + 4.0F, vs[1]};
               this.face(corners, uv, this.sprites.beam(), normals[i], rgb, true);
            }
         }

         if (capStart) {
            this.cap(start, ring, axis.reverse(), rgb);
         }

         if (capEnd) {
            this.cap(end, ring, axis, rgb);
         }
      }

      private void cap(Vec3 centre, Vec3[] ring, Vec3 normal, int rgb) {
         Vec3[] corners = new Vec3[4];

         for (int k = 0; k < 4; k++) {
            corners[k] = centre.add(ring[k]);
         }

         float[] uv = new float[]{16.0F, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F};
         this.face(corners, uv, this.sprites.beamEnd(), normal, rgb, true);
      }

      private void face(Vec3[] corners, float[] uv, DugoutMesher.Sprite sprite, Vec3 normal, int rgb, boolean shaded) {
         this.face(corners, uv, sprite, normal, rgb, shaded, null);
      }

      private void face(Vec3[] corners, float[] uv, DugoutMesher.Sprite sprite, Vec3 normal, int rgb, boolean shaded, @Nullable float[] tones) {
         Vec3 cross = corners[1].subtract(corners[0]).cross(corners[2].subtract(corners[0]));
         if (cross.lengthSqr() < 1.0E-12) {
            cross = corners[2].subtract(corners[0]).cross(corners[3].subtract(corners[0]));
         }

         int[] order = cross.dot(normal) < 0.0 ? new int[]{3, 2, 1, 0} : new int[]{0, 1, 2, 3};
         float[] xyz = new float[12];
         float[] atlas = new float[8];
         int[] colours = new int[4];

         for (int k = 0; k < 4; k++) {
            Vec3 corner = corners[order[k]];
            xyz[k * 3] = this.ox + (float)corner.x;
            xyz[k * 3 + 1] = this.oy + (float)corner.y;
            xyz[k * 3 + 2] = this.oz + (float)corner.z;
            atlas[k * 2] = sprite.u(Mth.clamp(uv[order[k] * 2], 0.0F, 16.0F));
            atlas[k * 2 + 1] = sprite.v(Mth.clamp(uv[order[k] * 2 + 1], 0.0F, 16.0F));
            double light = (shaded ? this.light(corner) : 1.0) * (tones == null ? 1.0 : tones[order[k]]);
            colours[k] = DugoutMesher.rgb((rgb >> 16 & 0xFF) / 255.0 * light, (rgb >> 8 & 0xFF) / 255.0 * light, (rgb & 0xFF) / 255.0 * light);
         }

         Vec3 n = !shaded && cross.lengthSqr() > 1.0E-12 ? (cross.dot(normal) < 0.0 ? cross.reverse() : cross).normalize() : normal.normalize();
         this.sink.quad(xyz, atlas, (float)n.x, (float)n.y, (float)n.z, colours, this.cell);
      }
   }

   public interface Sink {
      void quad(float[] var1, float[] var2, float var3, float var4, float var5, int[] var6, BlockPos var7);
   }

   public interface Sprite {
      float u(float var1);

      float v(float var1);
   }

   public record Sprites(
      DugoutMesher.Sprite planks,
      DugoutMesher.Sprite bark,
      DugoutMesher.Sprite beam,
      DugoutMesher.Sprite beamEnd,
      DugoutMesher.Sprite tarp,
      DugoutMesher.Sprite dirt
   ) {
   }
}
