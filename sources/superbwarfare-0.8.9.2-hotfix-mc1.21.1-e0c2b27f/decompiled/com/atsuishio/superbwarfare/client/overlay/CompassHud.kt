package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class CompassHud {
   public final var baseTexture: ResourceLocation
      internal set

   public final var needleTexture: ResourceLocation
      internal set

   public final var x: Float
      internal set

   public final var y: Float
      internal set

   public final var size: Float
      internal set

   public fun render(guiGraphics: GuiGraphics, vehicle: VehicleEntity, screenWidth: Int, screenHeight: Int, partialTick: Float) {
      val actualX: Float = if (this.x < 0.0F) screenWidth + this.x else this.x
      val actualY: Float = if (this.y < 0.0F) screenHeight + this.y else this.y
      val centerX: Float = actualX + this.size / 2
      val centerY: Float = actualY + this.size / 2
      val poseStack: PoseStack = guiGraphics.pose()
      poseStack.pushPose()
      poseStack.rotateAround(Axis.ZP.rotationDegrees(-vehicle.getYaw(partialTick) - (float)180), centerX, centerY, 0.0F)
      RenderHelper.preciseBlit(guiGraphics, this.baseTexture, actualX, actualY, 0.0F, 0.0F, this.size, this.size, this.size, this.size)
      poseStack.popPose()
      RenderHelper.preciseBlit(guiGraphics, this.needleTexture, actualX, actualY, 0.0F, 0.0F, this.size, this.size, this.size, this.size)
   }

   public companion object {
      public final val DEFAULT_BASE: ResourceLocation
      public final val DEFAULT_NEEDLE: ResourceLocation
   }
}
