package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler
import com.atsuishio.superbwarfare.entity.vehicle.AnnihilatorEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.tools.FormatTool
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object ArtilleryHud {
   public const val ID: String = "@Artillery"
   private final val COMPASS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png")
   private final val ROLL_IND_WHITE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/cannon/roll_ind_white.png")
   private final val CANNON_PITCH: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/cannon/cannon_pitch.png")
   private final val CANNON_PITCH_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/cannon/cannon_pitch_ind.png")

   public fun render(vehicle: VehicleEntity, player: Player, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      if (vehicle.getSeatIndex(player as Entity) == vehicle.computed().turretControllerIndex) {
         if (vehicle.getGunData(vehicle.getSeatIndex(player as Entity)) != null) {
            val poseStack: PoseStack = guiGraphics.pose()
            poseStack.pushPose()
            val yaw: Double = -VehicleVecUtils.getYRotFromVector(vehicle.getBarrelVector(partialTick))
            val pitch: Double = -VehicleVecUtils.getXRotFromVector(vehicle.getBarrelVector(partialTick))
            RenderHelper.preciseBlit(
               guiGraphics,
               COMPASS,
               (float)screenWidth / (float)2 - (float)128,
               10.0F,
               (float)128 + 1.4222223F * (float)yaw,
               0.0F,
               256.0F,
               16.0F,
               512.0F,
               16.0F
            )
            RenderHelper.preciseBlit(guiGraphics, ROLL_IND_WHITE, (float)screenWidth / (float)2 - (float)4, 27.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F)
            guiGraphics.drawString(
               Minecraft.getInstance().font,
               Component.literal(FormatTool.DECIMAL_FORMAT_1ZZ.format(yaw)) as Component,
               screenWidth / 2 - Minecraft.getInstance().font.width(FormatTool.DECIMAL_FORMAT_1ZZ.format(yaw)) / 2,
               40,
               -1,
               false
            )
            RenderHelper.preciseBlit(
               guiGraphics,
               CANNON_PITCH,
               (float)screenWidth / (float)2 + (float)166,
               (float)screenHeight / (float)2 - (float)64,
               0.0F,
               0.0F,
               8.0F,
               128.0F,
               8.0F,
               128.0F
            )
            val widthP: Int = Minecraft.getInstance().font.width(FormatTool.DECIMAL_FORMAT_1ZZ.format(pitch))
            poseStack.pushPose()
            guiGraphics.pose().translate(0.0, pitch * 0.7, 0.0)
            RenderHelper.preciseBlit(
               guiGraphics,
               CANNON_PITCH_IND,
               (float)screenWidth / (float)2 + (float)158,
               (float)screenHeight / (float)2 - (float)4,
               0.0F,
               0.0F,
               8.0F,
               8.0F,
               8.0F,
               8.0F
            )
            guiGraphics.drawString(
               Minecraft.getInstance().font,
               Component.literal(FormatTool.DECIMAL_FORMAT_1ZZ.format(pitch)) as Component,
               screenWidth / 2 + 157 - widthP,
               screenHeight / 2 - 4,
               -1,
               false
            )
            poseStack.popPose()
            var shootPos: Vec3 = player.getEyePosition(partialTick)
            if (vehicle !is AnnihilatorEntity) {
               shootPos = vehicle.getZoomPos(player as Entity, partialTick)
            }

            val lookingEntity: Entity = OverlayTraceHandler.cameraMaxRangeEntity
            var lookAtEntity: Boolean = false
            val blockRange: Double = player.getEyePosition(1.0F)
               .distanceTo(
                  player.level()
                     .clip(ClipContext(shootPos, shootPos.add(player.getViewVector(1.0F).scale(512.0)), Block.VISUAL, Fluid.NONE, player as Entity))
                     .getLocation()
               )
               var entityRange: Double = 0.0
            if (lookingEntity is LivingEntity) {
               lookAtEntity = true
               entityRange = player.distanceTo(lookingEntity)
            }

            if (lookAtEntity) {
               val var10001: Font = Minecraft.getInstance().font
               val var10002: MutableComponent = Component.translatable("tips.superbwarfare.drone.range")
               val var10003: java.lang.String = FormatTool.format1D(entityRange, "m ")
               val var10004: Component = lookingEntity.getDisplayName()
               guiGraphics.drawString(
                  var10001,
                  var10002.append(Component.literal("$var10003${var10004.getString()}") as Component) as Component,
                  screenWidth / 2 + 14,
                  screenHeight / 2 - 20,
                  -1,
                  false
               )
            } else if (blockRange > 511.0) {
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.drone.range").append(Component.literal("---m") as Component) as Component,
                  screenWidth / 2 + 14,
                  screenHeight / 2 - 20,
                  -1,
                  false
               )
            } else {
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.drone.range").append(Component.literal(FormatTool.format1D(blockRange, "m")) as Component) as Component,
                  screenWidth / 2 + 14,
                  screenHeight / 2 - 20,
                  -1,
                  false
               )
            }

            poseStack.popPose()
         }
      }
   }
}
