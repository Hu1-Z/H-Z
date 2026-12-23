package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;

public final class FogRuns {
   public static final int SLOTS = 24;
   private static final int REFOG = 900;
   private static final float DRAWN = 0.95F;
   private static final float FIST = 4.0F;
   private static final float FINGER = 1.0F;
   private static final double FINGER_REACH = 2.5;
   private static final double BREATH_REACH = 1.5;
   private static final int BREATH = 56;
   private static final float GAIN = 0.45F;
   private static final int RISE = 10;
   private static final float RX = 0.26F;
   private static final float RY = 0.22F;
   private static final float SPREAD = 1.7F;
   private static final int SPREAD_BREATHS = 5;
   private static final float SAME = 0.3F;
   private static final int HOLD = 700;
   private static final int BREATH_FADE = 400;
   private static final float BREATH_FROST = 0.8F;
   private static int nextBreath;
   private static int rise;
   private static FogRuns.Key breathKey;
   private static float breathU;
   private static float breathV;
   private static int breaths;
   private static double lastAlong;
   private static double lastY;
   public static volatile boolean devDrawing;
   public static volatile boolean devFinger;
   private static FogRuns.Key lastKey;
   private static float lastU;
   private static float lastV;
   private static final Map<FogRuns.Key, FogRuns.Face> FACES = new HashMap<>();
   private static final Map<FogRuns.Key, Integer> SLOT_OF = new ConcurrentHashMap<>();
   private static final FogRuns.Face[] OWNER = new FogRuns.Face[24];
   private static final boolean[] STALE = new boolean[24];
   private static ClientLevel lastLevel;
   private static int size = 16;
   private static int ticks;
   private static byte[] breathLayer;
   private static byte[] rimLayer;

   private FogRuns() {
   }

   public static int slot(BlockPos pos, Direction side) {
      if (SLOT_OF.isEmpty()) {
         return -1;
      }

      Integer slot = SLOT_OF.get(new FogRuns.Key(pos, side));
      return slot == null ? -1 : slot;
   }

   public static int faces() {
      return FACES.size();
   }

   public static float @Nullable [] density(BlockPos pos, Direction side) {
      FogRuns.Face face = FACES.get(new FogRuns.Key(pos, side));
      if (face == null) {
         return null;
      }

      if (face.densityTick != ticks || face.density == null) {
         if (face.density == null) {
            face.density = new float[face.clear.length];
         }

         for (int i = 0; i < face.density.length; i++) {
            face.density[i] = Math.max(face.cover[i] * (1.0F - face.clear[i]), face.breath[i]);
         }

         face.densityTick = ticks;
      }

      return face.density;
   }

   public static int breathFaces() {
      int n = 0;

      for (FogRuns.Face face : FACES.values()) {
         if (face.breathy()) {
            n++;
         }
      }

      return n;
   }

   public static float strongestBreath() {
      float max = 0.0F;

      for (FogRuns.Face face : FACES.values()) {
         for (float b : face.breath) {
            max = Math.max(max, b);
         }
      }

      return max;
   }

   public static int size() {
      return size;
   }

   public static int breathCells() {
      int n = 0;

      for (FogRuns.Face face : FACES.values()) {
         for (float b : face.breath) {
            if (b > 0.1F) {
               n++;
            }
         }
      }

      return n;
   }

