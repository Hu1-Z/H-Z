package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.mojang.blaze3d.platform.Window
import net.minecraft.client.Camera
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector3fc
import org.joml.Vector3i
import org.joml.Vector4d

public operator fun Vec3.plus(other: Vec3): Vec3 {
   val var10000: Vec3 = `$this$plus`.add(other)
   return var10000
}

public operator fun Vec3.minus(other: Vec3): Vec3 {
   val var10000: Vec3 = `$this$minus`.subtract(other)
   return var10000
}

public operator fun Vec3.times(factor: Double): Vec3 {
   val var10000: Vec3 = `$this$times`.scale(factor)
   return var10000
}

public operator fun Vec3.div(factor: Double): Vec3 {
   val var10000: Vec3 = `$this$div`.scale((double)1 / factor)
   return var10000
}

public operator fun Vec3.unaryMinus(): Vec3 {
   val var10000: Vec3 = `$this$unaryMinus`.reverse()
   return var10000
}

public fun Vec3.toVector3d(): Vector3d {
   return Vector3d(`$this$toVector3d`.x, `$this$toVector3d`.y, `$this$toVector3d`.z)
}

public fun Vec3.toVector3i(): Vector3i {
   return Vector3i((int)`$this$toVector3i`.x, (int)`$this$toVector3i`.y, (int)`$this$toVector3i`.z)
}

public fun Vec3.toBlockPos(): BlockPos {
   return BlockPos((int)`$this$toBlockPos`.x, (int)`$this$toBlockPos`.y, (int)`$this$toBlockPos`.z)
}

public fun BlockPos.toVec3f(): Vector3f {
   return Vector3f(`$this$toVec3f`.getX(), `$this$toVec3f`.getY(), `$this$toVec3f`.getZ())
}

@OnlyIn(Dist.CLIENT)
public fun Vec3.worldToScreen(): Vec3 {
   val window: Window = mc.getWindow()
   val worldPosRel: Vector4d = Vector4d(mc.gameRenderer.getMainCamera().getPosition().reverse().add(`$this$worldToScreen`).toVector3f() as Vector3fc, 1.0)
   val projection: Matrix4f = ClientEventHandler.projectionMatrix
   if (ClientEventHandler.modelViewMatrix != null && ClientEventHandler.projectionMatrix != null) {
      worldPosRel.mul(ClientEventHandler.modelViewMatrix as Matrix4fc)
      worldPosRel.mul(projection as Matrix4fc)
   }

   val depth: Double = worldPosRel.w
   if (worldPosRel.w != 0.0) {
      worldPosRel.div(worldPosRel.w)
   }

   return Vec3(window.getGuiScaledWidth() * (0.5F + worldPosRel.x * 0.5F), window.getGuiScaledHeight() * (0.5F - worldPosRel.y * 0.5F), depth)
}

@OnlyIn(Dist.CLIENT)
@JvmName(name = "canSee")
public fun Vec3.canBeSeen(): Boolean {
   val camera: Camera = mc.gameRenderer.getMainCamera()
   val viewVec: Vec3 = Vec3(camera.getLookVector())
   val v1: Vec3 = camera.getPosition().vectorTo(`$this$canBeSeen`)
   return angleTo(v1, viewVec) < ClientEventHandler.fov
}

public fun Vec3.angleTo(other: Vec3): Double {
   val dot: Double = `$this$angleTo`.dot(other)
   if (dot == 0.0) {
      return 90.0
   } else {
      val thisLengthSq: Double = `$this$angleTo`.lengthSqr()
      val otherLengthSq: Double = other.lengthSqr()
      return if (thisLengthSq > 0.0 && otherLengthSq > 0.0)
         Math.toDegrees(Math.acos(RangesKt.coerceIn(dot / Math.sqrt(thisLengthSq * otherLengthSq), -1.0, 1.0)))
         else
         0.0
      }
}

public fun Vec3.randomPos(radius: Int): Vec3 {
   val var10001: Vec3 = Vec3(Math.random() * (double)radius, 0.0, 0.0).yRot((float)((double)360 * Math.random()) * (float) (Math.PI / 180.0))
   return plus(`$this$randomPos`, var10001)
}

public fun Vector3f.toVec3(): Vec3 {
   return Vec3(`$this$toVec3`.x, `$this$toVec3`.y, `$this$toVec3`.z)
}

public fun Vector3d.toVec3(): Vec3 {
   return Vec3(`$this$toVec3`.x, `$this$toVec3`.y, `$this$toVec3`.z)
}

public fun Vector3i.toVec3(): Vec3 {
   return Vec3(`$this$toVec3`.x, `$this$toVec3`.y, `$this$toVec3`.z)
}

public operator fun Vec2.plus(other: Vec2): Vec2 {
   val var10000: Vec2 = `$this$plus`.add(other)
   return var10000
}

public operator fun Vec2.times(factor: Float): Vec2 {
   val var10000: Vec2 = `$this$times`.scale(factor)
   return var10000
}

public operator fun Vec2.div(factor: Float): Vec2 {
   val var10000: Vec2 = `$this$div`.scale((float)1 / factor)
   return var10000
}

public operator fun Vec2.unaryMinus(): Vec2 {
   val var10000: Vec2 = `$this$unaryMinus`.negated()
   return var10000
}
