package com.atsuishio.superbwarfare.entity.vehicle.ai

import com.atsuishio.superbwarfare.data.vehicle.subdata.SeekInfo
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.google.common.collect.UnmodifiableIterator
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.TraceableEntity
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.entity.LevelEntityGetter
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type

public class TowerAI(tower: AutoAimableEntity) {
   private final val tower: AutoAimableEntity
   public final val tracker: com.atsuishio.superbwarfare.entity.vehicle.ai.TowerAI.TargetTracker

   init {
      this.tower = tower
      this.tracker = TowerAI.TargetTracker()
   }

   @SourceDebugExtension(["SMAP\nTowerAI.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TowerAI.kt\ncom/atsuishio/superbwarfare/entity/vehicle/ai/TowerAI$TargetPrioritizer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,556:1\n1563#2:557\n1634#2,3:558\n774#2:561\n865#2,2:562\n1999#2,14:564\n*S KotlinDebug\n*F\n+ 1 TowerAI.kt\ncom/atsuishio/superbwarfare/entity/vehicle/ai/TowerAI$TargetPrioritizer\n*L\n366#1:557\n366#1:558,3\n370#1:561\n370#1:562,2\n371#1:564,14\n*E\n"])
   public object TargetPrioritizer {
      @JvmStatic
      public fun evaluateThreat(tower: AutoAimableEntity, target: Entity): Double {
         val config: TowerAI.ThreatConfig = tower.threatConfig
         val distance: Float = target.distanceTo(tower)
         val var10000: SeekInfo = tower.data().compute().seekInfo
         val distanceScore: Double = Math.max(0.0, 1.0 - (double)distance / (if (var10000 != null) var10000.maxSeekRange else 64.0))
            * 100.0
            * config.distanceWeight
            val typeScore: Double = INSTANCE.getEntityTypeScore(target) * config.typeWeight
         val var18: Double = if (target is LivingEntity)
            (1.0 - (target as LivingEntity).getHealth() / (target as LivingEntity).getMaxHealth()) * 100.0 * config.healthWeight
            else
            0.0
            var var17: Double = 0.0
         if (target is Projectile) {
            if (TowerAI.TargetValidator.isOnCollisionCourse(tower, target as Projectile, config.projectileInterceptDistance)) {
               var17 += config.projectileThreatBonus
            }

            var17 += (target as Projectile).getDeltaMovement().length() * config.projectileSpeedMultiplier
         }

         var attackerBonus: Double = 0.0
         val var19: Level = tower.level()
         val lastAttacker: Entity = EntityFindUtil.findEntity(var19, tower.getLastAttackerUUID())
         if (lastAttacker != null && target == lastAttacker) {
            attackerBonus = config.recentAttackerBonus
         }

         return distanceScore + typeScore + var18 + var17 + attackerBonus
      }

      private fun getEntityTypeScore(target: Entity): Double {
         return if (target is Player)
            100.0
            else
            (
               if (target is VehicleEntity)
                  75.0
                  else
                  (if (target is Enemy) 50.0 else (if (target is Projectile) 30.0 else (if (target is LivingEntity) 25.0 else 10.0)))
            )
         }

