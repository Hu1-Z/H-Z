package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.network.message.send.RadarChangeModeMessage
import com.atsuishio.superbwarfare.network.message.send.RadarSetParametersMessage
import com.atsuishio.superbwarfare.network.message.send.RadarSetPosMessage
import com.atsuishio.superbwarfare.network.message.send.RadarSetTargetMessage
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.Optional
import java.util.UUID
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class FuMO25Screen(pMenu: FuMO25Menu, pPlayerInventory: Inventory, pTitle: Component) : AbstractContainerScreen(pMenu, pPlayerInventory, pTitle) {
   private final var currentPos: BlockPos?
   private final var currentTarget: Entity?

   init {
      this.imageWidth = 340
      this.imageHeight = 166
   }

   protected open fun renderBg(pGuiGraphics: GuiGraphics, pPartialTick: Float, pMouseX: Int, pMouseY: Int) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      pGuiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 358, 328)
      this.renderTargets(pGuiGraphics)
      this.renderScan(pGuiGraphics)
      this.renderXLine(pGuiGraphics, i, j)
      pGuiGraphics.blit(TEXTURE, i + 278, j + 39, 178.0F, 167.0F, (int)((float)54 * ((float)(this.menu as FuMO25Menu).energy / 1000000.0F)), 16, 358, 328)
      this.renderInfo(pGuiGraphics)
      RenderSystem.depthMask(true)
      RenderSystem.defaultBlendFunc()
      RenderSystem.enableDepthTest()
      RenderSystem.disableBlend()
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
   }

   private fun renderXLine(guiGraphics: GuiGraphics, i: Int, j: Int) {
      val poseStack: PoseStack = guiGraphics.pose()
      poseStack.pushPose()
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE)
      guiGraphics.blit(TEXTURE, i + 8, j + 11, 0.0F, 167.0F, 147, 147, 358, 328)
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader({ 
         GameRenderer.getPositionTexShader()
      })
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
      poseStack.popPose()
   }

   private fun renderTargets(guiGraphics: GuiGraphics) {
      val entities: java.util.List = entities
      if (entities != null && !entities.isEmpty()) {
         val var10000: BlockPos = pos
         if (var10000 != null) {
            val var17: BlockPos = var10000
            if ((this.menu as FuMO25Menu).isPowered) {
               val range: Int = if ((int)(this.menu as FuMO25Menu).funcType == 1) 128 else 96
               val poseStack: PoseStack = guiGraphics.pose()
               poseStack.pushPose()
               val i: Int = (this.width - this.imageWidth) / 2
               val j: Int = (this.height - this.imageHeight) / 2
               val centerX: Int = i + 81
               val centerY: Int = j + 84

               for (entity in entities) {
                  RenderHelper.preciseBlit(
                     guiGraphics,
                     TEXTURE,
                     (float)((double)centerX + (entity.getX() - (double)var17.getX()) / (double)range * (double)74),
                     (float)((double)centerY + (entity.getZ() - (double)var17.getZ()) / (double)range * (double)74),
                     233.0F,
                     167.0F,
                     4.0F,
                     4.0F,
                     358.0F,
                     328.0F
                  )
               }

               poseStack.popPose()
            }
         }
      }
   }

   private fun renderScan(guiGraphics: GuiGraphics) {
      if ((this.menu as FuMO25Menu).energy > 0L) {
         if ((this.menu as FuMO25Menu).isPowered) {
            val poseStack: PoseStack = guiGraphics.pose()
            poseStack.pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader({ 
               GameRenderer.getPositionTexShader()
            })
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            val i: Int = (this.width - this.imageWidth) / 2
            val j: Int = (this.height - this.imageHeight) / 2
            poseStack.rotateAround(
               Axis.ZP.rotationDegrees((float)(System.currentTimeMillis() % (long)36000000) / 30.0F), (float)(i + 9) + 72.5F, (float)(j + 12) + 72.5F, 0.0F
            )
            guiGraphics.blit(SCAN, i + 9, j + 12, 0.0F, 0.0F, 145, 145, 145, 145)
            poseStack.popPose()
         }
      }
   }

   private fun renderInfo(guiGraphics: GuiGraphics) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      if (this.currentPos != null) {
         val var10001: Font = this.font
         val type: Array<Any> = arrayOfNulls(1)
         val var10005: BlockPos = this.currentPos
         val var14: Int = var10005.getX()
         val var10006: BlockPos = this.currentPos
         val var15: Int = var10006.getY()
         val var10007: BlockPos = this.currentPos
         type[0] = "[$var14, $var15, ${var10007.getZ()}]"
         guiGraphics.drawString(var10001, Component.translatable("des.superbwarfare.fumo_25.current_pos", type) as Component, i + 173, j + 13, 16777215)
      }

      if (this.currentTarget != null) {
         val var7: StringBuilder = StringBuilder()
         val var11: Entity = this.currentTarget
         val var12: Component = var11.getDisplayName()
         var7.append(if (var12 != null) var12.getString() else null)
         val var10000: Entity = this.currentTarget
         if (var10000 is LivingEntity) {
            var7.append(
               " (HP: ${FormatTool.format1D$default((double)(var10000 as LivingEntity).getHealth(), null, 2, null)}/${FormatTool.format1D$default(
                  (double)(var10000 as LivingEntity).getMaxHealth(), null, 2, null
               )})"
            )
         } else if (var10000 is VehicleEntity) {
            var7.append(
               " (HP: ${FormatTool.format1D$default((double)(var10000 as VehicleEntity).health, null, 2, null)}/${FormatTool.format1D$default(
                  (double)(var10000 as VehicleEntity).getMaxHealth(), null, 2, null
               )})"
            )
         }

         guiGraphics.drawString(
            this.font, Component.translatable("des.superbwarfare.fumo_25.current_target", arrayOf(var7.toString())) as Component, i + 173, j + 24, 16777215
         )
      }

      var var10: MutableComponent
      when ((int)(this.menu as FuMO25Menu).funcType) {
         1 -> var10 = Component.translatable("des.superbwarfare.fumo_25.type_1")
         2 -> var10 = Component.translatable("des.superbwarfare.fumo_25.type_2")
         3 -> var10 = Component.translatable("des.superbwarfare.fumo_25.type_3")
         else -> var10 = Component.translatable("des.superbwarfare.fumo_25.type_0")
      }

      guiGraphics.drawString(this.font, var10 as Component, i + 173, j + 43, 16777215)
   }

   public open fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
      val entities: java.util.List = entities
      if (entities == null || entities.isEmpty()) {
         return super.mouseClicked(pMouseX, pMouseY, pButton)
      } else {
         val var10000: BlockPos = pos
         if (var10000 == null) {
            return super.mouseClicked(pMouseX, pMouseY, pButton)
         } else {
            val var22: BlockPos = var10000
            if (pButton != 0) {
               return super.mouseClicked(pMouseX, pMouseY, pButton)
            } else if (!(this.menu as FuMO25Menu).isPowered) {
               return super.mouseClicked(pMouseX, pMouseY, pButton)
            } else {
               val range: Int = if ((int)(this.menu as FuMO25Menu).funcType == 1) 128 else 96
               val i: Int = (this.width - this.imageWidth) / 2
               val j: Int = (this.height - this.imageHeight) / 2
               val centerX: Int = i + 81
               val centerY: Int = j + 84

               for (entity in entities) {
                  val moveX: Double = (entity.getX() - var22.getX()) / range * 74
                  val moveZ: Double = (entity.getZ() - var22.getZ()) / range * 74
                  if (pMouseX <= centerX + moveX + 4 && centerX + moveX <= pMouseX && pMouseY <= centerY + moveZ + 4 && centerY + moveZ <= pMouseY) {
                     val var10002: BlockPos = entity.getOnPos()
                     MinecraftUtil.sendPacketToServer(RadarSetPosMessage(var10002))
                     this.currentPos = entity.getOnPos()
                     this.currentTarget = entity
                     return true
                  }
               }

               return super.mouseClicked(pMouseX, pMouseY, pButton)
            }
         }
      }
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      pGuiGraphics.pose().pushPose()
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      pGuiGraphics.pose().popPose()
      this.renderTooltip(pGuiGraphics, pMouseX, pMouseY)
   }

   protected open fun renderTooltip(pGuiGraphics: GuiGraphics, pX: Int, pY: Int) {
      super.renderTooltip(pGuiGraphics, pX, pY)
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      val tooltip: java.util.List = ArrayList()
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.charging_station.energy", arrayOf((this.menu as FuMO25Menu).energy, 1000000))
      tooltip.add(var10001)
      if (278 <= pX - i && pX - i < 333 && 39 <= pY - j && pY - j < 56) {
         pGuiGraphics.renderTooltip(this.font, tooltip, Optional.empty(), pX, pY)
      }
   }

   protected open fun renderLabels(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int) {
   }

   protected open fun init() {
      super.init()
      this.titleLabelX = 33
      this.titleLabelY = 5
      this.inventoryLabelX = 105
      this.inventoryLabelY = 128
      this.currentPos = null
      this.currentTarget = null
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.addRenderableWidget(FuMO25Screen.LockButton(i + 304, (this.height - this.imageHeight) / 2 + 61) as GuiEventListener)
      this.addRenderableWidget(FuMO25Screen.ModeButton(i + 171, j + 61, 1) as GuiEventListener)
      this.addRenderableWidget(FuMO25Screen.ModeButton(i + 201, j + 61, 2) as GuiEventListener)
      this.addRenderableWidget(FuMO25Screen.ModeButton(i + 231, j + 61, 3) as GuiEventListener)
   }

   public companion object {
      private final val TEXTURE: ResourceLocation
      private final val SCAN: ResourceLocation
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class LockButton(pX: Int, pY: Int) : AbstractButton(pX, pY, 29, 15, Component.empty() as Component) {
      public open fun onPress() {
         if ((FuMO25Screen.this.menu as FuMO25Menu).funcType == 3L && (FuMO25Screen.this.menu as FuMO25Menu).getSlot(0).getItem().isEmpty()) {
            if (FuMO25Screen.this.currentTarget == null) {
               return
            }

            val var10002: Entity = FuMO25Screen.this.currentTarget
            val var1: UUID = var10002.getUUID()
            MinecraftUtil.sendPacketToServer(RadarSetTargetMessage(var1))
         } else {
            MinecraftUtil.sendPacketToServer(RadarSetParametersMessage.INSTANCE)
         }
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         if ((FuMO25Screen.this.menu as FuMO25Menu).funcType == 3L && (FuMO25Screen.this.menu as FuMO25Menu).getSlot(0).getItem().isEmpty()) {
            pGuiGraphics.blit(FuMO25Screen.TEXTURE, this.getX(), this.getY(), 148.0F, (float)(if (this.isHovered()) 311 else 295), 29, 15, 358, 328)
         } else {
            pGuiGraphics.blit(FuMO25Screen.TEXTURE, this.getX(), this.getY(), 148.0F, (float)(if (this.isHovered()) 183 else 167), 29, 15, 358, 328)
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   internal class ModeButton(pX: Int, pY: Int, mode: Int) : AbstractButton(pX, pY, 29, 15, Component.empty() as Component) {
      private final val mode: Int

      init {
         this.mode = mode
      }

      public open fun onPress() {
         MinecraftUtil.sendPacketToServer(RadarChangeModeMessage((byte)this.mode))
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.blit(
            FuMO25Screen.TEXTURE,
            this.getX(),
            this.getY(),
            148.0F,
            (float)(if (this.isHovered()) 183 + this.mode * 32 else 167 + this.mode * 32),
            29,
            15,
            358,
            328
         )
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}
