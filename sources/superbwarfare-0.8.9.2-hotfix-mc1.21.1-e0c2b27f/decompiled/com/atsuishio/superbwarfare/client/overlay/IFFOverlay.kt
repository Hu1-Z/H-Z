package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler.ClientSyncedPlayer
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Camera
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.CollisionContext
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import top.theillusivec4.curios.api.CuriosApi

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nIFFOverlay.kt\nKotlin\n*S Kotlin\n*F\n+ 1 IFFOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/IFFOverlay\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,394:1\n1669#2,8:395\n*S KotlinDebug\n*F\n+ 1 IFFOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/IFFOverlay\n*L\n67#1:395,8\n*E\n"])
public object IFFOverlay : CommonOverlay("iff") {
   public final val FRIENDLY_INDICATOR: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_indicator.png")
   public final val FRIENDLY_AIRCRAFT: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_aircraft.png")
   public final val FRIENDLY_TANK: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_tank.png")
   public final val FRIENDLY_APC: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_apc.png")
   public final val FRIENDLY_AA: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_aa.png")
   public final val FRIENDLY_CAR: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_car.png")
   public final val FRIENDLY_ARTILLERY: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_artillery.png")
   public final val FRIENDLY_BOAT: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_boat.png")
   public final val FRIENDLY_DEFENSE: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_defense.png")
   public final val FRIENDLY_DRONE: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_drone.png")
   public final val FRIENDLY_HELICOPTER: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_helicopter.png")
   public final val FRIENDLY_MINE: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_mine.png")
   public final val FRIENDLY_MISSILE: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_missile.png")
   public final val FRIENDLY_MAID: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_maid.png")
   public final val FRIENDLY_AIRSHIP: ResourceLocation = Mod.Companion.loc("textures/overlay/teammate/friendly_airship.png")

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.IFF_HUD.get() as java.lang.Boolean
   }

   public override fun RenderContext.render() {
      val level: Level = `$this$render`.player.level()
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      poseStack.pushPose()
      CuriosApi.getCuriosInventory(`$this$render`.player as LivingEntity).flatMap({ p0: Any ->
         `$tmp0`(p0) as Optional
      }).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
      poseStack.popPose()
   }

   private fun getResourceLocation(entity: Entity): ResourceLocation {
      var var10000: ResourceLocation
      if (entity is Boat) {
         var10000 = FRIENDLY_BOAT
      } else if (entity is VehicleEntity) {
         val var2: VehicleType = (entity as VehicleEntity).vehicleType
         when (if (var2 == null) -1 else IFFOverlay.WhenMappings.$EnumSwitchMapping$0[var2.ordinal()]) {
            1 -> var10000 = FRIENDLY_AIRCRAFT
            2 -> var10000 = FRIENDLY_HELICOPTER
            3 -> var10000 = FRIENDLY_APC
            4 -> var10000 = FRIENDLY_CAR
            5 -> var10000 = FRIENDLY_AA
            6 -> var10000 = FRIENDLY_TANK
            7 -> var10000 = FRIENDLY_ARTILLERY
            8 -> var10000 = FRIENDLY_DRONE
            9 -> var10000 = FRIENDLY_BOAT
            10 -> var10000 = FRIENDLY_DEFENSE
            11 -> var10000 = FRIENDLY_AIRSHIP
            else -> var10000 = FRIENDLY_INDICATOR
         }
      } else {
         var10000 = if (entity.getType().is(ModTags.EntityTypes.MINE))
            FRIENDLY_MINE
            else
            (
               if (entity is MissileProjectile)
                  FRIENDLY_MISSILE
                  else
                  (if (entity.getType().getDescriptionId() == "entity.touhou_little_maid.maid") FRIENDLY_MAID else FRIENDLY_INDICATOR)
            )
         }

      return var10000
   }

   public fun checkNoClip(player: Player, teammate: Entity, pos: Vec3): Boolean {
      return player.level()
            .clip(
               ClipContext(
                  pos,
                  if (pos.vectorTo(teammate.position()).lengthSqr() > 262144.0)
                     pos.add(pos.vectorTo(teammate.position()).normalize().scale(512.0))
                     else
                     teammate.position(),
                  Block.VISUAL,
                  Fluid.ANY,
                  CollisionContext.empty()
               )
            )
            .getType()
         != Type.BLOCK
      }

   public fun checkNoClip(player: Player, targetPos: Vec3, pos: Vec3): Boolean {
      return player.level()
            .clip(
               ClipContext(
                  pos,
                  if (pos.vectorTo(targetPos).lengthSqr() > 262144.0) pos.add(pos.vectorTo(targetPos).normalize().scale(512.0)) else targetPos,
                  Block.VISUAL,
                  Fluid.ANY,
                  CollisionContext.empty()
               )
            )
            .getType()
         != Type.BLOCK
      }

   public fun calculateAngle(entityA: Entity, camera: Camera): Double {
      val v1: Vec3 = camera.getPosition().vectorTo(entityA.position())
      val v2: Vec3 = Vec3(camera.getLookVector())
      return VectorToolKt.angleTo(v1, v2)
   }

   private fun RenderContext.renderSyncedPlayer(
      info: ClientSyncedPlayer,
      color: Int,
      localPlayer: Player,
      level: Level,
      cameraPos: Vec3,
      poseStack: PoseStack,
      guiGraphics: GuiGraphics,
      partialTick: Float
   ) {
      val var10001: java.lang.String = info.uuid.toString()
      val foundPlayer: Player = EntityFindUtil.findPlayer(level, var10001)
      var pos: Vec3 = info.pos
      if (foundPlayer != null) {
         pos = VectorTool.lerpGetEntityBoundingBoxCenter(foundPlayer as Entity, partialTick)
      }

      if (VectorToolKt.canSee(pos)) {
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         if (this.checkNoClip(localPlayer, pos, cameraPos)) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         } else {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.4F)
         }

         if (foundPlayer != null && foundPlayer.getVehicle() != null) {
            val var10000: Entity = foundPlayer.getVehicle()
            pos = VectorTool.lerpGetEntityBoundingBoxCenter(var10000, partialTick)
         }

         val point: Vec3 = VectorToolKt.worldToScreen(pos)
         val xf: Float = (float)point.x
         val yf: Float = (float)point.y
         var height: Int = 10
         if (!info.onVehicle) {
            RenderHelper.preciseBlitWithColor(
               guiGraphics,
               FRIENDLY_INDICATOR,
               RangesKt.coerceIn(xf - (float)6, 0.0F, (float)(`$this$renderSyncedPlayer`.screenWidth - 12)),
               RangesKt.coerceIn(yf - (float)6, 0.0F, (float)(`$this$renderSyncedPlayer`.screenHeight - 12)),
               0.0F,
               0.0F,
               12.0F,
               12.0F,
               12.0F,
               12.0F,
               color
            )
         } else {
            height = 20
         }

         if (Vec2(xf, yf).distanceToSqr(Vec2((float)`$this$renderSyncedPlayer`.screenWidth / 2.0F, (float)`$this$renderSyncedPlayer`.screenHeight / 2.0F))
            < 12.0F) {
            poseStack.pushPose()
            poseStack.translate(xf, yf, 0.0F)
            poseStack.scale(0.75F, 0.75F, 1.0F)
            val str: java.lang.String = if (info.isDriver)
               info.name
               else
               (if (info.onVehicle) "" else "${info.name} [${FormatTool.format1DZ$default(pos.distanceTo(cameraPos), null, 2, null)}m]")
               guiGraphics.drawString(`$this$renderSyncedPlayer`.mc.font, str, -`$this$renderSyncedPlayer`.mc.font.width(str) / 2, height, color, false)
            poseStack.popPose()
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      }
   }
}