   public static void tick(Minecraft mc, int pixels) {
      ClientLevel level = mc.level;
      if (level != lastLevel || pixels != size) {
         for (FogRuns.Face face : new ArrayList<>(FACES.values())) {
            release(face, level == lastLevel ? mc : null);
         }

         FACES.clear();
         size = pixels;
         lastLevel = level;
      }

      if (level != null && !mc.isPaused()) {
         ticks++;
         WeatherGlassConfig config = WeatherGlassConfig.get();
         if (!config.inside) {
            for (FogRuns.Face face : new ArrayList<>(FACES.values())) {
               release(face, mc);
            }

            FACES.clear();
         } else {
            RandomSource random = level.getRandom();
            LocalPlayer player = mc.player;
            boolean drawing = config.snowOn() && player != null && player.getMainHandItem().isEmpty() && (mc.options.keyUse.isDown() || devDrawing);
            BlockHitResult touch = drawing ? aim(mc, level, 2.5) : null;
            WipeSway.wiping = touch != null;
            WipeSway.finger = player != null && (player.isShiftKeyDown() || devFinger);
            if (touch != null) {
               FogRuns.Key key = new FogRuns.Key(touch.getBlockPos().immutable(), touch.getDirection());
               Vec3 local = touch.getLocation().subtract(key.pos().getX(), key.pos().getY(), key.pos().getZ());
               float u = u(key.side(), local);
               float v = (float)(1.0 - local.y);
               FogRuns.Face face = face(mc, level, key);
               if (face != null) {
                  float radius = !player.isShiftKeyDown() && !devFinger ? 4.0F : 1.0F;
                  if (key.equals(lastKey)) {
                     line(face, lastU, lastV, u, v, radius);
                  } else {
                     line(face, u, v, u, v, radius);
                  }
               }

               lastKey = key;
               lastU = u;
               lastV = v;
            } else {
               lastKey = null;
            }

            if (config.breath && config.snowOn() && player != null && !player.isSpectator() && !drawing) {
               BlockHitResult hit = aimAny(mc, level, 1.5);
               if (hit != null) {
                  FogRuns.Key key = new FogRuns.Key(hit.getBlockPos().immutable(), hit.getDirection());
                  Vec3 local = hit.getLocation().subtract(key.pos().getX(), key.pos().getY(), key.pos().getZ());
                  float u = u(key.side(), local);
                  float v = (float)(1.0 - local.y);
                  float grown = config.condensationOn()
                     ? FogCover.at(FogCover.factors(FogCover.distances(level, key.pos(), key.side()), FogCover.cover()), along(key.side(), u), 1.0F - v)
                     : 0.0F;
                  if (grown < 0.5F && ticks >= nextBreath) {
                     nextBreath = ticks + 56 + random.nextInt(20);
                     rise = 10;
                     double worldAlong = (key.side().getAxis() == Axis.X ? key.pos().getZ() : key.pos().getX()) + along(key.side(), u);
                     double worldY = key.pos().getY() + 1.0 - v;
                     boolean same = breathKey != null
                        && breathKey.side() == key.side()
                        && plane(breathKey) == plane(key)
                        && Math.abs(worldAlong - lastAlong) < 0.3F
                        && Math.abs(worldY - lastY) < 0.3F;
                     breaths = same ? Math.min(5, breaths + 1) : 0;
                     lastAlong = worldAlong;
                     lastY = worldY;
                     breathKey = key;
                     breathU = u;
                     breathV = v;
                  }
               }
            }

            if (rise > 0 && breathKey != null) {
               rise--;
               breathe(mc, level, breathKey, breathU, breathV, 0.044999998F, 1.0F + 0.70000005F * breaths / 5.0F);
            }

            boolean redraw = ticks % 10 == 0;

            for (FogRuns.Face face : new ArrayList<>(FACES.values())) {
               float[] clear = face.clear;
               boolean fading = ticks - face.lastBreath > 700;

               for (int i = 0; i < clear.length; i++) {
                  if (clear[i] > 0.0F) {
                     clear[i] = Math.max(0.0F, clear[i] - 0.0011111111F);
                  }

                  if (fading && face.breath[i] > 0.0F) {
                     face.breath[i] = Math.max(0.0F, face.breath[i] - 0.0025F);
                  }
               }

               if (redraw) {
                  if (face.refit(level) && face.slot >= 0) {
                     STALE[face.slot] = true;
                  }

                  face.cover(config.condensationOn());
               }

               if (face.empty()) {
                  release(face, mc);
                  FACES.remove(face.key);
               } else if (redraw && face.slot >= 0) {
                  STALE[face.slot] = true;
               }
            }
         }
      }
   }

   private static void breathe(Minecraft mc, ClientLevel level, FogRuns.Key key, float u, float v, float amount, float spread) {
      float rx = 0.26F * spread;
      float ry = 0.22F * spread;

      Direction right = switch (key.side()) {
         case SOUTH -> Direction.EAST;
         case NORTH -> Direction.WEST;
         case EAST -> Direction.NORTH;
         default -> Direction.SOUTH;
      };

      for (int dv = -1; dv <= 1; dv++) {
         for (int du = -1; du <= 1; du++) {
            float cu = u - du;
            float cv = v - dv;
            if (!(cu + rx < 0.0F) && !(cu - rx > 1.0F) && !(cv + ry < 0.0F) && !(cv - ry > 1.0F)) {
               FogRuns.Key next = new FogRuns.Key(key.pos().relative(right, du).below(dv), key.side());
               if (foggable(level, next)) {
                  FogRuns.Face face = face(mc, level, next);
                  if (face != null) {
                     int n = face.size;

                     for (int y = 0; y < n; y++) {
                        for (int x = 0; x < n; x++) {
                           float fu = ((x + 0.5F) / n - cu) / rx;
                           float fv = ((y + 0.5F) / n - cv) / ry;
                           float r = fu * fu + fv * fv;
                           if (r < 1.0F) {
                              int i = y * n + x;
                              face.breath[i] = Math.min(1.0F, face.breath[i] + amount * Math.min(1.0F, (1.0F - r) * 2.0F) * 1.6F);
                           }
                        }
                     }

                     face.lastBreath = ticks;
                     STALE[face.slot] = true;
                  }
               }
            }
         }
      }
   }

