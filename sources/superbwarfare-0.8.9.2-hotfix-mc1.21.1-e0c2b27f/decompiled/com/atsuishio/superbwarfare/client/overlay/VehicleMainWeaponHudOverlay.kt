package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud
import com.atsuishio.superbwarfare.client.overlay.weapon.ArtilleryHud
import com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterHud
import com.atsuishio.superbwarfare.client.overlay.weapon.KirovHud
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud
import com.atsuishio.superbwarfare.client.overlay.weapon.OldAircraftHud
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MathTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object VehicleMainWeaponHudOverlay : CommonOverlay("vehicle_main_weapon_hud") {
   public const val EMPTY: String = "@Empty"
   private final var lerpLock: Float = 1.0F

   @JvmField
   public final var lock: Boolean
      private set

   private final val FRAME_GREEN: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_green.png")
   private final val FRAME_TARGET: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_target.png")
   private final val FRAME_TARGET_TRIANGLE: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png")
   private final val FRAME_LOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_lock.png")
   private final val IND_1: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind1.png")
   private final val IND_2: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind2.png")
   private final val IND_3: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind3.png")
   private final val IND_4: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind4.png")
   private final val SHOOT_INDICATOR: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_diamond.png")
   private final val BLOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/misc/block.png")

   public final var entities: List<Entity>?
      internal set

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && !ClientEventHandler.isEditing
   }

   @SubscribeEvent
   public fun onVehicleMainWeaponHudOverlayClientTick(event: Post) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity) {
            val var9: GunData = (vehicle as VehicleEntity).getGunData(var10000 as Entity)
            if (var9 != null) {
               val var10: SeekWeaponInfo = var9.get(GunProp.SEEK_WEAPON_INFO)
               if (var10 != null) {
                  entities = SeekTool.Builder(var10000 as Entity, false, 2, null)
                     .withinRangeSeekWeapon(var10.seekRange, var10.maxGuidedRange, var10.affectedByStealthTarget, var10.canGuidedByRadar)
                     .withinAngle(
                        mc.gameRenderer.getMainCamera().getPosition(), (vehicle as VehicleEntity).getSeekVec(var10000 as Entity, 1.0F), var10.seekAngle
                     )
                     .baseFilter()
                     .heightRange(var10.minTargetHeight, var10.maxTargetHeight)
                     .sizeBiggerThan(var10.minTargetSize)
                     .smokeFilter()
                     .noVehicle()
                     .noClip()
                     .notFriendly()
                     .buildSeekWeapon(var10.canGuidedByRadar)
                  }
            }
         }
      }
   }

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      poseStack.pushPose()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle !is VehicleEntity) {
         poseStack.popPose()
      } else {
         val type: java.lang.String = (vehicle as VehicleEntity).computed().hudType
         if (type == "@Empty") {
            poseStack.popPose()
         } else {
            RenderSystem.disableDepthTest()
RenderSystem.depthMask(false)
RenderSystem.enableBlend()
RenderSystem.setShader({ 
   GameRenderer.getPositionTexShader()
})
RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            when (type.hashCode()) {
               -1585305545 -> {
                  if (type.equals("@Helicopter")) {
                     HelicopterHud.INSTANCE
                        .render(
                           vehicle as VehicleEntity,
                           `$this$render`.player,
                           `$this$render`.guiGraphics,
                           `$this$render`.partialTick,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight
                        )
                     }
               }
               -1415139098 -> {
                  if (type.equals("@Artillery")) {
                     ArtilleryHud.INSTANCE
                        .render(
                           vehicle as VehicleEntity,
                           `$this$render`.player as Player,
                           `$this$render`.guiGraphics,
                           `$this$render`.partialTick,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight
                        )
                     }
               }
               -1283513859 -> {
                  if (type.equals("@OldAircraft")) {
                     OldAircraftHud.INSTANCE
                        .render(
                           vehicle as VehicleEntity,
                           `$this$render`.player as Player,
                           `$this$render`.guiGraphics,
                           `$this$render`.partialTick,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight
                        )
                     }
               }
               -337163402 -> {
                  if (type.equals("@Aircraft")) {
                     AircraftHud.INSTANCE
                        .render(
                           vehicle as VehicleEntity,
                           `$this$render`.player as Player,
                           `$this$render`.guiGraphics,
                           `$this$render`.partialTick,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight
                        )
                     }
               }
               61466187 -> {
                  if (type.equals("@Land")) {
                     LandVehicleHud.INSTANCE
                        .render(
                           vehicle as VehicleEntity,
                           `$this$render`.player,
                           `$this$render`.guiGraphics,
                           `$this$render`.partialTick,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight
                        )
                     }
               }
               1904770907 -> {
                  if (type.equals("@Kirov")) {
                     KirovHud.INSTANCE
                        .render(
                           vehicle as VehicleEntity,
                           `$this$render`.player as Player,
                           `$this$render`.guiGraphics,
                           `$this$render`.partialTick,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight
                        )
                     }
               }
               else -> {}
            }

            val var36: GunData = (vehicle as VehicleEntity).getGunData(`$this$render`.player as Entity)
            if (var36 == null) {
               poseStack.popPose()
            } else {
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               val seekInfo: SeekWeaponInfo = var36.get(GunProp.SEEK_WEAPON_INFO)
               val color: Int = var36.get(GunProp.CROSSHAIR_COLOR).get()
               if (seekInfo != null && !MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean) {
                  val level: ClientLevel = clientLevel
                  val seekTime: Int = seekInfo.seekTime
                  if (seekInfo.onlyLockEntity && entities != null) {
                     val var38: Entity = ClientEventHandler.lockingEntityVehicle
                     var var41: Entity = ClientEventHandler.nearestEntityVehicle
                     val var10000: java.util.List = entities

                     for (var46 in var10000) {
                        var var57: Entity = level.getEntity(var46.getId())
                        if (var57 == null) {
                           var57 = var46
                        }

                        if (!var57.getType().is(ModTags.EntityTypes.DECOY)) {
                           val var49: Vec3 = if (level.getEntity(var57.getId()) != null)
                              VectorTool.lerpGetEntityBoundingBoxCenter(var57, `$this$render`.partialTick)
                              else
                              ClientSyncedEntityHandler.getExtrapolatedPos(level as Level, var57).add(0.0, (double)var57.getBbHeight() / 2.0, 0.0)
                              val var58: Player = `$this$render`.player as Player
                           var var10001: Vec3 = `$this$render`.cameraPos
                           var var10002: Vec3 = `$this$render`.cameraPos.vectorTo(var49).normalize()
                           if (TraceTool.findLookDecoy(var58, var10001, var10002, seekInfo.seekRange) == null) {
                              if (VectorToolKt.canSee(var49) && !seekInfo.onlyLockBlock) {
                                 val var51: Vec3 = VectorToolKt.worldToScreen(var49)
                                 val lockOn: Boolean = ClientEventHandler.lockOnVehicle && var38 != null && var57.getId() == var38.getId()
                                 val var59: Int = var57.getId()
                                 val var64: Int = if (ClientEventHandler.seekingEntityVehicle == null)
                                    (if (var41 != null) var41.getId() else null)
                                    else
                                    (if (ClientEventHandler.seekingEntityVehicle != null) ClientEventHandler.seekingEntityVehicle.getId() else null)
                                    val nearest: Boolean = var64 != null && var59 == var64
                                 poseStack.pushPose()
                                 val x: Float = (float)var51.x
                                 val y: Float = (float)var51.y
                                 if (lockOn) {
                                    lock = true
                                    poseStack.pushPose()
                                    poseStack.translate(x, y, 0.0F)
                                    val var62: Component = var57.getDisplayName()
                                    val var52: java.lang.String = "${if (var62 != null) var62.getString() else null} [${FormatTool.format1D$default(
                                       (double)var57.distanceTo(`$this$render`.player as Entity), null, 2, null
                                    )}m]"
                                    `$this$render`.guiGraphics
                                       .drawString(`$this$render`.mc.font, var52, -`$this$render`.mc.font.width(var52) / 2, -20, 16760191, false)
                                       poseStack.popPose()
                                    RenderHelper.preciseBlitWithColor(
                                       `$this$render`.guiGraphics, FRAME_LOCK, x - (float)12, y - (float)12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, -31
                                    )
                                    var41 = var38
                                    if (seekInfo.calculateTrajectory) {
                                       val var63: Vec3 = (vehicle as VehicleEntity).getShootPos(`$this$render`.player as Entity, `$this$render`.partialTick)
                                       var10001 = VectorTool.lerpGetEntityBoundingBoxCenter(var38, `$this$render`.partialTick)
                                       var10002 = var38.getDeltaMovement().scale(1.25)
                                       var point0: Vec3 = (vehicle as VehicleEntity)
                                          .getShootPos(`$this$render`.player as Entity, `$this$render`.partialTick)
                                          .add(
                                             RangeTool.calculateFiringSolution(
                                                   var63,
                                                   var10001,
                                                   var10002,
                                                   (double)(vehicle as VehicleEntity).getProjectileVelocity(`$this$render`.player as Entity),
                                                   (double)(vehicle as VehicleEntity).getProjectileGravity(`$this$render`.player as Entity)
                                                )
                                                .normalize()
                                                .scale(
                                                   (vehicle as VehicleEntity)
                                                      .getShootPos(`$this$render`.player as Entity, `$this$render`.partialTick)
                                                      .distanceTo(VectorTool.lerpGetEntityBoundingBoxCenter(var38, `$this$render`.partialTick))
                                                )
                                          )
                                          point0 = VectorToolKt.worldToScreen(point0)
                                       if (VectorToolKt.canSee(point0)) {
                                          poseStack.pushPose()
                                          val x0: Float = (float)point0.x
                                          val y0: Float = (float)point0.y
                                          val targetHudPos: Vec3 = Vec3(x, y, 0.0)
                                          val shootHudPos: Vec3 = Vec3(x0, y0, 0.0)
                                          RenderHelper.preciseBlitWithColor(
                                             `$this$render`.guiGraphics,
                                             SHOOT_INDICATOR,
                                             x0 - (float)12,
                                             y0 - (float)12,
                                             0.0F,
                                             0.0F,
                                             24.0F,
                                             24.0F,
                                             24.0F,
                                             24.0F,
                                             -1
                                          )
                                          poseStack.popPose()
                                          val dis: Double = targetHudPos.distanceTo(shootHudPos)

                                          // $VF: Unable to resugar Kotlin loop from Java for loop
                                          var i: Double = 3.0
                                          while (true) {
                                             if (i < dis - 3) break
                                             val p0: Vec3 = targetHudPos.add(targetHudPos.vectorTo(shootHudPos).normalize().scale(i))
                                             RenderHelper.preciseBlitWithColor(
                                                `$this$render`.guiGraphics,
                                                BLOCK,
                                                (float)(p0.x - 0.5),
                                                (float)(p0.y - 0.5),
                                                0.0F,
                                                0.0F,
                                                1.0F,
                                                1.0F,
                                                1.0F,
                                                1.0F,
                                                -1
                                             )

                                             i += 3.0
                                          }
                                       }
                                    }
                                 } else if (nearest && !lock) {
                                    lerpLock = Mth.lerp(`$this$render`.partialTick, lerpLock, (float)ClientEventHandler.seekingTimeVehicle)
                                    val lockTime: Float = RangesKt.coerceIn(((float)seekTime - lerpLock) * (20.0F / (float)seekTime), 0.0F, 20.0F)
                                    if (ClientEventHandler.seekingTimeVehicle > 0) {
                                       RenderHelper.preciseBlitWithColor(
                                          `$this$render`.guiGraphics,
                                          IND_1,
                                          x - (float)12,
                                          y - (float)12 - lockTime,
                                          0.0F,
                                          0.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          -1
                                       )
                                       RenderHelper.preciseBlitWithColor(
                                          `$this$render`.guiGraphics,
                                          IND_2,
                                          x - (float)12,
                                          y - (float)12 + lockTime,
                                          0.0F,
                                          0.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          -1
                                       )
                                       RenderHelper.preciseBlitWithColor(
                                          `$this$render`.guiGraphics,
                                          IND_3,
                                          x - (float)12 - lockTime,
                                          y - (float)12,
                                          0.0F,
                                          0.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          -1
                                       )
                                       RenderHelper.preciseBlitWithColor(
                                          `$this$render`.guiGraphics,
                                          IND_4,
                                          x - (float)12 + lockTime,
                                          y - (float)12,
                                          0.0F,
                                          0.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          24.0F,
                                          -1
                                       )
                                    }

                                    if (ClientEventHandler.seekingTimeVehicle == 0) {
                                       poseStack.pushPose()
                                       poseStack.translate(x, y, 0.0F)
                                       val str: java.lang.String = "[${ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString()}]"
                                       `$this$render`.guiGraphics
                                          .drawString(`$this$render`.mc.font, str, -`$this$render`.mc.font.width(str) / 2, 10, 16760191, false)
                                          poseStack.popPose()
                                    }

                                    poseStack.pushPose()
                                    poseStack.translate(x, y, 0.0F)
                                    val var61: Component = var57.getDisplayName()
                                    val var53: java.lang.String = "${if (var61 != null) var61.getString() else null} [${FormatTool.format1D$default(
                                       (double)var57.distanceTo(`$this$render`.player as Entity), null, 2, null
                                    )}m]"
                                    `$this$render`.guiGraphics
                                       .drawString(`$this$render`.mc.font, var53, -`$this$render`.mc.font.width(var53) / 2, -20, 16760191, false)
                                       poseStack.popPose()
                                    RenderHelper.preciseBlitWithColor(
                                       `$this$render`.guiGraphics,
                                       if (ClientEventHandler.seekingTimeVehicle > 0) FRAME_TARGET else FRAME_TARGET_TRIANGLE,
                                       x - (float)12,
                                       y - (float)12,
                                       0.0F,
                                       0.0F,
                                       24.0F,
                                       24.0F,
                                       24.0F,
                                       24.0F,
                                       -1
                                    )
                                 } else {
                                    RenderHelper.preciseBlitWithColor(
                                       `$this$render`.guiGraphics, FRAME_GREEN, x - (float)12, y - (float)12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, -1
                                    )
                                 }

                                 poseStack.popPose()
                              }
                           }
                        }
                     }
                  } else if (seekInfo.onlyLockBlock) {
                     val stringX: Vec3 = ClientEventHandler.lockingPosVehicle
                     if (ClientEventHandler.lockingPosVehicle != null) {
                        val stringY: Boolean = ClientEventHandler.lockOnVehicle
                        val stringZ: Vec3 = VectorToolKt.worldToScreen(ClientEventHandler.lockingPosVehicle)
                        if (VectorToolKt.canSee(stringX)) {
                           poseStack.pushPose()
                           val string: Float = (float)stringZ.x
                           val yx: Float = (float)stringZ.y
                           lerpLock = Mth.lerp(`$this$render`.partialTick, lerpLock, (float)ClientEventHandler.seekingTimeVehicle)
                           val lockTimex: Float = RangesKt.coerceIn(((float)seekTime - lerpLock) * (20.0F / (float)seekTime), 0.0F, 20.0F)
                           if (ClientEventHandler.seekingTimeVehicle > 0 && !stringY) {
                              RenderHelper.preciseBlitWithColor(
                                 `$this$render`.guiGraphics, IND_1, string - (float)12, yx - (float)12 - lockTimex, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, -1
                              )
                              RenderHelper.preciseBlitWithColor(
                                 `$this$render`.guiGraphics, IND_2, string - (float)12, yx - (float)12 + lockTimex, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, -1
                              )
                              RenderHelper.preciseBlitWithColor(
                                 `$this$render`.guiGraphics, IND_3, string - (float)12 - lockTimex, yx - (float)12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, -1
                              )
                              RenderHelper.preciseBlitWithColor(
                                 `$this$render`.guiGraphics, IND_4, string - (float)12 + lockTimex, yx - (float)12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, -1
                              )
                           }

                           if (ClientEventHandler.seekingTimeVehicle == 0) {
                              poseStack.pushPose()
                              poseStack.translate(string, yx, 0.0F)
                              val stringx: java.lang.String = "[${ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString()}]"
                              `$this$render`.guiGraphics
                                 .drawString(`$this$render`.mc.font, stringx, -`$this$render`.mc.font.width(stringx) / 2, 10, 16760191, false)
                                 poseStack.popPose()
                           }

                           RenderHelper.preciseBlitWithColor(
                              `$this$render`.guiGraphics,
                              if (stringY) FRAME_LOCK else FRAME_TARGET,
                              string - (float)12,
                              yx - (float)12,
                              0.0F,
                              0.0F,
                              24.0F,
                              24.0F,
                              24.0F,
                              24.0F,
                              -1
                           )
                           poseStack.popPose()
                        }
                     } else {
                        poseStack.pushPose()
                        poseStack.translate((double)(`$this$render`.screenWidth / 2), (double)(`$this$render`.screenHeight / 2), 0.0)
                        RenderHelper.preciseBlit(`$this$render`.guiGraphics, FRAME_TARGET, -12.0F, -12.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                        val var39: java.lang.String = "[${ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString()}]"
                        `$this$render`.guiGraphics.drawString(`$this$render`.mc.font, var39, -`$this$render`.mc.font.width(var39) / 2, 10, 16760191, false)
                        poseStack.popPose()
                     }
                  } else if (seekInfo.inputBlockPos) {
                     poseStack.pushPose()
                     poseStack.translate((double)(`$this$render`.screenWidth / 2) + (double)90, (double)(`$this$render`.screenHeight / 2), 0.0)
                     val var37: java.lang.String = "X: ${if (ClientEventHandler.missileLockingPos != null)
                        ClientEventHandler.missileLockingPos.getX()
                        else
                        "---"}"
                     `$this$render`.guiGraphics.drawString(`$this$render`.mc.font, var37, 0, -17, color, false)
                     val var40: java.lang.String = "Y: ${if (ClientEventHandler.missileLockingPos != null)
                        ClientEventHandler.missileLockingPos.getY()
                        else
                        "---"}"
                     `$this$render`.guiGraphics.drawString(`$this$render`.mc.font, var40, 0, -8, color, false)
                     val var43: java.lang.String = "Z: ${if (ClientEventHandler.missileLockingPos != null)
                        ClientEventHandler.missileLockingPos.getZ()
                        else
                        "---"}"
                     `$this$render`.guiGraphics.drawString(`$this$render`.mc.font, var43, 0, 1, color, false)
                     `$this$render`.guiGraphics
                        .drawString(
                           `$this$render`.mc.font,
                           Component.translatable("tips.superbwarfare.input_missile_target", arrayOf(ModKeyMappings.EDIT_MODE.getTranslatedKeyMessage())) as Component,
                           0,
                           10,
                           color,
                           false
                        )
                        poseStack.popPose()
                  }

                  poseStack.popPose()
               } else {
                  poseStack.popPose()
               }
            }
         }
      }
   }

   @JvmStatic
   public fun renderEnergyInfo(vehicle: VehicleEntity, guiGraphics: GuiGraphics, screenWidth: Int, screenHeight: Int, font: Font) {
      if (vehicle.hasEnergyStorage()) {
         if (vehicle.energy < 0.02 * vehicle.maxEnergy) {
            guiGraphics.drawString(font, Component.literal("NO POWER!") as Component, screenWidth / 2 - 144, screenHeight / 2 + 14, -65536, false)
         } else if (vehicle.energy < 0.2 * vehicle.maxEnergy) {
            guiGraphics.drawString(font, Component.literal("LOW POWER") as Component, screenWidth / 2 - 144, screenHeight / 2 + 14, 16739072, false)
         }
      }
   }

   @JvmStatic
   public fun renderWeaponInfoFirst(
      guiGraphics: GuiGraphics,
      vehicle: VehicleEntity,
      player: Player?,
      data: GunData,
      font: Font,
      screenWidth: Int,
      screenHeight: Int,
      color: Int
   ) {
      val heat: Int = vehicle.getWeaponHeat(player as LivingEntity)
      val component: Component = vehicle.firstPersonAmmoComponent(data, player)
      guiGraphics.drawString(
         font,
         component,
         (screenWidth - font.width(component as FormattedText)) / 2,
         screenHeight - 65,
         MathTool.getGradientColor(color, 16711680, heat, 2),
         false
      )
   }

   @JvmStatic
   public fun renderWeaponInfoThird(guiGraphics: GuiGraphics, vehicle: VehicleEntity, player: Player?, data: GunData, font: Font) {
      if (vehicle.hasWeapon()) {
         guiGraphics.drawString(
            font,
            vehicle.thirdPersonAmmoComponent(data, player),
            30,
            -9,
            Mth.hsvToRgb(0.0F, (float)vehicle.getWeaponHeat(player as LivingEntity) / 100.0F, 1.0F),
            false
         )
      }
   }

   @JvmStatic
   public fun renderWeaponInfoThirdAir(guiGraphics: GuiGraphics, vehicle: VehicleEntity, player: Player?, data: GunData, font: Font) {
      if (vehicle.hasWeapon()) {
         val heat: Float = vehicle.getWeaponHeat(player as LivingEntity) / 100.0F
         val component: Component = vehicle.thirdPersonAmmoComponent(data, player)
         guiGraphics.drawString(font, component, -font.width(component as FormattedText) / 2, -9, Mth.hsvToRgb(0.0F, heat, 1.0F), false)
      }
   }
}
