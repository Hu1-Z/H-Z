package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.Ac130hEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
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
public object AircraftHud {
   public const val ID: String = "@Aircraft"
   private final var lerpVy: Float = 1.0F
   private final var lerpG: Float = 1.0F
   private final var diffY: Float
   private final var diffX: Float

   public final var bombHitPosX: Double
      internal set

   public final var bombHitPosY: Double
      internal set

   private final val BOMB_SCOPE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope.png")
   private final val BOMB_SCOPE_PITCH: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope_pitch.png")
   private final val HUD_BASE_MISSILE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_base_missile.png")
   private final val HUD_BASE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_base.png")
   public final val HUD_LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_line.png")
   public final val HUD_LINE_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_line_3p.png")
   public final val ROLL_HUD_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/roll_hud_3p.png")
   private final val HUD_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_ind.png")
   private final val HUD_BOMB: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb.png")
   private final val HUD_BASE2: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_base2.png")
   private final val COMPASS_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/compass_ind.png")
   private final val HELICOPTER_ROLL_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png")
   private final val HELICOPTER_SPEED_FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/speed_frame.png")
   public final val POWER_RULER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/power_ruler.png")
   private final val COMPASS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png")
   private final val BOMB_RING: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png")
   private final var mouseX: Float
   private final var mouseY: Float
   private final var lerpPower: Float
   private final var dis: Double = 512.0
   private final val ac130GunnerHud: Ac130GunnerHud = Ac130GunnerHud()

