package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.FormatTool
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Math

@OnlyIn(Dist.CLIENT)
public class Ac130GunnerHud {
   public final var lerpRecoil: Float
      internal set

   private final var cachedRange: Double
   private final var cachedBlockPos: BlockPos?
   private final var cachedIsEntity: Boolean
   private final var lastRangeTick: Int = -1

   public fun render(vehicle: VehicleEntity, player: Player, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      val mc: Minecraft = mc
      val poseStack: PoseStack = guiGraphics.pose()
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(player as Entity))
      if (var10000 != null) {
         if (vehicle.hasWeapon(vehicle.getSeatIndex(player as Entity))
            && (ClientEventHandler.zoomVehicle || mc.options.getCameraType() === CameraType.FIRST_PERSON)) {
            val color: Int = var10000.get(GunProp.CROSSHAIR_COLOR).get()
            val recoil: Float = Mth.lerp(partialTick, (float)vehicle.recoilShakeO, (float)vehicle.recoilShake)
            this.lerpRecoil = Mth.lerp(0.1F * partialTick, this.lerpRecoil, recoil * (float)((double)2 * (Math.random() - (double)0.5F)))
            val pitch: Float = Mth.lerp(partialTick, vehicle.fakePitchO, vehicle.fakePitch)
            poseStack.pushPose()
            poseStack.translate(
               this.lerpRecoil * (float)6 + (float)screenWidth * 0.025F * recoil, recoil * (float)3 + (float)screenHeight * 0.025F * recoil - pitch, 0.0F
            )
            poseStack.scale((float)1 - recoil * 0.05F, (float)1 - recoil * 0.05F, 1.0F)
            poseStack.rotateAround(
               Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + 2.5F * this.lerpRecoil),
               (float)screenWidth / 2.0F,
               (float)screenHeight / 2.0F,
               0.0F
            )
            val var10003: GunData = vehicle.getGunData(player as Entity)
            var var10004: Font = mc.font
            VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, player, var10003, var10004, screenWidth, screenHeight, color)
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            RenderHelper.preciseBlitWithColor(
               guiGraphics,
               COMPASS,
               (float)screenWidth / (float)2 - (float)128,
               10.0F,
               (float)128 - 1.4222223F * (float)VehicleVecUtils.getYRotFromVector(Vec3(mc.gameRenderer.getMainCamera().getLookVector())),
               0.0F,
               256.0F,
               16.0F,
               512.0F,
               16.0F,
               color
            )
            RenderHelper.preciseBlitWithColor(guiGraphics, ROLL_IND, (float)screenWidth / 2.0F - (float)8, 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color)
            RenderSystem.enableBlend()
            RenderHelper.preciseBlit(
               guiGraphics,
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
               guiGraphics, LINE, (float)screenWidth / 2.0F - (float)64, (float)(screenHeight - 56), 0.0F, 0.0F, 128.0F, 1.0F, 128.0F, 1.0F, color
            )
            guiGraphics.drawString(
               mc.font,
               Component.literal(FormatTool.format0D(vehicle.absoluteSpeed * (double)72, " km/h")) as Component,
               screenWidth / 2 + 160,
               screenHeight / 2 - 48,
               color,
               false
            )
            guiGraphics.drawString(
               Minecraft.getInstance().font,
               Component.literal(FormatTool.format0D(vehicle.getY(), " m")) as Component,
               screenWidth / 2 + 160,
               screenHeight / 2 - 39,
               color,
               false
            )
            var10004 = mc.font
            VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, var10004)
            if (vehicle.tickCount != this.lastRangeTick) {
               this.lastRangeTick = vehicle.tickCount
               val width: Vec3 = player.level()
                  .clip(
                     ClipContext(
                        vehicle.getShootPosForHud(player as Entity, 1.0F),
                        vehicle.getShootPosForHud(player as Entity, 1.0F).add(vehicle.getShootDirectionForHud(player as Entity, 1.0F).scale(512.0)),
                        Block.VISUAL,
                        Fluid.NONE,
                        player as Entity
                     )
                  )
                  .getLocation()
                  this.cachedBlockPos = BlockPos.containing(width as Position)
               this.cachedRange = player.getEyePosition(1.0F).distanceTo(width)
               this.cachedIsEntity = false
               val coordStr: Entity = OverlayTraceHandler.cameraMaxRangeEntity
               if (OverlayTraceHandler.cameraMaxRangeEntity != null) {
                  this.cachedIsEntity = true
                  this.cachedRange = player.distanceTo(coordStr)
                  this.cachedBlockPos = coordStr.blockPosition()
               }
            }

            val var23: java.lang.String
            if (!this.cachedIsEntity && !(this.cachedRange <= 500.0)) {
               var23 = "---m"
            } else {
               val var20: BlockPos = this.cachedBlockPos
               val var22: java.lang.String = if (this.cachedBlockPos != null) " [${this.cachedBlockPos.getX()}, ${var20.getY()}, ${var20.getZ()}]" else ""
               var23 = "${FormatTool.format0D(this.cachedRange, " m")}$var22"
            }

            guiGraphics.drawString(
               Minecraft.getInstance().font,
               Component.literal(var23) as Component,
               screenWidth / 2 - Minecraft.getInstance().font.width(var23) / 2,
               screenHeight - 53,
               color,
               false
            )
            poseStack.popPose()
         }
      }
   }

   public companion object {
      public final val ROLL_IND: ResourceLocation
      public final val FRAME: ResourceLocation
      public final val LINE: ResourceLocation
      public final val COMPASS: ResourceLocation
      public final val BLOCK: ResourceLocation
   }
}
