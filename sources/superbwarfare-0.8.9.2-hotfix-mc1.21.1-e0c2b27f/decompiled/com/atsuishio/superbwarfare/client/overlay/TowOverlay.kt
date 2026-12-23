package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpTowEntity
import com.atsuishio.superbwarfare.entity.vehicle.TowEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object TowOverlay : CommonOverlay("tow") {
   private final val SPYGLASS: ResourceLocation = Mod.Companion.loc("textures/overlay/spyglass/spyglass.png")
   private final var scopeScale: Float = 1.0F

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle !is TowEntity
            && (
               vehicle !is SodayoPickUpTowEntity
                  || (vehicle as SodayoPickUpTowEntity).getTurretControllerIndex()
                     != (vehicle as SodayoPickUpTowEntity).getSeatIndex(`$this$render`.player as Entity)
            )
         || !ClientEventHandler.zoomVehicle && `$this$render`.mc.options.getCameraType() != CameraType.FIRST_PERSON) {
         scopeScale = 1.0F
      } else {
         poseStack.pushPose()
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         scopeScale = (float)Mth.lerp(
            (double)(0.5F * `$this$render`.deltaFrame), (double)scopeScale, (double)1.35F + (double)0.2F * ClientEventHandler.boltMove
         )
         val f: Float = Math.min(`$this$render`.screenWidth, `$this$render`.screenHeight)
         val f1: Float = Math.min((float)`$this$render`.screenWidth / f, (float)`$this$render`.screenHeight / f) * scopeScale
         val i: Float = Mth.floor(f * f1)
         val j: Float = Mth.floor(f * f1)
         RenderHelper.preciseBlit(
            `$this$render`.guiGraphics,
            SPYGLASS,
            ((float)`$this$render`.screenWidth - i) / (float)2 - (float)2 * (i * (float)21 / (float)9) / (float)7,
            ((float)`$this$render`.screenHeight - j) / (float)2,
            0.0F,
            0.0F,
            i * (float)21 / (float)9,
            j,
            i * (float)21 / (float)9,
            j
         )
         poseStack.popPose()
      }
   }
}
