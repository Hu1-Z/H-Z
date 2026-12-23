package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", value = Dist.CLIENT)
public class BloodDecalManager {
   private static final int VARIANTS = 8;
   private static final long HOLE_LIFE_TICKS = 6000L;
   private static final long HOLE_FADE_TICKS = 1200L;
   private static final long CLOUD_LIFE = 110L;
   private static final float CLOUD_START = 0.2F;
   private static final float CLOUD_END = 1.15F;
   private static final float CLOUD_MAX_ALPHA = 0.5F;
   private static final int CLOUD_CAP = 80;
   private static ResourceLocation[] holeTex;
   private static ResourceLocation[] cloudTex;
   private static final Random RNG = new Random();
   private static final Direction[] HORIZ = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
   static final float[] RED_COLOR = new float[]{1.0F, 0.0F, 0.0F};
   private static final List<BloodDecalManager.BulletHole> holes = new ArrayList<>();
   private static final List<BloodDecalManager.BloodCloud> clouds = new ArrayList<>();
   private static final List<BloodDecalManager.WaterStain> waterStains = new ArrayList<>();
   private static final int WATER_STAIN_CAP = 48;
   private static boolean trailLeftFoot = false;
   private static ClientLevel lastLevel;
   private static String lastHoleTexCfg = "\u0000";
   private static ResourceLocation resolvedHoleTex = null;
   private static final Map<String, ResourceLocation> RECOLOR_CACHE = new HashMap<>();
   private static int recolorCounter = 0;

   public static void feedPool(ClientLevel level, LivingEntity entity, float bleed, long now, float[] color) {
      if (!entity.isInWater() && entity.onGround()) {
         float amount = BloodVisuals.bloodAmount();
         if (!(amount <= 0.01F)) {
            float scale = (float)Math.sqrt(bloodVolume(entity)) * Math.min(2.0F, amount);
            BloodSurfaces.pour(
               level,
               entity.getX() + (RNG.nextDouble() - 0.5) * entity.getBbWidth() * 0.5,
               entity.getY(),
               entity.getZ() + (RNG.nextDouble() - 0.5) * entity.getBbWidth() * 0.5,
               bleed * scale * 1.6F,
               color
            );
         }
      }
   }

   public static double surfaceAt(ClientLevel level, double x, double z, double fromY) {
      return surfaceYAt(level, x, z, fromY);
   }

   public static void dropIntoWater(ClientLevel level, Vec3 at, float vol, float[] color) {
      spawnBloodCloud(level, at.x, at.y - 0.05, at.z, color);
      if (vol > 1.2F) {
         spawnBloodCloud(level, at.x, at.y - 0.15, at.z, color);
      }
   }

   public static float bloodVolume(LivingEntity e) {
      float v = e.getBbWidth() * e.getBbWidth() * e.getBbHeight() / 0.648F;
      return Math.max(0.15F, Math.min(5.0F, v));
   }

   public static boolean freshPoolAt(double x, double y, double z, long now) {
      ClientLevel level = Minecraft.getInstance().level;
      return level != null && BloodSurfaces.liquidAt(level, x, y, z);
   }

   public static float[] freshPoolColorAt(double x, double y, double z, long now) {
      ClientLevel level = Minecraft.getInstance().level;
      return level == null ? RED_COLOR : BloodSurfaces.colorAt(level, x, y, z);
   }

   public static void maybeFeedCorpse(ClientLevel level, Entity entity, long now) {
      if (CorpseCompat.isCorpseEntity(entity)) {
         UUID owner = CorpseCompat.ownerOf(entity);
         if (owner != null) {
            float bleed = 0.0F;

            for (WoundStore.ClientWound cw : WoundStore.getCorpseWounds(owner)) {
               if (cw.data.category() == DamageCategory.BLOOD && now - cw.createdAt <= 600L) {
                  bleed += cw.data.severity();
               }
            }

            if (!(bleed < 0.4F)) {
               BloodSurfaces.pour(level, entity.getX(), entity.getY(), entity.getZ(), bleed * 1.6F, RED_COLOR);
            }
         }
      }
   }

   private static double surfaceYAt(ClientLevel level, double x, double z, double fromY) {
      int xi = Mth.floor(x);
      int zi = Mth.floor(z);
      int top = Mth.floor(fromY);
      MutableBlockPos p = new MutableBlockPos();

      for (int dy = 0; dy <= 4; dy++) {
         p.set(xi, top - dy, zi);
         double s = blockTopAt(level, p, x, z);
         if (!Double.isNaN(s) && s <= fromY + 0.6) {
            return s + 0.004;
         }
      }

      return Double.NaN;
   }

