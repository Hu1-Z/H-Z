package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object IglaHudOverlay : CommonOverlay("igla_9k38_hud") {
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_diamond.png")
   private final val PART_1: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/part_1.png")
   private final val PART_2: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/part_2.png")
   private final val PART_3: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/part_3.png")
   private final val PART_4: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/part_4.png")
   private final val HOLD: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/hold.png")
   private final val SHOOT: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/shoot.png")
   private final val IGLA_SCOPE: ResourceLocation = Mod.Companion.loc("textures/overlay/igla_9k38/igla_scope.png")
   private final var scopeScale: Float = 1.0F
   private final var lerpSeeking: Float = 1.0F

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && !ClientEventHandler.isEditing
   }

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity)) {
         if (stack.getItem() === ModItems.IGLA_9K38.get() && ClientEventHandler.zoomPos > 0.83 && `$this$render`.isFirstPerson && ClientEventHandler.zoom) {
            val var10000: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
            poseStack.pushPose()
            val moveX: Float = (float)(
               -32 * ClientEventHandler.turnRot[1]
                  - (if (`$this$render`.player.isSprinting()) 100 else 67) * ClientEventHandler.movePosX
                  + 3 * ClientEventHandler.cameraRot[2]
            )
            val moveY: Float = (float)(
               -32 * ClientEventHandler.turnRot[0]
                  + 100 * (float)ClientEventHandler.velocityY
                  - (if (`$this$render`.player.isSprinting()) 100 else 67) * ClientEventHandler.movePosY
                  - 12 * ClientEventHandler.boltMove
                  + 3 * ClientEventHandler.cameraRot[1]
            )
            scopeScale = (float)Mth.lerp(
               (double)(0.5F * `$this$render`.deltaFrame), (double)scopeScale, (double)1.35F + (double)0.2F * ClientEventHandler.boltMove
            )
            val f: Float = Math.min(`$this$render`.screenWidth, `$this$render`.screenHeight)
            val f1: Float = Math.min((float)`$this$render`.screenWidth / f, (float)`$this$render`.screenHeight / f) * scopeScale
            val i: Float = Mth.floor(f * f1)
            val j: Float = Mth.floor(f * f1)
            val var26: Vec3 = `$this$render`.camera.getPosition().add(Vec3(`$this$render`.camera.getLookVector()))
            val pCross: Vec3 = VectorToolKt.worldToScreen(var26)
            val x0: Float = (float)pCross.x + 4 * moveX
            val y0: Float = (float)pCross.y + 4 * moveY
            val combinedLightLevel: Int = `$this$render`.player.level().getMaxLocalRawBrightness(`$this$render`.player.blockPosition())
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(
               (float)combinedLightLevel / (float)15, (float)combinedLightLevel / (float)15, (float)combinedLightLevel / (float)15, 1.0F
            )
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics, IGLA_SCOPE, x0 - 1.5F * i, y0 - 1.5F * j, 0.0F, 0.0F, (float)3 * i, (float)3 * j, (float)3 * i, (float)3 * j
            )
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            val var27: Player = `$this$render`.player as Player
            val var10001: Vec3 = `$this$render`.cameraPos
            val var10002: Vec3 = `$this$render`.player.getViewVector(`$this$render`.deltaFrame)
            if (TraceTool.findLookDecoy(var27, var10001, var10002, 512.0) == null) {
               val targetEntity: Entity = if (ClientEventHandler.lockOn) ClientEventHandler.lockingEntity else ClientEventHandler.seekingEntity
               val seekingTime: Int = ClientEventHandler.seekingTime
               lerpSeeking = Mth.lerp(
                  `$this$render`.deltaFrame,
                  lerpSeeking,
                  (float)Mth.clamp(data.get(GunProp.SEEK_TIME).intValue() - seekingTime, 0, data.get(GunProp.SEEK_TIME).intValue()) * 0.6F
               )
               if (targetEntity != null) {
                  val point: Vec3 = VectorToolKt.worldToScreen(VectorTool.lerpGetEntityBoundingBoxCenter(targetEntity, `$this$render`.partialTick))
                  val x: Float = (float)point.x
                  val y: Float = (float)point.y
                  poseStack.pushPose()
                  poseStack.translate(x, y, 0.0F)
                  RenderHelper.preciseBlit(`$this$render`.guiGraphics, FRAME, -12.0F, -12.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics, PART_1, (float)-12 - lerpSeeking, (float)-12 - lerpSeeking, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                  )
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics, PART_2, (float)-12 + lerpSeeking, (float)-12 - lerpSeeking, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                  )
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics, PART_3, (float)-12 - lerpSeeking, (float)-12 + lerpSeeking, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                  )
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics, PART_4, (float)-12 + lerpSeeking, (float)-12 + lerpSeeking, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                  )
                  if (seekingTime >= data.get(GunProp.SEEK_TIME).intValue() && data.ammo.get() > 0) {
                     RenderHelper.preciseBlit(`$this$render`.guiGraphics, SHOOT, -12.0F, -26.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  } else {
                     RenderHelper.preciseBlit(`$this$render`.guiGraphics, HOLD, -12.0F, -26.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  }

                  poseStack.pushPose()
                  val range: java.lang.String = FormatTool.format0D$default((double)`$this$render`.player.distanceTo(targetEntity), null, 2, null)
                  val width: Int = Minecraft.getInstance().font.width(range)
                  poseStack.scale(0.8F, 0.8F, 1.0F)
                  poseStack.translate(0.1F, 0.0F, 0.0F)
                  `$this$render`.guiGraphics
                     .drawString(Minecraft.getInstance().font, Component.literal(range) as Component, (int)(-((float)width) / (float)2), 14, 16766646, false)
                     poseStack.popPose()
                  poseStack.popPose()
               }
            }

            poseStack.popPose()
         } else {
            scopeScale = 1.0F
         }
      }
   }
}
