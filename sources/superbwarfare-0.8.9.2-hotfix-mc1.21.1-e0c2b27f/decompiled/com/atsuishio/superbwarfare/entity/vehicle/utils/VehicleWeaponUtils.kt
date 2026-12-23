package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity
import com.atsuishio.superbwarfare.entity.projectile.SmokeDecoyEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.RangeTool
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector4d

public object VehicleWeaponUtils {
   @JvmStatic
   public fun adjustTurretAngle(vehicle: VehicleEntity) {
      if (!vehicle.isWreck) {
         val driver: Entity = vehicle.getNthEntity(vehicle.turretControllerIndex)
         val pos: Vec3 = vehicle.barrelPosition
         if (driver != null && pos != null) {
            val aimPos: Vec3 = vehicle.getBoundingBox().getCenter().add(driver.getViewVector(1.0F).scale(512.0))
            val worldPosition: Vector4d = VehicleVecUtils.transformPosition(vehicle.getTurretTransform(1.0F), pos.x, pos.y, pos.z)
            val aimVec: Vec3 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z).vectorTo(aimPos)
            turretAutoAimFromVector(vehicle, aimVec)
         }
      }
   }

   @JvmStatic
   public fun turretAutoAimFromVector(vehicle: VehicleEntity, shootVec: Vec3) {
      if (!vehicle.isWreck) {
         var ySpeed: Float = vehicle.turretTurnYSpeed
         var xSpeed: Float = vehicle.turretTurnXSpeed
         val barrelVector: Vec3 = vehicle.getBarrelVector(1.0F)
         val diffY: Float = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(shootVec) + VehicleVecUtils.getYRotFromVector(barrelVector))
         val diffX: Float = (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(shootVec) + VehicleVecUtils.getXRotFromVector(barrelVector))
         if (vehicle.getEntityData().get(VehicleEntity.TURRET_DAMAGED) as java.lang.Boolean) {
            ySpeed *= 0.2F
            xSpeed *= 0.2F
         }

         val min: Float = -ySpeed
         vehicle.turretXRot = Mth.clamp(
            vehicle.turretXRot + Mth.clamp(0.75F * diffX, -xSpeed, xSpeed),
            -vehicle.turretMaxPitch + vehicle.customTurretMaxPitch,
            -vehicle.turretMinPitch - vehicle.customTurretMinPitch
         )
         vehicle.turretYRot = Mth.clamp(vehicle.turretYRot - Mth.clamp(1.0F * diffY, min, ySpeed), -vehicle.turretMaxYaw, -vehicle.turretMinYaw)
         vehicle.turretTurnSound(vehicle.turretXRot - vehicle.turretXRotO, vehicle.turretYRot - vehicle.turretYRotO, 0.95F)
         vehicle.turretYRotLock = Mth.clamp(-1.0F * diffY, min, ySpeed)
      }
   }

   @JvmStatic
   public fun turretAutoAimFromUuid(vehicle: VehicleEntity, uuid: String?, pLiving: LivingEntity) {
      if (!vehicle.isWreck) {
         val var10000: Level = vehicle.level()
         val var9: Entity = EntityFindUtil.findEntity(var10000, uuid)
         if (var9 != null) {
            var target: Entity = var9
            if (var9.getVehicle() != null) {
               val var10: Entity = var9.getVehicle()
               target = var10
            }

            val targetPos: Vec3 = target.getBoundingBox().getCenter()
            var targetVel: Vec3 = target.getDeltaMovement()
            if (target is LivingEntity) {
               targetVel = targetVel.add(0.0, (target as LivingEntity).getAttributeValue(Attributes.GRAVITY), 0.0)
            }

            if (target is Player) {
               targetVel = targetVel.multiply(2.0, 1.0, 2.0)
            }

            val var11: Vec3 = vehicle.getShootPos(pLiving as Entity, 1.0F)
               .subtract(vehicle.getShootVec(pLiving as Entity, 1.0F).scale(vehicle.getShootPos(pLiving as Entity, 1.0F).distanceTo(pLiving.position())))
               vehicle.turretAutoAimFromVector(
               RangeTool.calculateFiringSolution(
                  var11,
                  targetPos,
                  targetVel,
                  (double)vehicle.getProjectileVelocity(pLiving as Entity),
                  (double)vehicle.getProjectileGravity(pLiving as Entity)
               )
            )
         }
      }
   }

   @JvmStatic
   public fun releaseSmokeDecoy(vehicle: VehicleEntity, vec3: Vec3) {
      if (vehicle.decoyInputDown) {
         if (vehicle.decoyCount > 0) {
            repeat(7) { i ->
               val var10002: Level = vehicle.level()
               val smokeDecoyEntity: SmokeDecoyEntity = SmokeDecoyEntity(var10002)
               smokeDecoyEntity.setPos(vehicle.getX(), vehicle.getY() + (double)vehicle.getBbHeight(), vehicle.getZ())
               val var10001: Entity = vehicle
               val var5: Vec3 = vec3.yRot((-78.75F + 22.5F * (float)i) * (float) (Math.PI / 180.0))
               smokeDecoyEntity.decoyShoot(var10001, var5, 4.0F, 8.0F)
               smokeDecoyEntity.getDeltaMovement().add(vehicle.getDeltaMovement())
               vehicle.level().addFreshEntity(smokeDecoyEntity)
            }

            vehicle.level().playSound(null, vehicle, ModSounds.DECOY_RELEASE.get() as SoundEvent, vehicle.getSoundSource(), 1.0F, 1.0F)
            vehicle.decoyCount = vehicle.decoyCount + -1
            if (vehicle.decoyCount == 0) {
               vehicle.decoyReloadCoolDown = vehicle.getDecoyReloadTime()
            }
         }

         vehicle.decoyInputDown = false
      }
   }

   @JvmStatic
   public fun releaseDecoy(vehicle: VehicleEntity) {
      if (vehicle.decoyInputDown) {
         if (vehicle.decoyCount > 0) {
            val transform: Matrix4d = vehicle.getVehicleTransform(1.0F)
            val worldPositionO: Vector4d = VehicleVecUtils.transformPosition(transform, 0.0, 0.0, 0.0)
            val worldPosition: Vector4d = VehicleVecUtils.transformPosition(transform, 1.0, -0.2, 0.6)
            val worldPosition2: Vector4d = VehicleVecUtils.transformPosition(transform, -1.0, -0.2, 0.6)
            val shootVecO: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
            val shootVec1: Vec3 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
            val shootVec2: Vec3 = Vec3(worldPosition2.x, worldPosition2.y, worldPosition2.z)
            var var10001: Vec3 = shootVecO.vectorTo(shootVec1).normalize()
            shootDecoy(vehicle, var10001)
            var10001 = shootVecO.vectorTo(shootVec2).normalize()
            shootDecoy(vehicle, var10001)
            vehicle.decoyCount = vehicle.decoyCount + -1
            if (vehicle.decoyCount == 0) {
               vehicle.decoyReloadCoolDown = vehicle.getDecoyReloadTime()
            }
         }

         vehicle.decoyInputDown = false
      }
   }

   @JvmStatic
   public fun shootDecoy(vehicle: VehicleEntity, shootVec: Vec3) {
      val var10002: Level = vehicle.level()
      val flareDecoyEntity: FlareDecoyEntity = FlareDecoyEntity(var10002)
      flareDecoyEntity.setPos(
         vehicle.getX() + vehicle.getDeltaMovement().x, vehicle.getY() + 0.5 + vehicle.getDeltaMovement().y, vehicle.getZ() + vehicle.getDeltaMovement().z
      )
      flareDecoyEntity.decoyShoot(vehicle, shootVec, (float)(vehicle.getDeltaMovement().length() * (double)0.3F + 0.7), 8.0F)
      vehicle.level().addFreshEntity(flareDecoyEntity)
      vehicle.level().playSound(null, vehicle, ModSounds.DECOY_RELEASE.get() as SoundEvent, vehicle.getSoundSource(), 3.0F, 1.0F)
   }

   @JvmStatic
   public fun reloadDecoy(vehicle: VehicleEntity) {
      if (vehicle.hasSmokeDecoy()) {
         vehicle.decoyCount = 1
         if (!vehicle.hasCreativeAmmoBoxCached()) {
            val var10000: Entity = vehicle
            val var10001: Any = ModItems.VEHICLE_SMOKE_AMMO.get()
            InventoryTool.consumeItem(var10000, var10001 as Item, 1)
         }
      } else if (vehicle.hasCreativeAmmoBoxCached()) {
         vehicle.decoyCount = vehicle.computed().decoyMagazineSize
      } else {
         val decoyMagazineCount: Int = RangesKt.coerceAtMost(vehicle.decoyItemCount, vehicle.computed().decoyMagazineSize)
         vehicle.decoyCount = vehicle.decoyCount + decoyMagazineCount
         val var2: Entity = vehicle
         val var3: Any = ModItems.FLYING_FLARE_AMMO.get()
         InventoryTool.consumeItem(var2, var3 as Item, decoyMagazineCount)
      }

      vehicle.level().playSound(null, vehicle, ModSounds.DECOY_RELOAD.get() as SoundEvent, vehicle.getSoundSource(), 2.0F, 1.0F)
   }

   @JvmStatic
   public fun passengerWeaponAutoAimFormUuid(vehicle: VehicleEntity, uuid: String?, pLiving: LivingEntity) {
      val var10000: Level = vehicle.level()
      var target: Entity = EntityFindUtil.findEntity(var10000, uuid)
      if (target != null) {
         if (target.getVehicle() != null) {
            target = target.getVehicle()
         }

         val targetPos: Vec3 = target.getBoundingBox().getCenter()
         var targetVel: Vec3 = target.getDeltaMovement()
         if (target is LivingEntity) {
            targetVel = targetVel.add(0.0, (target as LivingEntity).getAttributeValue(Attributes.GRAVITY), 0.0)
         }

         if (target is Player) {
            targetVel = targetVel.multiply(2.0, 1.0, 2.0)
         }

         val var9: Vec3 = vehicle.getShootPos(pLiving as Entity, 1.0F)
            .subtract(vehicle.getShootVec(pLiving as Entity, 1.0F).scale(vehicle.getShootPos(pLiving as Entity, 1.0F).distanceTo(pLiving.position())))
            passengerWeaponAutoAimFormVector(
            vehicle,
            RangeTool.calculateFiringSolution(
               var9, targetPos, targetVel, (double)vehicle.getProjectileVelocity(pLiving as Entity), (double)vehicle.getProjectileGravity(pLiving as Entity)
            )
         )
      }
   }

   @JvmStatic
   public fun passengerWeaponAutoAimFormVector(vehicle: VehicleEntity, shootVec: Vec3) {
      val ySpeed: Float = vehicle.passengerWeaponYSpeed
      val xSpeed: Float = vehicle.passengerWeaponXSpeed
      val diffY: Float = (float)Mth.wrapDegrees(
         -VehicleVecUtils.getYRotFromVector(shootVec) + VehicleVecUtils.getYRotFromVector(vehicle.getPassengerWeaponStationVector(1.0F))
      )
      vehicle.gunXRot = Mth.clamp(
         vehicle.gunXRot
            + Mth.clamp(
               (float)Mth.wrapDegrees(
                  -VehicleVecUtils.getXRotFromVector(shootVec) + VehicleVecUtils.getXRotFromVector(vehicle.getPassengerWeaponStationVector(1.0F))
               ),
               -xSpeed,
               xSpeed
            ),
         -vehicle.passengerWeaponMaxPitch,
         -vehicle.passengerWeaponMinPitch
      )
      vehicle.gunYRot = Mth.clamp(vehicle.gunYRot - Mth.clamp(diffY, -ySpeed, ySpeed), -vehicle.passengerWeaponMaxYaw, -vehicle.passengerWeaponMinYaw)
      vehicle.turretTurnSound(vehicle.gunXRot - vehicle.gunXRotO, vehicle.gunYRot - vehicle.gunYRotO, 0.95F)
   }

   @JvmStatic
   public fun adjustWeaponControllerAngle(vehicle: VehicleEntity) {
      val entity: Entity = vehicle.getNthEntity(vehicle.passengerWeaponStationControllerIndex)
      val pos: Vec3 = vehicle.passengerWeaponStationBarrelPosition
      if (entity != null && pos != null) {
         val aimPos: Vec3 = vehicle.getBoundingBox().getCenter().add(entity.getViewVector(1.0F).scale(512.0))
         val worldPosition: Vector4d = VehicleVecUtils.transformPosition(vehicle.getGunTransform(1.0F), pos.x, pos.y, pos.z)
         val aimVec: Vec3 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z).vectorTo(aimPos)
         passengerWeaponAutoAimFormVector(vehicle, aimVec)
      }

      if (entity == null) {
         vehicle.gunYRot = vehicle.gunYRot + vehicle.turretYRotLock
      }
   }
}
