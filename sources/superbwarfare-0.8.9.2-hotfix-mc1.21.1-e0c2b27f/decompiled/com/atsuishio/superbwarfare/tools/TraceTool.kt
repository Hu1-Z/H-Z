package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModTags
import java.util.ArrayList
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.neoforge.entity.PartEntity

@SourceDebugExtension(["SMAP\nTraceTool.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TraceTool.kt\ncom/atsuishio/superbwarfare/tools/TraceTool\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,457:1\n1011#2,2:458\n*S KotlinDebug\n*F\n+ 1 TraceTool.kt\ncom/atsuishio/superbwarfare/tools/TraceTool\n*L\n365#1:458,2\n*E\n"])
public object TraceTool {
   @JvmStatic
   public fun findLookingEntity(entity: Entity?, entityReach: Double): Entity? {
      if (entity == null) {
         return null
      } else {
         var distance: Double = entityReach * entityReach
         val eyePos: Vec3 = entity.getEyePosition(1.0F)
         var hitResult: HitResult = entity.pick(entityReach, 1.0F, false)
         if (hitResult.getType() != Type.MISS) {
            distance = hitResult.getLocation().distanceToSqr(eyePos)
            if (distance > 5.0 * 5.0) {
               val aabb: Vec3 = hitResult.getLocation()
               hitResult = BlockHitResult.miss(aabb, Direction.getNearest(eyePos.x, eyePos.y, eyePos.z), BlockPos.containing(aabb as Position)) as HitResult
            }
         }

         val var14: Vec3 = entity.getViewVector(1.0F)
         val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
            entity,
            eyePos,
            eyePos.add(var14.x * entityReach, var14.y * entityReach, var14.z * entityReach),
            entity.getBoundingBox().expandTowards(var14.scale(entityReach)).inflate(1.0),
            { it: Entity ->
               !it.isSpectator() && `$entity`.getVehicle() != it && it.isAlive() && SeekTool.NOT_IN_SMOKE.test(it)
            },
            distance
         )
         if (entityHitResult != null) {
            val targetPos: Vec3 = entityHitResult.getLocation()
            val distanceToTarget: Double = eyePos.distanceToSqr(targetPos)
            if (distanceToTarget > distance || distanceToTarget > entityReach * entityReach) {
               hitResult = BlockHitResult.miss(targetPos, Direction.getNearest(var14.x, var14.y, var14.z), BlockPos.containing(targetPos as Position)) as HitResult
            } else if (distanceToTarget < distance) {
               hitResult = entityHitResult as HitResult
            }
         }

         if (hitResult.getType() === Type.ENTITY) {
            return (hitResult as EntityHitResult).getEntity()
         } else {
            return null
         }
      }
   }

   @JvmStatic
   public fun findMeleeEntity(entity: Entity, entityReach: Double): Entity? {
      val distance: Double = entityReach * entityReach
      val eyePos: Vec3 = entity.getEyePosition(1.0F)
      var hitResult: HitResult = entity.pick(entityReach, 1.0F, false)
      val viewVec: Vec3 = entity.getViewVector(1.0F)
      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         entity,
         eyePos,
         eyePos.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         entity.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         { it: Entity ->
            !it.isSpectator() && `$entity`.getVehicle() != it && it.isAlive()
         },
         distance
      )
      if (entityHitResult != null) {
         hitResult = entityHitResult as HitResult
      }

      if (hitResult.getType() === Type.ENTITY) {
         return (hitResult as EntityHitResult).getEntity()
      } else {
         return null
      }
   }

   @JvmStatic
   public fun vehicleFindLookingPos(shooter: Entity, vehicle: VehicleEntity, eye: Vec3, entityReach: Double, partialTick: Float): Vec3? {
      val distance: Double = entityReach * entityReach
      var hitResult: HitResult = pickNew(eye, 512.0, vehicle)
      val viewVec: Vec3 = vehicle.getViewVec(shooter, partialTick)
      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         vehicle,
         eye,
         eye.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         vehicle.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         { it: Entity ->
            !it.isSpectator()
               && it.isAlive()
               && SeekTool.BASIC_FILTER.test(it)
               && !it.getType().is(ModTags.EntityTypes.DECOY)
               && SeekTool.NOT_IN_SMOKE.test(it)
               && it != `$shooter`
               && it !is Projectile
            },
         distance
      )
      if (entityHitResult != null) {
         hitResult = entityHitResult as HitResult
      }

      return if (hitResult.getType() === Type.ENTITY) hitResult.getLocation() else null
   }

   @JvmStatic
   public fun playerFindLookingPos(player: Entity, target: Entity, entityReach: Double): Vec3? {
      val distance: Double = entityReach * entityReach
      var hitResult: HitResult = player.pick(entityReach, 1.0F, false)
      val viewVec: Vec3 = player.getViewVector(1.0F)
      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         player.level(),
         player,
         player.getEyePosition(),
         player.getEyePosition().add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         target.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         { it: Entity ->
            true
         },
         (float)distance
      )
      if (entityHitResult != null) {
         hitResult = entityHitResult as HitResult
      }

      return if (hitResult.getType() === Type.ENTITY) hitResult.getLocation() else null
   }

   @JvmStatic
   public fun droneFindLookingEntity(entity: Entity, pos: Vec3, entityReach: Double, ticks: Float): Entity? {
      val distance: Double = entityReach * entityReach
      var hitResult: HitResult = entity.pick(entityReach, 1.0F, false)
      val viewVec: Vec3 = entity.getViewVector(ticks)
      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         entity,
         pos,
         pos.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         entity.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         { it: Entity ->
            !it.isSpectator()
               && it.isAlive()
               && it !is Projectile
               && SeekTool.BASIC_FILTER.test(it)
               && !it.getType().is(ModTags.EntityTypes.DECOY)
               && SeekTool.NOT_IN_SMOKE.test(it)
               && it != `$entity`
               && it != `$entity`.getVehicle()
            },
         distance
      )
      if (entityHitResult != null) {
         hitResult = entityHitResult as HitResult
      }

      if (hitResult.getType() === Type.ENTITY) {
         return (hitResult as EntityHitResult).getEntity()
      } else {
         return null
      }
   }

   @JvmStatic
   public fun cameraFindLookingEntity(player: Player, pos: Vec3, viewVec: Vec3, entityReach: Double): Entity? {
      var distance: Double = entityReach * entityReach
      var hitResult: HitResult = pickNew(pos, entityReach, viewVec, player as Entity)
      if (hitResult.getType() != Type.MISS) {
         distance = hitResult.getLocation().distanceToSqr(pos)
         if (distance > 5.0 * 5.0) {
            val var10000: BlockHitResult = BlockHitResult.miss(
               hitResult.getLocation(), Direction.getNearest(pos.x, pos.y, pos.z), BlockPos.containing(hitResult.getLocation() as Position)
            )
            hitResult = var10000 as HitResult
         }
      }

      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         player as Entity,
         pos,
         pos.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         player.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         { it: Entity ->
            !it.isSpectator()
               && it.isAlive()
               && it !is Projectile
               && SeekTool.BASIC_FILTER.test(it)
               && !it.getType().is(ModTags.EntityTypes.DECOY)
               && SeekTool.NOT_IN_SMOKE.test(it)
               && it != `$player`
               && it != `$player`.getVehicle()
            },
         distance
      )
      if (entityHitResult != null) {
         val targetPos: Vec3 = entityHitResult.getLocation()
         val distanceToTarget: Double = pos.distanceToSqr(targetPos)
         if (distanceToTarget > distance || distanceToTarget > entityReach * entityReach) {
            val var15: BlockHitResult = BlockHitResult.miss(
               targetPos, Direction.getNearest(viewVec.x, viewVec.y, viewVec.z), BlockPos.containing(targetPos as Position)
            )
            hitResult = var15 as HitResult
         } else if (distanceToTarget < distance) {
            hitResult = entityHitResult as HitResult
         }
      }

      if (hitResult.getType() === Type.ENTITY) {
         return (hitResult as EntityHitResult).getEntity()
      } else {
         return null
      }
   }

   @JvmStatic
   public fun findLookDecoy(player: Player, pos: Vec3, viewVec: Vec3, entityReach: Double): Entity? {
      var distance: Double = entityReach * entityReach
      var hitResult: HitResult = pickNew(pos, entityReach, viewVec, player as Entity)
      if (hitResult.getType() != Type.MISS) {
         distance = hitResult.getLocation().distanceToSqr(pos)
         if (distance > 5.0 * 5.0) {
            val var10000: BlockHitResult = BlockHitResult.miss(
               hitResult.getLocation(), Direction.getNearest(pos.x, pos.y, pos.z), BlockPos.containing(hitResult.getLocation() as Position)
            )
            hitResult = var10000 as HitResult
         }
      }

      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         player as Entity,
         pos,
         pos.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         player.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(2.0),
         { it: Entity ->
            it.getType().is(ModTags.EntityTypes.DECOY)
         },
         distance
      )
      if (entityHitResult != null) {
         val targetPos: Vec3 = entityHitResult.getLocation()
         val distanceToTarget: Double = pos.distanceToSqr(targetPos)
         if (distanceToTarget > distance || distanceToTarget > entityReach * entityReach) {
            val var15: BlockHitResult = BlockHitResult.miss(
               targetPos, Direction.getNearest(viewVec.x, viewVec.y, viewVec.z), BlockPos.containing(targetPos as Position)
            )
            hitResult = var15 as HitResult
         } else if (distanceToTarget < distance) {
            hitResult = entityHitResult as HitResult
         }
      }

      if (hitResult.getType() === Type.ENTITY) {
         return (hitResult as EntityHitResult).getEntity()
      } else {
         return null
      }
   }

   @JvmStatic
   public fun pickNew(pos: Vec3, pHitDistance: Double, vehicle: VehicleEntity): HitResult {
      val vec31: Vec3 = vehicle.getBarrelVector(1.0F)
      val var10000: BlockHitResult = vehicle.level()
         .clip(ClipContext(pos, pos.add(vec31.x * pHitDistance, vec31.y * pHitDistance, vec31.z * pHitDistance), Block.COLLIDER, Fluid.ANY, vehicle))
         return var10000 as HitResult
   }

   @JvmStatic
   public fun pickNew(pos: Vec3, pHitDistance: Double, viewVec: Vec3, entity: Entity): HitResult {
      val var10000: BlockHitResult = entity.level()
         .clip(ClipContext(pos, pos.add(viewVec.x * pHitDistance, viewVec.y * pHitDistance, viewVec.z * pHitDistance), Block.COLLIDER, Fluid.ANY, entity))
         return var10000 as HitResult
   }

   @JvmStatic
   public fun getBlocksAlongRay(start: Vec3, direction: Vec3, maxDistance: Double): MutableList<BlockPos> {
      val blocks: ArrayList = ArrayList()
      val normalizedDir: Vec3 = direction.normalize()
      val step: Double = 0.1
      var distance: Double = 0.0
      var lastPos: BlockPos = null

      while (distance <= maxDistance) {
         val currentPos: Vec3 = start.add(normalizedDir.scale(distance))
         val blockPos: BlockPos = BlockPos((int)Math.floor(currentPos.x), (int)Math.floor(currentPos.y), (int)Math.floor(currentPos.z))
         if (lastPos == null || !(lastPos == blockPos)) {
            blocks.add(blockPos)
            lastPos = blockPos
         }

         distance += step
      }

      return blocks
   }

   @JvmStatic
   public fun getEntitiesAlongVector(world: Level, start: Vec3, direction: Vec3, filterPredicate: Predicate<Entity>): MutableList<
         com.atsuishio.superbwarfare.tools.TraceTool.RayTraceResultEntity
      > {
      val hitEntities: ArrayList = ArrayList()
      val maxDistance: Double = direction.length()
      val normalizedDirection: Vec3 = direction.normalize()

      for (`$i$f$sortBy` in world.getEntities(null, AABB(start, start.add(normalizedDirection.scale(maxDistance))).inflate(1.0), filterPredicate)) {
         if (`$i$f$sortBy` !is PartEntity) {
            val var18: AABB = `$i$f$sortBy`.getBoundingBox().inflate(0.3)
            val var10000: TraceTool = INSTANCE
            val distanceToHit: java.lang.Double = var10000.rayIntersectsAABB(start, normalizedDirection, var18, maxDistance)
            if (distanceToHit != null) {
               hitEntities.add(TraceTool.RayTraceResultEntity(`$i$f$sortBy`, distanceToHit, start.add(normalizedDirection.scale(distanceToHit))))
            }
         }
      }

      val var16: java.util.List = hitEntities
      if (hitEntities.size() > 1) {
         CollectionsKt.sortWith(var16, TraceTool$getEntitiesAlongVector$$inlined$sortBy$1())
      }

      return hitEntities
   }

   private fun rayIntersectsAABB(start: Vec3, dir: Vec3, box: AABB, maxDist: Double): Double? {
      val invDx: Double = 1 / dir.x
      var t0x: Double = (box.minX - start.x) * (1 / dir.x)
      var t1x: Double = (box.maxX - start.x) * (1 / dir.x)
      if (invDx < 0.0) {
         val invDy: Double = t0x
         t0x = t1x
         t1x = invDy
      }

      var var30: Double = Math.max(0.0, t0x)
      var var33: Double = Math.min(maxDist, t1x)
      if (var33 <= var30) {
         return null
      } else {
         val var36: Double = 1 / dir.y
         var t0y: Double = (box.minY - start.y) * (1 / dir.y)
         var t1y: Double = (box.maxY - start.y) * (1 / dir.y)
         if (var36 < 0.0) {
            val invDz: Double = t0y
            t0y = t1y
            t1y = invDz
         }

         var30 = Math.max(var30, t0y)
         var33 = Math.min(var33, t1y)
         if (var33 <= var30) {
            return null
         } else {
            val var37: Double = 1 / dir.z
            var t0z: Double = (box.minZ - start.z) * (1 / dir.z)
            var t1z: Double = (box.maxZ - start.z) * (1 / dir.z)
            if (var37 < 0.0) {
               val temp: Double = t0z
               t0z = t1z
               t1z = temp
            }

            var30 = Math.max(var30, t0z)
            return if (Math.min(var33, t1z) <= var30) null else var30
         }
      }
   }

   public class RayTraceResultEntity(entity: Entity?, distance: Double, hitVec: Vec3?) {
      public final val entity: Entity?
      public final val distance: Double
      public final val hitVec: Vec3?

      init {
         this.entity = entity
         this.distance = distance
         this.hitVec = hitVec
      }

      public override fun toString(): String {
         return "RayTraceResultEntity{entity=${this.entity}, distance=${this.distance}, hitVec=${this.hitVec}}"
      }
   }
}
