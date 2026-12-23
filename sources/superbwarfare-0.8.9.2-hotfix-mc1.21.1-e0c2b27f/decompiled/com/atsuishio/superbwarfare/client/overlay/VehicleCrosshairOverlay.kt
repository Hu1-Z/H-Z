package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MathTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger
import com.atsuishio.superbwarfare.tools.VectorToolKt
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
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.apache.logging.log4j.Logger
import org.joml.Math

@OnlyIn(Dist.CLIENT)
public object VehicleCrosshairOverlay : CommonOverlay("vehicle_crosshair") {
   private final val LOGGER: ResourceOnceLogger = ResourceOnceLogger()
   public final val CROSSHAIR_MAP: Map<String, ResourceLocation> =
      MapsKt.mapOf(
         arrayOf(
            TuplesKt.to("@VehicleUsApc", Mod.Companion.loc("textures/overlay/vehicle/crosshair/us_apc.png")),
            TuplesKt.to("@VehicleUsTank", Mod.Companion.loc("textures/overlay/vehicle/crosshair/us_tank.png")),
            TuplesKt.to("@VehicleRuApc", Mod.Companion.loc("textures/overlay/vehicle/crosshair/ru_apc.png")),
            TuplesKt.to("@VehicleCnTank", Mod.Companion.loc("textures/overlay/vehicle/crosshair/cn_tank.png")),
            TuplesKt.to("@VehicleCommonMissile", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_missile.png")),
            TuplesKt.to("@VehicleCommonSeekMissile", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_seek_missile.png")),
            TuplesKt.to("@VehicleCommonGun", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_gun.png")),
            TuplesKt.to("@VehicleCommonGunDynamic", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_gun.png")),
            TuplesKt.to("@VehicleCommonCannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cannon.png")),
            TuplesKt.to("@VehicleCommonCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cross.png")),
            TuplesKt.to("@VehicleDynamicCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_dynamic_cross.png")),
            TuplesKt.to("@VehicleFixedPoint", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_fixed_point.png")),
            TuplesKt.to("@VehicleCnHpjZooming", Mod.Companion.loc("textures/overlay/vehicle/crosshair/cn_hpj_zooming.png")),
            TuplesKt.to("@VehicleCommonCannonZooming", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cannon_zooming.png")),
            TuplesKt.to("@VehicleLaserCannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/laser_cannon.png")),
            TuplesKt.to("@AirCraftCommon", Mod.Companion.loc("textures/overlay/vehicle/aircraft/common.png")),
            TuplesKt.to("@AirCraftNacelle", Mod.Companion.loc("textures/overlay/vehicle/crosshair/nacelle.png")),
            TuplesKt.to("@AC130Gun", Mod.Companion.loc("textures/overlay/vehicle/crosshair/ac_130_gun.png")),
            TuplesKt.to("@AC130Cannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/ac_130_cannon.png")),
            TuplesKt.to("@NoCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/empty.png"))
         )
      )
      private final val CROSSHAIR_THIRD_CAMERA: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png")
   private final var scopeScale: Float = 1.0F

   public override fun shouldRender(): Boolean {
      val shouldRender: Boolean = super.shouldRender()
      if (!shouldRender) {
         this.resetScale()
      }

      return shouldRender
   }

