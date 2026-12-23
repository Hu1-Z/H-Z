package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {
   @Inject(
      method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;",
      at = @At("TAIL"),
      cancellable = true
   )
   private static void getEntityHitResult(
      Level pLevel,
      Entity pProjectile,
      Vec3 pStartVec,
      Vec3 pEndVec,
      AABB pBoundingBox,
      Predicate<Entity> pFilter,
      float pInflationAmount,
      CallbackInfoReturnable<EntityHitResult> cir
   ) {
      EntityHitResult vanillaResult = (EntityHitResult)cir.getReturnValue();
      double pDistance = pStartVec.distanceToSqr(pEndVec);
      Vector3d startVec = OBB.vec3ToVector3d(pStartVec);
      Vector3d endVec = OBB.vec3ToVector3d(pEndVec);
      EntityHitResult bestHit = null;
      double bestDistanceSqr = Double.MAX_VALUE;
      OBB.Part bestPart = null;
      boolean vanillaHitCollisionObbVehicle = false;

      for (Entity entity : pLevel.getEntities(pProjectile, pBoundingBox.inflate(8.0), pFilter)) {
         if (entity instanceof OBBEntity obbEntity && !obbEntity.enableAABB()) {
            boolean isCollisionObbVehicle = entity instanceof VehicleEntity vehicle && vehicle.getCollisionOBB() != null;
            if (!(pProjectile instanceof Projectile projectile) || projectile.getOwner() != entity && !entity.getPassengers().contains(projectile.getOwner())) {
               for (OBB obb : obbEntity.getOBBs()) {
                  if (obb.part != OBB.Part.COLLISION) {
                     obb = obb.inflate(entity.getPickRadius() * 2.0F);
                     Optional<Vector3d> optional = obb.clip(startVec, endVec);
                     if (obb.contains(pStartVec)) {
                        if (pDistance >= 0.0) {
                           EntityHitResult hitResult = new EntityHitResult(entity, OBB.vector3dToVec3(optional.orElse(startVec)));
                           OBBHitter acc = OBBHitter.getInstance(pProjectile);
                           acc.sbw$setCurrentHitPart(obb.part);
                           cir.setReturnValue(hitResult);
                           if (pLevel instanceof ServerLevel serverLevel
                              && pProjectile.getDeltaMovement().lengthSqr() > 0.01
                              && pProjectile instanceof Projectile) {
                              Vec3 hitPos = hitResult.getLocation();
                              pLevel.playSound(null, BlockPos.containing(hitPos), (SoundEvent)ModSounds.HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                              ParticleTool.sendParticle(
                                 serverLevel, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.2, false
                              );
                              ParticleTool.sendParticle(serverLevel, ParticleTypes.SMOKE, hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.01, false);
                           }

                           return;
                        }
                     } else if (optional.isPresent()) {
                        Vector3d vec = new Vector3d((Vector3dc)optional.get());
                        double d1 = pStartVec.distanceToSqr(OBB.vector3dToVec3(vec));
                        if ((d1 < pDistance || pDistance == 0.0) && d1 < bestDistanceSqr) {
                           bestDistanceSqr = d1;
                           bestHit = new EntityHitResult(entity, OBB.vector3dToVec3(vec));
                           bestPart = obb.part;
                        }
                     }
                  }
               }

               if (isCollisionObbVehicle && vanillaResult != null && vanillaResult.getEntity() == entity) {
                  vanillaHitCollisionObbVehicle = true;
               }
            }
         }
      }

      if (bestHit != null) {
         OBBHitter acc = OBBHitter.getInstance(pProjectile);
         acc.sbw$setCurrentHitPart(bestPart);
         cir.setReturnValue(bestHit);
         if (pLevel instanceof ServerLevel serverLevel && pProjectile.getDeltaMovement().lengthSqr() > 0.01 && pProjectile instanceof Projectile) {
            Vec3 hitPos = bestHit.getLocation();
            pLevel.playSound(null, BlockPos.containing(hitPos), (SoundEvent)ModSounds.HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            ParticleTool.sendParticle(
               serverLevel, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.2, false
            );
            ParticleTool.sendParticle(serverLevel, ParticleTypes.SMOKE, hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.01, false);
         }
      } else {
         if (vanillaHitCollisionObbVehicle) {
            cir.setReturnValue(null);
         }
      }
   }

   @Inject(
      method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
      at = @At("TAIL"),
      cancellable = true
   )
   private static void getEntityHitResult(
      Entity pShooter,
      Vec3 pStartVec,
      Vec3 pEndVec,
      AABB pBoundingBox,
      Predicate<Entity> pFilter,
      double pDistance,
      CallbackInfoReturnable<EntityHitResult> cir
   ) {
      EntityHitResult vanillaResult = (EntityHitResult)cir.getReturnValue();
      Level level = pShooter.level();
      List<Entity> entities = level.getEntities(pShooter, pBoundingBox.inflate(8.0), pFilter);
      Vector3d startVec = OBB.vec3ToVector3d(pStartVec);
      Vector3d endVec = OBB.vec3ToVector3d(pEndVec);
      EntityHitResult bestHit = null;
      double bestDistanceSqr = Double.MAX_VALUE;
      boolean vanillaHitCollisionObbVehicle = false;

      for (Entity entity : entities) {
         if (entity instanceof OBBEntity obbEntity && !obbEntity.enableAABB()) {
            boolean isCollisionObbVehicle = entity instanceof VehicleEntity vehicle && vehicle.getCollisionOBB() != null;
            if (!entity.getPassengers().contains(pShooter)) {
               for (OBB obb : obbEntity.getOBBs()) {
                  if (obb.part != OBB.Part.COLLISION) {
                     obb = obb.inflate(entity.getPickRadius() * 2.0F);
                     Optional<Vector3d> optional = obb.clip(startVec, endVec);
                     if (obb.contains(pStartVec)) {
                        if (pDistance >= 0.0) {
                           cir.setReturnValue(new EntityHitResult(entity, OBB.vector3dToVec3(optional.orElse(startVec))));
                           return;
                        }
                     } else if (optional.isPresent()) {
                        Vector3d vec = new Vector3d((Vector3dc)optional.get());
                        double d1 = pStartVec.distanceToSqr(OBB.vector3dToVec3(vec));
                        if ((d1 < pDistance || pDistance == 0.0) && d1 < bestDistanceSqr) {
                           if (entity.getRootVehicle() != pShooter.getRootVehicle() || entity.canRiderInteract()) {
                              bestDistanceSqr = d1;
                              bestHit = new EntityHitResult(entity, OBB.vector3dToVec3(vec));
                           } else if (pDistance == 0.0) {
                              bestDistanceSqr = d1;
                              bestHit = new EntityHitResult(entity, OBB.vector3dToVec3(vec));
                           }
                        }
                     }
                  }
               }

               if (isCollisionObbVehicle && vanillaResult != null && vanillaResult.getEntity() == entity) {
                  vanillaHitCollisionObbVehicle = true;
               }
            }
         }
      }

      if (bestHit != null) {
         cir.setReturnValue(bestHit);
      } else {
         if (vanillaHitCollisionObbVehicle) {
            cir.setReturnValue(null);
         }
      }
   }
}
