package com.atsuishio.superbwarfare.client

import kotlin.jvm.internal.Intrinsics
import net.minecraft.client.MouseHandler
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.phys.Vec2
import org.joml.Vector3f
import org.lwjgl.glfw.GLFW

public object MouseMovementHandler {
   public final lateinit var delta: Vec2
      internal set

   public final lateinit var lastPos: Vec2
      internal set

   public final lateinit var vel: Vec2
      internal set

   private final lateinit var mouseHandler: MouseHandler
   private final var mouseLockActive: Boolean
   private final var savedRot: Vector3f = Vector3f()

   @JvmStatic
   public fun getMousePos(): Vec2 {
      var var10000: MouseHandler = mouseHandler
      if (mouseHandler == null) {
         Intrinsics.throwUninitializedPropertyAccessException("mouseHandler")
         var10000 = null
      }

      if (var10000.isMouseGrabbed()) {
         val var4: Vec2 = Vec2
         var var10002: MouseHandler = mouseHandler
         if (mouseHandler == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mouseHandler")
            var10002 = null
         }

         val var5: Float = (float)var10002.xpos()
         var var10003: MouseHandler = mouseHandler
         if (mouseHandler == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mouseHandler")
            var10003 = null
         }

         var4./* $VF: Unable to resugar constructor */<init>(var5, (float)var10003.ypos())
         return var4
      } else {
         val x: DoubleArray = doubleArrayOf(0.0)
         val var3: DoubleArray = doubleArrayOf(0.0)
         GLFW.glfwGetCursorPos(mc.getWindow().getWindow(), x, var3)
         return Vec2((float)x[0], (float)var3[0])
      }
   }

   @JvmStatic
   public fun resetCenter() {
      INSTANCE.delta = Vec2(0.0F, 0.0F)
      INSTANCE.vel = Vec2(0.0F, 0.0F)
      INSTANCE.lastPos = getMousePos()
   }

   @JvmStatic
   public fun init() {
      INSTANCE.delta = Vec2(0.0F, 0.0F)
      INSTANCE.vel = Vec2(0.0F, 0.0F)
      mouseHandler = mc.mouseHandler
      INSTANCE.lastPos = getMousePos()
   }

   @JvmStatic
   public fun getX(useVelocity: Boolean): Float {
      return if (useVelocity) INSTANCE.vel.x else INSTANCE.delta.x
   }

   @JvmStatic
   public fun getY(useVelocity: Boolean): Float {
      return if (useVelocity) INSTANCE.vel.y else INSTANCE.delta.y
   }

   @JvmStatic
   public fun activateMouseLock() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         savedRot.x = var10000.getXRot()
         savedRot.y = var10000.getYRot()
         savedRot.z = 0.0F
         mouseLockActive = true
         INSTANCE.lastPos = getMousePos()
      }
   }

   @JvmStatic
   public fun deactivateMouseLock() {
      mouseLockActive = false
   }

   @JvmStatic
   public fun cancelPlayerTurn() {
      if (mouseLockActive) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            var10000.turn((double)(savedRot.y - var10000.getYRot()) / 0.15, (double)(savedRot.x - var10000.getXRot()) / 0.15)
            var10000.xBob = savedRot.x
            var10000.yBob = savedRot.y
            var10000.xBobO = savedRot.x
            var10000.yBobO = savedRot.y
         }
      }
   }
}