   static double blockTopAt(BlockGetter level, BlockPos p, double x, double z) {
      BlockState st = level.getBlockState(p);
      if (st.isAir()) {
         return Double.NaN;
      }

      VoxelShape shape = st.getCollisionShape(level, p);
      if (shape.isEmpty() && SurfaceMaterial.of(st) == SurfaceMaterial.SNOW) {
         shape = st.getShape(level, p);
      }

      if (shape.isEmpty()) {
         return Double.NaN;
      }

      double sx = Math.min(p.getX() + 0.999, Math.max(p.getX() + 0.001, x));
      double sz = Math.min(p.getZ() + 0.999, Math.max(p.getZ() + 0.001, z));
      BlockHitResult hit = shape.clip(new Vec3(sx, p.getY() + 1.6, sz), new Vec3(sx, p.getY() - 0.01, sz), p);
      return hit != null && hit.getDirection() == Direction.UP ? hit.getLocation().y : Double.NaN;
   }

   public static void spawnWallSplats(ClientLevel level, LivingEntity entity, WoundRecord wound) {
      if (!(wound.severity() < 0.18F)) {
         boolean highV = wound.shape() == WoundShape.PUNCTURE || wound.category() == DamageCategory.BULLET;
         float[] color = BloodTypeRegistry.colorFor(entity.getType());
         double yaw = Math.toRadians(entity.yBodyRot);
         double fx = -Math.sin(yaw);
         double fz = Math.cos(yaw);
         double rx = -Math.cos(yaw);
         double rz = -Math.sin(yaw);
         double nx;
         double nz;
         switch (wound.faceIndex()) {
            case 1:
               nx = -fx;
               nz = -fz;
               break;
            case 2:
               nx = rx;
               nz = rz;
               break;
            case 3:
               nx = -rx;
               nz = -rz;
               break;
            default:
               nx = fx;
               nz = fz;
         }

         boolean head = wound.limb() == Limb.HEAD;
         float sev = wound.severity();
         float amount = BloodVisuals.bloodAmount();
         if (!(amount <= 0.01F)) {
            double startY = entity.getY() + entity.getBbHeight() * switch (wound.limb()) {
               case HEAD -> 0.9;
               case TORSO -> 0.62;
               case RIGHT_ARM, LEFT_ARM -> 0.6;
               default -> 0.25;
            };
            double half = entity.getBbWidth() * 0.5;
            double off = (wound.normU() - 0.5) * entity.getBbWidth();
            double tx;
            double tz;
            switch (wound.faceIndex()) {
               case 1:
                  tx = -rx;
                  tz = -rz;
                  break;
               case 2:
                  tx = fx;
                  tz = fz;
                  break;
               case 3:
                  tx = -fx;
                  tz = -fz;
                  break;
               default:
                  tx = rx;
                  tz = rz;
            }

            Vec3 start = new Vec3(entity.getX() + nx * half + tx * off, startY, entity.getZ() + nz * half + tz * off);
            boolean exit = wound.category() == DamageCategory.BULLET && wound.shape() == WoundShape.CHOP;
            float vScale = bloodVolume(entity);
            if (wound.category() == DamageCategory.BULLET) {
               vScale *= exit ? 1.8F : 0.35F;
            }

            Vec3 axis = new Vec3(nx, 0.0, nz);
            Vec3 src = attackerDirection(level, entity);
            if (src != null) {
               Vec3 a = exit ? src.scale(-1.0) : src;
               if (a.dot(axis) > 0.05) {
                  axis = a.add(axis.scale(0.3)).normalize();
               }
            }

            Vec3 carrier = new Vec3(Mth.clamp(entity.getX() - entity.xo, -0.4, 0.4), 0.0, Mth.clamp(entity.getZ() - entity.zo, -0.4, 0.4));
            BloodFlight.spatter(start, axis, sev, highV, head, vScale, color, wound.seed() * 2654435769L + 7L, carrier);
         }
      }
   }