   public override fun RenderContext.render() {
      val entity: Entity = `$this$render`.player.getVehicle()
      if (entity !is VehicleEntity) {
         this.resetScale()
      } else {
         val data: GunData = (entity as VehicleEntity).getGunData((entity as VehicleEntity).getSeatIndex(`$this$render`.player as Entity))
         if (data == null) {
            this.resetScale()
         } else {
            val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
            var crosshairPath: java.lang.String = data.get(GunProp.CROSSHAIR)
            if (crosshairPath == "@Empty") {
               this.resetScale()
            } else {
               if (ClientEventHandler.zoomVehicle && !(data.get(GunProp.CROSSHAIR_ZOOMING) == "@Empty")) {
                  crosshairPath = data.get(GunProp.CROSSHAIR_ZOOMING)
               }

               val color: Int = data.get(GunProp.CROSSHAIR_COLOR).get()
               poseStack.pushPose()
               val recoil: Float = Mth.lerp(
                  `$this$render`.partialTick, (float)(entity as VehicleEntity).recoilShakeO, (float)(entity as VehicleEntity).recoilShake
               )
               poseStack.translate(
                  LandVehicleHud.INSTANCE.lerpRecoil * (float)6 + (float)`$this$render`.screenWidth * 0.025F * recoil,
                  recoil * (float)3
                     + (float)`$this$render`.screenHeight * 0.025F * recoil
                     - Mth.lerp(`$this$render`.partialTick, (entity as VehicleEntity).fakePitchO, (entity as VehicleEntity).fakePitch),
                  0.0F
               )
               poseStack.scale((float)1 - recoil * 0.05F, (float)1 - recoil * 0.05F, 1.0F)
               poseStack.rotateAround(
                  Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + (float)4 * LandVehicleHud.INSTANCE.lerpRecoil),
                  (float)`$this$render`.screenWidth / 2.0F,
                  (float)`$this$render`.screenHeight / 2.0F,
                  0.0F
               )
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               scopeScale = Mth.lerp(`$this$render`.partialTick, scopeScale, 1.0F)
               val scale: Float = scopeScale
               var shootPos: Vec3 = (entity as VehicleEntity).getShootPosForHud(`$this$render`.player as Entity, `$this$render`.partialTick)
               val nacelleCam: Boolean = ClientEventHandler.isNacelleCam(`$this$render`.player as Player)
               if (nacelleCam) {
                  val var10000: Vec3 = `$this$render`.camera.getPosition()
                  shootPos = var10000
               }

               var var47: Vec3
               run label180@{
                  if (OverlayTraceHandler.blockMaxRangeResult != null) {
                     var47 = OverlayTraceHandler.blockMaxRangeResult.getLocation()
                     if (var47 != null) {
                        return@label180
                     }
                  }

                  var47 = shootPos
               }

               var dis: Double = shootPos.distanceTo(var47)
               var lookingEntity: Entity = (entity as VehicleEntity)
                  .getPlayerLookAtEntityOnVehicle(`$this$render`.player as Entity, 512.0, `$this$render`.partialTick)
                  if (nacelleCam) {
                  lookingEntity = OverlayTraceHandler.cameraMaxRangeEntity
               }

               if (lookingEntity != null) {
                  dis = shootPos.distanceTo(lookingEntity.position())
               }

               val pos: Vec3 = shootPos.add(
                  (entity as VehicleEntity).getShootDirectionForHud(`$this$render`.player as Entity, `$this$render`.partialTick).scale(dis)
               )
               val p: Vec3 = VectorToolKt.worldToScreen(pos)
               if (Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
                  if (Minecraft.getInstance().options.getCameraType() === CameraType.THIRD_PERSON_BACK
                     && !ClientEventHandler.zoomVehicle
                     && !MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean) {
                     val var34: SeekWeaponInfo = data.get(GunProp.SEEK_WEAPON_INFO)
                     if ((var34 == null || !var34.inputBlockPos)
                        && VectorToolKt.canSee(pos)
                        && (
                           (entity as VehicleEntity).vehicleType != VehicleType.AIRPLANE
                                 && (entity as VehicleEntity).vehicleType != VehicleType.HELICOPTER
                                 && !(data.get(GunProp.CROSSHAIR) == "@AirBomb")
                              || `$this$render`.player != (entity as VehicleEntity).getFirstPassenger()
                        )) {
                        val var37: Float = (float)p.x
                        val var38: Float = (float)p.y
                        RenderHelper.preciseBlit(
                           `$this$render`.guiGraphics, CROSSHAIR_THIRD_CAMERA, var37 - (float)12, var38 - (float)12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                        )
                        VehicleHudOverlay.renderKillIndicatorDynamic(
                           `$this$render`.guiGraphics,
                           var37 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                           var38 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                        )
                        poseStack.pushPose()
                        poseStack.translate(var37, var38, 0.0F)
                        poseStack.scale(0.75F, 0.75F, 1.0F)
                        val var49: GuiGraphics = `$this$render`.guiGraphics
                        val var50: VehicleEntity = entity as VehicleEntity
                        val var10002: Player = `$this$render`.player as Player
                        val var10004: Font = `$this$render`.mc.font
                        VehicleMainWeaponHudOverlay.renderWeaponInfoThird(var49, var50, var10002, data, var10004)
                        if (`$this$render`.player === (entity as VehicleEntity).getFirstPassenger()) {
                           DecoyOverlayHelper.renderThirdPersonDecoyInfo(entity as VehicleEntity, `$this$render`.guiGraphics, 30, 1, -1)
                        }

                        poseStack.popPose()
                     }
                  }
               } else {
                  poseStack.pushPose()
                  val seekInfo: ResourceLocation = if (StringsKt.startsWith$default(crosshairPath, "@", false, 2, null))
                     CROSSHAIR_MAP.get(crosshairPath)
                     else
                     ResourceLocation.tryParse(crosshairPath)
                     if (seekInfo == null) {
                     if (!(crosshairPath == "@Custom")) {
                        LOGGER.log(crosshairPath, { logger: Logger ->
                           logger.error("Failed to load crosshair texture for {}", `$finalCrosshairPath`)
                        })
                     }
                  } else {
                     val x: Float = Mth.floor((float)Math.min(`$this$render`.screenWidth, `$this$render`.screenHeight) * scale)
                     val y: Float = (`$this$render`.screenWidth - x) / 2
                     val centerH: Float = (`$this$render`.screenHeight - x) / 2
                     val xx: Float = (float)p.x
                     val yx: Float = (float)p.y
                     if (crosshairPath == "@VehicleDynamicCross" && VectorToolKt.canSee(pos)) {
                        RenderHelper.preciseBlitWithColor(
                           `$this$render`.guiGraphics, seekInfo, xx - x / (float)2, yx - x / (float)2, 0.0F, 0.0F, x, x, x, x, color
                        )
                        VehicleHudOverlay.renderKillIndicatorDynamic(
                           `$this$render`.guiGraphics,
                           xx - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                           yx - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                        )
                        RenderHelper.preciseBlitWithColor(
                           `$this$render`.guiGraphics, CROSSHAIR_MAP.get("@VehicleFixedPoint"), y, centerH, 0.0F, 0.0F, x, x, x, x, color
                        )
                     } else if ((
                           crosshairPath == "@AirCraftCommon"
                              || crosshairPath == "@VehicleLaserCannon"
                              || crosshairPath == "@VehicleCommonGunDynamic"
                              || crosshairPath == "@AC130Gun"
                              || crosshairPath == "@AC130Cannon"
                        )
                        && VectorToolKt.canSee(pos)) {
                        RenderHelper.preciseBlitWithColor(
                           `$this$render`.guiGraphics, seekInfo, xx - x / (float)2, yx - x / (float)2, 0.0F, 0.0F, x, x, x, x, color
                        )
                        VehicleHudOverlay.renderKillIndicatorDynamic(
                           `$this$render`.guiGraphics,
                           xx - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                           yx - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                        )
                     } else if (crosshairPath == "@AirCraftNacelle") {
                        RenderHelper.preciseBlitWithColor(`$this$render`.guiGraphics, seekInfo, y, centerH, 0.0F, 0.0F, x, x, x, x, color)
                        VehicleHudOverlay.renderKillIndicator(`$this$render`.guiGraphics, (float)`$this$render`.screenWidth, (float)`$this$render`.screenHeight)
                        `$this$render`.guiGraphics
                           .drawString(
                              Minecraft.getInstance().font,
                              Component.literal(FormatTool.format0D(dis, " m")) as Component,
                              `$this$render`.screenWidth / 2 - Minecraft.getInstance().font.width(FormatTool.format0D(dis, " m")) / 2,
                              `$this$render`.screenHeight / 2 + 30,
                              color,
                              false
                           )
                           val var44: Int = (entity as VehicleEntity).getWeaponHeat(`$this$render`.player as LivingEntity)
                        val var46: Component = (entity as VehicleEntity).firstPersonAmmoComponent(data, `$this$render`.player as Player)
                        `$this$render`.guiGraphics
                           .drawString(
                              font,
                              var46,
                              `$this$render`.screenWidth / 2 - 50 - font.width(var46 as FormattedText),
                              `$this$render`.screenHeight / 2 + 2,
                              MathTool.getGradientColor(color, 16711680, var44, 2),
                              false
                           )
                        } else if (crosshairPath == "@VehicleCnHpjZooming") {
                        RenderHelper.preciseBlitWithColor(
                           `$this$render`.guiGraphics,
                           CROSSHAIR_MAP.get("@VehicleDynamicCross"),
                           xx - x / (float)2,
                           yx - x / (float)2,
                           0.0F,
                           0.0F,
                           x,
                           x,
                           x,
                           x,
                           color
                        )
                        VehicleHudOverlay.renderKillIndicatorDynamic(
                           `$this$render`.guiGraphics,
                           xx - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                           yx - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                        )
                     } else if (crosshairPath == "@VehicleCommonCannonZooming") {
                        val var10001: Any = Minecraft.getInstance().options.fov().get()
                        val var39: Float = 60.0F / (var10001 as java.lang.Number).floatValue()
                        val var43: Float = Math.min(`$this$render`.screenWidth, `$this$render`.screenHeight)
                        val var45: Float = Math.min((float)`$this$render`.screenWidth / var43, (float)`$this$render`.screenHeight / var43) * var39
                        val i: Int = Mth.floor(var43 * var45)
                        val j: Int = Mth.floor(var43 * var45)
                        RenderHelper.preciseBlit(
                           `$this$render`.guiGraphics,
                           seekInfo,
                           (float)((`$this$render`.screenWidth - i) / 2),
                           (float)((`$this$render`.screenHeight - j) / 2),
                           0.0F,
                           0.0F,
                           (float)i,
                           (float)j,
                           (float)i,
                           (float)j
                        )
                        VehicleHudOverlay.renderKillIndicator(`$this$render`.guiGraphics, (float)`$this$render`.screenWidth, (float)`$this$render`.screenHeight)
                     } else {
                        run label193@{
                           if (crosshairPath == "@VehicleCommonSeekMissile" && data.get(GunProp.SEEK_WEAPON_INFO) != null) {
                              val var48: SeekWeaponInfo = data.get(GunProp.SEEK_WEAPON_INFO)
                              if (var48 != null && var48.onlyLockBlock) {
                                 var vec3: Vec3 = ClientEventHandler.seekingPosVehicle
                                 if (ClientEventHandler.seekingTimeVehicle > 0) {
                                    vec3 = ClientEventHandler.lockingPosVehicle
                                 }

                                 if (vec3 != null) {
                                    val string: java.lang.String = MinecraftUtil.toFormattedString(vec3)
                                    val width: Int = Minecraft.getInstance().font.width(string)
                                    RenderHelper.preciseBlitWithColor(`$this$render`.guiGraphics, seekInfo, y, centerH, 0.0F, 0.0F, x, x, x, x, color)
                                    `$this$render`.guiGraphics
                                       .drawString(
                                          Minecraft.getInstance().font,
                                          string,
                                          (float)`$this$render`.screenWidth / (float)2 - (float)width / (float)2,
                                          (float)`$this$render`.screenHeight - (float)73,
                                          color,
                                          false
                                       )
                                    }
                                 return@label193
                              }
                           }

                           RenderHelper.preciseBlitWithColor(`$this$render`.guiGraphics, seekInfo, y, centerH, 0.0F, 0.0F, x, x, x, x, color)
                           VehicleHudOverlay.renderKillIndicator(
                              `$this$render`.guiGraphics, (float)`$this$render`.screenWidth, (float)`$this$render`.screenHeight
                           )
                        }
                     }
                  }

                  poseStack.popPose()
               }

               poseStack.popPose()
            }
         }
      }
   }

   private fun resetScale() {
      scopeScale = 0.7F
   }
}