      @JvmStatic
      public fun selectBestTarget(tower: AutoAimableEntity, candidates: List<Entity>): Entity? {
         val config: TowerAI.ThreatConfig = tower.threatConfig
         var `iterator$iv`: java.lang.Iterable = candidates
         var `maxElem$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(candidates, 10))

         for (score in `iterator$iv`) {
            `maxElem$iv`.add(TuplesKt.to(score as Entity, evaluateThreat(tower, score as Entity)))
         }

         `iterator$iv` = `maxElem$iv` as java.util.List
         `maxElem$iv` = ArrayList()

         for (var33 in `iterator$iv`) {
            if (((var33 as Pair).component2() as java.lang.Number).doubleValue() >= config.minThreatScore) {
               `maxElem$iv`.add(var33)
            }
         }

         val var24: java.util.Iterator = (`maxElem$iv` as java.util.List).iterator()
         val var10000: Any
         if (!var24.hasNext()) {
            var10000 = null
         } else {
            var var26: Any = var24.next()
            if (!var24.hasNext()) {
               var10000 = var26
            } else {
               var var29: Double = ((var26 as Pair).component2() as java.lang.Number).doubleValue()

               do {
                  val var32: Any = var24.next()
                  val var38: Double = ((var32 as Pair).component2() as java.lang.Number).doubleValue()
                  if (java.lang.Double.compare(var29, var38) < 0) {
                     var26 = var32
                     var29 = var38
                  }
               } while (var24.hasNext())

               var10000 = var26
            }
         }

         return if (var10000 as Pair != null) (var10000 as Pair).getFirst() as Entity else null
      }

      @JvmStatic
      public fun shouldSwitchTarget(tower: AutoAimableEntity, currentTarget: Entity?, newTarget: Entity?): Boolean {
         if (newTarget == null) {
            return false
         } else {
            label28@
            if (currentTarget == null) {
               return true
            } else {
               return !(currentTarget == newTarget)
                  && evaluateThreat(tower, newTarget) > evaluateThreat(tower, currentTarget) + tower.threatConfig.targetSwitchHysteresis
               }
         }
      }
   }

   @SourceDebugExtension(["SMAP\nTowerAI.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TowerAI.kt\ncom/atsuishio/superbwarfare/entity/vehicle/ai/TowerAI$TargetTracker\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,556:1\n774#2:557\n865#2,2:558\n*S KotlinDebug\n*F\n+ 1 TowerAI.kt\ncom/atsuishio/superbwarfare/entity/vehicle/ai/TowerAI$TargetTracker\n*L\n518#1:557\n518#1:558,2\n*E\n"])
   public inner class TargetTracker {
      private final var lastSeekTick: Int

      public final var currentTargetUUID: String
         public final get() {
            return TowerAI.this.tower.targetUUID
         }

         private final set(value) {
            TowerAI.this.tower.targetUUID = value
         }


      public final var changeTargetTimer: Int
         public final get() {
            return TowerAI.this.tower.changeTargetTimer
         }

         public final set(value) {
            TowerAI.this.tower.changeTargetTimer = value
         }


      public fun validateCurrentTarget(barrelPos: Vec3): Boolean {
         val targetUUID: java.lang.String = this.currentTargetUUID
         if (targetUUID.length() == 0) {
            return false
         } else {
            val var10000: Level = TowerAI.this.tower.level()
            val var9: Entity = EntityFindUtil.findEntity(var10000, targetUUID)
            if (var9 == null) {
               this.clearTarget()
               return false
            } else if (!var9.isAlive()) {
               this.clearTarget()
               return false
            } else if (var9 is LivingEntity && (var9 as LivingEntity).getHealth() <= 0.0F) {
               this.clearTarget()
               return false
            } else if (var9 is VehicleEntity && (var9 as VehicleEntity).isWreck) {
               this.clearTarget()
               return false
            } else if (SeekTool.IS_INVULNERABLE.test(var9)) {
               this.clearTarget()
               return false
            } else if (!SeekTool.NOT_IN_SMOKE.test(var9)) {
               this.clearTarget()
               return false
            } else {
               val var10: SeekInfo = TowerAI.this.tower.data().compute().seekInfo
               if (var10 == null) {
                  return false
               } else {
                  val distance: Float = var9.distanceTo(TowerAI.this.tower)
                  if (distance < var10.minSeekRange || distance > var10.maxSeekRange) {
                     this.clearTarget()
                     return false
                  } else if (!TowerAI.TargetValidator.checkLineOfSight(TowerAI.this.tower, var9, barrelPos)) {
                     this.clearTarget()
                     return false
                  } else {
                     val targetVehicle: Entity = var9.getVehicle()
                     if (targetVehicle != null && targetVehicle !is AutoAimableEntity) {
                        val var10001: java.lang.String = targetVehicle.getStringUUID()
                        this.currentTargetUUID = var10001
                     }

                     return true
                  }
               }
            }
         }
      }

      public fun acquireTarget(pos: Vec3, minAngle: Double, maxAngle: Double, minRange: Double, maxRange: Double, minTargetSize: Double, seekIterative: Int) {
         if (TowerAI.this.tower.tickCount - this.lastSeekTick >= seekIterative) {
            this.lastSeekTick = TowerAI.this.tower.tickCount
            val seekRangeSqr: Double = maxRange * maxRange
            val minRangeSqr: Double = minRange * minRange
            val aabb: AABB = AABB(pos, pos).inflate(maxRange)
            val entitiesInRange: java.util.List = ArrayList()
            var var10000: Level = TowerAI.this.tower.level()
            val var34: LevelEntityGetter = EntityFindUtil.getEntities(var10000)
            if (var34 != null) {
               var34.get(aabb, { entity: Entity ->
                  `$entitiesInRange`.add(entity)
               })
            }

            val bestTarget: java.lang.Iterable = entitiesInRange
            val currentTarget: TowerAI = TowerAI.this
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in bestTarget) {
               val target: Entity = `element$iv$iv` as Entity
               val distSqr: Double = (`element$iv$iv` as Entity).distanceToSqr(currentTarget.tower)
               if (distSqr > minRangeSqr
                  && distSqr <= seekRangeSqr
                  && TowerAI.TargetValidator.checkLineOfSight(currentTarget.tower, target, pos)
                  && TowerAI.TargetValidator.isValidTarget(currentTarget.tower, target, pos, minAngle, maxAngle, minRange, maxRange)
                  && target.getBoundingBox().getSize() >= minTargetSize) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            val candidates: java.util.List = `destination$iv$iv` as java.util.List
            if (!(`destination$iv$iv` as java.util.List).isEmpty()) {
               val var35: Entity = TowerAI.TargetPrioritizer.selectBestTarget(TowerAI.this.tower, candidates)
               if (var35 != null) {
                  val var37: Entity
                  if (this.currentTargetUUID.length() > 0) {
                     var10000 = TowerAI.this.tower.level()
                     var37 = EntityFindUtil.findEntity(var10000, this.currentTargetUUID)
                  } else {
                     var37 = null
                  }

                  if (TowerAI.TargetPrioritizer.shouldSwitchTarget(TowerAI.this.tower, var37, var35)) {
                     val var10001: java.lang.String = var35.getStringUUID()
                     this.currentTargetUUID = var10001
                     this.changeTargetTimer = 0
                     val var38: SeekInfo = TowerAI.this.tower.data().compute().seekInfo
                     TowerAI.this.tower.consumeEnergy(if (var38 != null) var38.seekEnergyCost else 0)
                  }
               }
            }
         }
      }

      public fun clearTarget() {
         this.currentTargetUUID = ""
         this.changeTargetTimer = 0
      }
   }

   public object TargetValidator {
      @JvmStatic
      public fun isValidTarget(tower: AutoAimableEntity, target: Entity, pos: Vec3, minAngle: Double, maxAngle: Double, minRange: Double, maxRange: Double): Boolean {
         if (target === tower) {
            return false
         } else if (target is TargetEntity) {
            return false
         } else if (!target.isAlive()) {
            return false
         } else if (target is LivingEntity && (target as LivingEntity).getHealth() <= 0.0F) {
            return false
         } else if (target is VehicleEntity && (target as VehicleEntity).isWreck) {
            return false
         } else if (target is OwnableEntity && (target as OwnableEntity).getOwner() === tower.getOwner()) {
            return false
         } else {
            val distSqr: Double = target.distanceToSqr(tower)
            if (distSqr <= minRange * minRange) {
               return false
            } else if (distSqr > maxRange * maxRange) {
               return false
            } else if (!AutoAimableEntity.Companion.canAim(pos, target, minAngle, maxAngle)) {
               return false
            } else if (VehicleVecUtils.getSubmergedHeight(target) > target.getBbHeight()) {
               return false
            } else if (!SeekTool.NOT_IN_SMOKE.test(target)) {
               return false
            } else if (SeekTool.IN_BLACKLIST.test(target)) {
               return false
            } else if (target !is Player || !(target as Player).isSpectator() && !(target as Player).isCreative()) {
               if (SeekTool.IS_INVULNERABLE.test(target)) {
                  return false
               } else {
                  return if (target is Projectile)
                     isValidProjectileTarget(tower, target as Projectile, pos)
                     else
                     checkLineOfSight(tower, target, pos) && TowerAI.TeamResolver.isHostile(tower, target)
                  }
            } else {
               return false
            }
         }
      }

      @JvmStatic
      public fun isValidProjectileTarget(tower: AutoAimableEntity, projectile: Projectile, pos: Vec3): Boolean {
         if (projectile.onGround()) {
            return false
         } else if (projectile.getDeltaMovement().lengthSqr() < 1.0E-4) {
            return false
         } else {
            label45@
            if (projectile.getOwner() === tower.getOwner()) {
               return false
            } else {
               return projectile !is SmallCannonShellEntity
                  && (!(projectile.getBbWidth() < 0.25) || !(projectile.getBbHeight() < 0.25))
                  && TowerAI.TeamResolver.isHostileProjectile(tower, projectile)
                  && checkLineOfSight(tower, projectile as Entity, pos)
                  && isOnCollisionCourse(tower, projectile, tower.threatConfig.projectileInterceptDistance)
               }
         }
      }

      @JvmStatic
      public fun isOnCollisionCourse(tower: AutoAimableEntity, projectile: Projectile, threshold: Double): Boolean {
         val projPos: Vec3 = projectile.position()
         val velocity: Vec3 = projectile.getDeltaMovement()
         if (velocity.length() < 0.01) {
            return false
         } else {
            val direction: Vec3 = velocity.normalize()
            if (tower.getBoundingBox().getCenter().subtract(projPos).normalize().dot(direction) < -0.3) {
               return false
            } else {
               val var10000: TowerAI.TargetValidator = INSTANCE
               val var10003: AABB = tower.getBoundingBox().inflate(threshold)
               return var10000.rayToAABBDistance(projPos, direction, var10003) <= threshold
            }
         }
      }

      private fun rayToAABBDistance(rayOrigin: Vec3, rayDir: Vec3, aabb: AABB): Double {
         val t: Double = aabb.getCenter().subtract(rayOrigin).dot(rayDir)
         val closestOnRay: Vec3 = if (t <= 0.0) rayOrigin else rayOrigin.add(rayDir.scale(t))
         return Vec3(
               RangesKt.coerceIn(closestOnRay.x, aabb.minX, aabb.maxX),
               RangesKt.coerceIn(closestOnRay.y, aabb.minY, aabb.maxY),
               RangesKt.coerceIn(closestOnRay.z, aabb.minZ, aabb.maxZ)
            )
            .distanceTo(closestOnRay)
         }

      @JvmStatic
      public fun checkLineOfSight(tower: AutoAimableEntity, target: Entity, pos: Vec3): Boolean {
         return tower.level().clip(ClipContext(pos, target.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.ANY, tower)).getType() != Type.BLOCK
      }
   }

   public object TeamResolver {
      @JvmStatic
      public fun isHostile(tower: AutoAimableEntity, target: Entity): Boolean {
         if (target is Projectile) {
            return false
         } else {
            val var10000: LivingEntity = tower.getOwner()
            if (var10000 == null) {
               return false
            } else if (target.getTeam() == null && target !is Enemy) {
               return false
            } else if (target is Enemy && target is LivingEntity && (target as LivingEntity).getHealth() > 0.0F) {
               return true
            } else if (TDMSavedData.Companion.enabledTDM(target)) {
               return true
            } else {
               val var5: UnmodifiableIterator = target.passengers.iterator()
               val var3: UnmodifiableIterator = var5

               while (var3.hasNext()) {
                  val passenger: Entity = var3.next() as Entity
                  val var6: TDMSavedData.Companion = TDMSavedData.Companion
                  if (var6.enabledTDM(passenger)) {
                     return true
                  }
               }

               return !SeekTool.IS_FRIENDLY.test(var10000, target) && !SeekTool.IS_FRIENDLY.test(tower, target) && !target.isAlliedTo(var10000 as Entity)
            }
         }
      }

      @JvmStatic
      public fun isHostileProjectile(tower: AutoAimableEntity, projectile: Projectile): Boolean {
         val var10000: LivingEntity = tower.getOwner()
         if (var10000 == null) {
            return false
         } else {
            val var4: TraceableEntity = projectile as? TraceableEntity
            if ((projectile as? TraceableEntity) != null) {
               val var5: Entity = var4.getOwner()
               if (var5 != null) {
                  if (var5 === var10000) {
                     return false
                  }

                  if (var5.getTeam() != null && TDMSavedData.Companion.enabledTDM(var5)) {
                     return true
                  }

                  return !var5.isAlliedTo(var10000 as Entity)
               }
            }

            return false
         }
      }

      @JvmStatic
      public fun isFriendly(tower: AutoAimableEntity, target: Entity): Boolean {
         val var10000: LivingEntity = tower.getOwner()
         return var10000 != null
            && !TDMSavedData.Companion.enabledTDM(target)
            && (SeekTool.IS_FRIENDLY.test(var10000, target) || SeekTool.IS_FRIENDLY.test(tower, target))
         }
   }

   public data class ThreatConfig(distanceWeight: Double = 3.0,
      typeWeight: Double = 1.0,
      healthWeight: Double = 0.5,
      projectileThreatBonus: Double = 50.0,
      projectileSpeedMultiplier: Double = 5.0,
      recentAttackerBonus: Double = 30.0,
      projectileInterceptDistance: Double = 3.0,
      targetSwitchHysteresis: Double = 15.0,
      minThreatScore: Double = 0.0
   ) {
      public final val distanceWeight: Double
      public final val typeWeight: Double
      public final val healthWeight: Double
      public final val projectileThreatBonus: Double
      public final val projectileSpeedMultiplier: Double
      public final val recentAttackerBonus: Double
      public final val projectileInterceptDistance: Double
      public final val targetSwitchHysteresis: Double
      public final val minThreatScore: Double

      init {
         this.distanceWeight = distanceWeight
         this.typeWeight = typeWeight
         this.healthWeight = healthWeight
         this.projectileThreatBonus = projectileThreatBonus
         this.projectileSpeedMultiplier = projectileSpeedMultiplier
         this.recentAttackerBonus = recentAttackerBonus
         this.projectileInterceptDistance = projectileInterceptDistance
         this.targetSwitchHysteresis = targetSwitchHysteresis
         this.minThreatScore = minThreatScore
      }

      public operator fun component1(): Double {
         return this.distanceWeight
      }

      public operator fun component2(): Double {
         return this.typeWeight
      }

      public operator fun component3(): Double {
         return this.healthWeight
      }

      public operator fun component4(): Double {
         return this.projectileThreatBonus
      }

      public operator fun component5(): Double {
         return this.projectileSpeedMultiplier
      }

      public operator fun component6(): Double {
         return this.recentAttackerBonus
      }

      public operator fun component7(): Double {
         return this.projectileInterceptDistance
      }

      public operator fun component8(): Double {
         return this.targetSwitchHysteresis
      }

      public operator fun component9(): Double {
         return this.minThreatScore
      }

      public fun copy(
         distanceWeight: Double = this.distanceWeight,
         typeWeight: Double = this.typeWeight,
         healthWeight: Double = this.healthWeight,
         projectileThreatBonus: Double = this.projectileThreatBonus,
         projectileSpeedMultiplier: Double = this.projectileSpeedMultiplier,
         recentAttackerBonus: Double = this.recentAttackerBonus,
         projectileInterceptDistance: Double = this.projectileInterceptDistance,
         targetSwitchHysteresis: Double = this.targetSwitchHysteresis,
         minThreatScore: Double = this.minThreatScore
      ): com.atsuishio.superbwarfare.entity.vehicle.ai.TowerAI.ThreatConfig {
         return TowerAI.ThreatConfig(
            distanceWeight,
            typeWeight,
            healthWeight,
            projectileThreatBonus,
            projectileSpeedMultiplier,
            recentAttackerBonus,
            projectileInterceptDistance,
            targetSwitchHysteresis,
            minThreatScore
         )
      }

      public override fun toString(): String {
         return "ThreatConfig(distanceWeight=${this.distanceWeight}, typeWeight=${this.typeWeight}, healthWeight=${this.healthWeight}, projectileThreatBonus=${this.projectileThreatBonus}, projectileSpeedMultiplier=${this.projectileSpeedMultiplier}, recentAttackerBonus=${this.recentAttackerBonus}, projectileInterceptDistance=${this.projectileInterceptDistance}, targetSwitchHysteresis=${this.targetSwitchHysteresis}, minThreatScore=${this.minThreatScore})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        java.lang.Double.hashCode(this.distanceWeight) * 31
                                                                           + java.lang.Double.hashCode(this.typeWeight)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Double.hashCode(this.healthWeight)
                                                            )
                                                            * 31
                                                         + java.lang.Double.hashCode(this.projectileThreatBonus)
                                                   )
                                                   * 31
                                                + java.lang.Double.hashCode(this.projectileSpeedMultiplier)
                                          )
                                          * 31
                                       + java.lang.Double.hashCode(this.recentAttackerBonus)
                                 )
                                 * 31
                              + java.lang.Double.hashCode(this.projectileInterceptDistance)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.targetSwitchHysteresis)
               )
               * 31
            + java.lang.Double.hashCode(this.minThreatScore)
         }

      public override operator fun equals(other: Any?): Boolean {
         label70@
         if (this === other) {
            return true
         } else {
            return other is TowerAI.ThreatConfig
               && java.lang.Double.compare(this.distanceWeight, (other as TowerAI.ThreatConfig).distanceWeight) == 0
               && java.lang.Double.compare(this.typeWeight, (other as TowerAI.ThreatConfig).typeWeight) == 0
               && java.lang.Double.compare(this.healthWeight, (other as TowerAI.ThreatConfig).healthWeight) == 0
               && java.lang.Double.compare(this.projectileThreatBonus, (other as TowerAI.ThreatConfig).projectileThreatBonus) == 0
               && java.lang.Double.compare(this.projectileSpeedMultiplier, (other as TowerAI.ThreatConfig).projectileSpeedMultiplier) == 0
               && java.lang.Double.compare(this.recentAttackerBonus, (other as TowerAI.ThreatConfig).recentAttackerBonus) == 0
               && java.lang.Double.compare(this.projectileInterceptDistance, (other as TowerAI.ThreatConfig).projectileInterceptDistance) == 0
               && java.lang.Double.compare(this.targetSwitchHysteresis, (other as TowerAI.ThreatConfig).targetSwitchHysteresis) == 0
               && java.lang.Double.compare(this.minThreatScore, (other as TowerAI.ThreatConfig).minThreatScore) == 0
            }
      }

      fun ThreatConfig() {
         this(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 511, null)
      }
   }
}
