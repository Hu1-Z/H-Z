package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper
import com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MathTool
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Math

@OnlyIn(Dist.CLIENT)
public object LandVehicleHud {
   public const val ID: String = "@Land"
   private final val COMPASS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png")
   private final val ROLL_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png")
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/tv_frame.png")
   private final val LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/line.png")
   private final val BARREL: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/line.png")
   private final val BODY: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/body.png")
   private final val LEFT_WHEEL: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/left_wheel.png")
   private final val RIGHT_WHEEL: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/right_wheel.png")
   private final val ENGINE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/engine.png")

   public final var lerpRecoil: Float
      internal set

   public fun render(vehicle: VehicleEntity, player: LocalPlayer, gui: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      val mc: Minecraft = Minecraft.getInstance()
      if (vehicle.getSeatIndex(player as Entity) == vehicle.computed().turretControllerIndex) {
         val poseStack: PoseStack = gui.pose()
         val color: Int = vehicle.hudColor
         poseStack.pushPose()
         val recoil: Float = Mth.lerp(partialTick, (float)vehicle.recoilShakeO, (float)vehicle.recoilShake)
         lerpRecoil = Mth.lerp(0.1F * partialTick, lerpRecoil, recoil * (float)((double)2 * (Math.random() - (double)0.5F)))
         poseStack.translate(
            lerpRecoil * (float)6 + (float)screenWidth * 0.025F * recoil,
            recoil * (float)3 + (float)screenHeight * 0.025F * recoil - Mth.lerp(partialTick, vehicle.fakePitchO, vehicle.fakePitch),
            0.0F
         )
         poseStack.scale((float)1 - recoil * 0.05F, (float)1 - recoil * 0.05F, 1.0F)
         poseStack.rotateAround(
            Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + 2.5F * lerpRecoil), (float)screenWidth / 2.0F, (float)screenHeight / 2.0F, 0.0F
         )
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         if (Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
            RenderHelper.preciseBlit(
               gui,
               FRAME,
               -((float)(screenWidth / screenHeight * 48)) / (float)2,
               -((float)(screenWidth / screenHeight * 27)) / (float)2,
               10.0F,
               0.0F,
               0.0F,
               (float)(screenWidth + screenWidth / screenHeight * 48),
               (float)(screenHeight + screenWidth / screenHeight * 27),
               (float)(screenWidth + screenWidth / screenHeight * 48),
               (float)(screenHeight + screenWidth / screenHeight * 27)
            )
            RenderHelper.preciseBlitWithColor(
               gui, LINE, (float)screenWidth / 2.0F - (float)64, (float)(screenHeight - 56), 0.0F, 0.0F, 128.0F, 1.0F, 128.0F, 1.0F, color
            )
            RenderHelper.preciseBlitWithColor(
               gui,
               COMPASS,
               (float)screenWidth / (float)2 - (float)128,
               10.0F,
               (float)128 + 1.4222223F * player.getYRot(),
               0.0F,
               256.0F,
               16.0F,
               512.0F,
               16.0F,
               color
            )
            RenderHelper.preciseBlitWithColor(gui, ROLL_IND, (float)screenWidth / 2.0F - (float)8, 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color)
            RenderHelper.preciseBlitWithColor(
               gui,
               BARREL,
               (float)screenWidth / 2.0F + (float)112,
               (float)(screenHeight - 71),
               0.0F,
               0.0F,
               1.0F,
               16.0F,
               1.0F,
               16.0F,
               MathTool.getGradientColor(color, 16711680, (int)((float)100 - (float)100 * vehicle.turretHealth / vehicle.getTurretMaxHealth()), 2)
            )
            poseStack.pushPose()
            poseStack.rotateAround(
               Axis.ZP.rotationDegrees(Mth.lerp(partialTick, vehicle.turretYRotO, vehicle.turretYRot)),
               (float)screenWidth / 2.0F + (float)112,
               (float)(screenHeight - 56),
               0.0F
            )
            val bodyHeal: Int = (int)(100 - 100 * vehicle.health / vehicle.getMaxHealth())
            RenderHelper.preciseBlitWithColor(
               gui,
               BODY,
               (float)screenWidth / 2.0F + (float)96,
               (float)(screenHeight - 72),
               0.0F,
               0.0F,
               32.0F,
               32.0F,
               32.0F,
               32.0F,
               MathTool.getGradientColor(color, 16711680, bodyHeal, 2)
            )
            RenderHelper.preciseBlitWithColor(
               gui,
               LEFT_WHEEL,
               (float)screenWidth / 2.0F + (float)96,
               (float)(screenHeight - 72),
               0.0F,
               0.0F,
               32.0F,
               32.0F,
               32.0F,
               32.0F,
               MathTool.getGradientColor(color, 16711680, (int)((float)100 - (float)100 * vehicle.leftWheelHealth / vehicle.getLeftWheelMaxHealth()), 2)
            )
            RenderHelper.preciseBlitWithColor(
               gui,
               RIGHT_WHEEL,
               (float)screenWidth / 2.0F + (float)96,
               (float)(screenHeight - 72),
               0.0F,
               0.0F,
               32.0F,
               32.0F,
               32.0F,
               32.0F,
               MathTool.getGradientColor(color, 16711680, (int)((float)100 - (float)100 * vehicle.rightWheelHealth / vehicle.getRightWheelMaxHealth()), 2)
            )
            RenderHelper.preciseBlitWithColor(
               gui,
               ENGINE,
               (float)screenWidth / 2.0F + (float)96,
               (float)(screenHeight - 72),
               0.0F,
               0.0F,
               32.0F,
               32.0F,
               32.0F,
               32.0F,
               MathTool.getGradientColor(color, 16711680, (int)((float)100 - (float)100 * vehicle.mainEngineHealth / vehicle.getMainEngineMaxHealth()), 2)
            )
            poseStack.popPose()
            gui.drawString(
               mc.font,
               Component.literal(FormatTool.format0D(vehicle.getDeltaMovement().dot(vehicle.getViewVector(partialTick)) * (double)72, " km/h")) as Component,
               screenWidth / 2 + 160,
               screenHeight / 2 - 48,
               color,
               false
            )
            var var10004: Font = mc.font
            VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, gui, screenWidth, screenHeight, var10004)
            var lookAtEntity: Boolean = false
            val blockRange: Double = player.getEyePosition(1.0F)
               .distanceTo(
                  player.level()
                     .clip(
                        ClipContext(
                           player.getEyePosition(),
                           player.getEyePosition().add(player.getViewVector(1.0F).scale(512.0)),
                           Block.VISUAL,
                           Fluid.NONE,
                           player as Entity
                        )
                     )
                     .getLocation()
               )
               var entityRange: Double = 0.0
            if (OverlayTraceHandler.cameraMaxRangeEntity != null) {
               lookAtEntity = true
               entityRange = player.distanceTo(OverlayTraceHandler.cameraMaxRangeEntity)
            }

            if (lookAtEntity) {
               gui.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D(entityRange, " m")) as Component,
                  screenWidth / 2 - Minecraft.getInstance().font.width(FormatTool.format0D(entityRange, " m")) / 2,
                  screenHeight - 53,
                  color,
                  false
               )
            } else if (blockRange > 500.0) {
               gui.drawString(
                  Minecraft.getInstance().font,
                  Component.literal("---m") as Component,
                  screenWidth / 2 - Minecraft.getInstance().font.width("---m") / 2,
                  screenHeight - 53,
                  color,
                  false
               )
            } else {
               gui.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D(blockRange, " m")) as Component,
                  screenWidth / 2 - Minecraft.getInstance().font.width(FormatTool.format0D(blockRange, " m")) / 2,
                  screenHeight - 53,
                  color,
                  false
               )
            }

            gui.drawString(
               Minecraft.getInstance().font,
               Component.literal(
                  FormatTool.format0D$default((double)(100 - (int)((float)100 - (float)100 * vehicle.health / vehicle.getMaxHealth())), null, 2, null)
               ) as Component,
               screenWidth / 2 - 165,
               screenHeight / 2 - 46,
               MathTool.getGradientColor(color, 16711680, bodyHeal, 2),
               false
            )
            if (player === vehicle.getFirstPassenger()) {
               DecoyOverlayHelper.renderThirdPersonDecoyInfo(vehicle, gui, screenWidth / 2 - 165, screenHeight / 2 - 36, color)
            }

            val var10002: Player = player as Player
            val var10003: GunData = vehicle.getGunData(player as Entity)
            var10004 = mc.font
            VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(gui, vehicle, var10002, var10003, var10004, screenWidth, screenHeight, color)
         }

         poseStack.popPose()
      }
   }
}
