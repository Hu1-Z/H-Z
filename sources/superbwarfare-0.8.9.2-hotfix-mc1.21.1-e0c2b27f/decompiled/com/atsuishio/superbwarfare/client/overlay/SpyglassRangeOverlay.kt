package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object SpyglassRangeOverlay : CommonOverlay("spyglass_range") {
   private final val INDICATOR: ResourceLocation = Mod.Companion.loc("textures/overlay/spyglass/indicator.png")
   private final val SPYGLASS: ResourceLocation = Mod.Companion.loc("textures/overlay/spyglass/spyglass.png")
   private final var scopeScale: Float = 1.0F
   private final var lerpHoldArtilleryIndicator: Float

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val stack: ItemStack = `$this$render`.player.getUseItem()
      if ((
            `$this$render`.player.isUsingItem() && `$this$render`.player.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)
               || `$this$render`.player.isScoping()
         )
         && `$this$render`.mc.options.getCameraType() === CameraType.FIRST_PERSON) {
         if (`$this$render`.player.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
            poseStack.pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            scopeScale = (float)Mth.lerp(
               (double)(0.5F * `$this$render`.deltaFrame), (double)scopeScale, (double)1.35F + (double)0.2F * ClientEventHandler.boltMove
            )
            val lookAtEntity: Float = Math.min(`$this$render`.screenWidth, `$this$render`.screenHeight)
            val result: Float = Math.min((float)`$this$render`.screenWidth / lookAtEntity, (float)`$this$render`.screenHeight / lookAtEntity) * scopeScale
            val hitPos: Float = Mth.floor(lookAtEntity * result)
            val blockRange: Float = Mth.floor(lookAtEntity * result)
            RenderHelper.preciseBlit(
               `$this$render`.guiGraphics,
               SPYGLASS,
               ((float)`$this$render`.screenWidth - hitPos) / (float)2 - (float)2 * (hitPos * (float)21 / (float)9) / (float)7,
               ((float)`$this$render`.screenHeight - blockRange) / (float)2,
               0.0F,
               0.0F,
               hitPos * (float)21 / (float)9,
               blockRange,
               hitPos * (float)21 / (float)9,
               blockRange
            )
            val pos: Vec3 = firingParameters.pos.getCenter()
            val point: Vec3 = VectorToolKt.worldToScreen(pos)
            if (VectorToolKt.canSee(pos)) {
               val tags: Float = (float)point.x
               val alpha: Float = (float)point.y
               RenderHelper.preciseBlit(
                  `$this$render`.guiGraphics,
                  INDICATOR,
                  Mth.clamp(tags - (float)6, 0.0F, (float)(`$this$render`.screenWidth - 12)),
                  Mth.clamp(alpha - (float)6, 0.0F, (float)(`$this$render`.screenHeight - 12)),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F
               )
            }

            val var29: ListTag = NBTTool.getTag(stack).getList("Cannons", 10)
            var var30: Int = 0

            for (var16 in (var29 as java.util.Collection).size()..var30) {
               val tag: CompoundTag = var29.getCompound(var30)
               val var10000: Level = `$this$render`.player.level()
               val entity: Entity = EntityFindUtil.findEntity(var10000, tag.getString("UUID"))
               if (entity != null) {
                  val posF: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(entity, `$this$render`.partialTick)
                  val pointF: Vec3 = VectorToolKt.worldToScreen(posF)
                  if (VectorToolKt.canSee(posF)) {
                     val xf: Float = (float)pointF.x
                     val yf: Float = (float)pointF.y
                     RenderHelper.preciseBlit(
                        `$this$render`.guiGraphics,
                        IFFOverlay.INSTANCE.FRIENDLY_ARTILLERY,
                        Mth.clamp(xf - (float)6, 0.0F, (float)(`$this$render`.screenWidth - 12)),
                        Mth.clamp(yf - (float)6, 0.0F, (float)(`$this$render`.screenHeight - 12)),
                        0.0F,
                        0.0F,
                        12.0F,
                        12.0F,
                        12.0F,
                        12.0F
                     )
                  }
               }
            }

            poseStack.popPose()
            lerpHoldArtilleryIndicator = Mth.lerp(
               `$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true),
               lerpHoldArtilleryIndicator,
               0.05F * (float)ClientEventHandler.holdArtilleryIndicator
            )
            if (lerpHoldArtilleryIndicator > 0.0F) {
               val var31: Float = Mth.clamp(lerpHoldArtilleryIndicator * (float)20, 0.0F, 5.0F) * 0.2F
               RenderHelper.renderCircularRing(
                  `$this$render`.guiGraphics,
                  (float)`$this$render`.screenWidth / 2.0F,
                  (float)`$this$render`.screenHeight / 2.0F,
                  0.07F,
                  0.052F,
                  floatArrayOf(0.0F, 0.0F, 0.0F, 0.4F * var31),
                  floatArrayOf(1.0F, 1.0F, 1.0F, 0.8F * var31),
                  lerpHoldArtilleryIndicator,
                  true
               )
            }
         }

         var var23: Boolean = false
         val var26: Double = `$this$render`.player
            .getEyePosition(1.0F)
            .distanceTo(
               `$this$render`.player
                  .level()
                  .clip(
                     ClipContext(
                        `$this$render`.player.getEyePosition(),
                        `$this$render`.player.getEyePosition().add(`$this$render`.player.getViewVector(1.0F).scale(512.0)),
                        Block.OUTLINE,
                        Fluid.NONE,
                        `$this$render`.player as Entity
                     )
                  )
                  .getLocation()
            )
            var var27: Double = 0.0
         val var28: Entity = OverlayTraceHandler.maxRangeEntity
         if (OverlayTraceHandler.maxRangeEntity is VehicleEntity) {
            return
         }

         if (OverlayTraceHandler.maxRangeEntity != null) {
            var23 = true
            var27 = `$this$render`.player.distanceTo(var28)
         }

         if (var23) {
            val var35: GuiGraphics = `$this$render`.guiGraphics
            val var36: Font = Minecraft.getInstance().font
            val var37: MutableComponent = Component.translatable("tips.superbwarfare.drone.range")
            val var10003: java.lang.String = FormatTool.format1D(var27, "M ")
            val var10004: Component = var28.getDisplayName()
            var35.drawString(
               var36,
               var37.append(Component.literal("$var10003${var10004.getString()}") as Component) as Component,
               `$this$render`.screenWidth / 2 + 12,
               `$this$render`.screenHeight / 2 - 28,
               -1,
               false
            )
         } else if (var26 > 500.0) {
            `$this$render`.guiGraphics
               .drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.drone.range").append(Component.literal("---M") as Component) as Component,
                  `$this$render`.screenWidth / 2 + 12,
                  `$this$render`.screenHeight / 2 - 28,
                  -1,
                  false
               )
            } else {
            `$this$render`.guiGraphics
               .drawString(
                  Minecraft.getInstance().font,
                  Component.translatable("tips.superbwarfare.drone.range").append(Component.literal(FormatTool.format1D(var26, "M")) as Component) as Component,
                  `$this$render`.screenWidth / 2 + 12,
                  `$this$render`.screenHeight / 2 - 28,
                  -1,
                  false
               )
            }
      } else {
         scopeScale = 1.0F
      }
   }
}
