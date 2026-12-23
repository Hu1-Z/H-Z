package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond

@SourceDebugExtension(["SMAP\nVehicleDestroyUtils.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleDestroyUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleDestroyUtils\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,139:1\n1#2:140\n*E\n"])
public object VehicleDestroyUtils {
   @JvmStatic
   public fun destroy(vehicle: VehicleEntity) {
      val destroyInfo: DestroyInfo = vehicle.computed().destroyInfo
      if (vehicle.vehicleType != VehicleType.AIRPLANE && vehicle.vehicleType != VehicleType.HELICOPTER && vehicle.vehicleType != VehicleType.AIRSHIP) {
         if (destroyInfo.explodePassengers) {
            if (vehicle.crash && destroyInfo.crashPassengers) {
               crashPassengers(vehicle)
            } else {
               explodePassengers(vehicle)
            }
         }

         vehicleExplosion(vehicle, destroyInfo)
      }

      if (vehicle.hasTurret() && destroyInfo.sympatheticDetonation && Math.random() < destroyInfo.sympatheticDetonationChance) {
         vehicle.sympatheticDetonated = true
         var var10002: EntityType = (EntityType)ModEntities.TURRET_WRECK.get()
         var10002 = var10002
         val var10003: Level = vehicle.level()
         val turretWreckEntity: TurretWreckEntity = TurretWreckEntity(var10002, var10003)
         if (vehicle.turretPos != null) {
            var var10000: Vec3 = vehicle.turretPos
            var10000 = if (var10000 != null) vehicle.position().add(var10000) else null
            if (var10000 != null) {
               turretWreckEntity.setPos(var10000.x, var10000.y, var10000.z)
            }
         } else {
            turretWreckEntity.setPos(vehicle.getX(), vehicle.getEyeY(), vehicle.getZ())
         }

         val var12: Vec3 = vehicle.getUpVec(1.0F)
         val var10001: Vec3 = vehicle.getDeltaMovement()
         val var8: Vec3 = VectorToolKt.plus(var12, VectorToolKt.plus(var10001, Vec3(0.0, vehicle.computed().gravity, 0.0)))
         turretWreckEntity.setDeltaMovement(
            Vec3(var8.x, var8.y, var8.z)
               .normalize()
               .add(vehicle.getRandom().triangle(0.0, 0.20673), vehicle.getRandom().triangle(0.0, 0.20673), vehicle.getRandom().triangle(0.0, 0.20673))
               .scale((double)destroyInfo.sympatheticDetonationForce * ((Math.random() - 0.5) * 0.4 + (double)1))
         )
         val var10: Quaterniond = VectorTool.combineRotationsTurret(1.0F, vehicle)
         val var13: java.lang.String = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString()
         turretWreckEntity.vehicleName = var13
         turretWreckEntity.setXRot(vehicle.getTurretPitch(1.0F))
         turretWreckEntity.setYRot(-((float)VehicleVecUtils.getYRotFromVector(vehicle.getBarrelVector(1.0F))))
         turretWreckEntity.setQuaternion0(var10)
         turretWreckEntity.setQuaternion(var10)
         vehicle.level().addFreshEntity(turretWreckEntity)
      }

      if (destroyInfo.noWreck) {
         vehicle.discard()
      }
   }

   @JvmStatic
   public fun vehicleExplosion(vehicle: VehicleEntity, destroyInfo: DestroyInfo) {
      val radius: Float = destroyInfo.explosionRadius
      if (radius > 0.0F) {
         Mod.Companion
            .queueServerWork(
               1,
               { 
                  val explosion: CustomExplosion.Builder = CustomExplosion.Builder(`$vehicle`)
                     .attacker(`$vehicle`.lastAttacker)
                     .radius(`$radius`)
                     .damage(`$destroyInfo`.explosionDamage)
                     if (!`$destroyInfo`.explodeBlocks) {
                     explosion.keepBlock()
                  }

                  explosion.explode()
               }
            )
         }
   }

   @JvmStatic
   public fun crashPassengers(vehicle: VehicleEntity) {
      for (entity in vehicle.getPassengers()) {
         if (entity is LivingEntity) {
            val var10000: Any = VehicleConfig.AIR_CRASH_EXPLOSION_COUNT.get()
            val var3: Int = (var10000 as java.lang.Number).intValue()

            repeat(var3) { var4 ->
               val tempAttacker: Entity = if (entity === vehicle.lastAttacker) null else vehicle.lastAttacker
               (entity as LivingEntity).invulnerableTime = 0
               val var8: LivingEntity = entity as LivingEntity
               val var10001: RegistryAccess = vehicle.level().registryAccess()
               var8.hurt(
                  ModDamageTypes.causeAirCrashDamage(var10001, null, tempAttacker),
                  (float)(VehicleConfig.AIR_CRASH_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue()
               )
            }
         }
      }
   }

   @JvmStatic
   public fun explodePassengers(vehicle: VehicleEntity) {
      for (entity in vehicle.getPassengers()) {
         if (entity is LivingEntity) {
            val var10000: Any = VehicleConfig.SELF_EXPLOSION_COUNT.get()
            val var3: Int = (var10000 as java.lang.Number).intValue()

            repeat(var3) { var4 ->
               val tempAttacker: Entity = if (entity === vehicle.lastAttacker) null else vehicle.lastAttacker
               (entity as LivingEntity).invulnerableTime = 0
               val var8: LivingEntity = entity as LivingEntity
               val var10001: RegistryAccess = vehicle.level().registryAccess()
               var8.hurt(
                  ModDamageTypes.causeVehicleExplosionDamage(var10001, null, tempAttacker),
                  (float)(VehicleConfig.SELF_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue()
               )
            }
         }
      }
   }
}
