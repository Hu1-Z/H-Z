package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public final class BloodFlight {
   static int statOnEntity;
   static int statBreakup;
   static int statLava;
   private static final List<BloodFlight.Drop> drops = new ArrayList<>();
   static int statLaunched;
   static int statImpacts;
   static int statWater;
   private static final Random RNG = new Random();
   static final double G = 0.0245;
   private static ResourceLocation pixelTex;
   private static final double[] VT_D = new double[]{0.2, 0.5, 1.0, 1.5, 2.0, 3.0, 4.0, 5.0, 6.0};
   private static final double[] VT_MS = new double[]{0.72, 2.06, 4.03, 5.4, 6.49, 8.06, 8.83, 9.09, 9.17};
   private static final float VOXEL_VOL = 1.0F;

   private BloodFlight() {
   }

   static double gravity() {
      try {
         return 0.0245 * (Double)BloodConfig.CLIENT.gravity.get();
      } catch (Exception e) {
         return 0.0245;
      }
   }

   static float speedMul() {
      try {
         return ((Double)BloodConfig.CLIENT.spatterVelocity.get()).floatValue();
      } catch (Exception e) {
         return 1.0F;
      }
   }

   static float countMul() {
      try {
         return ((Double)BloodConfig.CLIENT.dropletCount.get()).floatValue();
      } catch (Exception e) {
         return 1.0F;
      }
   }

   static int cap() {
      try {
         return (Integer)BloodConfig.CLIENT.maxFlyingDrops.get();
      } catch (Exception e) {
         return 600;
      }
   }

   public static void launch(Vec3 pos, Vec3 vel, float vol, float[] color) {
      if (!(BloodVisuals.bloodAmount() <= 0.01F)) {
         statLaunched++;
         BloodFlight.Drop d = new BloodFlight.Drop();
         d.x = pos.x;
         d.y = pos.y;
         d.z = pos.z;
         d.vx = vel.x;
         d.vy = vel.y;
         d.vz = vel.z;
         d.vol = Math.max(0.05F, vol);
         LocalPlayer self = Minecraft.getInstance().player;
         if (self != null && self.getBoundingBox().inflate(0.5).contains(pos)) {
            d.grace = Integer.MAX_VALUE;
         }

         d.color = color;
         drops.add(d);
         int cap = cap();

         while (drops.size() > cap) {
            int min = 0;

            for (int i = 1; i < drops.size(); i++) {
               if (drops.get(i).vol < drops.get(min).vol) {
                  min = i;
               }
            }

            drops.remove(min);
         }
      }
   }

   public static void dripAt(ClientLevel level, Vec3 pos, float vol, float[] color) {
      dripAt(level, pos, vol, color, Vec3.ZERO);
   }

   public static void dripAt(ClientLevel level, Vec3 pos, float vol, float[] color, Vec3 carrier) {
      launch(
         pos,
         new Vec3(carrier.x + (RNG.nextDouble() - 0.5) * 0.004, Math.min(0.0, carrier.y) * 0.5 - 0.01, carrier.z + (RNG.nextDouble() - 0.5) * 0.004),
         vol,
         color
      );
   }

   public static void spatter(Vec3 origin, Vec3 normal, float severity, boolean highVelocity, boolean upward, float volumeScale, float[] color, long seed) {
      spatter(origin, normal, severity, highVelocity, upward, volumeScale, color, seed, Vec3.ZERO);
   }

   public static void spatter(
      Vec3 origin, Vec3 normal, float severity, boolean highVelocity, boolean upward, float volumeScale, float[] color, long seed, Vec3 carrier
   ) {
      Random r = new Random(seed);
      float amount = BloodVisuals.bloodAmount();
      int count = Math.round((highVelocity ? 26 : 12) * (0.4F + severity) * amount * countMul() * (float)Math.sqrt(Math.max(0.3F, volumeScale)));
      double vMain = (highVelocity ? 0.55 : 0.3) * (0.7 + severity * 0.6) * speedMul();
      Vec3 n = normal.normalize();
      Vec3 side = Math.abs(n.y) < 0.9 ? n.cross(new Vec3(0.0, 1.0, 0.0)).normalize() : new Vec3(1.0, 0.0, 0.0);
      Vec3 up = side.cross(n).normalize();

      for (int k = 0; k < count; k++) {
         boolean back = r.nextFloat() < (highVelocity ? 0.25F : 0.12F);
         Vec3 dir = back ? n.scale(0.25).add(side.scale(r.nextBoolean() ? 1.0 : -1.0)).normalize() : n;
         double spread = highVelocity ? 0.55 : 0.85;
         double a = (r.nextDouble() - 0.5) * 2.0 * spread;
         double b = (r.nextDouble() - 0.5) * 2.0 * spread;
         double lift = upward ? 0.35 + r.nextDouble() * 0.6 : (r.nextDouble() - 0.3) * 1.0;
         Vec3 v = dir.add(side.scale(a)).add(up.scale(b * 0.6 + lift)).normalize();
         double sp = vMain * (0.45 + r.nextDouble() * 0.9) * (back ? 0.6 : 1.0);
         float vol = (float)Math.exp(r.nextGaussian() * 0.7) * (highVelocity ? 0.35F : 1.1F) * (0.5F + severity);
         sp /= Math.pow(Math.max(0.3, vol), 0.15);
         launch(origin.add(n.scale(0.05)), v.scale(sp).add(carrier), vol, color);
      }
   }

   public static void castOff(Vec3 eye, Vec3 look, float load, float[] color) {
      if (!(load <= 0.02F)) {
         Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
         right = right.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
         Vec3 up = right.cross(look).normalize();
         Random r = RNG;
         float sp = speedMul();
         int back = Math.round((2 + r.nextInt(3)) * load * countMul());
         int down = Math.round((3 + r.nextInt(4)) * load * countMul());

         for (int k = 0; k < back; k++) {
            Vec3 p = eye.add(right.scale(0.35)).add(up.scale(0.45 + r.nextDouble() * 0.2)).add(look.scale(-0.1));
            Vec3 v = up.scale(0.9)
               .add(look.scale(-0.35 - r.nextDouble() * 0.3))
               .add(right.scale((r.nextDouble() - 0.3) * 0.5))
               .normalize()
               .scale((0.32 + r.nextDouble() * 0.22) * sp);
            launch(p, v, 0.6F + r.nextFloat() * 0.8F, color);
         }

         for (int k = 0; k < down; k++) {
            double t = down == 1 ? 0.5 : (double)k / (down - 1);
            Vec3 p = eye.add(right.scale(0.5 - 0.8 * t)).add(up.scale(0.35 - 0.85 * t)).add(look.scale(0.55 + 0.25 * t));
            Vec3 tan = right.scale(-0.55).add(up.scale(-0.75)).add(look.scale(0.35)).normalize();
            Vec3 v = tan.scale((0.28 + r.nextDouble() * 0.2) * sp).add(new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).scale(0.02));
            launch(p, v, 0.35F + r.nextFloat() * 0.6F, color);
         }
      }
   }

   public static void castOff(Vec3 eye, Vec3 look, float load, float[] color, int style, boolean leftward) {
      if (style == 0) {
         castOff(eye, look, load, color);
      } else if (!(load <= 0.02F)) {
         Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
         right = right.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
         Vec3 up = right.cross(look).normalize();
         Random r = RNG;
         float sp = speedMul();
         if (style != 2) {
            double sgn = leftward ? -1.0 : 1.0;
            int n = Math.round((5 + r.nextInt(4)) * load * countMul());

            for (int k = 0; k < n; k++) {
               double th = 0.2 - 1.1 * (n == 1 ? 0.5 : (double)k / (n - 1));
               Vec3 radial = look.scale(Math.cos(th)).add(right.scale(sgn * Math.sin(th)));
               Vec3 p = eye.add(radial.scale(0.8)).add(up.scale(-0.3));
               Vec3 tan = look.scale(Math.sin(th)).add(right.scale(-sgn * Math.cos(th))).normalize();
               Vec3 v = tan.scale((0.3 + r.nextDouble() * 0.2) * sp)
                  .add(radial.scale(0.08))
                  .add(new Vec3(r.nextGaussian(), r.nextGaussian() + 0.4, r.nextGaussian()).scale(0.025));
               launch(p, v, 0.35F + r.nextFloat() * 0.6F, color);
            }
         } else {
            int n = Math.max(1, Math.round((1 + r.nextInt(3)) * load * countMul()));

            for (int k = 0; k < n; k++) {
               Vec3 p = eye.add(look.scale(1.0 + r.nextDouble() * 0.2)).add(up.scale(-0.25));
               Vec3 v = look.scale(0.06 * sp).add(new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).scale(0.02));
               launch(p, v, 0.4F + r.nextFloat() * 0.5F, color);
            }
         }
      }
   }

   public static void spurt(Vec3 origin, Vec3 dir, float strength, float[] color) {
      Vec3 d = dir.normalize();
      int n = 4 + Math.round(strength * 6.0F);
      double sp = (0.2 + 0.2 * strength) * speedMul();

      for (int k = 0; k < n; k++) {
         Vec3 jitter = new Vec3(RNG.nextGaussian(), RNG.nextGaussian(), RNG.nextGaussian()).scale(0.05);
         double s = sp * (0.8 + RNG.nextDouble() * 0.35);
         Vec3 p = origin.add(d.scale(k * 0.012));
         launch(p, d.add(jitter).normalize().scale(s), 0.5F + RNG.nextFloat() * 0.6F, color);
      }
   }

   public static void tick(ClientLevel level) {
      if (!drops.isEmpty()) {
         double g = gravity();
         LocalPlayer self = Minecraft.getInstance().player;
         List<LivingEntity> bodies = new ArrayList<>();

         for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity le && le != self && le.isAlive() && !le.isSpectator() && !le.isInvisible() && le.distanceToSqr(self) < 4096.0) {
               bodies.add(le);
            }
         }

         List<BloodFlight.Drop> born = null;

         for (int i = drops.size() - 1; i >= 0; i--) {
            BloodFlight.Drop d = drops.get(i);
            if (++d.age > 600) {
               drops.remove(i);
            } else {
               if (d.age == 1) {
                  Vec3 p0 = new Vec3(d.x, d.y, d.z);
                  double bd = Double.MAX_VALUE;

                  for (LivingEntity b : bodies) {
                     if (b.getBoundingBox().inflate(0.3).contains(p0)) {
                        double dd = b.getBoundingBox().getCenter().distanceToSqr(p0);
                        if (dd < bd) {
                           bd = dd;
                           d.ignoreId = b.getId();
                        }
                     }
                  }
               }

               d.vy -= g;
               double speed = Math.sqrt(d.vx * d.vx + d.vy * d.vy + d.vz * d.vz);
               double vt = terminalVelocity(d.vol) * Math.sqrt(Math.max(0.05, g / 0.0245));
               double k = 1.0 / (1.0 + g * speed / (vt * vt));
               d.vx *= k;
               d.vy *= k;
               d.vz *= k;
               if (d.vol >= 0.8F) {
                  double vms = speed * 20.0;
                  double dm = diameterMm(d.vol) / 1000.0;
                  if (1.2 * vms * vms * dm / 0.055 > 12.0) {
                     int parts = 2 + RNG.nextInt(3);
                     float each = d.vol / parts;
                     d.vol = each;
                     if (born == null) {
                        born = new ArrayList<>();
                     }

                     for (int c = 1; c < parts; c++) {
                        BloodFlight.Drop q = new BloodFlight.Drop();
                        q.x = d.x;
                        q.y = d.y;
                        q.z = d.z;
                        q.vol = each;
                        q.color = d.color;
                        q.age = d.age;
                        q.grace = d.grace;
                        q.ignoreId = d.ignoreId;
                        q.vx = d.vx * 0.92 + RNG.nextGaussian() * speed * 0.12;
                        q.vy = d.vy * 0.92 + RNG.nextGaussian() * speed * 0.12;
                        q.vz = d.vz * 0.92 + RNG.nextGaussian() * speed * 0.12;
                        born.add(q);
                     }

                     statBreakup++;
                  }
               }

               Vec3 from = new Vec3(d.x, d.y, d.z);
               Vec3 to = new Vec3(d.x + d.vx, d.y + d.vy, d.z + d.vz);
               if (self != null && d.age > d.grace && !self.isSpectator()) {
                  AABB box = self.getBoundingBox().inflate(0.06);
                  Optional<Vec3> cut = box.clip(from, to);
                  if (box.contains(from) || cut.isPresent()) {
                     Vec3 at = cut.orElse(from);
                     Vec3 eye = self.getEyePosition();
                     if (at.y > eye.y - 0.32) {
                        Vec3 look = self.getViewVector(1.0F);
                        Vec3 v = new Vec3(d.vx, d.vy, d.vz);
                        double sp = v.length();
                        Vec3 dir = sp > 1.0E-4 ? v.scale(1.0 / sp) : new Vec3(0.0, -1.0, 0.0);
                        boolean fromFront = dir.dot(look) < 0.15;
                        boolean fromAbove = dir.y < -0.5 && at.y > eye.y - 0.1;
                        if (fromFront || fromAbove) {
                           Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
                           right = right.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
                           Vec3 up = right.cross(look).normalize();
                           Vec3 rel = at.subtract(eye);
                           float sx = 0.5F + (float)(rel.dot(right) * 1.6) + (RNG.nextFloat() - 0.5F) * 0.25F;
                           float sy = fromAbove ? 0.04F + RNG.nextFloat() * 0.25F : 0.5F - (float)(rel.dot(up) * 1.6) + (RNG.nextFloat() - 0.5F) * 0.25F;
                           HudBloodOverlay.spatterOnScreen(sx, sy, d.vol, (float)sp, d.color);
                        }
                     } else if (d.vol >= 0.3F) {
                        WoundStore.addSplashMark(self, at, new Vec3(d.vx, d.vy, d.vz), d.vol, d.color);
                     }

                     drops.remove(i);
                     continue;
                  }
               }

               LivingEntity struck = null;
               Vec3 struckAt = null;
               double best = Double.MAX_VALUE;
               AABB seg = new AABB(from, to).inflate(0.05);

               for (LivingEntity b : bodies) {
                  if (b.getId() != d.ignoreId) {
                     AABB bb = b.getBoundingBox();
                     if (bb.intersects(seg)) {
                        Optional<Vec3> cut = bb.clip(from, to);
                        Vec3 at = cut.orElse(bb.contains(from) ? from : null);
                        if (at != null) {
                           double dd = at.distanceToSqr(from);
                           if (dd < best) {
                              best = dd;
                              struck = b;
                              struckAt = at;
                           }
                        }
                     }
                  }
               }

               BlockHitResult hit = level.clip(new ClipContext(from, to, Block.COLLIDER, Fluid.ANY, CollisionContext.empty()));
               if (struck != null && (hit.getType() != Type.BLOCK || hit.getLocation().distanceToSqr(from) > best)) {
                  if (d.vol >= 0.3F) {
                     WoundStore.addSplashMark(struck, struckAt, new Vec3(d.vx, d.vy, d.vz), d.vol, d.color);
                  }

                  statOnEntity++;
                  drops.remove(i);
               } else if (hit.getType() == Type.BLOCK) {
                  BlockPos bp = hit.getBlockPos();
                  if (level.getFluidState(bp).is(FluidTags.LAVA)) {
                     Vec3 l = hit.getLocation();
                     if (d.vol >= 0.3F) {
                        level.addParticle(ParticleTypes.SMOKE, l.x, l.y + 0.05, l.z, 0.0, 0.03, 0.0);
                     }

                     statLava++;
                     drops.remove(i);
                  } else {
                     if (level.getFluidState(bp).is(FluidTags.WATER)) {
                        BloodDecalManager.dropIntoWater(level, hit.getLocation(), d.vol, d.color);
                     } else {
                        statImpacts++;
                        BloodSurfaces.impact(level, hit.getLocation(), hit.getDirection(), new Vec3(d.vx, d.vy, d.vz), d.vol, d.color);
                     }

                     drops.remove(i);
                  }
               } else {
                  d.x = to.x;
                  d.y = to.y;
                  d.z = to.z;
                  if (d.y < level.getMinBuildHeight() - 8) {
                     drops.remove(i);
                  }
               }
            }
         }

         if (born != null) {
            drops.addAll(born);
         }
      }
   }

   static double diameterMm(float vol) {
      return Math.max(0.2, Math.min(6.0, 3.0 * Math.cbrt(vol)));
   }

   static double terminalVelocity(float vol) {
      double dmm = diameterMm(vol);

      for (int i = 1; i < VT_D.length; i++) {
         if (dmm <= VT_D[i]) {
            double t = (dmm - VT_D[i - 1]) / (VT_D[i] - VT_D[i - 1]);
            return (VT_MS[i - 1] + t * (VT_MS[i] - VT_MS[i - 1])) / 20.0;
         }
      }

      return VT_MS[VT_MS.length - 1] / 20.0;
   }

   public static void clear() {
      drops.clear();
   }

   public static int count() {
      return drops.size();
   }

   static ResourceLocation pixel() {
      return tex();
   }

   private static ResourceLocation tex() {
      if (pixelTex == null) {
         pixelTex = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "flight/pixel");
         NativeImage img = new NativeImage(Format.RGBA, 1, 1, false);
         img.setPixelRGBA(0, 0, -1);
         Minecraft.getInstance().getTextureManager().register(pixelTex, new DynamicTexture(img));
      }

      return pixelTex;
   }

   public static void render(BufferSource buffer, Matrix4f mat, ClientLevel level, Vec3 cam, Vec3 right, Vec3 up, float partial, double maxD2) {
      if (!drops.isEmpty()) {
         VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(tex()));

         for (BloodFlight.Drop d : drops) {
            double px = d.x + d.vx * partial;
            double py = d.y + d.vy * partial;
            double pz = d.z + d.vz * partial;
            double dc = cam.distanceToSqr(px, py, pz);
            if (!(dc > maxD2) && !(dc < 0.7224999999999999)) {
               int light = LevelRenderer.getLightColor(level, BlockPos.containing(px, py, pz));
               float[] c = BloodChemistry.blood(d.color, 0.0F, BloodChemistry.oxygenation(0.0F));
               if (!(d.vol < 0.12F)) {
                  int tex = Math.max(1, Math.min(3, Math.round((float)Math.cbrt(d.vol) * 0.8F)));
                  double near = Math.min(1.0, Math.sqrt(dc) / 3.0);
                  double h = tex / 32.0 * near;
                  if (d.vol < 1.0F) {
                     square(vc, mat, px, py, pz, right, up, h, c, 1.0F, light);
                  }

                  double sp = Math.sqrt(d.vx * d.vx + d.vy * d.vy + d.vz * d.vz);
                  if (sp > 0.1) {
                     double len = Math.min(0.1875, Math.round(sp * 0.4 * 16.0) / 16.0);
                     if (len >= 0.0625) {
                        Vec3 ax = new Vec3(d.vx / sp, d.vy / sp, d.vz / sp);
                        Vec3 view = new Vec3(px - cam.x, py - cam.y, pz - cam.z);
                        Vec3 perp = ax.cross(view);
                        if (perp.lengthSqr() > 1.0E-8) {
                           perp = perp.normalize().scale(Math.max(1, tex - 1) / 32.0 * near);
                           streak(vc, mat, px, py, pz, ax.scale(-len * near), perp, c, 0.6F, light);
                        }
                     }
                  }
               }
            }
         }

         VertexConsumer vox = null;
         Matrix3f nm = null;

         for (BloodFlight.Drop d : drops) {
            if (!(d.vol < 1.0F)) {
               double px = d.x + d.vx * partial;
               double py = d.y + d.vy * partial;
               double pz = d.z + d.vz * partial;
               double dc = cam.distanceToSqr(px, py, pz);
               if (!(dc > maxD2) && !(dc < 0.7224999999999999)) {
                  if (vox == null) {
                     vox = buffer.getBuffer(BloodRenderType.voxel(tex()));
                     nm = new Matrix3f(mat);
                  }

                  int light = LevelRenderer.getLightColor(level, BlockPos.containing(px, py, pz));
                  float[] c = BloodChemistry.blood(d.color, 0.0F, BloodChemistry.oxygenation(0.0F));
                  float[] bc = new float[]{Math.min(1.0F, c[0] * 1.12F), Math.min(1.0F, c[1] * 1.12F), Math.min(1.0F, c[2] * 1.12F)};
                  int tex = Math.max(1, Math.min(2, Math.round((float)Math.cbrt(d.vol) * 0.8F)));
                  double near = Math.min(1.0, Math.sqrt(dc) / 1.5);
                  double hs = tex / 16.0 * near;
                  BloodPendants.box(vox, mat, nm, px, py + hs * 0.5, pz, hs * 0.5, hs, bc, light);
               }
            }
         }
      }
   }

   private static void streak(VertexConsumer vc, Matrix4f mat, double x, double y, double z, Vec3 back, Vec3 perp, float[] c, float a, int light) {
      vtx(vc, mat, x - perp.x, y - perp.y, z - perp.z, 0.0F, 1.0F, c, a, light);
      vtx(vc, mat, x + perp.x, y + perp.y, z + perp.z, 1.0F, 1.0F, c, a, light);
      vtx(vc, mat, x + back.x + perp.x, y + back.y + perp.y, z + back.z + perp.z, 1.0F, 0.0F, c, a, light);
      vtx(vc, mat, x + back.x - perp.x, y + back.y - perp.y, z + back.z - perp.z, 0.0F, 0.0F, c, a, light);
   }

   private static void square(VertexConsumer vc, Matrix4f mat, double x, double y, double z, Vec3 right, Vec3 up, double h, float[] c, float a, int light) {
      Vec3 r = right.scale(h);
      Vec3 u = up.scale(h);
      vtx(vc, mat, x - r.x - u.x, y - r.y - u.y, z - r.z - u.z, 0.0F, 1.0F, c, a, light);
      vtx(vc, mat, x + r.x - u.x, y + r.y - u.y, z + r.z - u.z, 1.0F, 1.0F, c, a, light);
      vtx(vc, mat, x + r.x + u.x, y + r.y + u.y, z + r.z + u.z, 1.0F, 0.0F, c, a, light);
      vtx(vc, mat, x - r.x + u.x, y - r.y + u.y, z - r.z + u.z, 0.0F, 0.0F, c, a, light);
   }

   private static void vtx(VertexConsumer vc, Matrix4f mat, double x, double y, double z, float u, float v, float[] c, float a, int light) {
      vc.addVertex(mat, (float)x, (float)y, (float)z)
         .setColor(c[0], c[1], c[2], a)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 1.0F, 0.0F);
   }

   private static final class Drop {
      double x;
      double y;
      double z;
      double vx;
      double vy;
      double vz;
      float vol;
      float[] color;
      int age;
      int grace = 2;
      int ignoreId = Integer.MIN_VALUE;
   }
}
