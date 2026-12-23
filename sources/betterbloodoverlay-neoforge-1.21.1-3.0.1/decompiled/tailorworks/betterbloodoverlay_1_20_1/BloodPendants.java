package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public final class BloodPendants {
   private static final Map<Long, BloodPendants.Pendant> pendants = new HashMap<>();
   private static final Random RNG = new Random();
   private static final float RESIDUE = 0.35F;
   private static final int STRETCH_TICKS = 5;
   private static final int CAP = 600;
   static int statReleased;

   private BloodPendants() {
   }

   public static void hang(ClientLevel level, Vec3 anchor, float vol, float[] color) {
      if (!(vol <= 0.0F)) {
         long key = (long)Math.floor(anchor.x * 8.0) & 4194303L
            | ((long)Math.floor(anchor.y * 16.0) & 1048575L) << 22
            | ((long)Math.floor(anchor.z * 8.0) & 4194303L) << 42;
         BloodPendants.Pendant p = pendants.get(key);
         long now = level.getGameTime();
         if (p == null) {
            if (pendants.size() >= 600) {
               BloodFlight.dripAt(level, anchor.add(0.0, -0.04, 0.0), vol, color);
               return;
            }

            p = new BloodPendants.Pendant();
            p.anchor = new Vec3((Math.floor(anchor.x * 16.0) + 0.5) / 16.0, anchor.y, (Math.floor(anchor.z * 16.0) + 0.5) / 16.0);
            p.threshold = newThreshold();
            p.color = color;
            p.born = now;
            p.minHang = 40 + RNG.nextInt(40);
            pendants.put(key, p);
         }

         p.vol += vol;
         p.fedThisTick += vol;
         p.lastFed = now;
      }
   }

   private static float newThreshold() {
      return 3.0F + RNG.nextFloat() * 0.7F;
   }

   public static void tick(ClientLevel level, long now) {
      if (!pendants.isEmpty()) {
         float clot = clotTicks();
         float life = BloodSurfaces.lifeTicks();
         Iterator<BloodPendants.Pendant> it = pendants.values().iterator();

         while (it.hasNext()) {
            BloodPendants.Pendant p = it.next();
            p.inflow = p.inflow * 0.8F + p.fedThisTick * 0.2F;
            p.fedThisTick = 0.0F;
            long idle = now - p.lastFed;
            if (now % 10L == 0L && !attached(level, p.anchor)) {
               BloodFlight.dripAt(level, bulbCentre(p, now), p.vol, p.color);
               it.remove();
            } else {
               boolean liquid = (float)idle < clot;
               if (liquid && p.pinchAt < 0L && p.vol >= p.threshold && now - p.born >= p.minHang) {
                  p.pinchAt = now + (p.inflow > p.threshold * 0.35F ? 0 : 5);
               }

               if (p.pinchAt >= 0L && now >= p.pinchAt) {
                  release(level, p, now);
                  p.pinchAt = -1L;
               }

               if ((float)idle > clot + life) {
                  it.remove();
               }
            }
         }
      }
   }

   private static void release(ClientLevel level, BloodPendants.Pendant p, long now) {
      Vec3 at = bulbCentre(p, now);
      float avail = p.vol - 0.35F;
      if (!(avail <= 0.05F)) {
         int n = Math.max(1, Math.min(4, (int)(avail / p.threshold)));
         float each = avail / n;

         for (int k = 0; k < n; k++) {
            Vec3 pos = at.add(0.0, -k * 0.11, 0.0);
            double vy = -0.01 - k * 0.05;
            BloodFlight.launch(pos, new Vec3((RNG.nextDouble() - 0.5) * 0.003, vy, (RNG.nextDouble() - 0.5) * 0.003), each, p.color);
            statReleased++;
         }

         p.vol = 0.35F;
         p.threshold = newThreshold();
         p.recoilAt = now;
      }
   }

   private static boolean attached(ClientLevel level, Vec3 a) {
      double e = 0.03;
      double[][] offs = new double[][]{{0.0, e, 0.0}, {e, 0.0, 0.0}, {-e, 0.0, 0.0}, {0.0, 0.0, e}, {0.0, 0.0, -e}, {0.0, -e, 0.0}};

      for (double[] o : offs) {
         if (!level.getBlockState(BlockPos.containing(a.x + o[0], a.y + o[1], a.z + o[2])).isAir()) {
            return true;
         }
      }

      return false;
   }

   private static float clotTicks() {
      try {
         return ((Double)BloodConfig.CLIENT.clotSeconds.get()).floatValue() * 20.0F;
      } catch (Exception e) {
         return 900.0F;
      }
   }

   private static float[] shape(BloodPendants.Pendant p, long now) {
      float f = p.vol / p.threshold;
      if (p.pinchAt >= 0L) {
         float s = 1.0F - (float)Math.max(0L, p.pinchAt - now) / 5.0F;
         return new float[]{1.0F + s * 1.5F, 1.0F};
      } else {
         long since = now - p.recoilAt;
         if (since < 4L) {
            return new float[]{0.0F, since % 2L == 0L ? 0.5F : 1.0F};
         } else if (f < 0.35F) {
            return new float[]{0.0F, 0.5F};
         } else if (now - p.lastFed > 30L) {
            return new float[]{0.0F, 1.0F};
         } else if (f < 0.65F) {
            return new float[]{0.0F, 1.0F};
         } else {
            return f < 0.85F ? new float[]{0.0F, 2.0F} : new float[]{1.0F, 1.0F};
         }
      }
   }

   private static Vec3 bulbCentre(BloodPendants.Pendant p, long now) {
      float[] s = shape(p, now);
      return p.anchor.add(0.0, -(s[0] + s[1] * 0.5) / 16.0, 0.0);
   }

   public static void clear() {
      pendants.clear();
   }

   public static int count() {
      return pendants.size();
   }

   public static void render(BufferSource buffer, Matrix4f mat, ClientLevel level, Vec3 cam, Vec3 camRight, double maxD2, long now) {
      if (!pendants.isEmpty()) {
         VertexConsumer vc = buffer.getBuffer(BloodRenderType.voxel(BloodFlight.pixel()));
         Matrix3f nm = new Matrix3f(mat);
         double t = 0.0625;

         for (BloodPendants.Pendant p : pendants.values()) {
            if (!(cam.distanceToSqr(p.anchor) > maxD2)) {
               float dry = BloodChemistry.dryness((float)(now - p.lastFed), p.vol);
               float[] c = BloodChemistry.blood(p.color, dry, BloodChemistry.oxygenation(dry));
               int light = LevelRenderer.getLightColor(level, BlockPos.containing(p.anchor.x, p.anchor.y - 0.1, p.anchor.z));
               float[] s = shape(p, now);
               double x = p.anchor.x;
               double z = p.anchor.z;
               double y = p.anchor.y;
               if (s[0] > 0.0F) {
                  float[] nc = new float[]{c[0] * 0.85F, c[1] * 0.85F, c[2] * 0.85F};
                  box(vc, mat, nm, x, y, z, 0.25 * t, s[0] * t, nc, light);
               }

               float gloss = dry < 0.3F ? 1.12F : 1.0F;
               float[] bc = new float[]{Math.min(1.0F, c[0] * gloss), Math.min(1.0F, c[1] * gloss), Math.min(1.0F, c[2] * gloss)};
               box(vc, mat, nm, x, y - s[0] * t, z, 0.5 * t, s[1] * t, bc, light);
            }
         }
      }
   }

   static void box(VertexConsumer vc, Matrix4f mat, Matrix3f nm, double x, double top, double z, double hw, double h, float[] c, int light) {
      float x0 = (float)(x - hw);
      float x1 = (float)(x + hw);
      float z0 = (float)(z - hw);
      float z1 = (float)(z + hw);
      float y1 = (float)(top - 5.0E-4);
      float y0 = (float)(top - h);
      q(vc, mat, nm, c, light, 0.0F, -1.0F, 0.0F, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
      q(vc, mat, nm, c, light, 0.0F, 0.0F, -1.0F, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
      q(vc, mat, nm, c, light, 0.0F, 0.0F, 1.0F, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
      q(vc, mat, nm, c, light, -1.0F, 0.0F, 0.0F, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
      q(vc, mat, nm, c, light, 1.0F, 0.0F, 0.0F, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
   }

   private static void q(
      VertexConsumer vc,
      Matrix4f mat,
      Matrix3f nm,
      float[] c,
      int light,
      float nx,
      float ny,
      float nz,
      float ax,
      float ay,
      float az,
      float bx,
      float by,
      float bz,
      float cx,
      float cy,
      float cz,
      float dx,
      float dy,
      float dz
   ) {
      float r = c[0];
      float g = c[1];
      float b = c[2];
      vc.addVertex(mat, ax, ay, az)
         .setColor(r, g, b, 1.0F)
         .setUv(0.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(BloodRenderType.nx(nm, nx, ny, nz), BloodRenderType.ny(nm, nx, ny, nz), BloodRenderType.nz(nm, nx, ny, nz));
      vc.addVertex(mat, bx, by, bz)
         .setColor(r, g, b, 1.0F)
         .setUv(1.0F, 1.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(BloodRenderType.nx(nm, nx, ny, nz), BloodRenderType.ny(nm, nx, ny, nz), BloodRenderType.nz(nm, nx, ny, nz));
      vc.addVertex(mat, cx, cy, cz)
         .setColor(r, g, b, 1.0F)
         .setUv(1.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(BloodRenderType.nx(nm, nx, ny, nz), BloodRenderType.ny(nm, nx, ny, nz), BloodRenderType.nz(nm, nx, ny, nz));
      vc.addVertex(mat, dx, dy, dz)
         .setColor(r, g, b, 1.0F)
         .setUv(0.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(BloodRenderType.nx(nm, nx, ny, nz), BloodRenderType.ny(nm, nx, ny, nz), BloodRenderType.nz(nm, nx, ny, nz));
   }

   private static final class Pendant {
      Vec3 anchor;
      float vol;
      float threshold;
      float[] color;
      long lastFed;
      long pinchAt = -1L;
      long recoilAt = -100L;
      float inflow;
      float fedThisTick;
      long born;
      int minHang;
   }
}
