package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.compat.realcamera.RealCameraCompatHolder
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.IAmmoStat
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.resource.gun.GunResource
import com.atsuishio.superbwarfare.tools.TraceTool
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
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object CrossHairOverlay : CommonOverlay("cross_hair") {
   public const val CROSSHAIR_EMPTY: String = "@Empty"
   public const val CROSSHAIR_CUSTOM: String = "@Custom"
   public const val CROSSHAIR_GUN_DEFAULT: String = "@GunDefault"
   public const val CROSSHAIR_GUN_REPAIR_TOOL: String = "@GunRepairTool"
   public const val CROSSHAIR_GUN_BOCEK: String = "@GunBocek"
   public const val CROSSHAIR_GUN_GRENADE: String = "@GunGrenade"
   private final val REX: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex.png")
   private final val REX_HORIZONTAL: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_horizontal.png")
   private final val REX_VERTICAL: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_vertical.png")
   private final val POINT: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/point.png")
   private final val SHOTGUN: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png")
   private final val HIT_MARKER: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/hit_marker.png")
   private final val HIT_MARKER_VEHICLE: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/hit_marker_vehicle.png")
   private final val HEADSHOT_MARKER: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/headshot_marker.png")
   private final val KILL_MARKER_1: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_1.png")
   private final val KILL_MARKER_2: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_2.png")
   private final val KILL_MARKER_3: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_3.png")
   private final val KILL_MARKER_4: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_4.png")

   @JvmField
   public final var hitIndicator: Int
      private set

   @JvmField
   public final var headIndicator: Int
      private set

   @JvmField
   public final var killIndicator: Int
      private set

   @JvmField
   public final var vehicleIndicator: Int
      private set

   @JvmField
   public final var gunRot: Float
      private set

   private final var scopeScale: Float = 1.0F

   public override fun shouldRender(): Boolean {
      return !MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean && super.shouldRender() && !ClientEventHandler.isEditing
   }

   public override fun RenderContext.render() {
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (stack.getItem() is GunItem && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity))) {
         val var10000: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         val crosshair: java.lang.String = data.get(GunProp.CROSSHAIR)
         if (!(crosshair == "@Empty") && !(crosshair == "@Custom")) {
            val spread: Double = ClientEventHandler.gunSpread + 1 * ClientEventHandler.boltMove
            var moveX: Float = 0.0F
            var moveY: Float = 0.0F
            val r: Int = 1
            if (`$this$render`.mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            }

            if (DisplayConfig.FLOAT_CROSS_HAIR.get() as java.lang.Boolean && `$this$render`.player.getVehicle() == null) {
               moveX = (float)(-6 * ClientEventHandler.turnRot[1] - (if (`$this$render`.player.isSprinting()) 10 else 6) * ClientEventHandler.movePosX)
               moveY = (float)(
                  -6 * ClientEventHandler.turnRot[0]
                     + 6 * (float)ClientEventHandler.velocityY
                     - (if (`$this$render`.player.isSprinting()) 10 else 6) * ClientEventHandler.movePosY
                     - 0.25 * ClientEventHandler.boltMove
               )
               if (RealCameraCompatHolder.hasMod()) {
                  moveX = RealCameraCompatHolder.getCompatMoveX(moveX)
                  moveY = RealCameraCompatHolder.getCompatMoveY(moveY)
               }
            }

            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            scopeScale = (float)Mth.lerp((double)(0.5F * `$this$render`.deltaFrame), (double)scopeScale, (double)1 + (double)1.5F * spread)
            val minLength: Float = Math.min(`$this$render`.screenWidth, `$this$render`.screenHeight)
            val finLength: Float = Mth.floor(
               minLength * (Math.min((float)`$this$render`.screenWidth / minLength, (float)`$this$render`.screenHeight / minLength) * 0.012F * scopeScale)
            )
            val finPosX: Float = (`$this$render`.screenWidth - finLength) / 2 + moveX
            val finPosY: Float = (`$this$render`.screenHeight - finLength) / 2 + moveY
            if (`$this$render`.mc.options.getCameraType() === CameraType.FIRST_PERSON) {
               when (crosshair.hashCode()) {
                  -850173988 -> {
                     if (crosshair.equals("@GunBocek")) {
                        this.renderBocekCrosshair(
                           `$this$render`.guiGraphics,
                           data,
                           `$this$render`.player as Player,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight,
                           moveX,
                           moveY,
                           finPosX,
                           finPosY,
                           finLength,
                           spread
                        )
                     }
                  }
                  -742868914 -> {
                     if (crosshair.equals("@GunGrenade")) {
                        this.renderGrenadeCrosshair(`$this$render`.guiGraphics, stack, `$this$render`.screenWidth, `$this$render`.screenHeight)
                     }
                  }
                  304079813 -> {
                     if (crosshair.equals("@GunRepairTool")) {
                        this.renderRepairToolCrosshair(
                           `$this$render`.guiGraphics,
                           data,
                           `$this$render`.player as Player,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight,
                           moveX,
                           moveY
                        )
                     }
                  }
                  517964097 -> {
                     if (crosshair.equals("@GunDefault")) {
                        this.renderGunDefaultCrosshair(
                           `$this$render`.guiGraphics,
                           stack,
                           `$this$render`.player as Player,
                           `$this$render`.screenWidth,
                           `$this$render`.screenHeight,
                           moveX,
                           moveY,
                           finPosX,
                           finPosY,
                           finLength,
                           spread
                        )
                     }
                  }
                  else -> {}
               }
            } else if (`$this$render`.mc.options.getCameraType() === CameraType.THIRD_PERSON_BACK
               && (ClientEventHandler.zoomTime > 0.0 || ClientEventHandler.bowPullPos > 0.0)) {
               this.renderGunDefaultCrosshair(
                  `$this$render`.guiGraphics,
                  stack,
                  `$this$render`.player as Player,
                  `$this$render`.screenWidth,
                  `$this$render`.screenHeight,
                  moveX,
                  moveY,
                  finPosX,
                  finPosY,
                  finLength,
                  spread
               )
            }

            if (DisplayConfig.KILL_INDICATION.get() as java.lang.Boolean) {
               this.renderKillIndicatorDynamic(`$this$render`.guiGraphics, `$this$render`.screenWidth, `$this$render`.screenHeight, moveX, moveY)
            }

            RenderSystem.depthMask(true)
            RenderSystem.defaultBlendFunc()
            RenderSystem.enableDepthTest()
            RenderSystem.disableBlend()
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         }
      }
   }

   public fun normalCrossHair(guiGraphics: GuiGraphics, w: Int, h: Int, spread: Double, moveX: Float, moveY: Float) {
      val poseStack: PoseStack = guiGraphics.pose()
      poseStack.pushPose()
      poseStack.rotateAround(Axis.ZP.rotationDegrees(-gunRot * (180.0F / (float)Math.PI)), (float)w / 2.0F + moveX, (float)h / 2.0F + moveY, 0.0F)
      RenderHelper.preciseBlit(
         guiGraphics,
         REX_HORIZONTAL,
         (float)((double)((float)w / 2.0F - 13.5F) - (double)2.8F * spread) + moveX,
         (float)h / 2.0F - 7.5F + moveY,
         0.0F,
         0.0F,
         16.0F,
         16.0F,
         16.0F,
         16.0F
      )
      RenderHelper.preciseBlit(
         guiGraphics,
         REX_HORIZONTAL,
         (float)((double)((float)w / 2.0F - 2.5F) + (double)2.8F * spread) + moveX,
         (float)h / 2.0F - 7.5F + moveY,
         0.0F,
         0.0F,
         16.0F,
         16.0F,
         16.0F,
         16.0F
      )
      RenderHelper.preciseBlit(
         guiGraphics,
         REX_VERTICAL,
         (float)w / 2.0F - 7.5F + moveX,
         (float)((double)((float)h / 2.0F - 2.5F) + (double)2.8F * spread) + moveY,
         0.0F,
         0.0F,
         16.0F,
         16.0F,
         16.0F,
         16.0F
      )
      RenderHelper.preciseBlit(
         guiGraphics,
         REX_VERTICAL,
         (float)w / 2.0F - 7.5F + moveX,
         (float)((double)((float)h / 2.0F - 13.5F) - (double)2.8F * spread) + moveY,
         0.0F,
         0.0F,
         16.0F,
         16.0F,
         16.0F,
         16.0F
      )
      poseStack.popPose()
   }

   public fun shotgunCrossHair(guiGraphics: GuiGraphics?, finPosX: Float, finPosY: Float, finLength: Float) {
      RenderHelper.preciseBlit(guiGraphics, SHOTGUN, finPosX, finPosY, 0.0F, 0.0F, finLength, finLength, finLength, finLength)
   }

   public fun renderGunDefaultCrosshair(
      guiGraphics: GuiGraphics,
      stack: ItemStack,
      player: Player,
      screenWidth: Int,
      screenHeight: Int,
      moveX: Float,
      moveY: Float,
      finPosX: Float,
      finPosY: Float,
      finLength: Float,
      spread: Double
   ) {
      val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
      if (mc.options.getCameraType() != CameraType.FIRST_PERSON || !(ClientEventHandler.zoomTime > 0.8) || !GunResource.compute(stack).hideCrosshairWhenZoom) {
         RenderHelper.preciseBlit(
            guiGraphics, POINT, (float)screenWidth / 2.0F - 7.5F + moveX, (float)screenHeight / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
         )
         if (!player.isSprinting() || ClientEventHandler.noSprintTicks > 0.0F) {
            if (data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
               this.shotgunCrossHair(guiGraphics, finPosX, finPosY, finLength)
            } else {
               this.normalCrossHair(guiGraphics, screenWidth, screenHeight, spread, moveX, moveY)
            }
         }
      }
   }

   public fun renderRepairToolCrosshair(
      guiGraphics: GuiGraphics,
      data: GunData,
      player: Player,
      screenWidth: Int,
      screenHeight: Int,
      moveX: Float,
      moveY: Float
   ) {
      val lookingEntity: Entity = TraceTool.findLookingEntity(player as Entity, (double)data.get(GunProp.RANGE).intValue())
      var health: Float = 0.0F
      if (lookingEntity is LivingEntity) {
         health = (lookingEntity as LivingEntity).getHealth() / (lookingEntity as LivingEntity).getMaxHealth()
      } else if (lookingEntity is VehicleEntity) {
         health = (lookingEntity as VehicleEntity).health / (lookingEntity as VehicleEntity).getMaxHealth()
      }

      RenderHelper.preciseBlit(
         guiGraphics, POINT, (float)screenWidth / 2.0F - 7.5F + moveX, (float)screenHeight / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
      )
      if (health > 0.0F) {
         RenderHelper.renderCircularRing(
            guiGraphics,
            (float)screenWidth / 2.0F + moveX,
            (float)screenHeight / 2.0F + moveY,
            0.035F,
            0.028F,
            floatArrayOf(0.0F, 0.0F, 0.0F, 0.4F),
            floatArrayOf(1.0F, 1.0F, 1.0F, 1.0F),
            health,
            true
         )
      }
   }

   public fun renderBocekCrosshair(
      guiGraphics: GuiGraphics,
      data: GunData,
      player: Player,
      screenWidth: Int,
      screenHeight: Int,
      moveX: Float,
      moveY: Float,
      finPosX: Float,
      finPosY: Float,
      finLength: Float,
      spread: Double
   ) {
      if (!(ClientEventHandler.zoomPos >= 0.7)) {
         val perk: Perk = data.perk.get(Perk.Type.AMMO)
         RenderHelper.preciseBlit(
            guiGraphics, POINT, (float)screenWidth / 2.0F - 7.5F + moveX, (float)screenHeight / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
         )
         if (!player.isSprinting() || ClientEventHandler.noSprintTicks > 0.0F || ClientEventHandler.bowPullPos > 0.0) {
            if (ClientEventHandler.zoomTime < 0.1) {
               if (if (perk is AmmoPerk) (perk as AmmoPerk).slug else perk is IAmmoStat && (perk as IAmmoStat).slug) {
                  this.normalCrossHair(guiGraphics, screenWidth, screenHeight, spread, moveX, moveY)
               } else {
                  this.shotgunCrossHair(guiGraphics, finPosX, finPosY, finLength)
               }
            } else {
               this.normalCrossHair(guiGraphics, screenWidth, screenHeight, spread, moveX, moveY)
            }
         }
      }
   }

   public fun renderGrenadeCrosshair(guiGraphics: GuiGraphics, stack: ItemStack?, screenWidth: Int, screenHeight: Int) {
      if (!(ClientEventHandler.zoomTime > 0.8) || !GunResource.compute(stack).hideCrosshairWhenZoom) {
         guiGraphics.blit(REX, screenWidth / 2 - 16, screenHeight / 2 - 16, 0.0F, 0.0F, 32, 32, 32, 32)
      }
   }

   private fun renderKillIndicatorDynamic(guiGraphics: GuiGraphics?, w: Int, h: Int, moveX: Float, moveY: Float) {
      val posX: Float = w / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F))
      val posY: Float = h / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F))
      val rate: Float = (40 - killIndicator * 5) / 5.5F
      if (hitIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX + moveX, posY + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (vehicleIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX + moveX, posY + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (headIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX + moveX, posY + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (killIndicator > 0) {
         val posX1: Float = w / 2.0F - 7.5F - 2 + rate + moveX
         val posY1: Float = h / 2.0F - 7.5F - 2 + rate + moveY
         val posX2: Float = w / 2.0F - 7.5F + 2 - rate + moveX
         val posY2: Float = h / 2.0F - 7.5F + 2 - rate + moveY
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }
   }

   @JvmStatic
   public fun handleRenderDamageIndicator() {
      headIndicator = Math.max(0, headIndicator - 1)
      hitIndicator = Math.max(0, hitIndicator - 1)
      killIndicator = Math.max(0, killIndicator - 1)
      vehicleIndicator = Math.max(0, vehicleIndicator - 1)
   }
}
