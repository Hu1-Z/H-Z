package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import com.atsuishio.superbwarfare.client.animation.AnimationTimer
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object HeatBarOverlay : CommonOverlay("heat_bar") {
   private final val TEXTURE: ResourceLocation = Mod.Companion.loc("textures/overlay/heat_bar/heat_bar.png")
   private final val ANIMATION_TIMER: AnimationTimer = AnimationTimer(200L, 0L, 2, null).animation(AnimationCurves.EASE_IN_QUART)

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.ENABLE_HEAT_BAR_HUD.get() as java.lang.Boolean
   }

   public override fun RenderContext.render() {
      val heat: Double = 0.0
      val vehicle: Entity = `$this$render`.player.getVehicle()
      val var10000: Double
      if (!ClientEventHandler.isEditing
         && `$this$render`.player.getMainHandItem().getItem() is GunItem
         && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity))) {
         val var22: GunData.Companion = GunData.Companion
         val var10001: ItemStack = `$this$render`.player.getMainHandItem()
         var10000 = GunData.Companion.from$default(var22, var10001, null, 2, null).heat.get()
      } else {
         var10000 = 0.0
      }

      val currentTime: Long = System.currentTimeMillis()
      if (var10000 <= 0.0) {
         ANIMATION_TIMER.forward(currentTime)
      } else {
         ANIMATION_TIMER.beginForward(currentTime)
      }

      if (!ANIMATION_TIMER.finished(currentTime)) {
         val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
         poseStack.pushPose()
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         val i: Int = (`$this$render`.screenWidth - 16) / 2
         val j: Int = (`$this$render`.screenHeight - 64) / 2
         val var23: Int = i + 64
         var var25: Any = DisplayConfig.HEAT_BAR_HUD_X_OFFSET.get()
         val posX: Float = var23 + (var25 as java.lang.Number).intValue() + ANIMATION_TIMER.lerp(0.0F, 5.0F, currentTime)
         val var24: Int = j + 6
         var25 = DisplayConfig.HEAT_BAR_HUD_Y_OFFSET.get()
         val posY: Float = var24 + (var25 as java.lang.Number).intValue()
         val alpha: Float = ANIMATION_TIMER.lerp(1.0F, 0.0F, currentTime)
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha)
         RenderHelper.preciseBlit(`$this$render`.guiGraphics, TEXTURE, posX, posY, 0.0F, 0.0F, 9.25F, 58.25F, (float)16, (float)64)
         val rate: Float = (float)Mth.clamp(var10000 / 100.0, 0.0, 1.0)
         val barHeight: Float = 56 * rate
         poseStack.pushPose()
         val color: Int = if (rate >= 0.795F) this.calculateGradientColor(rate) else 16777215
         RenderSystem.setShaderColor((float)ARGB32.red(color) / 255.0F, (float)ARGB32.green(color) / 255.0F, (float)ARGB32.blue(color) / 255.0F, alpha)
         RenderHelper.preciseBlit(
            `$this$render`.guiGraphics, TEXTURE, posX + 2.5F, posY + 1.5F + (float)56 - barHeight, 10.5F, 0.0F, 2.25F, barHeight, (float)16, (float)64
         )
         poseStack.popPose()
         RenderSystem.depthMask(true)
         RenderSystem.defaultBlendFunc()
         RenderSystem.enableDepthTest()
         RenderSystem.disableBlend()
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         poseStack.popPose()
      }
   }

   public fun calculateGradientColor(rate: Float): Int {
      val normalized: Float = (Mth.clamp(rate, 0.795F, 1.0F) - 0.795F) / 0.20499998F
      return 255 shl 16 or (int)(255 * (1 - normalized)) shl 8 or (int)(255 * (1 - normalized))
   }
}
