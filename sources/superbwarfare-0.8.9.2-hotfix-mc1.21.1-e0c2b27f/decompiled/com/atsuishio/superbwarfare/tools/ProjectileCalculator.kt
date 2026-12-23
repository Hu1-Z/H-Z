package com.atsuishio.superbwarfare.tools

import net.minecraft.core.BlockPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.CollisionContext

public object ProjectileCalculator {
   private const val HORIZONTAL_STEP: Double = 1.0
   private const val MAX_STEPS: Int = 4096

   @JvmStatic
   public fun calculatePreciseImpactPoint(level: Level, startPos: Vec3, launchVector: Vec3, velocity: Double, gravity: Double): Vec3 {
      val dir: Vec3 = launchVector.normalize()
      val vx: Double = dir.x * velocity
      val vy: Double = dir.y * velocity
      val vz: Double = dir.z * velocity
      val horizontalSpeed: Double = Math.sqrt(vx * vx + dir.z * velocity * (dir.z * velocity))
      if (horizontalSpeed < 1.0E-6) {
         return INSTANCE.calculateVerticalImpact(level, startPos)
      } else {
         val dt: Double = 1.0 / horizontalSpeed
         var t: Double = 0.0
         var prevX: Double = startPos.x
         var prevY: Double = startPos.y
         var prevZ: Double = startPos.z

         repeat(4095) { step ->
            t += dt
            val x: Double = startPos.x + vx * t
            val y: Double = startPos.y + vy * t + 0.5 * gravity * t * t
            val z: Double = startPos.z + vz * t
            if (y < level.getMinBuildHeight()) {
               return INSTANCE.raycastOrClamp(level, Vec3(prevX, prevY, prevZ), Vec3(x, y, z), (double)level.getMinBuildHeight())
            }

            val blockX: Int = (int)x
            val blockZ: Int = (int)z
            if (level.hasChunk(blockX shr 4, (int)z shr 4)) {
               val terrainHeight: Double = level.getHeight(Types.MOTION_BLOCKING, blockX, blockZ)
               if (y <= terrainHeight) {
                  return INSTANCE.preciseImpactRaycast(level, Vec3(prevX, prevY, prevZ), Vec3(x, y, z), terrainHeight)
               }
            }

            prevX = x
            prevY = y
            prevZ = z
         }

         return Vec3(prevX, prevY, prevZ)
      }
   }

   private fun calculateVerticalImpact(level: Level, startPos: Vec3): Vec3 {
      val bx: Int = (int)startPos.x
      val bz: Int = (int)startPos.z
      if (!level.hasChunk(bx shr 4, (int)startPos.z shr 4)) {
         return this.fallbackToWorldBottom(startPos, level.getMinBuildHeight())
      } else if (level.canSeeSky(BlockPos(bx, RangesKt.coerceIn((int)startPos.y, level.getMinBuildHeight(), level.getMaxBuildHeight() - 1), bz))) {
         val var13: Double = level.getHeight(Types.MOTION_BLOCKING, bx, bz)
         val hit: BlockHitResult = level.clip(
            ClipContext(
               Vec3(startPos.x, Math.max(startPos.y, var13) + (double)2, startPos.z),
               Vec3(startPos.x, (double)level.getMinBuildHeight() - (double)1, startPos.z),
               Block.COLLIDER,
               Fluid.ANY,
               CollisionContext.empty()
            )
         )
         if (hit.getType() === Type.BLOCK) {
            val var15: Vec3 = hit.getLocation()
            return var15
         } else {
            return Vec3(startPos.x, var13, startPos.z)
         }
      } else {
         val hitx: BlockHitResult = level.clip(
            ClipContext(
               startPos, Vec3(startPos.x, (double)level.getMinBuildHeight() - (double)1, startPos.z), Block.COLLIDER, Fluid.ANY, CollisionContext.empty()
            )
         )
         if (hitx.getType() === Type.BLOCK) {
            val var10000: Vec3 = hitx.getLocation()
            return var10000
         } else {
            return Vec3(startPos.x, level.getMinBuildHeight(), startPos.z)
         }
      }
   }

   private fun raycastOrClamp(level: Level, start: Vec3, end: Vec3, minY: Double): Vec3 {
      val hit: BlockHitResult = level.clip(
         ClipContext(start, Vec3(end.x, Math.max(end.y, minY - (double)1), end.z), Block.COLLIDER, Fluid.ANY, CollisionContext.empty())
      )
      if (hit.getType() === Type.BLOCK) {
         val var10000: Vec3 = hit.getLocation()
         return var10000
      } else {
         return Vec3(end.x, minY, end.z)
      }
   }

   private fun preciseImpactRaycast(level: Level, prev: Vec3, current: Vec3, terrainHeight: Double): Vec3 {
      val hit: BlockHitResult = level.clip(
         ClipContext(
            Vec3(current.x, terrainHeight + (double)2, current.z),
            Vec3(current.x, terrainHeight - (double)2, current.z),
            Block.COLLIDER,
            Fluid.ANY,
            CollisionContext.empty()
         )
      )
      if (hit.getType() === Type.BLOCK) {
         val var10: Vec3 = hit.getLocation()
         return var10
      } else {
         val hit2: BlockHitResult = level.clip(ClipContext(prev, current, Block.COLLIDER, Fluid.ANY, CollisionContext.empty()))
         if (hit2.getType() === Type.BLOCK) {
            val var10000: Vec3 = hit2.getLocation()
            return var10000
         } else {
            return Vec3(current.x, terrainHeight, current.z)
         }
      }
   }

   private fun fallbackToWorldBottom(startPos: Vec3, minBuildHeight: Int): Vec3 {
      return Vec3(startPos.x, minBuildHeight, startPos.z)
   }
}
