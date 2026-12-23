package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.SeekToolKt
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.RenderType
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object JavelinHudOverlay : CommonOverlay("javelin_hud") {
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame.png")
   private final val FRAME_TARGET: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png")
   private final val FRAME_LOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_lock.png")
   private final val JAVELIN_HUD: ResourceLocation = Mod.Companion.loc("textures/overlay/javelin/javelin_hud.png")
   private final val TOP: ResourceLocation = Mod.Companion.loc("textures/overlay/javelin/top.png")
   private final val DIR: ResourceLocation = Mod.Companion.loc("textures/overlay/javelin/dir.png")
   private final val MISSILE_GREEN: ResourceLocation = Mod.Companion.loc("textures/overlay/javelin/missile_green.png")
   private final val MISSILE_RED: ResourceLocation = Mod.Companion.loc("textures/overlay/javelin/missile_red.png")
   private final val SEEK: ResourceLocation = Mod.Companion.loc("textures/overlay/javelin/seek.png")
   private final var scopeScale: Float = 1.0F

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && !ClientEventHandler.isEditing
   }

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity)) {
         if (stack.getItem() === ModItems.JAVELIN.get() && ClientEventHandler.zoomPos > 0.8 && `$this$render`.isFirstPerson && ClientEventHandler.zoom) {
            val var10000: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
            val tag: CompoundTag = data.tag()
            poseStack.pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            val moveX: Float = (float)(
               -32 * ClientEventHandler.turnRot[1]
                  - (if (`$this$render`.player.isSprinting()) 100 else 67) * ClientEventHandler.movePosX
                  + 3 * ClientEventHandler.cameraRot[2]
            )
            val moveY: Float = (float)(
               -32 * ClientEventHandler.turnRot[0]
                  + 100 * (float)ClientEventHandler.velocityY
                  - (if (`$this$render`.player.isSprinting()) 100 else 67) * ClientEventHandler.movePosY
                  - 12 * ClientEventHandler.boltMove
                  + 3 * ClientEventHandler.cameraRot[1]
            )
            scopeScale = (float)Mth.lerp(
               (double)(0.5F * `$this$render`.deltaFrame), (double)scopeScale, (double)1.35F + (double)0.2F * ClientEventHandler.boltMove
            )
            val f: Float = Math.min(`$this$render`.w, `$this$render`.h)
            val f1: Float = Math.min((float)`$this$render`.w / f, (float)`$this$render`.h / f) * scopeScale
            val i: Float = Mth.floor(f * f1)
            val j: Float = Mth.floor(f * f1)
            val k: Float = (`$this$render`.w - i) / 2 + moveX
            val l: Float = (`$this$render`.h - j) / 2 + moveY
            val i1: Float = k + i
            val j1: Float = l + j
            RenderHelper.preciseBlit(`$this$render`.guiGraphics, JAVELIN_HUD, k, l, 0.0F, 0.0F, i, j, i, j)
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               if (GunData.selectedFireModeInfo$default(data, null, 1, null).name == "Top") TOP else DIR,
               k,
               l,
               0.0F,
               0.0F,
               i,
               j,
               i,
               j
            )
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               if (data.hasEnoughAmmoToShoot(`$this$render`.player as Entity)) MISSILE_GREEN else MISSILE_RED,
               k,
               l,
               0.0F,
               0.0F,
               i,
               j,
               i,
               j
            )
            val decoy: Int = tag.getInt("SeekTime")
            if (2 <= decoy && decoy < 20) {
               RenderHelper.preciseBlit(`$this$render`.guiGraphics, SEEK, k, l, 0.0F, 0.0F, i, j, i, j)
            }

            `$this$render`.guiGraphics.fill(RenderType.guiOverlay(), 0, (int)l, (int)k + 3, (int)j1, -90, -16777216)
            `$this$render`.guiGraphics.fill(RenderType.guiOverlay(), (int)i1, (int)l, `$this$render`.w, (int)j1, -90, -16777216)
            RenderSystem.depthMask(true)
            RenderSystem.defaultBlendFunc()
            RenderSystem.enableDepthTest()
            RenderSystem.disableBlend()
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            val var35: Player = `$this$render`.player as Player
            val var10001: Vec3 = `$this$render`.cameraPos
            val var10002: Vec3 = `$this$render`.player.getViewVector(`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true))
            if (TraceTool.findLookDecoy(var35, var10001, var10002, 512.0) == null) {
               val targetEntity: Entity = ClientEventHandler.lockingEntity
               val entities: java.util.List = SeekToolKt.seekQuery(
                     `$this$render`.player as Entity,
                     { $this$seekQuery: SeekTool.Builder ->
                        `$this$seekQuery`.withinRangeSeekWeapon(
                           `$data`.get(GunProp.SEEK_RANGE).doubleValue(),
                           `$data`.get(GunProp.MAX_GUIDED_RANGE).doubleValue(),
                           `$data`.get(GunProp.AFFECTED_BY_STEALTH_TARGET),
                           `$data`.get(GunProp.CAN_GUIDED_BY_RADAR)
                        )
                        `$this$seekQuery`.withinAngle(`$data`.get(GunProp.SEEK_ANGLE).doubleValue())
                        `$this$seekQuery`.baseFilter()
                        `$this$seekQuery`.heightRange(
                           `$data`.get(GunProp.MIN_TARGET_HEIGHT).doubleValue(), `$data`.get(GunProp.MAX_TARGET_HEIGHT).doubleValue()
                        )
                        `$this$seekQuery`.smokeFilter()
                        `$this$seekQuery`.noVehicle()
                        `$this$seekQuery`.noClip()
                        `$this$seekQuery`.notFriendly()
                        Unit.INSTANCE
                     }
                  )
                  .buildSeekWeapon(data.get(GunProp.CAN_GUIDED_BY_RADAR))
                  val nearestEntity: Entity = ClientEventHandler.nearestEntity
               if (ClientEventHandler.guideType == 0) {
                  for (var31 in entities) {
                     val var33: Vec3 = VectorToolKt.worldToScreen(VectorTool.lerpGetEntityBoundingBoxCenter(var31, `$this$render`.partialTick))
                     val var34: Boolean = ClientEventHandler.lockOn && targetEntity != null && var31.getId() == targetEntity.getId()
                     val nearest: Boolean = var31 === nearestEntity
                     poseStack.pushPose()
                     val x: Float = (float)var33.x
                     val y: Float = (float)var33.y
                     RenderHelper.preciseBlitWithColor(
                        `$this$render`.guiGraphics,
                        if (var34) FRAME_LOCK else (if (nearest) FRAME_TARGET else FRAME),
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
                     poseStack.popPose()
                  }
               } else {
                  val pos: Vec3 = ClientEventHandler.lockingPos
                  val lockOn: Boolean = ClientEventHandler.lockOn
                  if (ClientEventHandler.lockingPos != null) {
                     val point: Vec3 = VectorToolKt.worldToScreen(ClientEventHandler.lockingPos)
                     if (VectorToolKt.canSee(pos)) {
                        poseStack.pushPose()
                        val xx: Float = (float)point.x
                        val yx: Float = (float)point.y
                        RenderHelper.preciseBlitWithColor(
                           `$this$render`.guiGraphics,
                           if (lockOn) FRAME_LOCK else FRAME_TARGET,
                           xx - (float)12,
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
                  }
               }
            }

            poseStack.popPose()
         } else {
            scopeScale = 1.0F
         }
      }
   }
}
