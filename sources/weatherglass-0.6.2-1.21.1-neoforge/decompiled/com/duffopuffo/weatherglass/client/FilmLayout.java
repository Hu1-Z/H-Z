package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public final class FilmLayout {
   private static final float GAP = 0.0025F;
   public static final float INNER = 0.005F;
   public static final float RIM_INNER = 0.003F;
   private static final float SNOW_GAP = 0.005F;
   private static final float PANE_NEAR = 0.4375F;
   private static final float PANE_FAR = 0.5625F;
   public static final AtomicInteger FILMS = new AtomicInteger();
   public static final AtomicInteger SNOW_FILMS = new AtomicInteger();
   public static final AtomicInteger FROST_FILMS = new AtomicInteger();
   public static final AtomicInteger INSIDE_FROST_FILMS = new AtomicInteger();
   public static final AtomicInteger DUST_FILMS = new AtomicInteger();
   public static final AtomicInteger TOP_FILMS = new AtomicInteger();
   public static final int BEHIND_ONLY = 1;
   public static final int FOG = 2;

   public static FilmLayout.Films films(FilmLayout.Materials materials) {
      return new FilmLayout.Films(
         bake(materials, 64, FilmSprites::rainId),
         bake(materials, 16, FilmSprites::rainTopId),
         bake(materials, 32, FilmSprites::snowId),
         bake(materials, 16, FilmSprites::frostId),
         bake(materials, 64, FilmSprites::insideFrostId),
         bake(materials, 64, FilmSprites::rimId),
         bake(materials, 64, (pixels, i) -> FilmSprites.dustId(pixels, false, i)),
         bake(materials, 64, (pixels, i) -> FilmSprites.dustId(pixels, true, i)),
         bake(materials, 64, FilmSprites::dustCleanId),
         bake(materials, 24, FilmSprites::fogRunId)
      );
   }

   private static TextureAtlasSprite[][] bake(FilmLayout.Materials materials, int count, FilmLayout.Ids ids) {
      TextureAtlasSprite[][] baked = new TextureAtlasSprite[FilmSprites.PIXELS.length][count];

      for (int res = 0; res < baked.length; res++) {
         for (int i = 0; i < count; i++) {
            baked[res][i] = materials.get(ids.id(FilmSprites.PIXELS[res], i));
         }
      }

      return baked;
   }

   private FilmLayout() {
   }

   public static void emit(
      BlockAndTintGetter view,
      BlockPos pos,
      BlockState state,
      boolean pane,
      Predicate<@Nullable Direction> culled,
      FilmLayout.Films films,
      FilmLayout.LitQuadSink sink
   ) {
      int[][] lights = new int[5][];
      float[][] fogDistances = new float[4][];
      collect(view, pos, state, pane, culled, films, (side, plane, from, to, film, gap, flags) -> {
         int at = side == Direction.UP ? 4 : side.get2DDataValue();
         if (lights[at] == null) {
            lights[at] = FilmLight.corners(view, pos, side);
         }

         int[] corners = lights[at];
         boolean behindOnly = (flags & 1) != 0;
         FilmLayout.QuadSink quad = (vertices, face, cull) -> {
            int set = face == side ? 0 : 8;
            int[] light = new int[4];

            for (int i = 0; i < 4; i++) {
               float x = vertices[i * 5];
               float y = vertices[i * 5 + 1];
               float z = vertices[i * 5 + 2];
               light[i] = FilmLight.at(corners, set, FilmLight.along(side, x, z), FilmLight.across(side, y, z));
            }

            sink.quad(vertices, light, face, cull, film);
         };
         if ((flags & 2) == 0) {
            quads(side, plane, from, to, gap, pane, behindOnly, quad);
         } else {
            if (fogDistances[at] == null) {
               fogDistances[at] = FogCover.distances(view, pos, side);
            }

            long cells = FogCover.covered(fogDistances[at], FogCover.meshCover());

            for (float[] run : FogCover.runs(cells, from, to)) {
               quads(side, plane, run[0], run[1], run[2], run[3], gap, pane, behindOnly, quad);
            }
         }
      });
   }

   public static void collect(
      BlockAndTintGetter view,
      BlockPos pos,
      BlockState state,
      boolean pane,
      Predicate<@Nullable Direction> culled,
      FilmLayout.Films films,
      FilmLayout.FilmSink sink
   ) {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      if (config.enabled() && GlassBlocks.is(state) && !PlainGlass.has(pos)) {
         for (Direction side : Plane.HORIZONTAL) {
            float from = 0.0F;
            float to = 1.0F;
            float plane;
            if (pane) {
               if ((Boolean)state.getValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(side))) {
                  continue;
               }

               Direction negative = side.getAxis() == Axis.Z ? Direction.WEST : Direction.NORTH;
               boolean low = (Boolean)state.getValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(negative));
               boolean high = (Boolean)state.getValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(negative.getOpposite()));
               if (!low && !high) {
                  continue;
               }

               plane = side.getAxisDirection() == AxisDirection.POSITIVE ? 0.5625F : 0.4375F;
               from = low ? 0.0F : 0.4375F;
               to = high ? 1.0F : 0.5625F;
            } else {
               if (culled.test(side)) {
                  continue;
               }

               plane = side.getAxisDirection() == AxisDirection.POSITIVE ? 1.0F : 0.0F;
            }

            int weather = RainExposure.check(view, pos, side);
            if ((weather & 1) != 0) {
               int rainRes = FilmSprites.res(config.rainPixels);
               int res = FilmSprites.res(config.snowPixels);
               int strip = FilmSprites.rainIndex(pos.getX(), pos.getY(), pos.getZ(), side);
               int flakes = FilmSprites.snowIndex(pos.getX(), pos.getY(), pos.getZ(), side);
               if ((weather & 8) != 0 && (weather & 2) != 0) {
                  if (config.rainOn()) {
                     FilmSprites.moving(pos);
                     FilmSprites.rainFilms = true;
                     FilmSprites.exposed(0, pos);
                     if (FilmSprites.shown(0)) {
                        FILMS.incrementAndGet();
                        sink.film(side, plane, from, to, films.rain()[rainRes][strip], 0.0025F, 0);
                     }
                  }
               } else if ((weather & 4) != 0 && config.snowOn()) {
                  int edges = RainExposure.windowEdges(view, pos, side);
                  if (RainExposure.outside(view, pos, side)) {
                     FROST_FILMS.incrementAndGet();
                     FilmSprites.frostFilms = true;
                     FilmSprites.frosty(pos);
                     sink.film(side, plane, from, to, films.frost()[res][edges], 0.0025F, 0);
                  } else if (config.inside && RainExposure.outside(view, pos, side.getOpposite())) {
                     FilmSprites.frostFilms = true;
                     FilmSprites.frosty(pos);
                     int run = FogRuns.slot(pos, side);
                     if (config.condensationOn() && FogCover.meshCover() > 0.0F || run >= 0) {
                        INSIDE_FROST_FILMS.incrementAndGet();
                        sink.film(
                           side,
                           plane,
                           from,
                           to,
                           run >= 0 ? films.fogRun()[res][run] : films.insideFrost()[res][edges + 16 * FrostPattern.rimVariant(pos, side)],
                           -0.005F,
                           (run >= 0 ? 0 : 2) | (FogBlur.selfDrawn() ? 1 : 0)
                        );
                     }

                     if (edges != 0 && run < 0 && FilmSprites.rimVisibility() > 0.0F) {
                        sink.film(
                           side, plane, from, to, films.rim()[res][edges + 16 * FrostPattern.rimVariant(pos, side)], -0.003F, FogBlur.selfDrawn() ? 1 : 0
                        );
                     }

                     FogBlur.note(pos, side);
                  }

                  if ((weather & 2) != 0) {
                     FilmSprites.moving(pos);
                     FilmSprites.snowFilms = true;
                     FilmSprites.exposed(1, pos);
                     if (FilmSprites.shown(1)) {
                        SNOW_FILMS.incrementAndGet();
                        sink.film(side, plane, from, to, films.snow()[res][flakes], 0.005F, 0);
                     }
                  }
               } else if ((weather & 16) != 0 && (weather & 2) != 0 && config.dustOn()) {
                  boolean red = (weather & 32) != 0;
                  int edges = RainExposure.windowEdges(view, pos, side);
                  if (red) {
                     FilmSprites.redDustFilms = true;
                  } else {
                     FilmSprites.dustFilms = true;
                  }

                  FilmSprites.exposed(2, pos);
                  if (FilmSprites.shown(2) && !DustBrush.bare(pos, side)) {
                     DUST_FILMS.incrementAndGet();
                     int dustRes = FilmSprites.res(config.dustPixels);
                     int own = DustBrush.slot(pos, side);
                     TextureAtlasSprite[] dust = (red ? films.redDust() : films.dust())[dustRes];
                     sink.film(side, plane, from, to, own >= 0 ? films.dustClean()[dustRes][own] : dust[side.get2DDataValue() * 16 + edges], 0.0025F, 0);
                  }
               }
            }
         }

         boolean topOpen = !pane && Block.shouldRenderFace(state, view, pos, Direction.UP, pos.above());
         if (topOpen && config.rainOn() && RainExposure.rainsOnTop(view, pos)) {
            FilmSprites.moving(pos);
            FilmSprites.rainFilms = true;
            FilmSprites.rainTopFilms = true;
            FilmSprites.exposed(0, pos);
            if (FilmSprites.shown(0)) {
               TOP_FILMS.incrementAndGet();
               Direction way = FilmSprites.topWay(view, pos);
               sink.film(
                  Direction.UP,
                  1.0F,
                  way.get2DDataValue(),
                  1.0F,
                  films.rainTop()[FilmSprites.res(config.rainPixels)][FilmSprites.rainTopIndex(pos, way)],
                  0.0025F,
                  0
               );
            }
         }
      }
   }

   public static float @Nullable [] span(BlockState state, Direction side) {
      if (!GlassBlocks.isPane(state)) {
         return new float[]{side.getAxisDirection() == AxisDirection.POSITIVE ? 1.0F : 0.0F, 0.0F, 1.0F};
      }

      if ((Boolean)state.getValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(side))) {
         return null;
      }

      Direction negative = side.getAxis() == Axis.Z ? Direction.WEST : Direction.NORTH;
      boolean low = (Boolean)state.getValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(negative));
      boolean high = (Boolean)state.getValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(negative.getOpposite()));
      return !low && !high
         ? null
         : new float[]{side.getAxisDirection() == AxisDirection.POSITIVE ? 0.5625F : 0.4375F, low ? 0.0F : 0.4375F, high ? 1.0F : 0.5625F};
   }

   public static void quads(Direction side, float plane, float from, float to, float gap, boolean pane, boolean behindOnly, FilmLayout.QuadSink sink) {
      quads(side, plane, from, to, 0.0F, 1.0F, gap, pane, behindOnly, sink);
   }

   public static void quads(
      Direction side, float plane, float from, float to, float bottom, float top, float gap, boolean pane, boolean behindOnly, FilmLayout.QuadSink sink
   ) {
      if (side == Direction.UP) {
         topQuads(gap, Direction.from2DDataValue(Math.round(from)), sink);
      } else {
         float depth = plane + (side.getAxisDirection() == AxisDirection.POSITIVE ? gap : -gap);
         float u0;
         float u1;
         switch (side) {
            case NORTH:
            case EAST:
               u0 = 1.0F - to;
               u1 = 1.0F - from;
               break;
            default:
               u0 = from;
               u1 = to;
         }

         float[] vertices = new float[20];
         vertex(vertices, 0, side, depth, u0, top);
         vertex(vertices, 1, side, depth, u0, bottom);
         vertex(vertices, 2, side, depth, u1, bottom);
         vertex(vertices, 3, side, depth, u1, top);
         if (!behindOnly) {
            sink.quad(vertices, side, pane ? null : side);
         }

         vertex(vertices, 0, side, depth, u1, top);
         vertex(vertices, 1, side, depth, u1, bottom);
         vertex(vertices, 2, side, depth, u0, bottom);
         vertex(vertices, 3, side, depth, u0, top);
         sink.quad(vertices, side.getOpposite(), null);
      }
   }

   private static void topQuads(float gap, Direction way, FilmLayout.QuadSink sink) {
      float y = 1.0F + gap;
      float[][] corners = new float[][]{{0.0F, 0.0F}, {0.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, 0.0F}};
      float[] above = new float[20];

      for (int i = 0; i < 4; i++) {
         topVertex(above, i, corners[i][0], y, corners[i][1], way);
      }

      sink.quad(above, Direction.UP, Direction.UP);
      float[] below = new float[20];

      for (int i = 0; i < 4; i++) {
         float[] c = corners[(4 - i) % 4];
         topVertex(below, i, c[0], y, c[1], way);
      }

      sink.quad(below, Direction.DOWN, null);
   }

   private static void topVertex(float[] out, int i, float x, float y, float z, Direction way) {
      out[i * 5] = x;
      out[i * 5 + 1] = y;
      out[i * 5 + 2] = z;
      switch (way) {
         case NORTH:
            out[i * 5 + 3] = 1.0F - x;
            out[i * 5 + 4] = 1.0F - z;
            break;
         case EAST:
            out[i * 5 + 3] = 1.0F - z;
            out[i * 5 + 4] = x;
            break;
         case WEST:
            out[i * 5 + 3] = z;
            out[i * 5 + 4] = 1.0F - x;
            break;
         default:
            out[i * 5 + 3] = x;
            out[i * 5 + 4] = z;
      }
   }

   private static void vertex(float[] vertices, int index, Direction side, float depth, float u, float y) {
      float x;
      float z;
      switch (side) {
         case NORTH:
            x = 1.0F - u;
            z = depth;
            break;
         case EAST:
            x = depth;
            z = 1.0F - u;
            break;
         case WEST:
         default:
            x = depth;
            z = u;
            break;
         case SOUTH:
            x = u;
            z = depth;
      }

      int at = index * 5;
      vertices[at] = x;
      vertices[at + 1] = y;
      vertices[at + 2] = z;
      vertices[at + 3] = u;
      vertices[at + 4] = 1.0F - y;
   }

   @FunctionalInterface
   public interface FilmSink {
      void film(Direction var1, float var2, float var3, float var4, TextureAtlasSprite var5, float var6, int var7);
   }

   public record Films(
      TextureAtlasSprite[][] rain,
      TextureAtlasSprite[][] rainTop,
      TextureAtlasSprite[][] snow,
      TextureAtlasSprite[][] frost,
      TextureAtlasSprite[][] insideFrost,
      TextureAtlasSprite[][] rim,
      TextureAtlasSprite[][] dust,
      TextureAtlasSprite[][] redDust,
      TextureAtlasSprite[][] dustClean,
      TextureAtlasSprite[][] fogRun
   ) {
      public TextureAtlasSprite[][] all() {
         return Stream.of(this.rain, this.rainTop, this.snow, this.frost, this.insideFrost, this.rim, this.dust, this.redDust, this.dustClean, this.fogRun)
            .flatMap(Arrays::stream)
            .toArray(TextureAtlasSprite[][]::new);
      }
   }

   @FunctionalInterface
   private interface Ids {
      ResourceLocation id(int var1, int var2);
   }

   @FunctionalInterface
   public interface LitQuadSink {
      void quad(float[] var1, int[] var2, Direction var3, @Nullable Direction var4, TextureAtlasSprite var5);
   }

   @FunctionalInterface
   public interface Materials {
      TextureAtlasSprite get(ResourceLocation var1);
   }

   @FunctionalInterface
   public interface QuadSink {
      void quad(float[] var1, Direction var2, @Nullable Direction var3);
   }
}
