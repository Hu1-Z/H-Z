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
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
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
public object OldAircraftHud {
   public const val ID: String = "@OldAircraft"
   private final var lerpVy: Float = 1.0F
   private final var diffY: Float
   private final var diffX: Float

   public final var bombHitPosX: Double
      internal set

   public final var bombHitPosY: Double
      internal set

   private final val BOMB_SCOPE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope.png")
   private final val BOMB_SCOPE_PITCH: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope_pitch.png")
   private final val HUD_BASE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/old_aircraft_gun.png")
   private final val CROSSHAIR_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png")
   private final val BOMB_RING: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png")
   private final var mouseX: Float
   private final var mouseY: Float
   private final var dis: Double = 512.0
   private final val compassHud: CompassHud

   @SubscribeEvent
   public fun onOldAircraftHudClientTick(event: Post) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity) {
            if ((vehicle as VehicleEntity).computed().hudType == "@OldAircraft") {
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

   public fun render(vehicle: VehicleEntity, player: Player, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      if (player === vehicle.getFirstPassenger()) {
         val cameraPos: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val poseStack: PoseStack = guiGraphics.pose()
         val var10000: GunData = vehicle.getGunData(player as Entity)
         if (var10000 != null) {
            poseStack.pushPose()
            val bomb: Boolean = var10000.get(GunProp.CROSSHAIR) == "@AirBomb"
            val color: Int = vehicle.hudColor
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            lerpVy = (float)Mth.lerp((double)(0.021F * partialTick), (double)lerpVy, vehicle.getDeltaMovement().y() * (double)20)
            diffY = (float)Mth.lerp((double)partialTick, (double)diffY, ClientMouseHandler.lerpSpeedX)
            diffX = (float)Mth.lerp((double)partialTick, (double)diffX, ClientMouseHandler.lerpSpeedY)
            val shootPos: Vec3 = vehicle.getShootPosForHud(player as Entity, partialTick)
            val pos: Vec3 = cameraPos.add(vehicle.getViewVector(partialTick).scale(512.0))
            var posCross: Vec3 = shootPos.add(vehicle.getShootDirectionForHud(player as Entity, partialTick).scale(dis))
            if (bomb) {
               val p: Vec3 = ClientEventHandler.bombHitPosO
               val pCross: Vec3 = ClientEventHandler.bombHitPos
               posCross = Vec3(
                  Mth.lerp((double)partialTick, ClientEventHandler.bombHitPosO.x, ClientEventHandler.bombHitPos.x),
                  Mth.lerp((double)partialTick, p.y, pCross.y),
                  Mth.lerp((double)partialTick, p.z, pCross.z)
               )
            }

            val var26: Vec3 = VectorToolKt.worldToScreen(pos)
            val var27: Vec3 = VectorToolKt.worldToScreen(posCross)
            if (bomb && ClientEventHandler.zoomVehicle) {
               if (VectorToolKt.canSee(posCross)) {
                  val var33: Float = Math.min(screenWidth, screenHeight)
                  val var35: Float = Math.min((float)screenWidth / var33, (float)screenHeight / var33)
                  val var37: Int = Mth.floor(var33 * var35)
                  val var38: Int = Mth.floor(var33 * var35)
                  val var40: Float = (float)screenWidth / 2
                  val var41: Float = (float)screenHeight / 2
                  poseStack.pushPose()
                  poseStack.translate(var40, var41, 0.0F)
                  guiGraphics.drawString(mc.font, vehicle.thirdPersonAmmoComponent(var10000, player), 25, -11, 1, false)
                  poseStack.popPose()
                  RenderHelper.preciseBlit(
                     guiGraphics,
                     BOMB_SCOPE,
                     var40 - 1.5F * (float)var37,
                     var41 - 1.5F * (float)var38,
                     0.0F,
                     0.0F,
                     (float)(3 * var37),
                     (float)(3 * var38),
                     (float)(3 * var37),
                     (float)(3 * var38)
                  )
                  poseStack.pushPose()
                  poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var40, var41, 0.0F)
                  RenderHelper.preciseBlit(
                     guiGraphics,
                     BOMB_SCOPE_PITCH,
                     var40 - 1.5F * (float)var37,
                     var41 - 1.5F * (float)var38 - (float)4 * vehicle.getPitch(partialTick),
                     0.0F,
                     0.0F,
                     (float)(3 * var37),
                     (float)(3 * var38),
                     (float)(3 * var37),
                     (float)(3 * var38)
                  )
                  VehicleHudOverlay.renderKillIndicatorDynamic(
                     guiGraphics,
                     var40 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                     var41 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                  )
                  poseStack.popPose()
                  return
               }
            }

            compassHud.render(guiGraphics, vehicle, screenWidth, screenHeight, partialTick)
            poseStack.pushPose()
            if ((mc.options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) && VectorToolKt.canSee(pos)) {
               val var30: Float = (float)var26.x
               val y: Float = (float)var26.y
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               RenderHelper.preciseBlitWithColor(guiGraphics, HUD_BASE, var30 - (float)24, y - (float)18, 0.0F, 0.0F, 48.0F, 48.0F, 48.0F, 48.0F, color)
               VehicleHudOverlay.renderKillIndicatorDynamic(
                  guiGraphics,
                  var30 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                  y - 1.5F + (float)((double)2 * (Math.random() - (double)0.5F))
               )
            }

            poseStack.pushPose()
            if (VectorToolKt.canSee(posCross)) {
               val var32: Float = (float)var27.x
               val var34: Float = (float)var27.y
               var var36: Float = var32
               var yCross: Float = var34
               if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                  bombHitPosX = Mth.lerp(0.25 * (double)partialTick, bombHitPosX, (double)var32)
                  bombHitPosY = Mth.lerp(0.25 * (double)partialTick, bombHitPosY, (double)var34)
                  var36 = (float)bombHitPosX
                  yCross = (float)bombHitPosY
               }

               if (mc.options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
                  var var39: ResourceLocation = CROSSHAIR_3P
                  var size: Float = 16.0F
                  if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                     var39 = BOMB_RING
                     size = 24.0F
                  } else {
                     mouseX = Mth.lerp(0.1F * partialTick, mouseX, (float)ClientMouseHandler.lerpSpeedX)
                     mouseY = Mth.lerp(0.1F * partialTick, mouseY, (float)ClientMouseHandler.lerpSpeedY)
                     RenderHelper.preciseBlit(
                        guiGraphics, BOMB_RING, var36 - (float)8 + mouseX, yCross - (float)8 + mouseY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
                     )
                  }

                  poseStack.pushPose()
                  poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var36, yCross, 0.0F)
                  poseStack.pushPose()
                  poseStack.translate(var36, yCross, 0.0F)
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
                  if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                     RenderHelper.preciseBlit(guiGraphics, var39, var36 - 0.5F * size, yCross - 0.5F * size, 0.0F, 0.0F, size, size, size, size)
                  } else {
                     RenderHelper.preciseBlit(guiGraphics, var39, var36 - 0.5F * size, yCross - 0.5F * size, 0.0F, 0.0F, size, size, size, size)
                  }

                  VehicleHudOverlay.renderKillIndicatorDynamic(
                     guiGraphics,
                     var36 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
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

   @JvmStatic
   fun {
      val var0: CompassHud = CompassHud()
      var0.x = 130.0F
      var0.y = -76.0F
      var0.size = 72.0F
      compassHud = var0
   }
}