   static Vec3 attackerDirection(ClientLevel level, LivingEntity victim) {
      Minecraft mc = Minecraft.getInstance();
      LivingEntity best = null;
      if (mc.player != null
         && mc.player != victim
         && mc.player.distanceToSqr(victim) < 49.0
         && (mc.player.swingTime > 0 || mc.player.getAttackAnim(1.0F) > 0.0F || mc.player.isUsingItem() || mc.player.getAttackStrengthScale(0.0F) < 0.5F)) {
         best = mc.player;
      }

      if (best == null) {
         double bd = 30.25;

         for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity le && le != victim && le.isAlive()) {
               double d2 = le.distanceToSqr(victim);
               if (!(d2 >= bd)) {
                  Vec3 look = le.getViewVector(1.0F);
                  Vec3 to = victim.getBoundingBox().getCenter().subtract(le.getEyePosition()).normalize();
                  if (look.dot(to) > 0.8) {
                     bd = d2;
                     best = le;
                  }
               }
            }
         }
      }

      if (best == null) {
         return null;
      }

      double dx = best.getX() - victim.getX();
      double dz = best.getZ() - victim.getZ();
      double l = Math.sqrt(dx * dx + dz * dz);
      return l < 0.05 ? null : new Vec3(dx / l, 0.0, dz / l);
   }

   public static void spawnWriteMark(ClientLevel level, BlockHitResult hit, Vec3 dir, float[] color) {
      BloodSurfaces.impact(level, hit.getLocation(), hit.getDirection(), dir.normalize().scale(0.12), 1.4F + RNG.nextFloat() * 0.8F, color);
   }

   public static void spawnDeathGore(double x, double y, double z, float intensity, float dirX, float dirZ, int seed, float[] color) {
      if (BloodVisuals.groundPools() || BloodVisuals.wallSplats()) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (level != null) {
            float amount = BloodVisuals.bloodAmount();
            if (!(amount <= 0.01F)) {
               Random rng = new Random(seed);
               if (BloodVisuals.groundPools()) {
                  float vol = (18.0F + intensity * 60.0F) * Math.min(2.0F, amount);

                  for (int k = 0; k < 5; k++) {
                     BloodSurfaces.pour(level, x + (rng.nextDouble() - 0.5) * 0.6, y + 0.2, z + (rng.nextDouble() - 0.5) * 0.6, vol / 5.0F, color);
                  }
               }

               if (BloodVisuals.wallSplats()) {
                  double dl = Math.sqrt(dirX * dirX + dirZ * dirZ);
                  double bx = dl > 0.001 ? dirX / dl : rng.nextDouble() - 0.5;
                  double bz = dl > 0.001 ? dirZ / dl : rng.nextDouble() - 0.5;
                  double bn = Math.sqrt(bx * bx + bz * bz);
                  BloodFlight.spatter(
                     new Vec3(x, y + 0.8, z),
                     new Vec3(bx / bn, -0.15, bz / bn),
                     Math.min(1.0F, 0.45F + intensity * 0.4F),
                     false,
                     false,
                     1.5F + intensity,
                     color,
                     seed
                  );
               }
            }
         }
      }
   }

   public static void spawnBulletHole(BulletHolePacket m) {
      if ((Boolean)BloodConfig.CLIENT.bulletHoles.get()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            Direction face = Direction.values()[m.faceIndex % Direction.values().length];
            Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
            Vec3 hit = new Vec3(m.x, m.y, m.z);
            BlockPos pos = BlockPos.containing(hit.subtract(normal.scale(0.1)));
            if (SurfaceGeometry.isOnSolidFace(mc.level, pos, hit, face)) {
               BloodDecalManager.BulletHole h = new BloodDecalManager.BulletHole();
               h.face = face;
               h.anchor = hit.add(normal.scale(0.012));
               h.block = pos;
               h.size = Math.max(0.015F, Math.min(0.09F, m.size));
               h.variant = Math.floorMod(m.seed, 8);
               h.tint = SurfaceMaterial.of(mc.level.getBlockState(pos)).holeTint();
               h.created = mc.level.getGameTime();
               holes.add(h);
               int cap = (Integer)BloodConfig.CLIENT.maxWallSplats.get();

               while (holes.size() > cap) {
                  holes.remove(0);
               }
            }
         }
      }
   }

   static Vec3 carrier(Entity e) {
      double vx = e.getX() - e.xOld;
      double vz = e.getZ() - e.zOld;
      double vy = e.onGround() ? 0.0 : e.getY() - e.yOld;
      return new Vec3(vx, vy, vz);
   }

   public static void spawnTrail(ClientLevel level, LivingEntity entity, long now, float[] color) {
      if (!entity.isInWater() && !(BloodVisuals.bloodAmount() <= 0.01F)) {
         double w = entity.getBbWidth() * 0.6;
         BloodFlight.dripAt(
            level,
            new Vec3(entity.getX() + (RNG.nextDouble() - 0.5) * w, entity.getY() + entity.getBbHeight() * 0.45, entity.getZ() + (RNG.nextDouble() - 0.5) * w),
            0.6F + RNG.nextFloat() * 0.8F,
            color,
            carrier(entity)
         );
      }
   }

   public static void spawnTrail(ClientLevel level, LivingEntity entity, long now, float scale, float[] color) {
      if (!entity.isInWater() && entity.onGround()) {
         if (!(BloodVisuals.bloodAmount() <= 0.01F)) {
            Vec3 mv = entity.getDeltaMovement();
            double len = Math.sqrt(mv.x * mv.x + mv.z * mv.z);
            double px = -mv.z / Math.max(1.0E-4, len);
            double pz = mv.x / Math.max(1.0E-4, len);
            trailLeftFoot = !trailLeftFoot;
            double side = trailLeftFoot ? 0.16 : -0.16;
            double tx = entity.getX() + px * side;
            double tz = entity.getZ() + pz * side;
            double fxh = mv.x / Math.max(1.0E-4, len);
            double fzh = mv.z / Math.max(1.0E-4, len);
            BloodSurfaces.footprint(level, tx, entity.getY(), tz, fxh, fzh, Math.max(0.25F, scale), color);
         }
      }
   }

   public static void tick(ClientLevel level, long now) {
      if (level != lastLevel) {
         lastLevel = level;
         holes.clear();
         clouds.clear();
         waterStains.clear();
         BloodFlight.clear();
         BloodPendants.clear();
      } else {
         BloodSurfaces.tick(level, now);
         BloodFlight.tick(level);
         BloodPendants.tick(level, now);
         holes.removeIf(h -> now - h.created > lifeTicks(6000L) || level.hasChunkAt(h.block) && level.getBlockState(h.block).isAir());
         advanceClouds(level, now);
         advanceWaterStains(level, now);
      }
   }

   public static void spawnWaterCloud(ClientLevel level, LivingEntity e, int count) {
      if (BloodVisuals.dripParticles()) {
         float[] color = BloodTypeRegistry.colorFor(e.getType());
         double feetY = e.getY();
         double headY = e.getY() + e.getBbHeight();
         int bx = Mth.floor(e.getX());
         int bz = Mth.floor(e.getZ());
         MutableBlockPos bp = new MutableBlockPos();
         double surfaceY = Double.NaN;

         for (int y = Mth.floor(headY); y >= Mth.floor(feetY) - 1; y--) {
            bp.set(bx, y, bz);
            if (level.getFluidState(bp).is(FluidTags.WATER)) {
               surfaceY = y + 1.0;
               break;
            }
         }

         if (!Double.isNaN(surfaceY)) {
            double topWet = Math.min(headY, surfaceY) - 0.15;
            double width = e.getBbWidth();

            for (int i = 0; i < count; i++) {
               double sx = e.getX() + (RNG.nextDouble() - 0.5) * width;
               double sz = e.getZ() + (RNG.nextDouble() - 0.5) * width;
               double sy = feetY + RNG.nextDouble() * Math.max(0.1, topWet - feetY);
               bp.set(Mth.floor(sx), Mth.floor(sy), Mth.floor(sz));
               if (!level.getFluidState(bp).is(FluidTags.WATER)) {
                  sy = topWet;
               }

               spawnBloodCloud(level, sx, sy, sz, color);
            }

            if (RNG.nextFloat() < 0.4F) {
               level.addParticle(ParticleTypes.BUBBLE, e.getX(), topWet, e.getZ(), 0.0, 0.02 + RNG.nextDouble() * 0.03, 0.0);
            }
         }
      }
   }

   private static void spawnBloodCloud(ClientLevel level, double x, double y, double z, float[] color) {
      BloodDecalManager.BloodCloud c = new BloodDecalManager.BloodCloud();
      c.bloodColor = color;
      c.x = x;
      c.y = y;
      c.z = z;
      c.vx = (RNG.nextDouble() - 0.5) * 0.07;
      c.vy = (RNG.nextDouble() - 0.5) * 0.012;
      c.vz = (RNG.nextDouble() - 0.5) * 0.07;
      c.size = 0.2F;
      c.created = level.getGameTime();
      c.variant = RNG.nextInt(8);
      clouds.add(c);

      while (clouds.size() > 80) {
         clouds.remove(0);
      }

      feedWaterStain(level, x, z, y, 0.5F);
   }

   private static void advanceClouds(ClientLevel level, long now) {
      MutableBlockPos bp = new MutableBlockPos();

      for (int i = clouds.size() - 1; i >= 0; i--) {
         BloodDecalManager.BloodCloud c = clouds.get(i);
         if (now - c.created >= 110L) {
            clouds.remove(i);
         } else {
            double nx = c.x + c.vx;
            double ny = c.y + c.vy;
            double nz = c.z + c.vz;
            if (isWater(level, bp, nx, c.y, c.z)) {
               c.x = nx;
            } else {
               c.vx = 0.0;
            }

            if (isWater(level, bp, c.x, ny, c.z)) {
               c.y = ny;
            } else {
               c.vy = 0.0;
            }

            if (isWater(level, bp, c.x, c.y, nz)) {
               c.z = nz;
            } else {
               c.vz = 0.0;
            }

            c.vx *= 0.95;
            c.vy *= 0.95;
            c.vz *= 0.95;
            float t = (float)(now - c.created) / 110.0F;
            c.size = 0.2F + 0.95F * t;
         }
      }
   }

   private static boolean isWater(ClientLevel level, MutableBlockPos bp, double x, double y, double z) {
      bp.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
      return level.getFluidState(bp).is(FluidTags.WATER);
   }

   private static double waterSurfaceY(ClientLevel level, MutableBlockPos bp, double x, double y, double z) {
      if (!isWater(level, bp, x, y, z)) {
         return Double.NaN;
      }

      int xi = Mth.floor(x);
      int zi = Mth.floor(z);
      int yi = Mth.floor(y);
      int top = yi;

      for (int k = 1; k <= 12; k++) {
         bp.set(xi, yi + k, zi);
         if (!level.getFluidState(bp).is(FluidTags.WATER)) {
            break;
         }

         top = yi + k;
      }

      return top + 0.92;
   }

   private static void feedWaterStain(ClientLevel level, double x, double z, double fromY, float amount) {
      MutableBlockPos bp = new MutableBlockPos();
      double sy = waterSurfaceY(level, bp, x, fromY, z);
      if (!Double.isNaN(sy)) {
         for (BloodDecalManager.WaterStain s : waterStains) {
            double dx = s.x - x;
            double dz = s.z - z;
            double mr = Math.max(0.7, s.radius * 0.9);
            if (dx * dx + dz * dz < mr * mr && Math.abs(s.y - sy) < 0.7) {
               s.intensity = Math.min(1.0F, s.intensity + amount * 0.35F);
               s.radius = Math.min(2.6F, s.radius + amount * 0.1F);
               s.lastFed = level.getGameTime();
               return;
            }
         }

         BloodDecalManager.WaterStain s = new BloodDecalManager.WaterStain();
         s.x = x;
         s.y = sy;
         s.z = z;
         s.radius = 0.45F;
         s.intensity = Math.min(1.0F, 0.3F + amount * 0.4F);
         s.lastFed = level.getGameTime();
         waterStains.add(s);

         while (waterStains.size() > 48) {
            waterStains.remove(0);
         }
      }
   }

   private static void advanceWaterStains(ClientLevel level, long now) {
      MutableBlockPos bp = new MutableBlockPos();

      for (int i = waterStains.size() - 1; i >= 0; i--) {
         BloodDecalManager.WaterStain s = waterStains.get(i);
         if (!isWater(level, bp, s.x, s.y - 0.5, s.z)) {
            waterStains.remove(i);
         } else {
            int w = 0;

            for (Direction d : HORIZ) {
               if (isWater(level, bp, s.x + d.getStepX() * (s.radius + 0.5), s.y - 0.5, s.z + d.getStepZ() * (s.radius + 0.5))) {
                  w++;
               }
            }

            float dilute = 0.994F - w * 0.004F;
            s.intensity *= dilute;
            s.radius = Math.min(2.6F, s.radius + 0.008F);
            if (s.intensity < 0.05F) {
               waterStains.remove(i);
            }
         }
      }
   }

   public static float waterBloodAt(double px, double py, double pz) {
      float best = 0.0F;

      for (BloodDecalManager.WaterStain s : waterStains) {
         double dx = s.x - px;
         double dz = s.z - pz;
         if (dx * dx + dz * dz < s.radius * s.radius && py < s.y + 0.3 && py > s.y - 8.0) {
            best = Math.max(best, s.intensity);
         }
      }

      return best;
   }

   public static void clear() {
      holes.clear();
      clouds.clear();
      waterStains.clear();
      BloodSurfaces.clear();
      BloodFlight.clear();
      BloodPendants.clear();
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         if (BloodSurfaces.faceCount() != 0
            || BloodFlight.count() != 0
            || BloodPendants.count() != 0
            || !holes.isEmpty()
            || !clouds.isEmpty()
            || !waterStains.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            ClientLevel level = mc.level;
            if (level != null) {
               ensureTextures();
               long now = level.getGameTime();
               float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
               PoseStack ps = event.getPoseStack();
               Vec3 cam = event.getCamera().getPosition();
               Vector3f camLeftV = event.getCamera().getLeftVector();
               Vector3f camUpV = event.getCamera().getUpVector();
               Vec3 camRight = new Vec3(-camLeftV.x, -camLeftV.y, -camLeftV.z);
               Vec3 camUp = new Vec3(camUpV.x, camUpV.y, camUpV.z);
               Vec3 camRightH = new Vec3(camRight.x, 0.0, camRight.z);
               if (camRightH.lengthSqr() > 1.0E-4) {
                  camRightH.normalize();
               } else {
                  new Vec3(1.0, 0.0, 0.0);
               }

               double maxD2 = (double)BloodVisuals.renderDistance() * BloodVisuals.renderDistance();
               BufferSource buffer = mc.renderBuffers().bufferSource();
               ps.pushPose();
               ps.translate(-cam.x, -cam.y, -cam.z);
               Matrix4f mat = ps.last().pose();
               if (BloodVisuals.groundPools() || BloodVisuals.wallSplats()) {
                  BloodSurfaces.render(buffer, mat, level, cam, maxD2, now);
               }

               BloodFlight.render(buffer, mat, level, cam, camRight, camUp, partial, maxD2);
               BloodPendants.render(buffer, mat, level, cam, camRight, maxD2, now);
               if (!holes.isEmpty() && (Boolean)BloodConfig.CLIENT.bulletHoles.get()) {
                  for (BloodDecalManager.BulletHole h : holes) {
                     if (!(cam.distanceToSqr(h.anchor) > maxD2)) {
                        long age = lifeAdjusted(now - h.created);
                        float alpha = age <= 4800L ? 1.0F : Math.max(0.0F, (float)(6000L - age) / 1200.0F);
                        if (!(alpha <= 0.02F)) {
                           ResourceLocation htex = holeTexFor(h.variant);
                           boolean custom = htex != holeTex[h.variant];
                           float[] tint = custom ? new float[]{1.0F, 1.0F, 1.0F, alpha} : new float[]{h.tint[0], h.tint[1], h.tint[2], alpha};
                           int light = LevelRenderer.getLightColor(level, h.block.relative(h.face));
                           VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(htex));
                           Vec3 n = Vec3.atLowerCornerOf(h.face.getNormal());
                           Vec3 t1 = h.face.getAxis().isVertical() ? new Vec3(1.0, 0.0, 0.0) : n.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
                           Vec3 t2 = h.face.getAxis().isVertical() ? new Vec3(0.0, 0.0, 1.0) : new Vec3(0.0, 1.0, 0.0);
                           double sz = h.size;
                           Vec3 a = h.anchor.subtract(t1.scale(sz)).subtract(t2.scale(sz));
                           Vec3 b = h.anchor.add(t1.scale(sz)).subtract(t2.scale(sz));
                           Vec3 c = h.anchor.add(t1.scale(sz)).add(t2.scale(sz));
                           Vec3 d = h.anchor.subtract(t1.scale(sz)).add(t2.scale(sz));
                           quadN(vc, mat, light, tint, a, b, c, d, (float)n.x, (float)n.y, (float)n.z);
                        }
                     }
                  }
               }

               if (!clouds.isEmpty()) {
                  Camera camera = event.getCamera();
                  Vector3f L = camera.getLeftVector();
                  Vector3f U = camera.getUpVector();

                  for (BloodDecalManager.BloodCloud cl : clouds) {
                     if (!(cam.distanceToSqr(cl.x, cl.y, cl.z) > maxD2)) {
                        float t = (float)(now - cl.created) / 110.0F;
                        float alpha = t < 0.12F ? 0.5F * (t / 0.12F) : 0.5F * (1.0F - (t - 0.12F) / 0.88F);
                        if (!(alpha <= 0.02F)) {
                           float[] tint = isRed(cl.bloodColor)
                              ? new float[]{0.45F + 0.25F * t, 0.02F + 0.06F * t, 0.02F + 0.06F * t, alpha}
                              : new float[]{0.55F + 0.25F * t, 0.55F + 0.25F * t, 0.55F + 0.25F * t, alpha};
                           double px = cl.x - cl.vx * (1.0F - partial);
                           double py = cl.y - cl.vy * (1.0F - partial);
                           double pz = cl.z - cl.vz * (1.0F - partial);
                           int light = LevelRenderer.getLightColor(level, BlockPos.containing(px, py, pz));
                           VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(recolored(cloudTex[cl.variant], cl.bloodColor)));
                           float hs = cl.size;
                           Vec3 ctr = new Vec3(px, py, pz);
                           Vec3 lv = new Vec3(L.x * hs, L.y * hs, L.z * hs);
                           Vec3 uv = new Vec3(U.x * hs, U.y * hs, U.z * hs);
                           quad(
                              vc,
                              mat,
                              light,
                              tint,
                              ctr.add(lv).add(uv),
                              ctr.subtract(lv).add(uv),
                              ctr.subtract(lv).subtract(uv),
                              ctr.add(lv).subtract(uv),
                              0.0F,
                              1.0F,
                              0.0F
                           );
                        }
                     }
                  }
               }

               if (!waterStains.isEmpty()) {
                  for (BloodDecalManager.WaterStain s : waterStains) {
                     if (!(cam.distanceToSqr(s.x, s.y, s.z) > maxD2)) {
                        float a = Math.min(0.55F, s.intensity * 0.55F);
                        if (!(a <= 0.02F)) {
                           float[] tint = new float[]{0.55F, 0.02F, 0.02F, a};
                           int light = LevelRenderer.getLightColor(level, BlockPos.containing(s.x, s.y + 0.5, s.z));
                           VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(cloudTex[0]));
                           float r = s.radius;
                           quad(
                              vc,
                              mat,
                              light,
                              tint,
                              new Vec3(s.x - r, s.y, s.z - r),
                              new Vec3(s.x + r, s.y, s.z - r),
                              new Vec3(s.x + r, s.y, s.z + r),
                              new Vec3(s.x - r, s.y, s.z + r),
                              0.0F,
                              1.0F,
                              0.0F
                           );
                        }
                     }
                  }
               }

               ps.popPose();
               buffer.endBatch();
            }
         }
      }
   }

   private static long lifeAdjusted(long age) {
      return (long)((float)age / Math.max(0.1F, BloodVisuals.bloodLifetime()));
   }

   private static long lifeTicks(long base) {
      return (long)((float)base * Math.max(0.1F, BloodVisuals.bloodLifetime()));
   }

   private static void quad(VertexConsumer vc, Matrix4f mat, int light, float[] tint, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float nx, float ny, float nz) {
      vtx(vc, mat, a, 0.0F, 0.0F, tint, light, nx, ny, nz);
      vtx(vc, mat, b, 1.0F, 0.0F, tint, light, nx, ny, nz);
      vtx(vc, mat, c, 1.0F, 1.0F, tint, light, nx, ny, nz);
      vtx(vc, mat, d, 0.0F, 1.0F, tint, light, nx, ny, nz);
   }

   private static void vtx(VertexConsumer vc, Matrix4f mat, Vec3 p, float u, float v, float[] tint, int light, float nx, float ny, float nz) {
      vc.addVertex(mat, (float)p.x, (float)p.y, (float)p.z)
         .setColor(tint[0], tint[1], tint[2], tint[3])
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 1.0F, 0.0F);
   }

   private static void quadN(VertexConsumer vc, Matrix4f mat, int light, float[] tint, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float nx, float ny, float nz) {
      vtxN(vc, mat, a, 0.0F, 0.0F, tint, light, nx, ny, nz);
      vtxN(vc, mat, b, 1.0F, 0.0F, tint, light, nx, ny, nz);
      vtxN(vc, mat, c, 1.0F, 1.0F, tint, light, nx, ny, nz);
      vtxN(vc, mat, d, 0.0F, 1.0F, tint, light, nx, ny, nz);
   }

   private static void vtxN(VertexConsumer vc, Matrix4f mat, Vec3 p, float u, float v, float[] tint, int light, float nx, float ny, float nz) {
      vc.addVertex(mat, (float)p.x, (float)p.y, (float)p.z)
         .setColor(tint[0], tint[1], tint[2], tint[3])
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(nx, ny, nz);
   }

   private static ResourceLocation holeTexFor(int variant) {
      String cfg = (String)BloodConfig.CLIENT.bulletHoleTexture.get();
      if (!cfg.equals(lastHoleTexCfg)) {
         lastHoleTexCfg = cfg;
         resolvedHoleTex = null;
         String s = cfg.trim();
         if (!s.isEmpty()) {
            ResourceLocation rl = ResourceLocation.tryParse(s);
            if (rl != null && (BulletHoleTextures.isReady(rl) || Minecraft.getInstance().getResourceManager().getResource(rl).isPresent())) {
               resolvedHoleTex = rl;
            }
         }
      }

      return resolvedHoleTex != null ? resolvedHoleTex : holeTex[variant];
   }

   private static void ensureTextures() {
      if (holeTex == null) {
         holeTex = new ResourceLocation[8];
         cloudTex = new ResourceLocation[8];

         for (int i = 0; i < 8; i++) {
            holeTex[i] = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "decal/hole_" + i);
            register(holeTex[i], generateHole(8393191L + i * 49957L));
            cloudTex[i] = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "decal/cloud_" + i);
            register(cloudTex[i], generateCloud(49421L + i * 87383L));
         }
      }
   }

   private static NativeImage generateCloud(long seed) {
      int S = 12;
      NativeImage img = blank(12, 12);
      Random rng = new Random(seed);
      int lobes = 3 + rng.nextInt(2);
      float[][] b = new float[lobes][3];
      b[0] = new float[]{6.0F, 6.0F, 3.6F + rng.nextFloat()};

      for (int i = 1; i < lobes; i++) {
         double ang = rng.nextDouble() * 2.0 * Math.PI;
         double dist = 1.5 + rng.nextDouble() * 2.0;
         b[i] = new float[]{6.0F + (float)(Math.cos(ang) * dist), 6.0F + (float)(Math.sin(ang) * dist), 2.0F + rng.nextFloat() * 1.5F};
      }

      int[] steps = new int[]{0, 85, 153, 208};

      for (int y = 0; y < 12; y++) {
         for (int x = 0; x < 12; x++) {
            float m = 0.0F;

            for (float[] lobe : b) {
               float dx = x + 0.5F - lobe[0];
               float dy = y + 0.5F - lobe[1];
               m = Math.max(m, 1.0F - (float)Math.sqrt(dx * dx + dy * dy) / lobe[2]);
            }

            int st = m > 0.55F ? 3 : (m > 0.25F ? 2 : (m > 0.0F ? 1 : 0));
            if (st != 0) {
               int r = 180 + rng.nextInt(24);
               img.setPixelRGBA(x, y, abgr(steps[st], r, 5, 5));
            }
         }
      }

      return img;
   }

   private static NativeImage generateHole(long seed) {
      NativeImage img = blank(32, 32);
      Random rng = new Random(seed);
      float coreR = 5.5F + rng.nextFloat() * 1.5F;
      float craterR = coreR + 4.5F + rng.nextFloat() * 2.5F;

      for (int y = 0; y < 32; y++) {
         for (int x = 0; x < 32; x++) {
            double dx = x - 15.5;
            double dy = y - 15.5;
            double d = Math.sqrt(dx * dx + dy * dy);
            if (d <= coreR) {
               int n = rng.nextInt(10);
               img.setPixelRGBA(x, y, abgr(216, 28 + n, 22 + n, 20 + n));
            } else if (d <= craterR) {
               float t = (float)((d - coreR) / (craterR - coreR));
               int a = (int)(192.0F * (1.0F - t));
               int g = 74 + rng.nextInt(42);
               img.setPixelRGBA(x, y, abgr(a, g, g, g));
            }
         }
      }

      int cracks = 3 + rng.nextInt(3);

      for (int c = 0; c < cracks; c++) {
         double ang = rng.nextDouble() * 2.0 * Math.PI;
         double len = craterR + 2.0F + rng.nextDouble() * 4.0;

         for (double r = coreR; r < len; r += 0.7) {
            int x = 16 + (int)(Math.cos(ang) * r);
            int y = 16 + (int)(Math.sin(ang) * r);
            if (x >= 0 && x <= 31 && y >= 0 && y <= 31) {
               int a = (int)(160.0 * Math.max(0.0, 1.0 - r / len));
               img.setPixelRGBA(x, y, abgr(a, 24, 24, 24));
            }
         }
      }

      return img;
   }

   private static void register(ResourceLocation loc, NativeImage img) {
      Minecraft.getInstance().getTextureManager().register(loc, new DynamicTexture(img));
   }

   private static NativeImage blank(int w, int h) {
      NativeImage img = new NativeImage(Format.RGBA, w, h, false);

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            img.setPixelRGBA(x, y, 0);
         }
      }

      return img;
   }

   private static int abgr(int a, int r, int g, int b) {
      return BloodColors.abgr(a, r, g, b);
   }

   static boolean isRed(float[] c) {
      return c == null || c[0] == 1.0F && c[1] == 0.0F && c[2] == 0.0F;
   }

   private static ResourceLocation recolored(ResourceLocation base, float[] c) {
      if (isRed(c)) {
         return base;
      }

      String key = base + "#" + (int)(c[0] * 255.0F) + "," + (int)(c[1] * 255.0F) + "," + (int)(c[2] * 255.0F);
      ResourceLocation cached = RECOLOR_CACHE.get(key);
      if (cached != null) {
         return cached;
      }

      TextureManager tm = Minecraft.getInstance().getTextureManager();
      if (tm.getTexture(base) instanceof DynamicTexture dt && dt.getPixels() != null) {
         NativeImage src = dt.getPixels();
         NativeImage dst = new NativeImage(Format.RGBA, src.getWidth(), src.getHeight(), false);

         for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
               int col = src.getPixelRGBA(x, y);
               int a = col >>> 24 & 0xFF;
               if (a == 0) {
                  dst.setPixelRGBA(x, y, 0);
               } else {
                  int b = col >> 16 & 0xFF;
                  int g = col >> 8 & 0xFF;
                  int r = col & 0xFF;
                  int lum = Math.max(r, Math.max(g, b));
                  dst.setPixelRGBA(
                     x, y, abgr(a, Math.min(255, Math.round(lum * c[0])), Math.min(255, Math.round(lum * c[1])), Math.min(255, Math.round(lum * c[2])))
                  );
               }
            }
         }

         ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "decal/recolor_" + recolorCounter++);
         register(rl, dst);
         RECOLOR_CACHE.put(key, rl);
         return rl;
      } else {
         return base;
      }
   }

   static void cleanWorldDecals(Vec3 at, double radius) {
   }

   private static class BloodCloud {
      double x;
      double y;
      double z;
      double vx;
      double vy;
      double vz;
      float size;
      long created;
      int variant;
      float[] bloodColor = BloodDecalManager.RED_COLOR;
   }

   private static class BulletHole {
      BlockPos block;
      Vec3 anchor;
      Direction face;
      float size;
      int variant;
      long created;
      float[] tint = new float[]{0.72F, 0.72F, 0.74F};
   }

   private static class WaterStain {
      double x;
      double y;
      double z;
      float radius;
      float intensity;
      long lastFed;
   }
}
