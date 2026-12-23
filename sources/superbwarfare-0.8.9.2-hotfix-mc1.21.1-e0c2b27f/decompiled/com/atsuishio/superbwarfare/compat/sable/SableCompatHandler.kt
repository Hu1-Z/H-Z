package com.atsuishio.superbwarfare.compat.sable

import com.atsuishio.superbwarfare.entity.projectile.IAdvancedHitDetection
import dev.ryanhcode.sable.companion.SableCompanion
import dev.ryanhcode.sable.companion.math.BoundingBox3d
import dev.ryanhcode.sable.companion.math.BoundingBox3dc
import dev.ryanhcode.sable.companion.math.Pose3d
import dev.ryanhcode.sable.companion.math.Pose3dc
import dev.ryanhcode.sable.sublevel.SubLevel
import java.util.ArrayList
import java.util.function.Predicate
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.ExplosionDamageCalculator
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.CollisionContext
import net.neoforged.fml.ModList
import org.joml.Vector3d

public object SableCompatHandler {
   @JvmStatic
   public fun hasMod(): Boolean {
      return ModList.get().isLoaded("sable")
   }

   @JvmStatic
   public fun collectSubLevelBlockCollisions(level: Level, worldSearchBox: AABB, targetList: MutableList<AABB>) {
      try {
         for (subLevelAccess in SableCompanion.INSTANCE
            .getAllIntersecting(
               level,
               BoundingBox3d(worldSearchBox.minX, worldSearchBox.minY, worldSearchBox.minZ, worldSearchBox.maxX, worldSearchBox.maxY, worldSearchBox.maxZ) as BoundingBox3dc
            )) {
            val var10000: SubLevel = subLevelAccess as? SubLevel
            if ((subLevelAccess as? SubLevel) != null) {
               val var24: Level = var10000.getLevel()
               if (var24 != null) {
                  val pose: Pose3d = (subLevelAccess as SubLevel).logicalPose()
                  val var25: SableCompatHandler.JOMLConversion = SableCompatHandler.JOMLConversion.INSTANCE
                  val var10001: Vec3 = worldSearchBox.getCenter()
                  val localCenter: Vector3d = pose.transformPositionInverse(var25.toJOML(var10001 as Position))
                  val hw: Double = worldSearchBox.getXsize() / 2.0
                  val var23: Double = worldSearchBox.getYsize() / 2.0
                  val hd: Double = worldSearchBox.getZsize() / 2.0

                  for (shape in var24.getBlockCollisions(
                     null, AABB(localCenter.x - hw, localCenter.y - var23, localCenter.z - hd, localCenter.x + hw, localCenter.y + var23, localCenter.z + hd)
                  )) {
                     for (aabb in shape.toAabbs()) {
                        val var26: SableCompatHandler = INSTANCE
                        val var10002: Pose3dc = pose as Pose3dc
                        targetList.add(var26.transformAabbToWorld(var10002, aabb))
                     }
                  }
               }
            }
         }
      } catch (var22: Exception) {
      }
   }

   @JvmStatic
   public fun rayTraceBlocksWithSable(world: Level, context: ClipContext, ignorePredicate: Predicate<BlockState>): BlockHitResult {
      val vanillaResult: BlockHitResult = IAdvancedHitDetection.Companion.rayTraceBlocks(world, context, ignorePredicate)
      val startVec: Vec3 = context.getFrom()
      val endVec: Vec3 = context.getTo()
      var closestResult: BlockHitResult = vanillaResult
      var closestDistSqr: Double = if (vanillaResult.getType() === Type.MISS)
         java.lang.Double.MAX_VALUE
         else
         startVec.distanceToSqr(vanillaResult.getLocation())

      try {
         val rayBox: AABB = AABB(
            Math.min(startVec.x, endVec.x),
            Math.min(startVec.y, endVec.y),
            Math.min(startVec.z, endVec.z),
            Math.max(startVec.x, endVec.x),
            Math.max(startVec.y, endVec.y),
            Math.max(startVec.z, endVec.z)
         )

         for (subLevelAccess in SableCompanion.INSTANCE
            .getAllIntersecting(world, BoundingBox3d(rayBox.minX, rayBox.minY, rayBox.minZ, rayBox.maxX, rayBox.maxY, rayBox.maxZ) as BoundingBox3dc)) {
            val var10000: SubLevel = subLevelAccess as? SubLevel
            if ((subLevelAccess as? SubLevel) != null) {
               val var34: Level = var10000.getLevel()
               if (var34 != null) {
                  val pose: Pose3d = (subLevelAccess as SubLevel).logicalPose()
                  val localStartJOML: Vector3d = pose.transformPositionInverse(Vector3d(startVec.x, startVec.y, startVec.z))
                  val localEndJOML: Vector3d = pose.transformPositionInverse(Vector3d(endVec.x, endVec.y, endVec.z))
                  val localResult: BlockHitResult = IAdvancedHitDetection.Companion
                     .rayTraceBlocks(
                        var34,
                        ClipContext(
                           Vec3(localStartJOML.x, localStartJOML.y, localStartJOML.z),
                           Vec3(localEndJOML.x, localEndJOML.y, localEndJOML.z),
                           Block.COLLIDER,
                           Fluid.NONE,
                           CollisionContext.empty()
                        ),
                        ignorePredicate
                     )
                     if (localResult.getType() != Type.MISS) {
                     val localHit: Vec3 = localResult.getLocation()
                     val worldHitJOML: Vector3d = pose.transformPosition(Vector3d(localHit.x, localHit.y, localHit.z))
                     val worldHit: Vec3 = Vec3(worldHitJOML.x, worldHitJOML.y, worldHitJOML.z)
                     val distSqr: Double = startVec.distanceToSqr(worldHit)
                     if (distSqr < closestDistSqr) {
                        closestDistSqr = distSqr
                        val origin: Vector3d = pose.transformPosition(Vector3d(0.0, 0.0, 0.0))
                        val worldDirJOML: Vector3d = pose.transformPosition(
                           Vector3d(
                              (double)localResult.getDirection().getStepX(),
                              (double)localResult.getDirection().getStepY(),
                              (double)localResult.getDirection().getStepZ()
                           )
                        )
                        val worldDir: Vector3d = Vector3d(worldDirJOML.x - origin.x, worldDirJOML.y - origin.y, worldDirJOML.z - origin.z)
                        closestResult = BlockHitResult(
                           worldHit,
                           Direction.getNearest(worldDir.x, worldDir.y, worldDir.z),
                           BlockPos.containing(worldHit as Position),
                           localResult.isInside()
                        )
                     }
                  }
               }
            }
         }
      } catch (var33: Exception) {
      }

      return closestResult
   }

