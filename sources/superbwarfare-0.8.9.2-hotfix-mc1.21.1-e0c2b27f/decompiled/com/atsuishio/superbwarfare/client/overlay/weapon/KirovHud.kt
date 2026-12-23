package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.CompassHud
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.joml.Math

@OnlyIn(Dist.CLIENT)
public object KirovHud {
   public const val ID: String = "@Kirov"
   private final val BOMB_SCOPE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope.png")
   private final val BOMB_SCOPE_PITCH: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope_pitch.png")
   private final val BOMB_RING: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png")
   private final val compassHud: CompassHud

   public fun render(vehicle: VehicleEntity, player: Player, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      if (player === vehicle.getFirstPassenger()) {
         val poseStack: PoseStack = guiGraphics.pose()
         val var10000: GunData = vehicle.getGunData(player as Entity)
         if (var10000 != null) {
            poseStack.pushPose()
            val bomb: Boolean = var10000.get(GunProp.CROSSHAIR) == "@AirBomb"
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            val bombHitPosO: Vec3 = ClientEventHandler.bombHitPosO
            val bombHitPos: Vec3 = ClientEventHandler.bombHitPos
            val posCross: Vec3 = Vec3(
               Mth.lerp((double)partialTick, ClientEventHandler.bombHitPosO.x, ClientEventHandler.bombHitPos.x),
               Mth.lerp((double)partialTick, bombHitPosO.y, bombHitPos.y),
               Mth.lerp((double)partialTick, bombHitPosO.z, bombHitPos.z)
            )
            val pCross: Vec3 = VectorToolKt.worldToScreen(posCross)
            if (bomb && ClientEventHandler.zoomVehicle && VectorToolKt.canSee(posCross)) {
               val var28: Float = Math.min(screenWidth, screenHeight)
               val var29: Float = Math.min((float)screenWidth / var28, (float)screenHeight / var28)
               val var30: Int = Mth.floor(var28 * var29)
               val var31: Int = Mth.floor(var28 * var29)
               val var32: Float = (float)screenWidth / 2
               val var33: Float = (float)screenHeight / 2
               poseStack.pushPose()
               poseStack.translate(var32, var33, 0.0F)
               guiGraphics.drawString(mc.font, vehicle.thirdPersonAmmoComponent(var10000, player), 25, -11, 1, false)
               poseStack.popPose()
               RenderHelper.preciseBlit(
                  guiGraphics,
                  BOMB_SCOPE,
                  var32 - 1.5F * (float)var30,
                  var33 - 1.5F * (float)var31,
                  0.0F,
                  0.0F,
                  (float)(3 * var30),
                  (float)(3 * var31),
                  (float)(3 * var30),
                  (float)(3 * var31)
               )
               poseStack.pushPose()
               poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var32, var33, 0.0F)
               RenderHelper.preciseBlit(
                  guiGraphics,
                  BOMB_SCOPE_PITCH,
                  var32 - 1.5F * (float)var30,
                  var33 - 1.5F * (float)var31 - (float)4 * vehicle.getPitch(partialTick),
                  0.0F,
                  0.0F,
                  (float)(3 * var30),
                  (float)(3 * var31),
                  (float)(3 * var30),
                  (float)(3 * var31)
               )
               VehicleHudOverlay.renderKillIndicatorDynamic(
                  guiGraphics,
                  var32 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                  var33 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
               )
               poseStack.popPose()
            } else {
               compassHud.render(guiGraphics, vehicle, screenWidth, screenHeight, partialTick)
               poseStack.pushPose()
               poseStack.pushPose()
               if (VectorToolKt.canSee(posCross)) {
                  val x: Float = (float)pCross.x
                  val y: Float = (float)pCross.y
                  var xCross: Float = x
                  var yCross: Float = y
                  if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                     OldAircraftHud.INSTANCE.bombHitPosX = Mth.lerp(0.25 * (double)partialTick, OldAircraftHud.INSTANCE.bombHitPosX, (double)x)
                     OldAircraftHud.INSTANCE.bombHitPosY = Mth.lerp(0.25 * (double)partialTick, OldAircraftHud.INSTANCE.bombHitPosY, (double)y)
                     xCross = (float)OldAircraftHud.INSTANCE.bombHitPosX
                     yCross = (float)OldAircraftHud.INSTANCE.bombHitPosY
                  }

                  if (mc.options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
                     val cross: ResourceLocation = BOMB_RING
                     poseStack.pushPose()
                     poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), xCross, yCross, 0.0F)
                     poseStack.pushPose()
                     poseStack.translate(xCross, yCross, 0.0F)
                     poseStack.scale(0.75F, 0.75F, 1.0F)
                     guiGraphics.drawString(
                        mc.font,
                        vehicle.thirdPersonAmmoComponent(var10000, player),
                        25,
                        -9,
                        Mth.hsvToRgb(0.0F, (float)vehicle.getWeaponHeat(player as LivingEntity) / 100.0F, 1.0F),
                        false
                     )
                     DecoyOverlayHelper.renderThirdPersonDecoyInfo(vehicle, guiGraphics, 25, 1, -1)
                     poseStack.popPose()
                     RenderHelper.preciseBlit(guiGraphics, cross, xCross - 0.5F * 24.0F, yCross - 0.5F * 24.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                     VehicleHudOverlay.renderKillIndicatorDynamic(
                        guiGraphics,
                        xCross - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                        yCross - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                     )
                     poseStack.popPose()
                  }
               }

               poseStack.popPose()
               poseStack.popPose()
            }
         }
      }
   }

   @JvmStatic
   fun {
      val var0: CompassHud = CompassHud()
      var0.x = 130.0F
      var0.y = -76.0F
      var0.size = 72.0F
      compassHud = var0
   }
}