   private static void line(FogRuns.Face face, float u0, float v0, float u1, float v1, float pixels) {
      int n = face.size;
      float radius = pixels * n / 16.0F;
      float steps = Math.max(1.0F, Math.max(Math.abs(u1 - u0), Math.abs(v1 - v0)) * n * 2.0F);

      for (int s = 0; s <= steps; s++) {
         float cx = (u0 + (u1 - u0) * s / steps) * n;
         float cy = (v0 + (v1 - v0) * s / steps) * n;

         for (int y = (int)Math.floor(cy - radius); y <= (int)Math.ceil(cy + radius); y++) {
            for (int x = (int)Math.floor(cx - radius); x <= (int)Math.ceil(cx + radius); x++) {
               if (x >= 0 && y >= 0 && x < n && y < n) {
                  float dx = x + 0.5F - cx;
                  float dy = y + 0.5F - cy;
                  if (dx * dx + dy * dy <= radius * radius) {
                     face.clear[y * n + x] = Math.max(face.clear[y * n + x], 0.95F);
                     face.breath[y * n + x] = 0.0F;
                  }
               }
            }
         }
      }

      if (face.slot >= 0) {
         STALE[face.slot] = true;
      }
   }

   private static FogRuns.Face face(Minecraft mc, ClientLevel level, FogRuns.Key key) {
      FogRuns.Face face = FACES.get(key);
      if (face != null) {
         return face;
      }

      int slot = -1;

      for (int i = 0; i < 24; i++) {
         if (OWNER[i] == null) {
            slot = i;
            break;
         }
      }

      if (slot < 0) {
         return null;
      }

      face = new FogRuns.Face(key, size, RainExposure.windowEdges(level, key.pos(), key.side()), FogCover.distances(level, key.pos(), key.side()));
      face.cover(WeatherGlassConfig.get().condensationOn());
      face.slot = slot;
      OWNER[slot] = face;
      STALE[slot] = true;
      FACES.put(key, face);
      SLOT_OF.put(key, slot);
      dirty(mc, key.pos());
      return face;
   }

   private static void release(FogRuns.Face face, Minecraft mc) {
      if (face.slot >= 0) {
         OWNER[face.slot] = null;
         STALE[face.slot] = true;
         SLOT_OF.remove(face.key);
         face.slot = -1;
         if (mc != null) {
            dirty(mc, face.key.pos());
         }
      }
   }

   private static void dirty(Minecraft mc, BlockPos pos) {
      mc.levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
   }

   private static BlockHitResult aim(Minecraft mc, ClientLevel level, double reach) {
      BlockHitResult hit = aimAny(mc, level, reach);
      return hit != null && fogged(level, new FogRuns.Key(hit.getBlockPos(), hit.getDirection())) ? hit : null;
   }

   private static BlockHitResult aimAny(Minecraft mc, ClientLevel level, double reach) {
      LocalPlayer player = mc.player;
      Vec3 eye = player.getEyePosition();
      Vec3 end = eye.add(player.getViewVector(1.0F).scale(reach));
      BlockHitResult hit = level.clip(new ClipContext(eye, end, Block.OUTLINE, Fluid.NONE, player));
      if (hit.getType() == Type.BLOCK && hit.getDirection().getAxis().isHorizontal()) {
         return foggable(level, new FogRuns.Key(hit.getBlockPos(), hit.getDirection())) ? hit : null;
      } else {
         return null;
      }
   }

   private static boolean fogged(ClientLevel level, FogRuns.Key key) {
      if (FogCover.cover() < 0.05F) {
         FogRuns.Face face = FACES.get(key);
         boolean rim = FilmSprites.rimVisibility() > 0.0F && RainExposure.windowEdges(level, key.pos(), key.side()) != 0;
         if ((face == null || !face.breathy()) && !rim) {
            return false;
         }
      }

      return foggable(level, key);
   }

   private static boolean foggable(ClientLevel level, FogRuns.Key key) {
      if (GlassBlocks.is(level.getBlockState(key.pos())) && !PlainGlass.has(key.pos())) {
         Direction out = key.side().getOpposite();
         return (RainExposure.check(level, key.pos(), out) & 4) != 0
            && RainExposure.outside(level, key.pos(), out)
            && !RainExposure.outside(level, key.pos(), key.side());
      } else {
         return false;
      }
   }

   private static float u(Direction side, Vec3 local) {
      return switch (side) {
         case SOUTH -> (float)local.x;
         case NORTH -> (float)(1.0 - local.x);
         case EAST -> (float)(1.0 - local.z);
         default -> (float)local.z;
      };
   }

