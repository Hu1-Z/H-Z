package dev.rilith.swinginglanterns.client.render;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraWallLanterns;
import dev.rilith.swinginglanterns.client.util.ClientWallLanterns;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.physics.LanternExplosionBurstQueue;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ProjectileImpactHooks {
   private static final float MIN_EXPLOSION_POWER = 1.0F;
   private static final double EXPLOSION_RADIUS_PER_POWER = 2.0;
   private static final double EXPLOSION_SPEED_PER_POWER = 0.8;
   private static final double EXPLOSION_RADIUS_BASE = 0.6;
   private static final double EXPLOSION_SPEED_BASE = 0.5;
   private static final double EXPLOSION_MAX_RADIUS = 8.0;

   private ProjectileImpactHooks() {
   }

   public static void trackProjectileCollision(Projectile projectile, HitResult hitResult) {
      if (projectile != null && hitResult != null) {
         if (projectile instanceof AbstractArrow) {
            Vec3 velocity = projectile.getDeltaMovement();
            double speedSq = velocity.x * velocity.x + velocity.y * velocity.y + velocity.z * velocity.z;
            if (speedSq < 4.0E-4) {
               return;
            }
         }

         Level world = projectile.getCommandSenderWorld();
         if (world != null) {
            if (!world.isClientSide()) {
               Minecraft client = Minecraft.getInstance();
               Level clientLevel = client == null ? null : client.level;
               if (clientLevel == null || clientLevel.dimension() != world.dimension()) {
                  return;
               }

               world = clientLevel;
            }

            if (hitResult instanceof BlockHitResult blockHitResult) {
               ProjectileImpactHooks.ResolvedTarget target = resolveTarget(world, blockHitResult.getBlockPos());
               if (target != null) {
                  Vec3 velocity = projectile.getDeltaMovement();
                  float dirX = 0.0F;
                  float dirZ = 0.0F;
                  float horizontalSpeed = (float)Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                  if (horizontalSpeed > 1.0E-4F) {
                     float inv = 1.0F / horizontalSpeed;
                     dirX = (float)(velocity.x * inv);
                     dirZ = (float)(velocity.z * inv);
                  }

                  if (dirX * dirX + dirZ * dirZ < 1.0E-4F) {
                     float normalX = blockHitResult.getDirection().getStepX();
                     float normalZ = blockHitResult.getDirection().getStepZ();
                     float normalLenSq = normalX * normalX + normalZ * normalZ;
                     if (normalLenSq > 1.0E-4F) {
                        float inv = Mth.invSqrt(normalLenSq);
                        dirX = -normalX * inv;
                        dirZ = -normalZ * inv;
                     }
                  }

                  if (dirX * dirX + dirZ * dirZ < 1.0E-4F) {
                     double dx = target.lanternPos().getX() + 0.5 - projectile.getX();
                     double dz = target.lanternPos().getZ() + 0.5 - projectile.getZ();
                     float lenSq = (float)(dx * dx + dz * dz);
                     if (lenSq > 1.0E-4F) {
                        float inv = Mth.invSqrt(lenSq);
                        dirX = (float)(dx * inv);
                        dirZ = (float)(dz * inv);
                     }
                  }

                  if (dirX * dirX + dirZ * dirZ < 1.0E-4F) {
                     float yawRad = projectile.getYRot() * (float) (Math.PI / 180.0);
                     dirX = -Mth.sin(yawRad);
                     dirZ = Mth.cos(yawRad);
                  }

                  if (!(dirX * dirX + dirZ * dirZ < 1.0E-4F)) {
                     Vec3 hitPos = blockHitResult.getLocation();
                     ProjectileImpactTracker.recordImpact(
                        world,
                        target.lanternPos(),
                        velocity.x,
                        velocity.y,
                        velocity.z,
                        dirX,
                        dirZ,
                        hitPos.x,
                        hitPos.y,
                        hitPos.z,
                        target.offsetX(),
                        target.offsetY(),
                        target.offsetZ(),
                        target.linkIndex(),
                        projectile.getId(),
                        world.getGameTime()
                     );
                  }
               }
            }
         }
      }
   }

   public static void applyExplosionBurst(Level world, double x, double y, double z, float power) {
      if (diagnosticsEnabled()) {
         SwingingLanterns.LOGGER
            .info("[SL-BOTTO] esplosione potenza={} a ({}, {}, {}) soglia={} attivo={}", new Object[]{power, x, y, z, 1.0F, isExplosionBurstEnabled()});
      }

      if (world != null && world.isClientSide() && Float.isFinite(power) && !(power < 1.0F) && isExplosionBurstEnabled()) {
         double burstRadius = Math.min((0.6 + 2.0 * power) * burstRadiusScale(), 8.0);
         double burstSpeed = (0.5 + 0.8 * power) * burstForceScale();
         LanternExplosionBurstQueue.record(x, y, z, burstRadius, burstSpeed, world.getGameTime());
         applyRadialBurst(world, x, y, z, burstRadius, burstSpeed, -1);
      }
   }

   private static boolean diagnosticsEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg != null && cfg.debugOverlayKeybindEnabled;
   }

   public static void reportExplosionPacket(String stage) {
      if (diagnosticsEnabled()) {
         SwingingLanterns.LOGGER.info("[SL-BOTTO] pacchetto: {}", stage);
      }
   }

   private static boolean isExplosionBurstEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null || cfg.physicsEnabled && cfg.physicsExplosionBurstEnabled;
   }

   private static double burstForceScale() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null ? 1.0 : clampBurstScale(cfg.physicsExplosionBurstForce);
   }

   private static double burstRadiusScale() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null ? 1.0 : clampBurstScale(cfg.physicsExplosionBurstRadius);
   }

   private static double clampBurstScale(float value) {
      return !Float.isFinite(value) ? 1.0 : Math.max(0.0F, Math.min(3.0F, value));
   }

   public static void applyRadialBurst(Level world, double burstX, double burstY, double burstZ, double burstRadius, double burstSpeed, int sourceEntityId) {
      int radius = (int)Math.ceil(burstRadius);
      int centerX = (int)Math.floor(burstX);
      int centerY = (int)Math.floor(burstY);
      int centerZ = (int)Math.floor(burstZ);
      MutableBlockPos cursor = new MutableBlockPos();
      long worldTime = world.getGameTime();

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dy = -radius; dy <= radius; dy++) {
            for (int dz = -radius; dz <= radius; dz++) {
               cursor.set(centerX + dx, centerY + dy, centerZ + dz);
               BlockState state = world.getBlockState(cursor);
               if (LanternChainHelper.isSupportedHangingLantern(state)
                  || AuroraWallLanterns.isDriven(state)
                  || ClientWallLanterns.isDriven(state)
                  || AddonBodies.isDriven(state)) {
                  double lanternX = cursor.getX() + 0.5;
                  double lanternY = cursor.getY() + 0.5;
                  double lanternZ = cursor.getZ() + 0.5;
                  double offsetX = lanternX - burstX;
                  double offsetY = lanternY - burstY;
                  double offsetZ = lanternZ - burstZ;
                  double distance = Math.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ);
                  double speed = LanternExplosionBurstQueue.speedAt(distance, burstRadius, burstSpeed);
                  if (!(speed <= 0.0)) {
                     double directionX = 1.0;
                     double directionY = 0.0;
                     double directionZ = 0.0;
                     if (distance > 1.0E-4) {
                        double inverse = 1.0 / distance;
                        directionX = offsetX * inverse;
                        directionY = offsetY * inverse;
                        directionZ = offsetZ * inverse;
                     }

                     float horizontal = (float)Math.sqrt(directionX * directionX + directionZ * directionZ);
                     float fallbackX = 1.0F;
                     float fallbackZ = 0.0F;
                     if (horizontal > 1.0E-4F) {
                        fallbackX = (float)(directionX / horizontal);
                        fallbackZ = (float)(directionZ / horizontal);
                     }

                     ProjectileImpactTracker.recordImpact(
                        world,
                        cursor.immutable(),
                        directionX * speed,
                        directionY * speed,
                        directionZ * speed,
                        fallbackX,
                        fallbackZ,
                        lanternX,
                        lanternY,
                        lanternZ,
                        0,
                        0,
                        0,
                        -1,
                        sourceEntityId,
                        worldTime
                     );
                  }
               }
            }
         }
      }
   }

   private static ProjectileImpactHooks.ResolvedTarget resolveTarget(Level world, BlockPos hitPos) {
      BlockState hitState = world.getBlockState(hitPos);
      if (!LanternChainHelper.isSupportedHangingLantern(hitState)
         && !AuroraWallLanterns.isDriven(hitState)
         && !ClientWallLanterns.isDriven(hitState)
         && !AddonBodies.isDriven(hitState)) {
         if (!LanternChainHelper.isVerticalChain(hitState)) {
            return null;
         }

         MutableBlockPos cursor = hitPos.mutable();

         for (int i = 0; i < 32; i++) {
            cursor.move(Direction.DOWN);
            BlockState belowState = world.getBlockState(cursor);
            if (!LanternChainHelper.isVerticalChain(belowState)) {
               if (!LanternChainHelper.isSupportedHangingLantern(belowState)) {
                  return null;
               }

               BlockPos lanternPos = cursor.immutable();
               int offsetX = hitPos.getX() - lanternPos.getX();
               int offsetY = hitPos.getY() - lanternPos.getY();
               int offsetZ = hitPos.getZ() - lanternPos.getZ();
               return new ProjectileImpactHooks.ResolvedTarget(lanternPos, offsetX, offsetY, offsetZ, Math.max(0, offsetY - 1));
            }
         }

         return null;
      } else {
         return new ProjectileImpactHooks.ResolvedTarget(hitPos.immutable(), 0, 0, 0, -1);
      }
   }

   private record ResolvedTarget(BlockPos lanternPos, int offsetX, int offsetY, int offsetZ, int linkIndex) {
   }
}
