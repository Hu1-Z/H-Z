package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper
import com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MathTool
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
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post
import org.joml.Math

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object HelicopterHud {
   public const val ID: String = "@Helicopter"
   private final val HELI_BASE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_base.png")
   private final val ROLL_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png")
   public final val HELI_POWER_RULER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_power_ruler.png")
   public final val HELI_POWER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_power.png")
   private final val HELI_VY_MOVE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_vy_move.png")
   private final val SPEED_FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/speed_frame.png")
   private final val CROSSHAIR_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/crosshair_ind.png")
   private final val HELI_DRIVER_ANGLE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_driver_angle.png")
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/tv_frame.png")
   private final val LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/line.png")
   private final val COMPASS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png")
   public final val CROSSHAIR_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera_2.png")
   public final val RING: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/rex_circle.png")
   public final val BLOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/misc/block_white.png")
   private final var scopeScale: Float = 1.0F
   private final var lerpVy: Float = 1.0F
   private final var lerpPower: Float
   private final var mouseX: Float
   private final var mouseY: Float
   private final var dis: Double = 512.0

   @SubscribeEvent
   public fun onHelicopterHudClientTick(event: Post) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity) {
            if ((vehicle as VehicleEntity).computed().hudType == "@Helicopter") {
               if (var10000 == (vehicle as VehicleEntity).getFirstPassenger()) {
                  val shootPos: Vec3 = (vehicle as VehicleEntity).getShootPosForHud(var10000 as Entity, 1.0F)
                  dis = shootPos.distanceTo(
                     var10000.level()
                        .clip(
                           ClipContext(
                              shootPos,
                              shootPos.add((vehicle as VehicleEntity).getShootDirectionForHud(var10000 as Entity, 1.0F).scale(512.0)),
                              Block.VISUAL,
                              Fluid.NONE,
                              var10000 as Entity
                           )
                        )
                        .getLocation()
                  )
                  val lookingEntity: Entity = (vehicle as VehicleEntity).getPlayerLookAtEntityOnVehicle(var10000 as Entity, 512.0, 1.0F)
                  if (lookingEntity != null) {
                     dis = shootPos.distanceTo(lookingEntity.position())
                  }
               }
            }
         }
      }
   }

   public fun render(vehicle: VehicleEntity, player: LocalPlayer, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      val mc: Minecraft = mc
      val poseStack: PoseStack = guiGraphics.pose()
      val data: GunData = vehicle.getGunData(vehicle.getSeatIndex(player as Entity))
      if (data == null) {
         scopeScale = 0.7F
      } else {
         val color: Int = vehicle.hudColor
         if (vehicle.getSeatIndex(player as Entity) != vehicle.computed().turretControllerIndex || !vehicle.hasTurret()) {
            poseStack.pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            scopeScale = Mth.lerp(partialTick, scopeScale, 1.0F)
            val var34: Float = Math.min(screenWidth, screenHeight)
            val var35: Float = Math.min((float)screenWidth / var34, (float)screenHeight / var34) * scopeScale
            val var36: Float = Mth.floor(var34 * var35)
            val var37: Float = Mth.floor(var34 * var35)
            val var38: Float = (screenWidth - var36) / 2.0F
            val var39: Float = (screenHeight - var37) / 2.0F
            val var40: Vec3 = vehicle.getShootPosForHud(player as Entity, partialTick)
               .add(vehicle.getShootDirectionForHud(player as Entity, partialTick).scale(dis))
               val screenPos: Vec3 = VectorToolKt.worldToScreen(var40)
            val var41: Double = vehicle.getDeltaMovement().length() * 72
            lerpVy = (float)Mth.lerp((double)(0.021F * partialTick), (double)lerpVy, vehicle.getDeltaMovement().y() * (double)20)
            val x: Float = (float)screenPos.x
            val y: Float = (float)screenPos.y
            if (mc.options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
               if (VectorToolKt.canSee(var40)) {
                  mouseX = Mth.lerp(0.1F * partialTick, mouseX, (float)ClientMouseHandler.lerpSpeedX)
                  mouseY = Mth.lerp(0.1F * partialTick, mouseY, (float)ClientMouseHandler.lerpSpeedY)
                  RenderHelper.preciseBlit(guiGraphics, RING, x - (float)2 + mouseX, y - (float)2 + mouseY, 0.0F, 0.0F, 4.0F, 4.0F, 4.0F, 4.0F)
                  val var44: Vec3 = Vec3(x, y, 0.0)
                  val var45: Vec3 = Vec3((double)x + mouseX, (double)y + mouseY, 0.0)
                  val var46: Double = var45.distanceTo(var44)

                  // $VF: Unable to resugar Kotlin loop from Java for loop
                  var ix: Double = 0.0
                  while (true) {
                     if (ix < var46 - 3) break
                     val component: Vec3 = var45.add(var45.vectorTo(var44).normalize().scale(ix))
                     RenderHelper.preciseBlitWithColor(
                        guiGraphics, BLOCK, (float)(component.x - 0.25), (float)(component.y - 0.25), 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, -1
                     )

                     ix += 3
                  }

                  RenderHelper.preciseBlitWithColor(
                     guiGraphics,
                     AircraftHud.INSTANCE.HUD_LINE_3P,
                     x - (float)96,
                     y - (float)48,
                     0.0F,
                     (float)195 + 1.36F * vehicle.getPitch(partialTick),
                     192.0F,
                     96.0F,
                     192.0F,
                     486.0F,
                     -1
                  )
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics, AircraftHud.INSTANCE.ROLL_HUD_3P, x - (float)48, y - (float)48, 0.0F, 0.0F, 96.0F, 96.0F, 96.0F, 96.0F, -1
                  )
                  poseStack.pushPose()
                  poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), x, y, 0.0F)
                  RenderHelper.preciseBlit(guiGraphics, CROSSHAIR_3P, x - (float)34, y - 8.5F, 0.0F, 0.0F, 68.0F, 17.0F, 68.0F, 17.0F)
                  VehicleHudOverlay.renderKillIndicatorDynamic(
                     guiGraphics,
                     x - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                     y - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                  )
                  poseStack.pushPose()
                  poseStack.translate(x, y, 0.0F)
                  poseStack.scale(0.75F, 0.75F, 1.0F)
                  guiGraphics.drawString(
                     Minecraft.getInstance().font,
                     Component.translatable("${FormatTool.format0D$default((double)vehicle.getRoll(partialTick), null, 2, null)}°") as Component,
                     -42,
                     -9,
                     -1,
                     false
                  )
                  guiGraphics.drawString(
                     Minecraft.getInstance().font,
                     Component.translatable("${FormatTool.format0D$default(vehicle.getY(), null, 2, null)}m") as Component,
                     -42,
                     2,
                     -1,
                     false
                  )
                  poseStack.popPose()
                  poseStack.popPose()
                  poseStack.pushPose()
                  poseStack.translate(x, y, 0.0F)
                  poseStack.scale(0.75F, 0.75F, 1.0F)
                  guiGraphics.drawString(mc.font, Component.literal(FormatTool.format0D(var41, "km/h")) as Component, -60, -52, -1, false)
                  val var49: MutableComponent = Component.literal("${FormatTool.format0D$default((double)lerpVy, null, 2, null)}m/s")
                  val font: Font = Minecraft.getInstance().font
                  guiGraphics.drawString(font, var49 as Component, 60 - font.width(var49 as FormattedText), -52, -1, false)
                  poseStack.popPose()
                  poseStack.pushPose()
                  poseStack.translate(x, y + (float)50, 0.0F)
                  poseStack.scale(0.75F, 0.75F, 1.0F)
                  val var50: Player = player as Player
                  VehicleMainWeaponHudOverlay.renderWeaponInfoThirdAir(guiGraphics, vehicle, var50, data, font)
                  DecoyOverlayHelper.renderFirstPersonDecoyInfo(vehicle, guiGraphics, 1, -1)
                  poseStack.popPose()
               }
            } else {
               RenderHelper.preciseBlitWithColor(guiGraphics, HELI_BASE, var38, var39, 0.0F, 0.0F, var36, var37, var36, var37, color)
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  HELI_DRIVER_ANGLE,
                  var38 + -Mth.lerp(partialTick, vehicle.turretYRotO, vehicle.turretYRot) * 0.3F,
                  var39
                     + (float)(
                        Mth.wrapDegrees(
                              -VehicleVecUtils.getXRotFromVector(vehicle.getBarrelVector(partialTick))
                                 - (double)Mth.lerp(partialTick, vehicle.xRotO, vehicle.getXRot())
                           )
                           * (double)0.072F
                     ),
                  0.0F,
                  0.0F,
                  var36,
                  var37,
                  var36,
                  var37,
                  color
               )
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  COMPASS,
                  (float)screenWidth / (float)2 - (float)128,
                  6.0F,
                  (float)128 + 1.4222223F * vehicle.getYRot(),
                  0.0F,
                  256.0F,
                  16.0F,
                  512.0F,
                  16.0F,
                  color
               )
               poseStack.pushPose()
               poseStack.rotateAround(Axis.ZP.rotationDegrees(-vehicle.getRoll(partialTick)), (float)screenWidth / 2.0F, (float)screenHeight / 2.0F, 0.0F)
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  AircraftHud.INSTANCE.HUD_LINE,
                  (float)screenWidth / 2.0F - (float)144,
                  (float)screenHeight / 2.0F - (float)128,
                  0.0F,
                  722.5F + 4.725F * vehicle.getPitch(partialTick),
                  288.0F,
                  256.0F,
                  288.0F,
                  1701.0F,
                  color
               )
               poseStack.popPose()
               poseStack.pushPose()
               poseStack.rotateAround(
                  Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), (float)screenWidth / 2.0F, (float)screenHeight / 2.0F - (float)56, 0.0F
               )
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  ROLL_IND,
                  (float)screenWidth / (float)2 - (float)8,
                  (float)screenHeight / (float)2 - (float)88,
                  0.0F,
                  0.0F,
                  16.0F,
                  16.0F,
                  16.0F,
                  16.0F,
                  color
               )
               poseStack.popPose()
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  HELI_POWER_RULER,
                  (float)screenWidth / (float)2 + (float)100,
                  (float)screenHeight / (float)2 - (float)64,
                  0.0F,
                  0.0F,
                  64.0F,
                  128.0F,
                  64.0F,
                  128.0F,
                  color
               )
               lerpPower = Mth.lerp(0.5F * partialTick, lerpPower, vehicle.power)
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  HELI_POWER,
                  (float)screenWidth / (float)2 + 130.0F,
                  (float)screenHeight / (float)2 - (float)64 + (float)124 - lerpPower * (float)980,
                  0.0F,
                  0.0F,
                  4.0F,
                  lerpPower * (float)980,
                  4.0F,
                  lerpPower * (float)980,
                  color
               )
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  HELI_VY_MOVE,
                  (float)screenWidth / (float)2 + (float)138,
                  (float)screenHeight / (float)2 - (float)3 - Mth.clamp(lerpVy * (float)3, -24.0F, 24.0F) * 2.5F,
                  0.0F,
                  0.0F,
                  8.0F,
                  8.0F,
                  8.0F,
                  8.0F,
                  color
               )
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D((double)lerpVy, "m/s")) as Component,
                  screenWidth / 2 + 146,
                  (int)((double)((float)screenHeight / 2.0F - (float)3) - (double)Mth.clamp(lerpVy * (float)3, -24.0F, 24.0F) * 2.5),
                  if (lerpVy < -12.0F) -65536 else color,
                  false
               )
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D$default(vehicle.getY(), null, 2, null)) as Component,
                  screenWidth / 2 + 104,
                  screenHeight / 2,
                  color,
                  false
               )
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  SPEED_FRAME,
                  (float)screenWidth / (float)2 - (float)144,
                  (float)screenHeight / (float)2 - (float)6,
                  0.0F,
                  0.0F,
                  50.0F,
                  18.0F,
                  50.0F,
                  18.0F,
                  color
               )
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D(var41, "km/h")) as Component,
                  screenWidth / 2 - 140,
                  screenHeight / 2,
                  color,
                  false
               )
               DecoyOverlayHelper.renderThirdPersonDecoyInfo(vehicle, guiGraphics, screenWidth / 2 - 160, screenHeight / 2 - 50, color)
               guiGraphics.drawString(
                  mc.font,
                  vehicle.firstPersonAmmoComponent(data, player as Player),
                  screenWidth / 2 - 160,
                  screenHeight / 2 - 59,
                  MathTool.getGradientColor(color, 16711680, vehicle.getWeaponHeat(player as LivingEntity), 2),
                  false
               )
               val var52: Font = mc.font
               VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, var52)
               RenderHelper.preciseBlitWithColor(guiGraphics, CROSSHAIR_IND, x - (float)8, y - (float)8, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color)
               VehicleHudOverlay.renderKillIndicatorDynamic(
                  guiGraphics, x - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)), y - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
               )
            }

            poseStack.popPose()
         } else if (ClientEventHandler.zoomVehicle) {
            val var10002: Player = player as Player
            val var10003: GunData = vehicle.getGunData(player as Entity)
            var var10004: Font = mc.font
            VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, var10002, var10003, var10004, screenWidth, screenHeight, color)
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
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
            var i: Boolean = false
            val l: Double = player.getEyePosition(1.0F)
               .distanceTo(
                  player.level()
                     .clip(
                        ClipContext(
                           vehicle.getShootPosForHud(player as Entity, partialTick),
                           vehicle.getShootPosForHud(player as Entity, partialTick)
                              .add(vehicle.getShootDirectionForHud(player as Entity, partialTick).scale(512.0)),
                           Block.VISUAL,
                           Fluid.NONE,
                           player as Entity
                        )
                     )
                     .getLocation()
               )
               var pos: Double = 0.0
            if (OverlayTraceHandler.cameraMaxRangeEntity != null) {
               i = true
               pos = player.distanceTo(OverlayTraceHandler.cameraMaxRangeEntity)
            }

            if (i) {
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D(pos, " m")) as Component,
                  screenWidth / 2 - Minecraft.getInstance().font.width(FormatTool.format0D(pos, " m")) / 2,
                  screenHeight - 53,
                  color,
                  false
               )
            } else if (l > 500.0) {
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal("---m") as Component,
                  screenWidth / 2 - Minecraft.getInstance().font.width("---m") / 2,
                  screenHeight - 53,
                  color,
                  false
               )
            } else {
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D(l, " m")) as Component,
                  screenWidth / 2 - Minecraft.getInstance().font.width(FormatTool.format0D(l, " m")) / 2,
                  screenHeight - 53,
                  color,
                  false
               )
            }
         }
      }
   }
}
