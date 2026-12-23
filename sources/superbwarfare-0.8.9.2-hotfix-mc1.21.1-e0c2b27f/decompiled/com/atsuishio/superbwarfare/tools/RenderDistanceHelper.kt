package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import net.createmod.ponder.api.level.PonderLevel
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Matrix4f

@OnlyIn(Dist.CLIENT)
public object RenderDistanceHelper {
   private final var GUI_RENDER_TIMESTAMP: Long = -1L

   @JvmStatic
   public fun markGuiRenderTimestamp() {
      GUI_RENDER_TIMESTAMP = System.currentTimeMillis()
   }

   @JvmStatic
   public fun isInGui(): Boolean {
      return System.currentTimeMillis() - GUI_RENDER_TIMESTAMP < 100L
   }

   @JvmStatic
   public fun shouldRenderLOD(entity: VehicleEntity, poseStack: PoseStack, distance: Double): Boolean {
      if (isInGui()) {
         return false
      } else if (entity.level() is PonderLevel) {
         return false
      } else {
         var matrix: Int
         try {
            matrix = DisplayConfig.VEHICLE_LOD_DISTANCE.get() as Int
         } catch (var7: Exception) {
            matrix = -1
         }

         if (matrix < 0) {
            return false
         } else if (distance < matrix.intValue()) {
            return false
         } else {
            val var8: Matrix4f = poseStack.last().pose()
            return var8.m30() * var8.m30() + var8.m31() * var8.m31() + var8.m32() * var8.m32() >= distance * distance
         }
      }
   }
}
