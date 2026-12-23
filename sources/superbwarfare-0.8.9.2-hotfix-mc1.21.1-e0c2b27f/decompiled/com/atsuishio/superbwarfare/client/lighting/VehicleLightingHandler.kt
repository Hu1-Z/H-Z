package com.atsuishio.superbwarfare.client.lighting

import com.atsuishio.superbwarfare.api.event.ClientVehicleFireEvent
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.concurrent.ThreadLocalRandom
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.lighting.LevelLightEngine
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleLightingHandler {
   @JvmStatic
   public fun onVehicleFire(event: ClientVehicleFireEvent) {
      val vehicle: VehicleEntity = event.vehicle
      if (vehicle.level().isClientSide) {
         val weaponName: java.lang.String = event.weaponName
         val shooter: Entity = event.shooter
         val var10000: GunData = if (weaponName as java.lang.CharSequence != null && weaponName.length() != 0)
            vehicle.getGunData(weaponName)
            else
            vehicle.getGunData(event.index)
            if (var10000 == null) {
            val var19: VehicleLightingHandler = INSTANCE
         } else {
            val shootPos: Vec3 = vehicle.getShootPos(shooter, 1.0F)
            var var18: Vec3 = vehicle.getShootVec(shooter, 1.0F)
            if (var18.lengthSqr() < 1.0E-4) {
               val var23: Vec3 = shooter.getLookAngle()
               var18 = var23
            }

            if (!(var18.lengthSqr() < 1.0E-4)) {
               val damage: Double = var10000.get(GunProp.DAMAGE).doubleValue()
               val var20: Byte
               val var21: Byte
               val var22: Byte
               if (damage >= 30.0) {
                  var20 = 15
                  var21 = 11
                  var22 = 4
               } else if (damage >= 12.0) {
                  var20 = 14
                  var21 = 9
                  var22 = 4
               } else {
                  var20 = 13
                  var21 = 8
                  var22 = 3
               }

               MuzzleFlashHelper.spawnFlashCone(shootPos, var18, MuzzleFlashHelper.FlashParams(var20, var21, var22))
               val engine: LevelLightEngine = vehicle.level().getLightEngine()
               val mountPos: Vec3 = shootPos.subtract(var18.normalize().scale(0.8))
               val mountBp: BlockPos = BlockPos.containing(mountPos.x, mountPos.y, mountPos.z)
               LightPositionRegistry.putSparkRadius(mountBp, RangesKt.coerceAtLeast(var20 - 2, 8), 5, var22, 1)
               engine.checkBlock(mountBp)
               val centerBp: BlockPos = BlockPos.containing(vehicle.getX(), vehicle.getY() + (double)vehicle.getBbHeight() * 0.5, vehicle.getZ())
               LightPositionRegistry.putSparkRadius(centerBp, var20, var21, var22, 2)
               engine.checkBlock(centerBp)
            }
         }
      }
   }

   @JvmStatic
   public fun handleVehicleFireLight(vehicle: VehicleEntity) {
      val level: Level = vehicle.level()
      if (level.isClientSide) {
         if (vehicle.data().compute().hasLowHealthWarning) {
            val tick: Int = vehicle.tickCount
            val engine: LevelLightEngine = level.getLightEngine()
            val healthRatio: Float = RangesKt.coerceIn(vehicle.health / vehicle.getMaxHealth(), 0.0F, 1.0F)
            val random: ThreadLocalRandom = ThreadLocalRandom.current()
            val forward: Vec3 = vehicle.getLookAngle().normalize()
            val right: Vec3 = vehicle.getRightVec(1.0F).normalize()
            val halfLen: Double = RangesKt.coerceAtLeast((double)vehicle.getBbWidth() * 0.5, 1.2)
            if (vehicle.turretBurnTimer > 0 && !vehicle.sympatheticDetonated) {
               var var10000: Vec3 = vehicle.turretBurnEffectPos()
               if (var10000 == null) {
                  var10000 = vehicle.position().add(0.0, (double)vehicle.getBbHeight() * 0.7, 0.0)
               }

               val var23: BlockPos = BlockPos.containing(var10000.x, var10000.y, var10000.z)
               val var25: Int = RangesKt.coerceIn(14 + random.nextInt(2), 14, 15)
               LightPositionRegistry.putSparkRadius(var23, var25, 10, 3, 2)
               engine.checkBlock(var23)
               val var27: Vec3 = vehicle.position().add(forward.scale(halfLen * 0.4)).add(0.0, (double)vehicle.getBbHeight() * 0.6, 0.0)
               val var29: BlockPos = BlockPos.containing(var27.x, var27.y, var27.z)
               val var30: Int = RangesKt.coerceIn(12 + random.nextInt(3), 12, 14)
               LightPositionRegistry.putSparkRadius(var29, var30, 8, 3, 1)
               engine.checkBlock(var29)
               val var31: Vec3 = vehicle.position().subtract(right.scale((double)vehicle.getBbWidth() * 0.4)).add(0.0, 0.2, 0.0)
               val bpC: BlockPos = BlockPos.containing(var31.x, var31.y, var31.z)
               LightPositionRegistry.putSpark(bpC.asLong(), RangesKt.coerceIn(10 + random.nextInt(3), 10, 12), 6, 3)
               engine.checkBlock(bpC)
            } else if (vehicle.isWreck) {
               if (tick % 3 == 0) {
                  val var22: Int = if (random.nextFloat() < 0.05F) 6 else 8 + random.nextInt(3)
                  val pos: Vec3 = if (random.nextBoolean())
                     vehicle.position().subtract(forward.scale(halfLen * 0.5)).add(0.0, (double)vehicle.getBbHeight() * 0.5, 0.0)
                     else
                     vehicle.position().add(0.0, (double)vehicle.getBbHeight() * 0.5, 0.0)
                     val bp: BlockPos = BlockPos.containing(pos.x, pos.y, pos.z)
                  LightPositionRegistry.putSparkRadius(bp, var22, 5, 6, 1)
                  engine.checkBlock(bp)
               }
            } else {
               if (0.15F <= healthRatio && healthRatio <= 0.5F && tick % 2 == 0) {
                  val enginePos: Vec3 = vehicle.position().subtract(forward.scale(halfLen * 0.4)).add(0.0, (double)vehicle.getBbHeight() * 0.6, 0.0)
                  val bp: BlockPos = BlockPos.containing(enginePos.x, enginePos.y, enginePos.z)
                  LightPositionRegistry.putSpark(bp.asLong(), 6, 3, 5)
                  engine.checkBlock(bp)
               }
            }
         }
      }
   }

   @JvmStatic
   public fun handleTurretWreckLight(wreck: TurretWreckEntity) {
      val level: Level = wreck.level()
      if (level.isClientSide) {
         if (wreck.tickCount % 2 == 0) {
            val mc: Minecraft = Minecraft.getInstance()
            if (mc.player != null) {
               if (!(mc.player.distanceToSqr(wreck.getX(), wreck.getY(), wreck.getZ()) > 36864.0)) {
                  val random: ThreadLocalRandom = ThreadLocalRandom.current()
                  val maxLvl: Int = if (random.nextFloat() < 0.1F) 4 else 7 + random.nextInt(2)
                  val pos: Vec3 = Vec3(wreck.getX(), wreck.getY() + wreck.getBbHeight() * 0.5, wreck.getZ())
                  val bp: BlockPos = BlockPos.containing(pos.x, pos.y, pos.z)
                  LightPositionRegistry.putSpark(bp.asLong(), maxLvl, 3, 4)
                  level.getLightEngine().checkBlock(bp)
               }
            }
         }
      }
   }

   @JvmStatic
   public fun handleTurretWreckExplosion(wreck: TurretWreckEntity) {
      val level: Level = wreck.level()
      if (level.isClientSide) {
         val center: Vec3 = Vec3(wreck.getX(), wreck.getY() + wreck.getBbHeight() * 0.5, wreck.getZ())
         ProjectileLightHelper.emitExplosionFlashDirect(level, center, 5.0F)
      }
   }

   @JvmStatic
   public fun emitVehicleExplosionLight(vehicle: VehicleEntity, customRadius: Float = 0.0F) {
      val level: Level = vehicle.level()
      if (level.isClientSide) {
         val destroyRadius: Float = vehicle.computed().destroyInfo.explosionRadius
         val baseRadius: Float = if (customRadius > 0.0F) customRadius else (if (destroyRadius > 0.0F) destroyRadius else 6.0F)
         val sizeFactor: Float = RangesKt.coerceIn(vehicle.getBbWidth() * vehicle.getBbHeight() / 3.0F, 1.0F, 2.5F)
         val center: Vec3 = Vec3(vehicle.getX(), vehicle.getY() + vehicle.getBbHeight() * 0.5, vehicle.getZ())
         ProjectileLightHelper.emitExplosionFlashDirect(level, center, baseRadius * sizeFactor)
      }
   }
}
