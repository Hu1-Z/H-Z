package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public final class BloodSurfaces {
   static final int N = 16;
   static final int NN = 256;
   private static final int ATLAS = 1024;
   private static final int TILES = 64;
   private static final ResourceLocation ATLAS_RL = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "surface/atlas");
   private static DynamicTexture atlasTex;
   private static final ArrayDeque<Integer> freeSlots = new ArrayDeque<>();
   private static final Map<BloodSurfaces.Key, BloodSurfaces.Face> faces = new HashMap<>();
   private static final List<float[]> palette = new ArrayList<>();
   private static ClientLevel lastLevel;
   private static final Set<BloodSurfaces.Key> NO_INNER = new HashSet<>();
   private static final Random RNG = new Random();
   private static final List<Runnable> deferred = new ArrayList<>();
   private static final float[] ALPHA_STEPS = new float[]{0.0F, 0.38F, 0.58F, 0.78F, 0.92F};
   private static long lastRecolor = 0L;

   private BloodSurfaces() {
   }

   static float clotTicks() {
      return cfg(() -> (Double)BloodConfig.CLIENT.clotSeconds.get(), 45.0) * 20.0F;
   }

   static float oxidizeTicks() {
      return cfg(() -> (Double)BloodConfig.CLIENT.oxidizeSeconds.get(), 240.0) * 20.0F;
   }

   static float lifeTicks() {
      return cfg(() -> (Double)BloodConfig.CLIENT.stainLifetimeSeconds.get(), 900.0) * 20.0F * Math.max(0.1F, BloodVisuals.bloodLifetime());
   }

   static float viscosity() {
      return cfg(() -> (Double)BloodConfig.CLIENT.viscosity.get(), 1.0);
   }

   static boolean flowEnabled() {
      try {
         return (Boolean)BloodConfig.CLIENT.surfaceFlow.get();
      } catch (Exception e) {
         return true;
      }
   }

   static int maxFaces() {
      try {
         return (Integer)BloodConfig.CLIENT.maxStainedFaces.get();
      } catch (Exception e) {
         return 2048;
      }
   }

   private static float cfg(Supplier<Double> s, double def) {
      try {
         return s.get().floatValue();
      } catch (Exception e) {
         return (float)def;
      }
   }

   public static void impact(ClientLevel level, Vec3 hit, Direction face, Vec3 vel, float volume, float[] color) {
      double speed = vel.length();
      Vec3 n = Vec3.atLowerCornerOf(face.getNormal());
      double sinA = speed > 1.0E-4 ? Math.min(1.0, Math.abs(vel.dot(n)) / speed) : 1.0;
      Vec3 inPlane = vel.subtract(n.scale(vel.dot(n)));
      double ipl = inPlane.length();
      Vec3 along = ipl > 1.0E-4 ? inPlane.scale(1.0 / ipl) : tangent(face);
      Vec3 across = n.cross(along).normalize();
      int ci = colorIndex(color);
      Random r = new Random(Double.doubleToLongBits(hit.x * 31.0 + hit.y * 17.0 + hit.z));
      if (face == Direction.UP && volume >= 0.3F && speed > 0.12 && liquidAt(level, hit.x, hit.y, hit.z)) {
         int k = 2 + (int)Math.min(6.0, (speed - 0.12) * 18.0);
         float sv = Math.min(0.35F, volume * 0.06F + 0.18F);

         for (int s = 0; s < k; s++) {
            double ang = r.nextDouble() * Math.PI * 2.0;
            double h = 0.02 + r.nextDouble() * 0.05 * (0.5 + speed * 3.0);
            double vy = 0.03 + r.nextDouble() * speed * 0.22;
            BloodFlight.launch(hit.add(0.0, 0.02, 0.0), new Vec3(Math.cos(ang) * h, vy, Math.sin(ang) * h), sv, color);
         }

         volume = Math.max(0.05F, volume - k * sv);
         depositPoint(level, hit, face, volume, ci, true);
      } else {
         float dTex = (float)Math.cbrt(Math.max(0.05F, volume)) * 1.25F;
         float width = dTex * (1.0F + (float)Math.min(1.6, speed * 2.2));
         float length = (float)(width / Math.max(0.22, sinA));
         float hw = Math.max(0.5F, width * 0.5F);
         float hl = Math.max(0.5F, length * 0.5F);
         Vec3 c = hit.add(along.scale((hl - hw) * 0.35 / 16.0));
         if (face == Direction.DOWN) {
            depositPoint(level, hit, face, volume * 0.55F, ci, true);
            stampEllipse(level, c, face, along, across, hl, hw, volume * 0.45F, ci);
         } else {
            stampEllipse(level, c, face, along, across, hl, hw, volume * 0.85F, ci);
         }

         float DOT = 0.3F;
         if (sinA > 0.85) {
            int spines = speed > 0.24 ? Math.min(8, 2 + (int)((speed - 0.24) * 30.0)) : 0;

            for (int s = 0; s < spines; s++) {
               double ang = r.nextDouble() * Math.PI * 2.0;
               double rad = (Math.max(hw, hl) + 0.5 + r.nextDouble() * 0.8) / 16.0;
               depositPoint(level, c.add(along.scale(Math.cos(ang) * rad)).add(across.scale(Math.sin(ang) * rad)), face, 0.3F, ci, true);
            }

            int sats = speed > 0.38 ? 1 + r.nextInt(3) : 0;

            for (int s = 0; s < sats; s++) {
               double ang = r.nextDouble() * Math.PI * 2.0;
               double rad = (Math.max(hw, hl) + 2.0 + r.nextDouble() * 3.0) / 16.0;
               depositPoint(level, c.add(along.scale(Math.cos(ang) * rad)).add(across.scale(Math.sin(ang) * rad)), face, 0.3F, ci, true);
            }
         } else {
            if (sinA < 0.75 && hl > 1.2F) {
               Vec3 tail = c.add(along.scale((hl + 0.8) / 16.0));
               stampEllipse(level, tail, face, along, across, Math.max(0.6F, hl * 0.35F), 0.5F, Math.max(0.3F, volume * 0.08F), ci);
            }

            int sats = speed > 0.35 ? 1 + r.nextInt(3) : (speed > 0.2 ? r.nextInt(2) : 0);

            for (int s = 0; s < sats; s++) {
               double off = (hl + 1.5 + r.nextFloat() * 3.0) / 16.0;
               double side = (r.nextFloat() - 0.5) * hw * 1.6 / 16.0;
               Vec3 p = c.add(along.scale(off)).add(across.scale(side));
               depositPoint(level, p, face, 0.3F, ci, true);
            }
         }
      }
   }

   public static void pour(ClientLevel level, double x, double y, double z, float volume, float[] color) {
      double sy = BloodDecalManager.surfaceAt(level, x, z, y);
      if (!Double.isNaN(sy)) {
         float rad = (float)Math.max(1.1, Math.sqrt(volume) * 0.55);
         stampEllipse(level, new Vec3(x, sy - 0.004, z), Direction.UP, new Vec3(1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), rad, rad, volume, colorIndex(color));
      }
   }

   public static void footprint(ClientLevel level, double x, double y, double z, double fx, double fz, float strength, float[] color) {
      double sy = BloodDecalManager.surfaceAt(level, x, z, y);
      if (!Double.isNaN(sy)) {
         int ci = colorIndex(color);
         Vec3 along = new Vec3(fx, 0.0, fz).normalize();
         Vec3 across = new Vec3(-along.z, 0.0, along.x);
         float v = 0.55F * strength;

         for (int a = -2; a <= 1; a++) {
            for (int b = 0; b <= 1; b++) {
               if (a != 0 || !(strength < 0.6F)) {
                  Vec3 p = new Vec3(x, sy - 0.004, z).add(along.scale((a + 0.5) / 16.0)).add(across.scale((b - 0.5) / 16.0));
                  depositPoint(level, p, Direction.UP, v, ci, true);
               }
            }
         }
      }
   }

   public static boolean liquidAt(ClientLevel level, double x, double y, double z) {
      BloodSurfaces.Face f = floorFaceAt(level, x, y, z);
      if (f == null) {
         return false;
      }

      int idx = idxFor(f, x, y, z);
      return idx >= 0 && f.vol[idx] > 0.35F && dryness(f, idx, level.getGameTime()) < 0.35F;
   }

   public static float[] colorAt(ClientLevel level, double x, double y, double z) {
      BloodSurfaces.Face f = floorFaceAt(level, x, y, z);
      if (f == null) {
         return BloodDecalManager.RED_COLOR;
      }

      int idx = idxFor(f, x, y, z);
      return idx >= 0 ? palette(f.colIdx[idx]) : BloodDecalManager.RED_COLOR;
   }

   public static void clean(ClientLevel level, Vec3 centre, double radius, float strength, float soakStrength) {
      double r2 = radius * radius;
      long now = level.getGameTime();

      for (BloodSurfaces.Face f : faces.values()) {
         if (!(f.pos.distToCenterSqr(centre) > (radius + 1.0) * (radius + 1.0))) {
            boolean changed = false;

            for (int j = 0; j < 16; j++) {
               for (int i = 0; i < 16; i++) {
                  int k = j * 16 + i;
                  if ((!(f.vol[k] <= 0.0F) || !(f.soak[k] <= 0.0F)) && !(texelWorld(f, i, j).distanceToSqr(centre) > r2)) {
                     f.vol[k] = f.vol[k] * (1.0F - strength);
                     f.soak[k] = f.soak[k] * (1.0F - soakStrength * (f.material.porous() ? 0.75F : 1.0F));
                     if (f.vol[k] < 0.02F) {
                        f.vol[k] = 0.0F;
                     }

                     if (f.soak[k] < 0.02F) {
                        f.soak[k] = 0.0F;
                     }

                     changed = true;
                  }
               }
            }

            if (changed) {
               f.dirty = true;
               f.lastTouched = now;
            }
         }
      }
   }

   static float[] sumNear(Vec3 centre, double radius) {
      float v = 0.0F;
      float s = 0.0F;
      double r2 = radius * radius;

      for (BloodSurfaces.Face f : faces.values()) {
         if (!(f.pos.distToCenterSqr(centre) > (radius + 1.0) * (radius + 1.0))) {
            for (int j = 0; j < 16; j++) {
               for (int i = 0; i < 16; i++) {
                  int k = j * 16 + i;
                  if (!(texelWorld(f, i, j).distanceToSqr(centre) > r2)) {
                     v += f.vol[k];
                     s += f.soak[k];
                  }
               }
            }
         }
      }

      return new float[]{v, s};
   }

   static String dumpFaces() {
      StringBuilder sb = new StringBuilder();

      for (BloodSurfaces.Face f : faces.values()) {
         float v = 0.0F;
         float s = 0.0F;
         int m = 0;

         for (int k = 0; k < 256; k++) {
            v += f.vol[k];
            s += f.soak[k];
            if (f.mask[k]) {
               m++;
            }
         }

         sb.append(
            String.format(
               " %d,%d,%d/%s%s p=%.2f m=%d v=%.1f s=%.1f act=%b;",
               f.pos.getX(),
               f.pos.getY(),
               f.pos.getZ(),
               f.dir,
               f.inner ? "*" : "",
               f.plane,
               m,
               v,
               s,
               f.active
            )
         );
      }

      return sb.toString();
   }

   public static void clear() {
      NO_INNER.clear();

      for (BloodSurfaces.Face f : faces.values()) {
         releaseSlot(f);
      }

      faces.clear();
   }

   public static int faceCount() {
      return faces.size();
   }

   private static Vec3 tangent(Direction face) {
      return face.getAxis().isVertical() ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, -1.0, 0.0);
   }

   private static void stampEllipse(ClientLevel level, Vec3 centre, Direction face, Vec3 along, Vec3 across, float hl, float hw, float volume, int ci) {
      int R = (int)Math.ceil(Math.max(hl, hw)) + 1;
      Vec3 u = uAxis(face);
      Vec3 v = vAxis(face);
      List<BloodSurfaces.Face> fs = new ArrayList<>();
      List<Integer> ix = new ArrayList<>();
      List<Float> w = new ArrayList<>();
      float total = 0.0F;

      for (int a = -R; a <= R; a++) {
         for (int b = -R; b <= R; b++) {
            Vec3 p = centre.add(u.scale(a / 16.0)).add(v.scale(b / 16.0));
            Vec3 d = p.subtract(centre).scale(16.0);
            double ea = d.dot(along) / hl;
            double eb = d.dot(across) / hw;
            double e = ea * ea + eb * eb;
            if (Math.max(hl, hw) >= 0.9F && (a != 0 || b != 0)) {
               e *= 0.72 + 0.56 * rimNoise(p);
            }

            if (!(e > 1.0)) {
               BloodSurfaces.Face f = faceFor(level, BlockPos.containing(p.subtract(Vec3.atLowerCornerOf(face.getNormal()).scale(0.01))), face, p);
               if (f != null) {
                  int idx = idxFor(f, p.x, p.y, p.z);
                  float wt = (float)(1.0 - 0.65 * e);
                  fs.add(f);
                  ix.add(idx);
                  w.add(wt);
                  total += wt;
               }
            }
         }
      }

      if (fs.isEmpty()) {
         depositPoint(level, centre, face, volume, ci, true);
      } else {
         long now = level.getGameTime();

         for (int k = 0; k < fs.size(); k++) {
            add(fs.get(k), ix.get(k), volume * w.get(k) / total, ci, now, true);
         }
      }
   }

   private static double rimNoise(Vec3 p) {
      long h = (long)Math.floor(p.x * 16.0) * 73856093L ^ (long)Math.floor(p.y * 16.0) * 19349663L ^ (long)Math.floor(p.z * 16.0) * 83492791L;
      h ^= h >>> 29;
      h *= -4658895280553007687L;
      h ^= h >>> 32;
      return (h & 65535L) / 65535.0;
   }

   private static BloodSurfaces.Face faceAt(ClientLevel level, Vec3 p, Direction face) {
      Vec3 n = Vec3.atLowerCornerOf(face.getNormal());
      return getOrCreate(level, BlockPos.containing(p.subtract(n.scale(0.01))), face);
   }

   private static void depositPoint(ClientLevel level, Vec3 p, Direction face, float volume, int ci, boolean fresh) {
      Vec3 n = Vec3.atLowerCornerOf(face.getNormal());
      BlockPos bp = BlockPos.containing(p.subtract(n.scale(0.01)));
      BloodSurfaces.Face f = faceFor(level, bp, face, p);
      if (f != null) {
         int idx = idxFor(f, p.x, p.y, p.z);
         add(f, idx, volume, ci, level.getGameTime(), fresh);
      }
   }

   private static BloodSurfaces.Face faceFor(ClientLevel level, BlockPos bp, Direction dir, Vec3 p) {
      BloodSurfaces.Face f = getOrCreate(level, bp, dir, false);
      int idx = f == null ? -1 : idxFor(f, p.x, p.y, p.z);
      boolean fOk = idx >= 0 && f.mask[idx];
      if (fOk && onPlane(f, p)) {
         return f;
      } else {
         BloodSurfaces.Face g = getOrCreate(level, bp, dir, true);
         if (g != null && onPlane(g, p)) {
            int gi = idxFor(g, p.x, p.y, p.z);
            return gi >= 0 && g.mask[gi] ? g : null;
         } else {
            return fOk ? f : null;
         }
      }
   }

   private static boolean onPlane(BloodSurfaces.Face f, Vec3 p) {
      return Math.abs(axisCoord(f.dir, p) - axisCoord(f.dir, Vec3.atLowerCornerOf(f.pos)) - f.plane) < 0.12;
   }

   private static void add(BloodSurfaces.Face f, int idx, float volume, int ci, long now, boolean fresh) {
      float before = f.vol[idx] + f.soak[idx];
      f.vol[idx] = f.vol[idx] + volume;
      if (fresh || before < 0.05F) {
         f.wet[idx] = (int)(now - f.base);
      }

      if (before < 0.05F || volume > before * 0.5F) {
         f.colIdx[idx] = (byte)ci;
      }

      f.active = true;
      f.dirty = true;
      f.lastTouched = now;
   }

   static Vec3 uAxis(Direction d) {
      return switch (d) {
         case UP, DOWN, NORTH, SOUTH -> new Vec3(1.0, 0.0, 0.0);
         default -> new Vec3(0.0, 0.0, 1.0);
      };
   }

   static Vec3 vAxis(Direction d) {
      return d.getAxis().isVertical() ? new Vec3(0.0, 0.0, 1.0) : new Vec3(0.0, -1.0, 0.0);
   }

   private static int idxFor(BloodSurfaces.Face f, double x, double y, double z) {
      double lx = x - f.pos.getX();
      double ly = y - f.pos.getY();
      double lz = z - f.pos.getZ();
      double uu;
      double vv;
      switch (f.dir) {
         case UP:
         case DOWN:
            uu = lx;
            vv = lz;
            break;
         case NORTH:
         case SOUTH:
            uu = lx;
            vv = 1.0 - ly;
            break;
         default:
            uu = lz;
            vv = 1.0 - ly;
      }

      int i = (int)Math.floor(uu * 16.0);
      int j = (int)Math.floor(vv * 16.0);
      return i >= 0 && i < 16 && j >= 0 && j < 16 ? j * 16 + i : -1;
   }

   static Vec3 texelWorld(BloodSurfaces.Face f, int i, int j) {
      double uu = (i + 0.5) / 16.0;
      double vv = (j + 0.5) / 16.0;
      int x = f.pos.getX();
      int y = f.pos.getY();
      int z = f.pos.getZ();

      return switch (f.dir) {
         case UP, DOWN -> new Vec3(x + uu, y + f.plane, z + vv);
         case NORTH, SOUTH -> new Vec3(x + uu, y + 1 - vv, z + f.plane);
         default -> new Vec3(x + f.plane, y + 1 - vv, z + uu);
      };
   }

   static float climateDryRate(ClientLevel level, BlockPos p) {
      try {
         float t = ((Biome)level.getBiome(p).value()).getBaseTemperature();
         float r = 0.55F + 0.45F * Math.max(0.0F, Math.min(2.0F, t));
         r *= level.canSeeSky(p) ? 1.08F : 0.85F;
         return Math.max(0.45F, Math.min(1.6F, r));
      } catch (Throwable e) {
         return 1.0F;
      }
   }

   private static BloodSurfaces.Face getOrCreate(ClientLevel level, BlockPos pos, Direction dir) {
      return getOrCreate(level, pos, dir, false);
   }

   private static BloodSurfaces.Face getOrCreate(ClientLevel level, BlockPos pos, Direction dir, boolean inner) {
      BloodSurfaces.Key k = new BloodSurfaces.Key(pos.asLong(), dir.ordinal() + (inner ? 6 : 0));
      BloodSurfaces.Face f = faces.get(k);
      if (f != null) {
         return f.mask == null ? null : f;
      }

      if (inner && NO_INNER.contains(k)) {
         return null;
      }

      f = new BloodSurfaces.Face(pos.immutable(), dir);
      f.inner = inner;
      if (!computeMask(level, f)) {
         if (inner) {
            if (NO_INNER.size() > 20000) {
               NO_INNER.clear();
            }

            NO_INNER.add(k);
         }

         return null;
      } else {
         if (!allocSlot(f)) {
            return null;
         }

         f.base = level.getGameTime();
         f.dryRate = climateDryRate(level, pos.relative(dir));
         f.lastTouched = f.base;
         f.lastValidated = f.base;
         faces.put(k, f);
         return f;
      }
   }

   private static boolean computeMask(ClientLevel level, BloodSurfaces.Face f) {
      BlockState st = level.getBlockState(f.pos);
      f.state = st;
      if (st.isAir()) {
         return false;
      }

      VoxelShape shape = st.getCollisionShape(level, f.pos);
      if (shape.isEmpty() && SurfaceMaterial.of(st) == SurfaceMaterial.SNOW) {
         shape = st.getShape(level, f.pos);
      }

      if (shape.isEmpty()) {
         return false;
      }

      f.material = SurfaceMaterial.of(st);
      Direction d = f.dir;
      Vec3 n = Vec3.atLowerCornerOf(d.getNormal());
      boolean positive = d.getAxisDirection() == AxisDirection.POSITIVE;
      double[] coord = new double[256];
      double best = positive ? -1.0 : 2.0;
      boolean any = false;

      for (int j = 0; j < 16; j++) {
         for (int i = 0; i < 16; i++) {
            Vec3 c = texelLocal(d, i, j, positive ? 1.0 : 0.0);
            Vec3 from = new Vec3(f.pos.getX(), f.pos.getY(), f.pos.getZ()).add(c).add(n.scale(0.6));
            Vec3 to = from.subtract(n.scale(1.7));
            BlockHitResult hit = shape.clip(from, to, f.pos);
            int idx = j * 16 + i;
            if (hit != null && hit.getDirection() == d) {
               double cc = axisCoord(d, hit.getLocation()) - axisCoord(d, Vec3.atLowerCornerOf(f.pos));
               coord[idx] = cc;
               best = positive ? Math.max(best, cc) : Math.min(best, cc);
               any = true;
            } else {
               coord[idx] = Double.NaN;
            }
         }
      }

      if (!any) {
         return false;
      }

      if (f.inner) {
         double in = positive ? 2.0 : -1.0;

         for (double c : coord) {
            if (!Double.isNaN(c)) {
               in = positive ? Math.min(in, c) : Math.max(in, c);
            }
         }

         if (Math.abs(in - best) < 0.05) {
            return false;
         }

         best = in;
      }

      f.plane = (float)best;
      boolean[] mask = new boolean[256];
      boolean anyMask = false;
      BlockPos np = f.pos.relative(d);
      BlockState ns = level.getBlockState(np);
      VoxelShape nShape = ns.getCollisionShape(level, np);
      List<AABB> nBoxes = atBoundary(f.plane, positive) && !nShape.isEmpty() ? nShape.toAabbs() : List.of();

      for (int idx = 0; idx < 256; idx++) {
         if (!Double.isNaN(coord[idx]) && !(Math.abs(coord[idx] - best) > 0.001)) {
            if (!nBoxes.isEmpty()) {
               Vec3 out = texelWorld(f, idx % 16, idx / 16).add(n.scale(0.02)).subtract(Vec3.atLowerCornerOf(np));
               boolean covered = false;

               for (AABB bb : nBoxes) {
                  if (bb.contains(out)) {
                     covered = true;
                     break;
                  }
               }

               if (covered) {
                  continue;
               }
            }

            mask[idx] = true;
            anyMask = true;
         }
      }

      if (!anyMask) {
         return false;
      }

      f.mask = mask;
      return true;
   }

   private static boolean atBoundary(float plane, boolean positive) {
      return positive ? plane > 0.999F : plane < 0.001F;
   }

   private static double axisCoord(Direction d, Vec3 p) {
      return switch (d.getAxis()) {
         case X -> p.x;
         case Y -> p.y;
         case Z -> p.z;
         default -> throw new MatchException(null, null);
      };
   }

   private static Vec3 texelLocal(Direction d, int i, int j, double planeC) {
      double uu = (i + 0.5) / 16.0;
      double vv = (j + 0.5) / 16.0;

      return switch (d) {
         case UP, DOWN -> new Vec3(uu, planeC, vv);
         case NORTH, SOUTH -> new Vec3(uu, 1.0 - vv, planeC);
         default -> new Vec3(planeC, 1.0 - vv, uu);
      };
   }

   private static BloodSurfaces.Face floorFaceAt(ClientLevel level, double x, double y, double z) {
      double sy = BloodDecalManager.surfaceAt(level, x, z, y + 0.3);
      if (Double.isNaN(sy)) {
         return null;
      }

      BlockPos bp = BlockPos.containing(x, sy - 0.01, z);
      Vec3 p = new Vec3(x, sy - 0.004, z);
      BloodSurfaces.Face f = faces.get(new BloodSurfaces.Key(bp.asLong(), Direction.UP.ordinal()));
      if (f != null) {
         int idx = idxFor(f, x, y, z);
         if (idx >= 0 && f.mask[idx] && onPlane(f, p)) {
            return f;
         }
      }

      BloodSurfaces.Face g = faces.get(new BloodSurfaces.Key(bp.asLong(), Direction.UP.ordinal() + 6));
      return g != null ? g : f;
   }

   private static void ensureAtlas() {
      if (atlasTex == null) {
         NativeImage img = new NativeImage(Format.RGBA, 1024, 1024, false);
         img.fillRect(0, 0, 1024, 1024, 0);
         atlasTex = new DynamicTexture(img);
         Minecraft.getInstance().getTextureManager().register(ATLAS_RL, atlasTex);
         freeSlots.clear();

         for (int s = 0; s < 4096; s++) {
            freeSlots.add(s);
         }
      }
   }

   private static boolean allocSlot(BloodSurfaces.Face f) {
      ensureAtlas();
      if (faces.size() >= maxFaces() || freeSlots.isEmpty()) {
         evictOldest();
      }

      Integer s = freeSlots.poll();
      if (s == null) {
         return false;
      }

      f.slot = s;
      return true;
   }

   private static void releaseSlot(BloodSurfaces.Face f) {
      if (f.slot >= 0) {
         if (atlasTex != null && atlasTex.getPixels() != null) {
            int ox = f.slot % 64 * 16;
            int oy = f.slot / 64 * 16;
            atlasTex.getPixels().fillRect(ox, oy, 16, 16, 0);
            uploadTile(ox, oy);
         }

         freeSlots.add(f.slot);
         f.slot = -1;
      }
   }

   private static void evictOldest() {
      BloodSurfaces.Key victim = null;
      long oldest = Long.MAX_VALUE;

      for (Entry<BloodSurfaces.Key, BloodSurfaces.Face> e : faces.entrySet()) {
         BloodSurfaces.Face f = e.getValue();
         if (!f.active && f.lastTouched < oldest) {
            oldest = f.lastTouched;
            victim = e.getKey();
         }
      }

      if (victim == null) {
         for (Entry<BloodSurfaces.Key, BloodSurfaces.Face> e : faces.entrySet()) {
            if (e.getValue().lastTouched < oldest) {
               oldest = e.getValue().lastTouched;
               victim = e.getKey();
            }
         }
      }

      if (victim != null) {
         releaseSlot(faces.remove(victim));
      }
   }

   private static void uploadTile(int ox, int oy) {
      atlasTex.bind();
      atlasTex.getPixels().upload(0, ox, oy, ox, oy, 16, 16, false, false, false, false);
   }

   public static void tick(ClientLevel level, long now) {
      if (level != lastLevel) {
         lastLevel = level;
         clear();
      } else if (!faces.isEmpty()) {
         if (now % 200L == 0L) {
            NO_INNER.clear();
         }

         boolean flow = flowEnabled();
         float visc = Math.max(0.2F, viscosity());
         float rate = 0.3F / visc;
         float life = lifeTicks();
         Iterator<Entry<BloodSurfaces.Key, BloodSurfaces.Face>> it = faces.entrySet().iterator();
         List<BloodSurfaces.Face> snapshot = new ArrayList<>();

         while (it.hasNext()) {
            BloodSurfaces.Face f = it.next().getValue();
            if (now - f.lastValidated >= 20L) {
               f.lastValidated = now;
               if (!level.hasChunkAt(f.pos)) {
                  continue;
               }

               if (level.getBlockState(f.pos) != f.state) {
                  boolean[] oldMask = f.mask;
                  if (!computeMask(level, f)) {
                     releaseSlot(f);
                     it.remove();
                     continue;
                  }

                  if (oldMask != null) {
                     for (int k = 0; k < 256; k++) {
                        if (!f.mask[k]) {
                           f.vol[k] = 0.0F;
                           f.soak[k] = 0.0F;
                        }
                     }
                  }

                  f.dirty = true;
               }

               if (!f.active && (float)(now - f.lastTouched) > life + oxidizeTicks()) {
                  releaseSlot(f);
                  it.remove();
                  continue;
               }
            }

            snapshot.add(f);
         }

         for (BloodSurfaces.Face f : snapshot) {
            washAndSoak(level, f, now);
            if (flow && f.active) {
               simulate(level, f, now, rate);
            }
         }

         for (Runnable r : deferred) {
            r.run();
         }

         deferred.clear();
      }
   }

   private static void changed0(BloodSurfaces.Face f) {
      f.dirty = true;
   }

   static byte thermalState(ClientLevel level, BloodSurfaces.Face f) {
      try {
         BlockPos front = f.pos.relative(f.dir);
         BlockState st = level.getBlockState(f.pos);
         if (st.is(Blocks.MAGMA_BLOCK) || st.is(Blocks.CAMPFIRE) || st.is(Blocks.SOUL_CAMPFIRE)) {
            return 1;
         }

         for (BlockPos q : new BlockPos[]{front, front.north(), front.south(), front.east(), front.west(), front.below()}) {
            BlockState s2 = level.getBlockState(q);
            if (s2.is(Blocks.FIRE) || s2.is(Blocks.SOUL_FIRE) || level.getFluidState(q).is(FluidTags.LAVA)) {
               return 1;
            }
         }

         if (st.is(Blocks.ICE) || st.is(Blocks.PACKED_ICE) || st.is(Blocks.BLUE_ICE)) {
            return 2;
         }

         if (((Biome)level.getBiome(front).value()).getBaseTemperature() < 0.15F) {
            return 2;
         }
      } catch (Throwable var9) {
      }

      return 0;
   }

   private static void washAndSoak(ClientLevel level, BloodSurfaces.Face f, long now) {
      if (now % 4L == 0L) {
         BlockPos front = f.pos.relative(f.dir);
         boolean water = level.getFluidState(front).is(FluidTags.WATER) || level.getFluidState(f.pos).is(FluidTags.WATER);
         boolean rain = f.dir != Direction.DOWN && level.isRainingAt(front);
         boolean wallRain = rain && f.dir != Direction.UP;
         if (f.thermal < 0 || now % 100L == 0L) {
            byte th = thermalState(level, f);
            if (th != f.thermal) {
               f.thermal = th;
               f.dryRate = th == 1 ? 8.0F : (th == 2 ? 0.3F : climateDryRate(level, front));
               changed0(f);
            }
         }

         if (f.thermal == 1 && RNG.nextFloat() < 0.15F) {
            Vec3 c = texelWorld(f, 8, 8);
            level.addParticle(ParticleTypes.SMOKE, c.x, c.y + 0.05, c.z, 0.0, 0.03, 0.0);
         }

         if (rain && f.dilute < 1.0F) {
            f.dilute = Math.min(1.0F, f.dilute + (wallRain ? 0.01F : 0.02F));
            changed0(f);
         } else if (!rain && f.dilute > 0.0F) {
            f.dilute = Math.max(0.0F, f.dilute - 0.004F);
            changed0(f);
         }

         float abs = f.material.absorbency();
         boolean changed = false;

         for (int k = 0; k < 256; k++) {
            if (f.mask[k]) {
               float v = f.vol[k];
               float s = f.soak[k];
               if (!(v <= 0.0F) || !(s <= 0.0F)) {
                  if (f.thermal == 1) {
                     v *= 0.88F;
                  }

                  if (water) {
                     v *= 0.8F;
                     s *= 0.88F;
                  } else if (rain) {
                     if (wallRain) {
                        v *= 0.985F;
                        s *= 0.993F;
                     } else {
                        v *= 0.97F;
                        s *= 0.985F;
                     }
                  }

                  if (abs > 0.1F && v > 0.0F) {
                     float cap = abs * 1.6F - s;
                     if (cap > 0.0F) {
                        float t = Math.min(cap, v * 0.25F * abs);
                        v -= t;
                        s += t;
                     }
                  }

                  if (v < 0.01F) {
                     v = 0.0F;
                  }

                  if (s < 0.01F) {
                     s = 0.0F;
                  }

                  if (v != f.vol[k] || s != f.soak[k]) {
                     f.vol[k] = v;
                     f.soak[k] = s;
                     changed = true;
                  }
               }
            }
         }

         if (changed) {
            f.dirty = true;
            f.lastTouched = now;
         }
      }
   }

   private static float hold(BloodSurfaces.Face f, int idx) {
      float base = switch (f.dir) {
         case UP -> 1.0F;
         case DOWN -> 1.3F;
         default -> 0.45F;
      };
      int h = (f.pos.hashCode() * 31 + f.dir.ordinal()) * -1640531527 + idx * -2048144789;
      h ^= h >>> 16;
      h *= 2146121005;
      h ^= h >>> 15;
      h *= -2073254261;
      h ^= h >>> 16;
      float rough = (h >>> 8 & 0xFF) / 255.0F;
      return base * (0.75F + 0.5F * rough) * (0.6F + 0.4F * Math.max(0.2F, viscosity()));
   }

   private static void simulate(ClientLevel level, BloodSurfaces.Face f, long now, float rate) {
      if (f.thermal != 2) {
         float clot = clotTicks();
         float[] delta = new float[256];
         boolean moved = false;
         boolean anyLiquid = false;

         for (int idx = 0; idx < 256; idx++) {
            if (f.mask[idx] && !(f.vol[idx] <= 0.0F) && !((float)(now - f.base - f.wet[idx]) > clot)) {
               anyLiquid = true;
               float excess = f.vol[idx] - hold(f, idx);
               if (!(excess <= 0.02F)) {
                  int i = idx % 16;
                  int j = idx / 16;
                  float move = excess * rate;
                  switch (f.dir) {
                     case UP:
                        moved |= flowFloor(level, f, i, j, move, delta, now);
                        break;
                     case DOWN:
                        moved |= flowCeiling(level, f, i, j, excess, delta, now);
                        break;
                     default:
                        moved |= flowWall(level, f, i, j, move, delta, now);
                  }
               }
            }
         }

         if (moved) {
            for (int k = 0; k < 256; k++) {
               if (delta[k] != 0.0F) {
                  f.vol[k] = Math.max(0.0F, f.vol[k] + delta[k]);
               }
            }

            f.dirty = true;
            f.lastTouched = now;
         }

         if (!anyLiquid) {
            f.active = false;
         }
      }
   }

   private static boolean flowFloor(ClientLevel level, BloodSurfaces.Face f, int i, int j, float move, float[] delta, long now) {
      int idx = j * 16 + i;
      float lvl = f.vol[idx];
      int[][] dirs = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      float[] share = new float[4];
      float sum = 0.0F;
      Object[] targets = new Object[4];

      for (int d = 0; d < 4; d++) {
         int ni = i + dirs[d][0];
         int nj = j + dirs[d][1];
         if (ni >= 0 && ni < 16 && nj >= 0 && nj < 16) {
            int nidx = nj * 16 + ni;
            if (!f.mask[nidx]) {
               if (!f.inner) {
                  BloodSurfaces.Face low = getOrCreate(level, f.pos, Direction.UP, true);
                  if (low != null && low.mask[nidx] && low.plane < f.plane - 0.05F) {
                     Direction hd = dirs[d][0] > 0 ? Direction.EAST : (dirs[d][0] < 0 ? Direction.WEST : (dirs[d][1] > 0 ? Direction.SOUTH : Direction.NORTH));
                     share[d] = lvl;
                     sum += lvl;
                     targets[d] = new Object[]{"step", hd, i, j, nidx};
                  }
               }
            } else {
               float diff = lvl - f.vol[nidx];
               if (diff > 0.02F) {
                  share[d] = diff;
                  sum += diff;
                  targets[d] = nidx;
               }
            }
         } else {
            Direction hd = dirs[d][0] > 0 ? Direction.EAST : (dirs[d][0] < 0 ? Direction.WEST : (dirs[d][1] > 0 ? Direction.SOUTH : Direction.NORTH));
            Vec3 p = texelWorld(f, i, j).add(hd.getStepX() / 16.0, 0.0, hd.getStepZ() / 16.0);
            double ny = BloodDecalManager.surfaceAt(level, p.x, p.z, p.y + 0.5);
            if (!Double.isNaN(ny) && Math.abs(ny - 0.004 - p.y) < 0.07) {
               share[d] = lvl * 0.5F;
               sum += share[d];
               targets[d] = new Object[]{"floor", new Vec3(p.x, ny - 0.004, p.z)};
            } else if (Double.isNaN(ny) || !(ny - 0.004 > p.y + 0.07)) {
               share[d] = lvl;
               sum += share[d];
               targets[d] = new Object[]{"brink", hd, i, j};
            }
         }
      }

      if (sum <= 0.0F) {
         return false;
      }

      delta[idx] -= move;
      int ci = f.colIdx[idx];

      for (int d = 0; d < 4; d++) {
         if (targets[d] != null) {
            float amt = move * share[d] / sum;
            if (targets[d] instanceof Integer nidx) {
               delta[nidx] += amt;
               if (f.vol[nidx] < 0.05F) {
                  f.colIdx[nidx] = (byte)ci;
                  f.wet[nidx] = f.wet[idx];
               }
            } else {
               Object[] t = (Object[])targets[d];
               if (t[0].equals("floor")) {
                  Vec3 p = (Vec3)t[1];
                  deferred.add(() -> depositPoint(level, p, Direction.UP, amt, ci, false));
               } else if (t[0].equals("step")) {
                  Direction sd = (Direction)t[1];
                  int si = (Integer)t[2];
                  int sj = (Integer)t[3];
                  int sn = (Integer)t[4];
                  deferred.add(() -> stepDown(level, f, sd, si, sj, sn, amt, ci));
               } else {
                  Direction hd = (Direction)t[1];
                  deferred.add(() -> overflowEdge(level, f, hd, i, j, amt, ci));
               }
            }
         }
      }

      return true;
   }

   private static void stepDown(ClientLevel level, BloodSurfaces.Face top, Direction hd, int i, int j, int nidx, float amt, int ci) {
      long now = level.getGameTime();
      BloodSurfaces.Face riser = getOrCreate(level, top.pos, hd, true);
      if (riser != null) {
         int col = hd != Direction.NORTH && hd != Direction.SOUTH ? j : i;

         for (int row = 0; row < 16; row++) {
            int idx = row * 16 + col;
            if (riser.mask[idx]) {
               add(riser, idx, amt, ci, now, false);
               return;
            }
         }
      }

      BloodSurfaces.Face low = getOrCreate(level, top.pos, Direction.UP, true);
      if (low != null && low.mask[nidx]) {
         add(low, nidx, amt, ci, now, false);
      }
   }

   private static void overflowEdge(ClientLevel level, BloodSurfaces.Face floor, Direction hd, int i, int j, float amt, int ci) {
      BloodSurfaces.Face side = getOrCreate(level, floor.pos, hd);
      Vec3 at = texelWorld(floor, i, j);
      if (side != null) {
         int col = hd != Direction.NORTH && hd != Direction.SOUTH ? j : i;

         for (int row = 0; row < 16; row++) {
            int idx = row * 16 + col;
            if (side.mask[idx]) {
               add(side, idx, amt, ci, level.getGameTime(), false);
               return;
            }
         }
      }

      Vec3 rim = at.add(hd.getStepX() * 0.03125, 0.0, hd.getStepZ() * 0.03125);
      BloodPendants.hang(level, rim, amt, palette(ci));
   }

   private static boolean flowWall(ClientLevel level, BloodSurfaces.Face f, int i, int j, float move, float[] delta, long now) {
      int idx = j * 16 + i;
      int ci = f.colIdx[idx];
      int ni = i;
      float r = RNG.nextFloat();
      if (r < 0.1F && i > 0) {
         ni = i - 1;
      } else if (r > 0.9F && i < 15) {
         ni = i + 1;
      }

      int nj = j + 1;
      if (nj >= 16) {
         delta[idx] -= move;
         int col = i;
         deferred.add(() -> wallBottom(level, f, col, move, ci));
         return true;
      }

      int nidx = nj * 16 + ni;
      if (!f.mask[nidx]) {
         nidx = nj * 16 + i;
      }

      if (f.mask[nidx]) {
         delta[idx] -= move;
         delta[nidx] += move;
         if (f.vol[nidx] < 0.05F) {
            f.colIdx[nidx] = (byte)ci;
            f.wet[nidx] = f.wet[idx];
         }

         return true;
      } else {
         delta[idx] -= move;
         Vec3 p = texelWorld(f, i, j).add(0.0, -0.03125, 0.0).add(Vec3.atLowerCornerOf(f.dir.getNormal()).scale(0.03125));
         double sy = BloodDecalManager.surfaceAt(level, p.x, p.z, p.y + 0.02);
         if (!Double.isNaN(sy) && p.y - (sy - 0.004) < 0.08) {
            Vec3 q = new Vec3(p.x, sy - 0.004, p.z);
            deferred.add(() -> depositPoint(level, q, Direction.UP, move, ci, false));
         } else {
            deferred.add(() -> BloodPendants.hang(level, p, move, palette(ci)));
         }

         return true;
      }
   }

   private static void wallBottom(ClientLevel level, BloodSurfaces.Face f, int col, float amt, int ci) {
      long now = level.getGameTime();
      BloodSurfaces.Face below = getOrCreate(level, f.pos.below(), f.dir);
      if (below != null) {
         for (int row = 0; row < 16; row++) {
            int idx = row * 16 + col;
            if (below.mask[idx]) {
               add(below, idx, amt, ci, now, false);
               return;
            }
         }
      }

      Vec3 p = texelWorld(f, col, 15);
      Vec3 n = Vec3.atLowerCornerOf(f.dir.getNormal());
      Vec3 foot = p.add(n.scale(0.03125));
      double fy = BloodDecalManager.surfaceAt(level, foot.x, foot.z, p.y + 0.02);
      if (!Double.isNaN(fy) && p.y - 0.0625 - (fy - 0.004) < 0.08) {
         depositPoint(level, new Vec3(foot.x, fy - 0.004, foot.z), Direction.UP, amt, ci, false);
      } else {
         BloodPendants.hang(level, p.add(n.scale(0.03125)).add(0.0, -0.03125, 0.0), amt, palette(ci));
      }
   }

   private static boolean flowCeiling(ClientLevel level, BloodSurfaces.Face f, int i, int j, float excess, float[] delta, long now) {
      int idx = j * 16 + i;
      if (excess < 0.08F) {
         return false;
      }

      float age = (float)(now - f.base - f.wet[idx]);
      float fluid = Math.max(0.0F, 1.0F - age / Math.max(1.0F, clotTicks()));
      float v = excess * 0.035F * fluid * fluid / Math.max(0.2F, viscosity());
      if (v < 0.002F) {
         return false;
      }

      delta[idx] -= v;
      int ci = f.colIdx[idx];
      Vec3 p = texelWorld(f, i, j);
      deferred.add(() -> BloodPendants.hang(level, p, v, palette(ci)));
      return true;
   }

   static float dryness(BloodSurfaces.Face f, int idx, long now) {
      return BloodChemistry.dryness((float)(now - f.base - f.wet[idx]) * f.dryRate, f.vol[idx] + f.soak[idx]);
   }

   private static int texelColor(BloodSurfaces.Face f, int idx, long now, float life, float shade) {
      float v = f.vol[idx];
      float s = f.soak[idx];
      float tot = v + s;
      if (!(tot < 0.02F) && f.mask[idx]) {
         float[] species = palette(f.colIdx[idx]);
         float dry = dryness(f, idx, now);
         float[] c = BloodChemistry.blood(species, dry, BloodChemistry.oxygenation(dry));
         float r = c[0];
         float g = c[1];
         float b = c[2];
         float dark = Math.max(0.72F, 1.0F / (1.0F + 0.08F * Math.max(0.0F, tot - 1.5F)));
         float soakFrac = tot > 0.0F ? s / tot : 0.0F;
         dark *= 1.0F - 0.25F * soakFrac;
         if (f.material == SurfaceMaterial.SNOW && soakFrac > 0.3F) {
            r = r * 0.6F + 0.36F;
            g = g * 0.6F + 0.12F;
            b = b * 0.6F + 0.14F;
         }

         r *= dark;
         g *= dark;
         b *= dark;
         if (f.thermal == 1 && dry > 0.5F) {
            r *= 0.42F;
            g *= 0.4F;
            b *= 0.4F;
         } else if (f.thermal == 2) {
            r = r * 0.78F + 0.03F;
            g = g * 0.78F + 0.04F;
            b = b * 0.78F + 0.08F;
         }

         if (f.dilute > 0.0F && v > 0.05F) {
            float dl = f.dilute * 0.55F * (v / tot);
            r = r * (1.0F - dl) + 0.62F * dl;
            g = g * (1.0F - dl) + 0.2F * dl;
            b = b * (1.0F - dl) + 0.22F * dl;
         }

         if (dry > 0.45F && isStainEdge(f, idx)) {
            r *= 0.78F;
            g *= 0.78F;
            b *= 0.78F;
         }

         if (v > 1.1F && dry < 0.3F && !f.material.porous()) {
            int h = idx * -1640531535 + f.pos.hashCode() * -2048144789 + f.dir.ordinal();
            h ^= h >>> 16;
            h *= 2146121005;
            h ^= h >>> 15;
            h *= -2073254261;
            h ^= h >>> 16;
            if ((h & 31) == 0) {
               r = r * 1.35F + 0.06F;
               g = g * 1.2F + 0.03F;
               b = b * 1.2F + 0.03F;
            }
         }

         float a = 1.0F - (float)Math.exp(-1.7 * tot);
         if (soakFrac > 0.5F) {
            a = Math.min(a, 0.62F);
         }

         float age = (float)(now - f.base - f.wet[idx]);
         float fadeStart = oxidizeTicks() + life * 0.5F;
         if (age > fadeStart) {
            a *= Math.max(0.0F, 1.0F - (age - fadeStart) / (life * 0.5F));
         }

         int step = f.shown[idx];

         while (step < ALPHA_STEPS.length - 1 && a >= ALPHA_STEPS[step + 1] - 0.08F + 0.05F) {
            step++;
         }

         while (step > 0 && a < ALPHA_STEPS[step] - 0.08F - 0.05F) {
            step--;
         }

         f.shown[idx] = (byte)step;
         float q = ALPHA_STEPS[step];
         if (q <= 0.0F) {
            return 0;
         }

         r *= shade;
         g *= shade;
         b *= shade;
         return BloodColors.abgr((int)(q * 255.0F), clamp8(r), clamp8(g), clamp8(b));
      } else {
         f.shown[idx] = 0;
         return 0;
      }
   }

   private static boolean isStainEdge(BloodSurfaces.Face f, int idx) {
      int x = idx % 16;
      int y = idx / 16;
      int[][] nb = new int[][]{{x - 1, y}, {x + 1, y}, {x, y - 1}, {x, y + 1}};

      for (int[] q : nb) {
         if (q[0] >= 0 && q[0] < 16 && q[1] >= 0 && q[1] < 16) {
            int j = q[1] * 16 + q[0];
            if (f.mask[j] && f.vol[j] + f.soak[j] < 0.04F) {
               return true;
            }
         }
      }

      return false;
   }

   private static int clamp8(float v) {
      return Math.max(0, Math.min(255, Math.round(v * 255.0F)));
   }

   private static int colorIndex(float[] c) {
      if (c != null && !BloodChemistry.isRed(c)) {
         if (palette.isEmpty()) {
            palette.add(BloodDecalManager.RED_COLOR);
         }

         for (int i = 0; i < palette.size(); i++) {
            float[] p = palette.get(i);
            if (p[0] == c[0] && p[1] == c[1] && p[2] == c[2]) {
               return i;
            }
         }

         if (palette.size() >= 127) {
            return 0;
         }

         palette.add(c);
         return palette.size() - 1;
      } else {
         if (palette.isEmpty()) {
            palette.add(BloodDecalManager.RED_COLOR);
         }

         return 0;
      }
   }

   static float[] palette(int i) {
      if (palette.isEmpty()) {
         palette.add(BloodDecalManager.RED_COLOR);
      }

      return i >= 0 && i < palette.size() ? palette.get(i) : palette.get(0);
   }

   public static void render(BufferSource buffer, Matrix4f mat, ClientLevel level, Vec3 cam, double maxD2, long now) {
      if (!faces.isEmpty()) {
         ensureAtlas();
         NativeImage img = atlasTex.getPixels();
         if (img != null) {
            float life = lifeTicks();
            boolean recolorAll = now - lastRecolor >= 20L;
            if (recolorAll) {
               lastRecolor = now;
            }

            VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(ATLAS_RL));

            for (BloodSurfaces.Face f : faces.values()) {
               if (f.slot >= 0) {
                  if (f.dirty || recolorAll) {
                     float shade = level.getShade(f.dir, true);
                     int ox = f.slot % 64 * 16;
                     int oy = f.slot / 64 * 16;

                     for (int idx = 0; idx < 256; idx++) {
                        img.setPixelRGBA(ox + idx % 16, oy + idx / 16, texelColor(f, idx, now, life, shade));
                     }

                     uploadTile(ox, oy);
                     f.dirty = false;
                  }

                  Vec3 c = texelWorld(f, 8, 8);
                  if (!(c.distanceToSqr(cam) > maxD2)) {
                     emitFace(vc, mat, level, f);
                  }
               }
            }
         }
      }
   }

   private static void emitFace(VertexConsumer vc, Matrix4f mat, ClientLevel level, BloodSurfaces.Face f) {
      float u0 = f.slot % 64 * 16 / 1024.0F;
      float v0 = f.slot / 64 * 16 / 1024.0F;
      float du = 0.015625F;
      Vec3 n = Vec3.atLowerCornerOf(f.dir.getNormal());
      double off = 0.0025;
      new Vec3(f.pos.getX(), f.pos.getY(), f.pos.getZ());
      Vec3 u = uAxis(f.dir);
      Vec3 v = vAxis(f.dir);
      Vec3 origin = texelWorld(f, 0, 0).subtract(u.scale(0.03125)).subtract(v.scale(0.03125)).add(n.scale(off));
      Vec3 a = origin;
      Vec3 b = origin.add(u);
      Vec3 c = origin.add(u).add(v);
      Vec3 d = origin.add(v);
      int light = LevelRenderer.getLightColor(level, f.plane > 0.001F && f.plane < 0.999F ? f.pos : f.pos.relative(f.dir));
      vtx(vc, mat, a, u0, v0, light);
      vtx(vc, mat, b, u0 + du, v0, light);
      vtx(vc, mat, c, u0 + du, v0 + du, light);
      vtx(vc, mat, d, u0, v0 + du, light);
   }

   private static void vtx(VertexConsumer vc, Matrix4f mat, Vec3 p, float u, float v, int light) {
      vc.addVertex(mat, (float)p.x, (float)p.y, (float)p.z)
         .setColor(1.0F, 1.0F, 1.0F, 1.0F)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 1.0F, 0.0F);
   }

   static final class Face {
      final BlockPos pos;
      final Direction dir;
      final float[] vol = new float[256];
      final byte[] shown = new byte[256];
      final float[] soak = new float[256];
      final int[] wet = new int[256];
      final byte[] colIdx = new byte[256];
      final float[] edge = new float[16];
      boolean[] mask;
      float plane;
      long base;
      int slot = -1;
      boolean active;
      boolean dirty;
      boolean inner;
      long lastTouched;
      long lastValidated;
      SurfaceMaterial material = SurfaceMaterial.DEFAULT;
      float dryRate = 1.0F;
      byte thermal = -1;
      float dilute;
      BlockState state;

      Face(BlockPos pos, Direction dir) {
         this.pos = pos;
         this.dir = dir;
      }
   }

   private record Key(long pos, int dir) {
   }
}