   @SubscribeEvent
   public fun onAircraftHudClientTick(event: Post) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity) {
            if ((vehicle as VehicleEntity).computed().hudType == "@Aircraft") {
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
      if (vehicle is Ac130hEntity) {
         ac130GunnerHud.render(vehicle, player, guiGraphics, partialTick, screenWidth, screenHeight)
      }

      if (player === vehicle.getFirstPassenger()) {
         val cameraPos: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val poseStack: PoseStack = guiGraphics.pose()
         val gunData: GunData = vehicle.getGunData(player as Entity)
         poseStack.pushPose()
         val bomb: Boolean = (if (gunData != null) gunData.get(GunProp.CROSSHAIR) else null) == "@AirBomb"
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
         val speed: Double = vehicle.absoluteSpeed * 72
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

         val var33: Vec3 = VectorToolKt.worldToScreen(pos)
         val var34: Vec3 = VectorToolKt.worldToScreen(posCross)
         if (bomb && ClientEventHandler.zoomVehicle) {
            if (VectorToolKt.canSee(posCross)) {
               val var39: Float = Math.min(screenWidth, screenHeight)
               val var41: Float = Math.min((float)screenWidth / var39, (float)screenHeight / var39)
               val var44: Int = Mth.floor(var39 * var41)
               val var47: Int = Mth.floor(var39 * var41)
               val var50: Float = (float)screenWidth / 2
               val var51: Float = (float)screenHeight / 2
               poseStack.pushPose()
               poseStack.translate(var50, var51, 0.0F)
               guiGraphics.drawString(mc.font, vehicle.thirdPersonAmmoComponent(gunData, player), 25, -11, 1, false)
               poseStack.popPose()
               RenderHelper.preciseBlit(
                  guiGraphics,
                  BOMB_SCOPE,
                  var50 - 1.5F * (float)var44,
                  var51 - 1.5F * (float)var47,
                  0.0F,
                  0.0F,
                  (float)(3 * var44),
                  (float)(3 * var47),
                  (float)(3 * var44),
                  (float)(3 * var47)
               )
               poseStack.pushPose()
               poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var50, var51, 0.0F)
               RenderHelper.preciseBlit(
                  guiGraphics,
                  BOMB_SCOPE_PITCH,
                  var50 - 1.5F * (float)var44,
                  var51 - 1.5F * (float)var47 - (float)4 * vehicle.getPitch(partialTick),
                  0.0F,
                  0.0F,
                  (float)(3 * var44),
                  (float)(3 * var47),
                  (float)(3 * var44),
                  (float)(3 * var47)
               )
               VehicleHudOverlay.renderKillIndicatorDynamic(
                  guiGraphics,
                  var50 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                  var51 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
               )
               poseStack.popPose()
               return
            }
         }

         if (!ClientEventHandler.isNacelleCam(player)) {
            poseStack.pushPose()
            if ((mc.options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) && VectorToolKt.canSee(pos)) {
               val var37: Float = (float)var33.x
               val y: Float = (float)var33.y
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               if ((if (gunData != null) gunData.get(GunProp.CROSSHAIR) else null) == "@AirCraftMissile") {
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics, HUD_BASE_MISSILE, var37 - (float)160, y - (float)160, 0.0F, 0.0F, 320.0F, 320.0F, 320.0F, 320.0F, color
                  )
               } else {
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics, HUD_BASE, var37 - (float)160, y - (float)160, 0.0F, 0.0F, 320.0F, 320.0F, 320.0F, 320.0F, color
                  )
               }

               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  COMPASS,
                  var37 - (float)128,
                  y - (float)122,
                  (float)128 + 1.4222223F * vehicle.getYaw(partialTick),
                  0.0F,
                  256.0F,
                  16.0F,
                  512.0F,
                  16.0F,
                  color
               )
               RenderHelper.preciseBlitWithColor(guiGraphics, COMPASS_IND, var37 - (float)4, y - (float)130, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F, color)
               poseStack.pushPose()
               poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var37, y + (float)48, 0.0F)
               RenderHelper.preciseBlitWithColor(guiGraphics, HELICOPTER_ROLL_IND, var37 - (float)4, y + (float)144, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F, color)
               poseStack.popPose()
               lerpPower = Mth.lerp(0.5F * partialTick, lerpPower, vehicle.power)
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  HelicopterHud.INSTANCE.HELI_POWER,
                  var37 - 105.0F,
                  y - 57.0F + 124.0F - Math.min(lerpPower, 1.0F) * 117.6F,
                  0.0F,
                  0.0F,
                  4.0F,
                  Math.min(lerpPower, 1.0F) * 117.6F,
                  4.0F,
                  Math.min(lerpPower, 1.0F) * 117.6F,
                  color
               )
               if (lerpPower > 1.0F) {
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics,
                     HelicopterHud.INSTANCE.HELI_POWER,
                     var37 - 105.0F,
                     y - 57.0F + 124.0F - (lerpPower - 1.0F) * 58.8F,
                     0.0F,
                     0.0F,
                     4.0F,
                     (lerpPower - 1.0F) * 58.8F,
                     4.0F,
                     (lerpPower - 1.0F) * 58.8F,
                     16739072
                  )
               }

               RenderHelper.preciseBlitWithColor(guiGraphics, POWER_RULER, var37 - 135.0F, y - 57.0F, 0.0F, 0.0F, 64.0F, 128.0F, 64.0F, 128.0F, color)
               poseStack.pushPose()
               poseStack.translate((double)var37, (double)y, 0.0)
               guiGraphics.drawString(mc.font, Component.literal(FormatTool.format0D$default(speed, null, 2, null)) as Component, -105, -61, color, false)
               guiGraphics.drawString(
                  mc.font, Component.literal(FormatTool.format0D$default(vehicle.getY(), null, 2, null)) as Component, 75, -61, color, false
               )
               guiGraphics.drawString(mc.font, Component.literal(FormatTool.DECIMAL_FORMAT_1ZZ.format((double)lerpVy)) as Component, -96, 60, color, false)
               lerpG = (float)Mth.lerp((double)(0.25F * partialTick), (double)lerpG, (double)400 * vehicle.getAcceleration() / 9.8)
               guiGraphics.drawString(mc.font, Component.literal("M") as Component, -105, 70, color, false)
               guiGraphics.drawString(mc.font, Component.literal("0.2") as Component, -96, 70, color, false)
               guiGraphics.drawString(mc.font, Component.literal("G") as Component, -105, 78, color, false)
               guiGraphics.drawString(mc.font, Component.literal(FormatTool.DECIMAL_FORMAT_1ZZ.format((double)lerpG)) as Component, -96, 78, color, false)
               DecoyOverlayHelper.renderThirdPersonDecoyInfo(vehicle, guiGraphics, 72, 0, color)
               guiGraphics.drawString(mc.font, Component.literal("TGT") as Component, 76, 78, color, false)
               if (gunData != null) {
                  val yCross: Int = vehicle.getWeaponHeat(player as LivingEntity)
                  val var48: Component = vehicle.firstPersonAmmoComponent(gunData, player)
                  guiGraphics.drawString(
                     mc.font, var48, -mc.font.width(var48 as FormattedText) / 2, 91, MathTool.getGradientColor(color, 16711680, yCross, 2), false
                  )
               }

               if (vehicle.hasEnergyStorage()) {
                  if (vehicle.energy < 0.02 * vehicle.maxEnergy) {
                     guiGraphics.drawString(mc.font, Component.literal("NO POWER!") as Component, -144, 14, -65536, false)
                  } else if (vehicle.energy < 0.2 * vehicle.maxEnergy) {
                     guiGraphics.drawString(mc.font, Component.literal("LOW POWER") as Component, -144, 14, 16739072, false)
                  }
               }

               poseStack.popPose()
               RenderHelper.preciseBlitWithColor(
                  guiGraphics, HELICOPTER_SPEED_FRAME, var37 - (float)108, y - (float)64, 0.0F, 0.0F, 36.0F, 12.0F, 36.0F, 12.0F, color
               )
               RenderHelper.preciseBlitWithColor(
                  guiGraphics, HELICOPTER_SPEED_FRAME, var37 + (float)108 - (float)36, y - (float)64, 0.0F, 0.0F, 36.0F, 12.0F, 36.0F, 12.0F, color
               )
               poseStack.pushPose()
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               poseStack.rotateAround(Axis.ZP.rotationDegrees(-vehicle.getRoll(partialTick)), var37, y, 0.0F)
               RenderHelper.preciseBlitWithColor(
                  guiGraphics,
                  HUD_LINE,
                  var37 - (float)144 + diffY,
                  y - (float)128,
                  0.0F,
                  722.5F + 4.725F * vehicle.getPitch(partialTick),
                  288.0F,
                  256.0F,
                  288.0F,
                  1701.0F,
                  color
               )
               if (bomb) {
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics, HUD_BOMB, var37 - (float)64 + diffY, y - (float)64, 0.0F, 0.0F, 128.0F, 128.0F, 128.0F, 128.0F, color
                  )
               } else {
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics, HUD_IND, var37 - (float)18 + diffY, y - (float)12, 0.0F, 0.0F, 36.0F, 24.0F, 36.0F, 24.0F, color
                  )
               }

               poseStack.popPose()
            }

            poseStack.pushPose()
            if (VectorToolKt.canSee(pos)) {
               var var38: Float = (float)var34.x
               var var40: Float = (float)var34.y
               if ((mc.options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
                  && !((if (gunData != null) gunData.get(GunProp.CROSSHAIR) else null) == "@AirBomb")
                  && !((if (gunData != null) gunData.get(GunProp.CROSSHAIR) else null) == "@AirCraftMissile")) {
                  RenderSystem.disableDepthTest()
                  RenderSystem.depthMask(false)
                  RenderSystem.enableBlend()
                  RenderSystem.setShader({ 
                     GameRenderer.getPositionTexShader()
                  })
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics, HUD_BASE2, var38 - (float)72 + diffY, var40 - (float)72 + diffX, 0.0F, 0.0F, 144.0F, 144.0F, 144.0F, 144.0F, color
                  )
               } else if (mc.options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
                  if ((if (gunData != null) gunData.get(GunProp.CROSSHAIR) else null) == "@AirBomb") {
                     bombHitPosX = Mth.lerp(0.25 * (double)partialTick, bombHitPosX, (double)var38)
                     bombHitPosY = Mth.lerp(0.25 * (double)partialTick, bombHitPosY, (double)var40)
                     RenderHelper.preciseBlit(
                        guiGraphics, BOMB_RING, (float)bombHitPosX - 12.0F, (float)bombHitPosY - 12.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                     )
                     var38 = (float)var33.x
                     var40 = (float)var33.y
                  }

                  mouseX = Mth.lerp(0.1F * partialTick, mouseX, (float)ClientMouseHandler.lerpSpeedX)
                  mouseY = Mth.lerp(0.1F * partialTick, mouseY, (float)ClientMouseHandler.lerpSpeedY)
                  RenderHelper.preciseBlit(
                     guiGraphics, HelicopterHud.INSTANCE.RING, var38 - (float)2 + mouseX, var40 - (float)2 + mouseY, 0.0F, 0.0F, 4.0F, 4.0F, 4.0F, 4.0F
                  )
                  val var49: Vec3 = Vec3(var38, var40, 0.0)
                  val ringPos: Vec3 = Vec3((double)var38 + mouseX, (double)var40 + mouseY, 0.0)
                  val distance: Double = ringPos.distanceTo(var49)

                  // $VF: Unable to resugar Kotlin loop from Java for loop
                  var i: Double = 0.0
                  while (true) {
                     if (i < distance - 3) break
                     val component: Vec3 = ringPos.add(ringPos.vectorTo(var49).normalize().scale(i))
                     RenderHelper.preciseBlitWithColor(
                        guiGraphics,
                        HelicopterHud.INSTANCE.BLOCK,
                        (float)(component.x - 0.25),
                        (float)(component.y - 0.25),
                        0.0F,
                        0.0F,
                        0.5F,
                        0.5F,
                        0.5F,
                        0.5F,
                        -1
                     )

                     i += 3
                  }

                  RenderHelper.preciseBlitWithColor(
                     guiGraphics,
                     HUD_LINE_3P,
                     var38 - (float)96,
                     var40 - (float)48,
                     0.0F,
                     (float)195 + 1.36F * vehicle.getPitch(partialTick),
                     192.0F,
                     96.0F,
                     192.0F,
                     486.0F,
                     -1
                  )
                  RenderHelper.preciseBlitWithColor(guiGraphics, ROLL_HUD_3P, var38 - (float)48, var40 - (float)48, 0.0F, 0.0F, 96.0F, 96.0F, 96.0F, 96.0F, -1)
                  poseStack.pushPose()
                  poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var38, var40, 0.0F)
                  RenderHelper.preciseBlit(
                     guiGraphics, HelicopterHud.INSTANCE.CROSSHAIR_3P, var38 - (float)34, var40 - 8.5F, 0.0F, 0.0F, 68.0F, 17.0F, 68.0F, 17.0F
                  )
                  VehicleHudOverlay.renderKillIndicatorDynamic(
                     guiGraphics,
                     var38 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F)),
                     var40 - 7.5F + (float)((double)2 * (Math.random() - (double)0.5F))
                  )
                  poseStack.pushPose()
                  poseStack.translate(var38, var40, 0.0F)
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
                  poseStack.translate(var38, var40, 0.0F)
                  poseStack.scale(0.75F, 0.75F, 1.0F)
                  guiGraphics.drawString(mc.font, Component.literal(FormatTool.format0D(speed, "km/h")) as Component, -60, -52, -1, false)
                  val var54: MutableComponent = Component.literal("${FormatTool.format0D$default((double)lerpVy, null, 2, null)}m/s")
                  val font: Font = Minecraft.getInstance().font
                  guiGraphics.drawString(font, var54 as Component, 60 - font.width(var54 as FormattedText), -52, -1, false)
                  poseStack.popPose()
                  poseStack.pushPose()
                  poseStack.translate(var38, var40 + (float)50, 0.0F)
                  poseStack.scale(0.75F, 0.75F, 1.0F)
                  if (gunData != null) {
                     VehicleMainWeaponHudOverlay.renderWeaponInfoThirdAir(guiGraphics, vehicle, player, gunData, font)
                  }

                  DecoyOverlayHelper.renderFirstPersonDecoyInfo(vehicle, guiGraphics, 1, -1)
                  poseStack.popPose()
               }
            }

            poseStack.popPose()
            poseStack.popPose()
         }
      }
   }
}