   @JvmStatic
   public fun processExplosionOnSubLevels(
      world: Level,
      center: Vec3,
      radius: Float,
      damage: Float,
      explosion: Explosion,
      damageCalculator: ExplosionDamageCalculator
   ) {
      try {
         val searchAABB: AABB = AABB(center.x - radius, center.y - radius, center.z - radius, center.x + radius, center.y + radius, center.z + radius)

         for (subLevelAccess in SableCompanion.INSTANCE
            .getAllIntersecting(
               world, BoundingBox3d(searchAABB.minX, searchAABB.minY, searchAABB.minZ, searchAABB.maxX, searchAABB.maxY, searchAABB.maxZ) as BoundingBox3dc
            )) {
            val var10000: SubLevel = subLevelAccess as? SubLevel
            if ((subLevelAccess as? SubLevel) != null) {
               val var34: Level = var10000.getLevel()
               if (var34 != null) {
                  val subLevelWorld: Level = var34
                  val pose: Pose3d = (subLevelAccess as SubLevel).logicalPose()
                  val localCenterJOML: Vector3d = pose.transformPositionInverse(Vector3d(center.x, center.y, center.z))
                  val localCenter: Vec3 = Vec3(localCenterJOML.x, localCenterJOML.y, localCenterJOML.z)
                  val localMinPos: BlockPos = BlockPos.containing(
                     localCenter.x - (double)radius * 1.3, localCenter.y - (double)radius * 1.3, localCenter.z - (double)radius * 1.3
                  )
                  val localMaxPos: BlockPos = BlockPos.containing(
                     localCenter.x + (double)radius * 1.3, localCenter.y + (double)radius * 1.3, localCenter.z + (double)radius * 1.3
                  )
                  val random: RandomSource = var34.random
                  val qualified: java.util.List = ArrayList()
                  BlockPos.betweenClosedStream(localMinPos, localMaxPos).forEach({ p0: Any ->
                     `$tmp0`(p0)
                  })
                  val var22: java.util.Iterator = qualified.iterator()

                  while (var22.hasNext()) {
                     val localBlockPos: BlockPos = (var22.next() as Pair).component1() as BlockPos
                     val blockState: BlockState = subLevelWorld.getBlockState(localBlockPos)
                     if (!blockState.isAir()) {
                        val worldDropCenter: Vector3d = pose.transformPosition(
                           Vector3d((double)localBlockPos.getX() + 0.5, (double)localBlockPos.getY() + 0.5, (double)localBlockPos.getZ() + 0.5)
                        )
                        val worldDropPos: BlockPos = BlockPos.containing(worldDropCenter.x, worldDropCenter.y, worldDropCenter.z)
                        val dropList: java.util.List = ArrayList()
                        blockState.onExplosionHit(subLevelWorld, localBlockPos, explosion, { stack: ItemStack, var3: BlockPos ->
                           val var10000: SableCompatHandler = INSTANCE
                           var10000.addOrAppendStack(`$dropList`, stack, `$worldDropPos`)
                        })

                        for (var30 in dropList) {
                           net.minecraft.world.level.block.Block.popResource(world, var30.component2() as BlockPos, var30.component1() as ItemStack)
                        }
                     }
                  }
               }
            }
         }
      } catch (var33: Exception) {
      }
   }

