package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.RenderType
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object StaminaOverlay : CommonOverlay("stamina") {
   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.STAMINA_HUD.get() as java.lang.Boolean && !ClientEventHandler.isEditing
   }

   public override fun RenderContext.render() {
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity)) {
         if (!(ClientEventHandler.switchTime <= 0.0)) {
            `$this$render`.guiGraphics.pose().pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            if (ClientEventHandler.exhaustion) {
               RenderSystem.setShaderColor(1.0F, 0.0F, 0.0F, (float)Mth.clamp(ClientEventHandler.switchTime, 0.0, 1.0))
            } else {
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)Mth.clamp(ClientEventHandler.switchTime, 0.0, 1.0))
            }

            RenderHelper.fill(
               `$this$render`.guiGraphics,
               RenderType.guiOverlay(),
               (float)`$this$render`.w / (float)2 - (float)90,
               (float)(`$this$render`.h - 23),
               (float)`$this$render`.w / (float)2 + (float)90,
               (float)(`$this$render`.h - 24),
               -90.0F,
               -16777216
            )
            RenderHelper.fill(
               `$this$render`.guiGraphics,
               RenderType.guiOverlay(),
               (float)`$this$render`.w / (float)2 - (float)90,
               (float)(`$this$render`.h - 23),
               (float)((double)((float)`$this$render`.w / 2.0F + (float)90) - 1.8 * (double)ClientEventHandler.stamina),
               (float)(`$this$render`.h - 24),
               -90.0F,
               -1
            )
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            `$this$render`.guiGraphics.pose().popPose()
         }
      }
   }
}
