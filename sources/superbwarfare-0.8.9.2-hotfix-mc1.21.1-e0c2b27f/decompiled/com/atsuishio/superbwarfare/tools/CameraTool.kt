@file:JvmName(name = "CameraTool")

package com.atsuishio.superbwarfare.tools

import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4d
import org.joml.Vector4d

@OnlyIn(Dist.CLIENT)
public fun Vector4d.maxZoom(transform: Matrix4d): Vec3 {
   return getMaxZoom(transform, `$this$maxZoom`)
}

@OnlyIn(Dist.CLIENT)
public fun getMaxZoom(transform: Matrix4d, maxCameraPos: Vector4d): Vec3 {
   val vehiclePos: Vector4d = transform.transform(Vector4d(0.0, 0.0, 0.0, 1.0))
   val maxCameraPosVec3: Vec3 = Vec3(maxCameraPos.x, maxCameraPos.y, maxCameraPos.z)
   val var10000: LocalPlayer = localPlayer
   if (var10000 == null) {
      return maxCameraPosVec3
   } else {
      val vehiclePosVec3: Vec3 = Vec3(vehiclePos.x, vehiclePos.y, vehiclePos.z)
      val toVec: Vec3 = vehiclePosVec3.vectorTo(maxCameraPosVec3)
      val hitResult: BlockHitResult = var10000.level()
         .clip(ClipContext(vehiclePosVec3, vehiclePosVec3.add(toVec).add(toVec.normalize().scale(1.0)), Block.VISUAL, Fluid.NONE, var10000 as Entity))
         val var9: Vec3
      if (hitResult.getType() === Type.BLOCK) {
         val var8: Vec3 = hitResult.getLocation().add(toVec.normalize().scale(-1.0))
         var9 = var8
      } else {
         var9 = maxCameraPosVec3
      }

      return var9
   }
}