   private static int plane(FogRuns.Key key) {
      return key.side().getAxis() == Axis.X ? key.pos().getX() : key.pos().getZ();
   }

   private static float along(Direction side, float u) {
      return side != Direction.NORTH && side != Direction.EAST ? u : 1.0F - u;
   }

   static boolean takeStale(int slot) {
      boolean stale = STALE[slot];
      STALE[slot] = false;
      return stale;
   }

   public static void markAllStale() {
      Arrays.fill(STALE, true);
   }

   static void draw(int slot, int pixels, byte[] out, float frost, boolean fog) {
      FogRuns.Face face = OWNER[slot];
      if (face != null && face.size == pixels) {
         if (fog) {
            FrostPattern.drawFog(out, pixels, face.mask, frost, face.variant, WeatherGlassConfig.get().fogOpacity, WeatherGlassConfig.get().fogWhite);
         } else {
            Arrays.fill(out, 0, pixels * pixels * 4, (byte)0);
         }

         if (breathLayer == null || breathLayer.length < pixels * pixels * 4) {
            breathLayer = new byte[pixels * pixels * 4];
         }

         FrostPattern.drawFog(breathLayer, pixels, 0, 0.8F, face.variant, WeatherGlassConfig.get().breathOpacity, WeatherGlassConfig.get().breathWhite);
         if (rimLayer == null || rimLayer.length < pixels * pixels * 4) {
            rimLayer = new byte[pixels * pixels * 4];
         }

         FrostPattern.drawRim(rimLayer, pixels, face.mask, frost, face.variant, FilmSprites.rimVisibility());

         for (int i = 0; i < pixels * pixels; i++) {
            int o = i * 4;
            float grown = (out[o + 3] & 0xFF) * face.cover[i] * (1.0F - face.clear[i]);
            float rim = (rimLayer[o + 3] & 0xFF) * (1.0F - face.clear[i]);
            if (rim > 0.0F) {
               float ra = rim / 255.0F;
               float fa = grown / 255.0F;
               float a = ra + fa * (1.0F - ra);

               for (int k = 0; k < 3; k++) {
                  float c = ((rimLayer[o + k] & 0xFF) * ra + (out[o + k] & 0xFF) * fa * (1.0F - ra)) / Math.max(a, 1.0E-4F);
                  out[o + k] = (byte)Math.round(Math.min(255.0F, c));
               }

               grown = a * 255.0F;
            }

            float breathed = (breathLayer[o + 3] & 0xFF) * face.breath[i];
            if (breathed > grown) {
               out[o] = breathLayer[o];
               out[o + 1] = breathLayer[o + 1];
               out[o + 2] = breathLayer[o + 2];
               out[o + 3] = (byte)Math.round(breathed);
            } else {
               out[o + 3] = (byte)Math.round(grown);
            }
         }
      } else {
         Arrays.fill(out, 0, pixels * pixels * 4, (byte)0);
      }
   }

   private static final class Face {
      final FogRuns.Key key;
      final int size;
      final float[] clear;
      final float[] breath;
      final float[] cover;
      float[] distances;
      int mask;
      final int variant;
      int slot = -1;
      int lastBreath = -700;
      float[] density;
      int densityTick = Integer.MIN_VALUE;

      Face(FogRuns.Key key, int size, int mask, float[] distances) {
         this.key = key;
         this.size = size;
         this.clear = new float[size * size];
         this.breath = new float[size * size];
         this.cover = new float[size * size];
         this.distances = distances;
         this.mask = mask;
         this.variant = FrostPattern.rimVariant(key.pos(), key.side());
      }

      boolean refit(BlockAndTintGetter level) {
         int mask = RainExposure.windowEdges(level, this.key.pos(), this.key.side());
         float[] distances = FogCover.distances(level, this.key.pos(), this.key.side());
         if (mask == this.mask && Arrays.equals(distances, this.distances)) {
            return false;
         }

         this.mask = mask;
         this.distances = distances;
         return true;
      }

      boolean empty() {
         for (int i = 0; i < this.clear.length; i++) {
            if (this.clear[i] > 0.0F || this.breath[i] > 0.0F) {
               return false;
            }
         }

         return true;
      }

      boolean breathy() {
         for (float b : this.breath) {
            if (b > 0.0F) {
               return true;
            }
         }

         return false;
      }

      void cover(boolean on) {
         float[] f = FogCover.factors(this.distances, on ? FogCover.cover() : 0.0F);

         for (int y = 0; y < this.size; y++) {
            for (int x = 0; x < this.size; x++) {
               this.cover[y * this.size + x] = FogCover.at(f, FogRuns.along(this.key.side(), (x + 0.5F) / this.size), 1.0F - (y + 0.5F) / this.size);
            }
         }
      }
   }

   private record Key(BlockPos pos, Direction side) {
   }
}
