package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class FilmSprites {
   public static final int RAIN_COUNT = 64;
   public static final int TOP_COUNT = 16;
   public static final int SNOW_COUNT = 32;
   public static final int DUST_COUNT = 64;
   public static final int[] PIXELS = new int[]{16, 32, 64};
   private static final ResourceLocation[][] RAIN = new ResourceLocation[][]{strips("rain16_", 64), strips("rain_", 64), strips("rain64_", 64)};
   private static final ResourceLocation[][] RAIN_TOP = new ResourceLocation[][]{strips("raintop16_", 16), strips("raintop_", 16), strips("raintop64_", 16)};
   private static final ResourceLocation[][] SNOW = new ResourceLocation[][]{strips("snow16_", 32), strips("snow_", 32), strips("snow64_", 32)};
   private static final ResourceLocation[][] FROST = new ResourceLocation[][]{frosts("frost16_"), frosts("frost_"), frosts("frost64_")};
   public static final int INSIDE_COUNT = 64;
   private static final ResourceLocation[][] FROST_INSIDE = new ResourceLocation[][]{insides("frostin16_"), insides("frostin_"), insides("frostin64_")};
   private static final ResourceLocation[][] RIM = new ResourceLocation[][]{insides("frostrim16_"), insides("frostrim_"), insides("frostrim64_")};
   private static final float DAY_RIM = 0.45F;
   private static final ResourceLocation[][] DUST = new ResourceLocation[][]{dusts("dust16_"), dusts("dust_"), dusts("dust64_")};
   private static final ResourceLocation[][] RED_DUST = new ResourceLocation[][]{dusts("reddust16_"), dusts("reddust_"), dusts("reddust64_")};
   private static final ResourceLocation[][] FOG_RUN = new ResourceLocation[][]{numbered("fogrun16_", 24), numbered("fogrun_", 24), numbered("fogrun64_", 24)};
   private static final ResourceLocation[][] DUST_CLEAN = new ResourceLocation[][]{
      numbered("dustclean16_", 64), numbered("dustclean_", 64), numbered("dustclean64_", 64)
   };
   private static final int NEAR = 4;
   private static final int FORGET = 40;
   private static final Set<Long> MOVING = ConcurrentHashMap.newKeySet();
   private static boolean near;
   private static final Set<Long> FROSTY = ConcurrentHashMap.newKeySet();
   private static boolean nearFrost;
   private static boolean nearDust;
   private static boolean atlasChanged;
   private static final float[] SHARE = new float[4];
   private static final float[] LEAN = new float[4];
   private static final RainSurface[] RAIN_SURFACES = new RainSurface[]{
      new RainSurface(RainSurface.Detail.PIXELS_16), new RainSurface(RainSurface.Detail.PIXELS_32), new RainSurface(RainSurface.Detail.PIXELS_64)
   };
   private static final SnowSurface[] SNOW_SURFACES = new SnowSurface[]{new SnowSurface(16), new SnowSurface(32), new SnowSurface(64)};
   public static final int SHOW_RAIN = 0;
   public static final int SHOW_SNOW = 1;
   public static final int SHOW_DUST = 2;
   private static final List<Set<Long>> EXPOSED = List.of(ConcurrentHashMap.newKeySet(), ConcurrentHashMap.newKeySet(), ConcurrentHashMap.newKeySet());
   private static final boolean[] SHOWN = new boolean[3];
   private static final int[] REMARK = new int[3];
   private static final Map<ResourceLocation[], boolean[]> STALE = new IdentityHashMap<>();
   private static int frame;
   public static volatile boolean rainFilms;
   public static volatile boolean rainTopFilms;
   public static volatile boolean snowFilms;
   public static volatile boolean frostFilms;
   public static volatile boolean dustFilms;
   public static volatile boolean redDustFilms;
   private static int lastRainPixels;
   private static int lastSnowPixels;
   private static int lastDustPixels;
   private static Object lastAtlas;
   private static byte[] stripPixels;
   private static ClientLevel frostLevel;
   private static float frost;
   private static float snowLedge;
   private static float drawnFrost = -1.0F;
   private static float drawnLedge = -1.0F;
   private static byte[] frostPixels;
   private static float dust;
   private static final float[] DRAWN_DUST = new float[]{-1.0F, -1.0F, -1.0F, -1.0F};
   private static ClientLevel dustLevel;
   private static boolean sandDrawn;
   private static boolean redSandDrawn;
   public static long nanos;
   public static int ticks;
   private static final RainSurface[] TOP_SURFACES = new RainSurface[]{
      new RainSurface(RainSurface.Detail.PIXELS_16, true),
      new RainSurface(RainSurface.Detail.PIXELS_32, true),
      new RainSurface(RainSurface.Detail.PIXELS_64, true)
   };
   private static final float[] FLAT_SHARE = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   private static final float[] FLAT_LEAN = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   private static final Set<Long> TOPS = ConcurrentHashMap.newKeySet();
   private static float dustTarget;
   private static final boolean[] DUST_PENDING = new boolean[128];
   private static final Object DUST_KIND = new Object();
   private static final int BUDGET = 8;
   private static final boolean[] FROST_PENDING = new boolean[144];
   private static float drawnRim = -1.0F;
   private static final Object FROST_KIND = new Object();
   private static final Object CLEAN_KIND = new Object();
   private static final Object RUN_KIND = new Object();

   private FilmSprites() {
   }

   private static ResourceLocation[] strips(String prefix, int count) {
      ResourceLocation[] ids = new ResourceLocation[count];

      for (int i = 0; i < count; i++) {
         ids[i] = ResourceLocation.fromNamespaceAndPath("weatherglass", "block/" + prefix + i / 4 + "_" + i % 4);
      }

      return ids;
   }

   private static ResourceLocation[] frosts(String prefix) {
      ResourceLocation[] ids = new ResourceLocation[16];

      for (int i = 0; i < ids.length; i++) {
         ids[i] = ResourceLocation.fromNamespaceAndPath("weatherglass", "block/" + prefix + i);
      }

      return ids;
   }

   private static ResourceLocation[] insides(String prefix) {
      ResourceLocation[] ids = new ResourceLocation[64];

      for (int i = 0; i < ids.length; i++) {
         int variant = i / 16;
         ids[i] = ResourceLocation.fromNamespaceAndPath("weatherglass", "block/" + prefix + i % 16 + (variant == 0 ? "" : "v" + variant));
      }

      return ids;
   }

   private static ResourceLocation[] dusts(String prefix) {
      ResourceLocation[] ids = new ResourceLocation[64];

      for (int i = 0; i < ids.length; i++) {
         ids[i] = ResourceLocation.fromNamespaceAndPath("weatherglass", "block/" + prefix + i / 16 + "_" + i % 16);
      }

      return ids;
   }

   private static ResourceLocation[] numbered(String prefix, int count) {
      ResourceLocation[] ids = new ResourceLocation[count];

      for (int i = 0; i < ids.length; i++) {
         ids[i] = ResourceLocation.fromNamespaceAndPath("weatherglass", "block/" + prefix + i);
      }

      return ids;
   }

   public static ResourceLocation fogRunId(int pixels, int slot) {
      return FOG_RUN[res(pixels)][slot];
   }

   public static ResourceLocation dustCleanId(int pixels, int slot) {
      return DUST_CLEAN[res(pixels)][slot];
   }

   public static float dustTarget() {
      return dustTarget;
   }

   public static int res(int pixels) {
      return pixels >= 64 ? 2 : (pixels <= 16 ? 0 : 1);
   }

   public static ResourceLocation rainId(int pixels, int index) {
      return RAIN[res(pixels)][index];
   }

   public static ResourceLocation snowId(int pixels, int index) {
      return SNOW[res(pixels)][index];
   }

   public static ResourceLocation frostId(int pixels, int mask) {
      return FROST[res(pixels)][mask];
   }

   public static ResourceLocation dustId(int pixels, boolean red, int index) {
      return (red ? RED_DUST : DUST)[res(pixels)][index];
   }

   public static float dust() {
      return dust;
   }

   public static void setFrost(float value) {
      frost = value;
      snowLedge = value;
      redrawFrost();
   }

   public static void setDust(float value) {
      dust = value;
      Arrays.fill(DRAWN_DUST, -1.0F);
   }

   public static ResourceLocation insideFrostId(int pixels, int index) {
      return FROST_INSIDE[res(pixels)][index];
   }

   public static ResourceLocation rimId(int pixels, int index) {
      return RIM[res(pixels)][index];
   }

   public static float rimVisibility() {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      if (config.condensationOn() && config.rimStyle != 2) {
         float cover = FogCover.cover();
         return config.rimStyle == 1 ? Math.max(0.45F, cover) : cover;
      } else {
         return 0.0F;
      }
   }

   public static int rainIndex(int x, int y, int z, Direction side) {
      Direction right = side.getCounterClockWise();
      int along = x * right.getStepX() + z * right.getStepZ();
      int wall = wall(side.getAxis() == Axis.X ? x : z, side);
      int panel = WindSource.found().isEmpty() ? wall & 1 : side.get2DDataValue();
      int strip = panel * 4 + Math.floorMod(along + (wall >>> 1), 4);
      return strip * 4 + Math.floorMod(-y + (wall >>> 3), 4);
   }

   private static int wall(int plane, Direction side) {
      int h = plane * 522133279 ^ (side.get3DDataValue() + 1) * 668265261;
      h ^= h >>> 15;
      h *= 739982445;
      h ^= h >>> 12;
      return h >>> 8;
   }

   public static int snowIndex(int x, int y, int z, Direction side) {
      int strip = column(x, z, side) & 7;
      return strip * 4 + Math.floorMod(-y, 4);
   }

   private static int column(int x, int z, Direction side) {
      int h = x * 522133279 ^ z * 1540483477 ^ (side.get3DDataValue() + 1) * 668265261;
      h ^= h >>> 15;
      h *= 739982445;
      h ^= h >>> 12;
      return h >>> 8;
   }

   public static RainSurface topSurface() {
      return TOP_SURFACES[res(WeatherGlassConfig.get().rainPixels)];
   }

   public static int rainTopIndex(BlockPos pos, Direction way) {
      Direction across = way.getCounterClockWise();
      int along = pos.getX() * way.getStepX() + pos.getZ() * way.getStepZ();
      int row = pos.getX() * across.getStepX() + pos.getZ() * across.getStepZ();
      int h = row * 668265261;
      h ^= h >>> 15;
      return Math.floorMod(row, 4) * 4 + Math.floorMod(along + h, 4);
   }

   public static Direction topWay(BlockAndTintGetter view, BlockPos pos) {
      TOPS.add(SectionPos.asLong(pos));
      Direction wind = WindSource.topWay();
      if (wind != null) {
         return wind;
      }

      int h = pos.getX() * 522133279 ^ pos.getZ() * 1540483477;
      h ^= h >>> 13;
      Direction best = Direction.SOUTH;
      int nearest = Integer.MAX_VALUE;
      MutableBlockPos at = new MutableBlockPos();

      for (int i = 0; i < 4; i++) {
         Direction way = Direction.from2DDataValue(i + h & 3);
         int steps = 0;
         at.set(pos);

         while (steps < 8) {
            at.move(way);
            BlockState state = view.getBlockState(at);
            if (!GlassBlocks.is(state) || GlassBlocks.isPane(state) || !Block.shouldRenderFace(state, view, at, Direction.UP, at.above())) {
               break;
            }

            steps++;
         }

         if (steps < nearest) {
            nearest = steps;
            best = way;
         }
      }

      return best;
   }

   public static ResourceLocation rainTopId(int pixels, int index) {
      return RAIN_TOP[res(pixels)][index];
   }

   public static RainSurface surface() {
      return RAIN_SURFACES[res(WeatherGlassConfig.get().rainPixels)];
   }

   public static SnowSurface snowSurface() {
      return SNOW_SURFACES[res(WeatherGlassConfig.get().snowPixels)];
   }

   public static float frost() {
      return frost;
   }

   public static void exposed(int kind, BlockPos pos) {
      EXPOSED.get(kind).add(SectionPos.asLong(pos));
   }

   public static boolean shown(int kind) {
      synchronized (SHOWN) {
         return SHOWN[kind];
      }
   }

   private static void show(Minecraft mc, int kind, boolean value) {
      synchronized (SHOWN) {
         if (SHOWN[kind] == value) {
            if (REMARK[kind] > 0 && --REMARK[kind] == 0) {
               markExposed(mc, kind);
            }

            return;
         }

         SHOWN[kind] = value;
      }

      REMARK[kind] = 20;
      markExposed(mc, kind);
   }

   private static void markExposed(Minecraft mc, int kind) {
      for (long key : EXPOSED.get(kind)) {
         mc.levelRenderer.setSectionDirty(SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
      }
   }

   public static void moving(BlockPos pos) {
      MOVING.add(SectionPos.asLong(pos));
   }

   public static void frosty(BlockPos pos) {
      FROSTY.add(SectionPos.asLong(pos));
   }

   public static boolean near() {
      return near;
   }

   private static int distance(long key, int x, int y, int z) {
      return Math.max(Math.abs(SectionPos.x(key) - x), Math.max(Math.abs(SectionPos.y(key) - y), Math.abs(SectionPos.z(key) - z)));
   }

   private static boolean filmsNear(Minecraft mc) {
      if (mc.player == null) {
         return false;
      }

      int x = SectionPos.blockToSectionCoord(mc.player.getBlockX());
      int y = SectionPos.blockToSectionCoord(mc.player.getBlockY());
      int z = SectionPos.blockToSectionCoord(mc.player.getBlockZ());
      boolean found = false;
      Iterator<Long> it = MOVING.iterator();

      while (it.hasNext()) {
         int d = distance(it.next(), x, y, z);
         if (d > 40) {
            it.remove();
         } else if (d <= 4) {
            found = true;
         }
      }

      for (Set<Long> sections : EXPOSED) {
         sections.removeIf(key -> distance(key, x, y, z) > 40);
      }

      FROSTY.removeIf(key -> distance(key, x, y, z) > 40);
      TOPS.removeIf(key -> distance(key, x, y, z) > 40);
      nearFrost = FROSTY.stream().anyMatch(key -> distance(key, x, y, z) <= 4);
      nearDust = EXPOSED.get(2).stream().anyMatch(key -> distance(key, x, y, z) <= 4);
      return found;
   }

   public static void tick(Minecraft mc) {
      GlassBlocks.tick(mc);
      PlainGlass.tick(mc);
      ClientLevel level = mc.level;
      if (level != null && !mc.isPaused()) {
         long start = System.nanoTime();
         WeatherGlassConfig config = WeatherGlassConfig.get();
         TextureAtlas atlas = SpriteUpload.atlas(mc);
         if (atlas != null) {
            Object gpu = SpriteUpload.atlasToken(atlas);
            boolean forceRain = false;
            boolean forceSnow = false;
            if (gpu != lastAtlas) {
               lastAtlas = gpu;
               atlasChanged = true;
               redrawFrost();
               DustBrush.markAllStale();
               FogRuns.markAllStale();
               lastRainPixels = 0;
               lastSnowPixels = 0;
               lastDustPixels = 0;
               sandDrawn = false;
               redSandDrawn = false;
            }

            if (config.rainPixels != lastRainPixels) {
               for (RainSurface surface : RAIN_SURFACES) {
                  surface.clear();
               }

               lastRainPixels = config.rainPixels;
               forceRain = true;
            }

            if (config.snowPixels != lastSnowPixels) {
               for (SnowSurface surface : SNOW_SURFACES) {
                  surface.clear();
               }

               lastSnowPixels = config.snowPixels;
               forceSnow = true;
            }

            int rainPixels = PIXELS[res(config.rainPixels)];
            int pixels = PIXELS[res(config.snowPixels)];
            float weather = level.getRainLevel(1.0F) * (1.0F + 0.4F * level.getThunderLevel(1.0F));
            WindSource.tick(mc, config);
            if (ticks % 20 == 0 || forceRain || forceSnow || atlasChanged) {
               near = filmsNear(mc);
               atlasChanged = false;
            }

            if (rainFilms && config.rainOn() && near) {
               for (Direction side : Plane.HORIZONTAL) {
                  SHARE[side.get2DDataValue()] = WindSource.rainShare(side);
                  LEAN[side.get2DDataValue()] = WindSource.rainLean(side);
               }

               RainSurface rain = surface();
               if (WindSource.calmed()) {
                  rain.evenOut();
               }

               int used = WindSource.found().isEmpty() ? 8 : 16;
               if (rain.tick(weather, config.rainFactor(), config.rainStyle, SHARE, LEAN, used) || forceRain) {
                  boolean all = forceRain;
                  uploadStrips(atlas, RAIN[res(rainPixels)], rainPixels, rain::pixels, strip -> all || rain.changed(strip), all);
               }

               if (rainTopFilms) {
                  RainSurface top = topSurface();
                  Direction way = WindSource.topWay();
                  if (WindSource.topWayChanged()) {
                     for (long key : TOPS) {
                        mc.levelRenderer.setSectionDirty(SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
                     }
                  }

                  FLAT_LEAN[0] = way == null ? 0.0F : Math.max(-1.0F, Math.min(1.0F, WindSource.rainToward(way.getCounterClockWise())));
                  top.setSlide(way == null ? 1.0F : 1.0F + 1.5F * Math.max(0.0F, WindSource.rainToward(way)));
                  if (top.tick(weather, config.rainFactor(), 0, FLAT_SHARE, FLAT_LEAN, 4) || forceRain) {
                     boolean all = forceRain;
                     uploadStrips(atlas, RAIN_TOP[res(rainPixels)], rainPixels, top::pixels, strip -> all || top.changed(strip), all);
                  }
               }
            }

            if (config.snowOn() && (snowFilms || frostFilms)) {
               if (snowFilms && near) {
                  SnowSurface snow = snowSurface();
                  if (snow.tick(weather, config.snowFactor()) || forceSnow) {
                     boolean all = forceSnow;
                     uploadStrips(atlas, SNOW[res(pixels)], pixels, snow::pixels, strip -> all || snow.changed(strip), all);
                  }
               }

               if (frostFilms) {
                  boolean jump = forceSnow || level != frostLevel;
                  updateFrost(level, weather, jump);
                  if (FogCover.tick(level, level.getRainLevel(1.0F), jump) && config.condensationOn()) {
                     for (long key : FROSTY) {
                        mc.levelRenderer.setSectionDirty(SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
                     }
                  }

                  frostLevel = level;
                  if (forceSnow) {
                     redrawFrost();
                  }

                  if (nearFrost) {
                     if (Math.abs(frost - drawnFrost) > 0.015625F || Math.abs(snowLedge - drawnLedge) > 0.03125F) {
                        redrawFrost();
                     } else if (Math.abs(rimVisibility() - drawnRim) > 0.03125F) {
                        drawnRim = rimVisibility();
                        Arrays.fill(FROST_PENDING, 80, FROST_PENDING.length, true);
                     }

                     uploadFrost(atlas, pixels);
                  }
               }
            }

            if (config.dustOn() && (dustFilms || redDustFilms)) {
               if (config.dustPixels != lastDustPixels) {
                  lastDustPixels = config.dustPixels;
                  DustBrush.markAllStale();
                  sandDrawn = false;
                  redSandDrawn = false;
               }

               boolean forceDust = dustFilms && !sandDrawn || redDustFilms && !redSandDrawn;
               updateDust(level, config, level != dustLevel);
               dustLevel = level;
               if (nearDust) {
                  uploadDust(atlas, PIXELS[res(config.dustPixels)], forceDust);
               }
            }

            show(mc, 0, rainFilms && config.rainOn() && (weather > 0.05F || !surface().dry() || rainTopFilms && !topSurface().dry()));
            show(mc, 1, snowFilms && config.snowOn() && (weather > 0.05F || snowSurface().count() > 0));
            show(mc, 2, (dustFilms || redDustFilms) && config.dustOn() && dust > 0.015625F);
            frame++;
            FogRuns.tick(mc, pixels);
            uploadRuns(atlas, pixels);
            DustBrush.tick(mc);
            uploadDustClean(atlas, PIXELS[res(config.dustPixels)]);
            nanos = nanos + (System.nanoTime() - start);
            ticks++;
         }
      }
   }

   private static void updateFrost(ClientLevel level, float weather, boolean jump) {
      boolean snowing = weather > 0.05F;
      float target = snowing ? 1.0F : (level.isNight() ? 0.7F : 0.45F);
      float ledgeTarget = snowing ? 1.0F : 0.0F;
      if (jump) {
         frost = target;
         snowLedge = snowing ? 1.0F : 0.0F;
      } else {
         frost = frost < target ? Math.min(target, frost + 5.5555557E-4F) : Math.max(target, frost - 3.3333333E-4F);
         snowLedge = snowLedge < ledgeTarget ? Math.min(1.0F, snowLedge + 8.3333335E-4F) : Math.max(0.0F, snowLedge - 2.0833334E-4F);
      }
   }

   private static void updateDust(ClientLevel level, WeatherGlassConfig config, boolean jump) {
      float storm = level.getRainLevel(1.0F);
      float target = storm > 0.05F ? Math.min(1.0F, (level.getThunderLevel(1.0F) > 0.5F ? 1.0F : 0.5F) * config.dustFactor()) : 0.0F;
      dustTarget = target;
      if (jump) {
         dust = target;
      } else {
         dust = dust < target ? Math.min(target, dust + 8.3333335E-4F) : Math.max(target, dust - 2.7777778E-4F);
      }
   }

   private static void uploadDust(TextureAtlas atlas, int size0, boolean force) {
      for (Direction side : Plane.HORIZONTAL) {
         int s = side.get2DDataValue();
         float amount = dust * WindSource.dustShare(side);
         if (force || !(Math.abs(amount - DRAWN_DUST[s]) <= 0.015625F)) {
            DRAWN_DUST[s] = amount;

            for (int red = 0; red < 2; red++) {
               Arrays.fill(DUST_PENDING, red * 64 + s * 16, red * 64 + (s + 1) * 16, true);
            }
         }
      }

      if (force) {
         sandDrawn = sandDrawn | dustFilms;
         redSandDrawn = redSandDrawn | redDustFilms;
      }

      SpriteUpload batch = null;
      int done = 0;

      for (int i = 0; i < DUST_PENDING.length && done < 8; i++) {
         if (DUST_PENDING[i]) {
            DUST_PENDING[i] = false;
            boolean red = i >= 64;
            if (red ? redDustFilms : dustFilms) {
               if (batch == null) {
                  batch = SpriteUpload.begin(DUST_KIND, atlas, size0, 8, Integer.MAX_VALUE);
                  if (frostPixels == null || frostPixels.length < size0 * size0 * 4) {
                     frostPixels = new byte[size0 * size0 * 4];
                  }
               }

               int index = i % 64;
               DustPattern.draw(frostPixels, size0, index % 16, DRAWN_DUST[index / 16], red ? DustPattern.RED_SAND : DustPattern.SAND);
               batch.add(dustId(size0, red, index), frostPixels);
               done++;
            }
         }
      }

      if (batch != null) {
         batch.flush();
      }
   }

   private static void uploadStrips(TextureAtlas atlas, ResourceLocation[] ids, int size0, FilmSprites.Pixels pixels, IntPredicate changed, boolean force) {
      int bytes = size0 * size0 * 4;
      int levels = !force && frame % 4 != 0 ? (frame % 2 == 0 ? 2 : 1) : Integer.MAX_VALUE;
      boolean[] stale = STALE.computeIfAbsent(ids, k -> new boolean[k.length]);
      SpriteUpload batch = SpriteUpload.begin(ids, atlas, size0, ids.length, levels);

      for (int i = 0; i < ids.length; i++) {
         if (changed.test(i / 4) || stale[i] && levels == Integer.MAX_VALUE) {
            stale[i] = levels != Integer.MAX_VALUE;
            if (stripPixels == null || stripPixels.length < bytes) {
               stripPixels = new byte[bytes];
            }

            System.arraycopy(pixels.strip(i / 4), i % 4 * bytes, stripPixels, 0, bytes);
            batch.add(ids[i], stripPixels);
         }
      }

      batch.flush();
   }

   public static void opacityChanged() {
      redrawFrost();
      FogRuns.markAllStale();
   }

   private static void redrawFrost() {
      Arrays.fill(FROST_PENDING, true);
      drawnRim = rimVisibility();
      drawnFrost = frost;
      drawnLedge = snowLedge;
   }

   private static void uploadFrost(TextureAtlas atlas, int size0) {
      SpriteUpload batch = null;
      int done = 0;

      for (int i = 0; i < FROST_PENDING.length && done < 8; i++) {
         if (FROST_PENDING[i]) {
            FROST_PENDING[i] = false;
            if (batch == null) {
               batch = SpriteUpload.begin(FROST_KIND, atlas, size0, 8, Integer.MAX_VALUE);
               if (frostPixels == null || frostPixels.length < size0 * size0 * 4) {
                  frostPixels = new byte[size0 * size0 * 4];
               }
            }

            boolean rim = i >= 80;
            boolean inside = !rim && i >= 16;
            int index = rim ? i - 16 - 64 : (inside ? i - 16 : i);
            int mask = index % 16;
            if (rim) {
               FrostPattern.drawRim(frostPixels, size0, mask, drawnFrost, index / 16, drawnRim);
            } else if (inside) {
               FrostPattern.drawFog(frostPixels, size0, mask, drawnFrost, index / 16, WeatherGlassConfig.get().fogOpacity, WeatherGlassConfig.get().fogWhite);
            } else {
               FrostPattern.draw(frostPixels, size0, mask, drawnFrost, drawnLedge);
            }

            batch.add((rim ? RIM : (inside ? FROST_INSIDE : FROST))[res(size0)][index], frostPixels);
            done++;
         }
      }

      if (batch != null) {
         batch.flush();
      }
   }

   private static void uploadRuns(TextureAtlas atlas, int size0) {
      SpriteUpload batch = null;
      int done = 0;
      boolean fog = WeatherGlassConfig.get().condensationOn();

      for (int slot = 0; slot < 24 && done < 16; slot++) {
         if (FogRuns.takeStale(slot)) {
            if (batch == null) {
               batch = SpriteUpload.begin(RUN_KIND, atlas, size0, 16, Integer.MAX_VALUE);
               if (frostPixels == null || frostPixels.length < size0 * size0 * 4) {
                  frostPixels = new byte[size0 * size0 * 4];
               }
            }

            FogRuns.draw(slot, size0, frostPixels, drawnFrost, fog);
            batch.add(FOG_RUN[res(size0)][slot], frostPixels);
            done++;
         }
      }

      if (batch != null) {
         batch.flush();
      }
   }

   private static void uploadDustClean(TextureAtlas atlas, int size0) {
      SpriteUpload batch = null;
      int done = 0;

      for (int slot = 0; slot < 64 && done < 16; slot++) {
         if (DustBrush.takeStale(slot)) {
            if (batch == null) {
               batch = SpriteUpload.begin(CLEAN_KIND, atlas, size0, 16, Integer.MAX_VALUE);
               if (frostPixels == null || frostPixels.length < size0 * size0 * 4) {
                  frostPixels = new byte[size0 * size0 * 4];
               }
            }

            DustBrush.draw(slot, size0, frostPixels);
            batch.add(DUST_CLEAN[res(size0)][slot], frostPixels);
            done++;
         }
      }

      if (batch != null) {
         batch.flush();
      }
   }

   private interface Pixels {
      byte[] strip(int var1);
   }
}