   private fun addOrAppendStack(drops: MutableList<Pair<ItemStack, BlockPos>>, stack: ItemStack, pos: BlockPos) {
      var i: Int = 0

      for (var5 in drops.size()..i) {
         val pair: Pair = drops.get(i) as Pair
         val itemstack: ItemStack = pair.getFirst() as ItemStack
         if (ItemEntity.areMergable(itemstack, stack)) {
            drops.set(i, Pair(ItemEntity.merge(itemstack, stack, 16), pair.getSecond()))
            if (stack.isEmpty()) {
               return
            }
         }
      }

      drops.add(Pair(stack, pos))
   }

   @JvmStatic
   public fun isOnSubLevelGround(level: Level, testObbAabb: AABB): Boolean {
      var searchBounds: Boolean
      try {
         for (subLevelAccess in SableCompanion.INSTANCE
            .getAllIntersecting(
               level,
               BoundingBox3d(testObbAabb.minX, testObbAabb.minY, testObbAabb.minZ, testObbAabb.maxX, testObbAabb.maxY, testObbAabb.maxZ) as BoundingBox3dc
            )) {
            val var10000: SubLevel = subLevelAccess as? SubLevel
            if ((subLevelAccess as? SubLevel) != null) {
               val var19: Level = var10000.getLevel()
               if (var19 != null) {
                  val subLevelWorld: Level = var19
                  val pose: Pose3d = (subLevelAccess as SubLevel).logicalPose()
                  val var20: SableCompatHandler.JOMLConversion = SableCompatHandler.JOMLConversion.INSTANCE
                  val var10001: Vec3 = testObbAabb.getCenter()
                  val localCenter: Vector3d = pose.transformPositionInverse(var20.toJOML(var10001 as Position))
                  val localBox: AABB = AABB(
                     localCenter.x - testObbAabb.getXsize() / 2.0,
                     localCenter.y - testObbAabb.getYsize() / 2.0,
                     localCenter.z - testObbAabb.getZsize() / 2.0,
                     localCenter.x + testObbAabb.getXsize() / 2.0,
                     localCenter.y + testObbAabb.getYsize() / 2.0,
                     localCenter.z + testObbAabb.getZsize() / 2.0
                  )
                  val var17: java.util.Iterator = BlockPos.betweenClosedStream(
                        BlockPos.containing(localBox.minX, localBox.minY, localBox.minZ), BlockPos.containing(localBox.maxX, localBox.maxY, localBox.maxZ)
                     )
                     .iterator()

                  while (var17.hasNext()) {
                     val var18: BlockPos = var17.next() as BlockPos
                     val state: BlockState = subLevelWorld.getBlockState(var18)
                     if (!state.isAir() && !state.getCollisionShape(subLevelWorld as BlockGetter, var18).isEmpty()) {
                        return true
                     }
                  }
               }
            }
         }

         searchBounds = false
      } catch (var15: Exception) {
         searchBounds = false
      }

      return searchBounds
   }

   private fun transformAabbToWorld(pose: Pose3dc, local: AABB): AABB {
      val corners: Array<Vector3d> = arrayOf(
         Vector3d(local.minX, local.minY, local.minZ),
         Vector3d(local.minX, local.minY, local.maxZ),
         Vector3d(local.minX, local.maxY, local.minZ),
         Vector3d(local.minX, local.maxY, local.maxZ),
         Vector3d(local.maxX, local.minY, local.minZ),
         Vector3d(local.maxX, local.minY, local.maxZ),
         Vector3d(local.maxX, local.maxY, local.minZ),
         Vector3d(local.maxX, local.maxY, local.maxZ)
      )
      var var20: Double = java.lang.Double.MAX_VALUE
      var wyMin: Double = java.lang.Double.MAX_VALUE
      var wzMin: Double = java.lang.Double.MAX_VALUE
      var wxMax: Double = -java.lang.Double.MAX_VALUE
      var wyMax: Double = -java.lang.Double.MAX_VALUE
      var wzMax: Double = -java.lang.Double.MAX_VALUE

      for (c in corners) {
         val w: Vector3d = pose.transformPosition(c)
         if (w.x < var20) {
            var20 = w.x
         }

         if (w.y < wyMin) {
            wyMin = w.y
         }

         if (w.z < wzMin) {
            wzMin = w.z
         }

         if (w.x > wxMax) {
            wxMax = w.x
         }

         if (w.y > wyMax) {
            wyMax = w.y
         }

         if (w.z > wzMax) {
            wzMax = w.z
         }
      }

      return AABB(var20, wyMin, wzMin, wxMax, wyMax, wzMax)
   }

   private object JOMLConversion {
      public fun toJOML(pos: Position): Vector3d {
         return Vector3d(pos.x(), pos.y(), pos.z())
      }
   }
}
