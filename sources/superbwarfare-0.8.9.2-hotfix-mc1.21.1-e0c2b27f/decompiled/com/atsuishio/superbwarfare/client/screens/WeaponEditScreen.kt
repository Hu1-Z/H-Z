package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.message.send.EditMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class WeaponEditScreen(stack: ItemStack) : Screen(Component.empty() as Component) {
   private final val stack: ItemStack

   init {
      this.stack = stack
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderEdit(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
   }

   public fun renderEdit(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      if (this.stack.getItem() is GunItem) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            val itemStack: ItemStack = var10000.getMainHandItem()
            val item: Item = itemStack.getItem()
            if (item is GunItem) {
               if (item === this.stack.getItem()) {
                  val pose: PoseStack = pGuiGraphics.pose()
                  pose.pushPose()
                  pGuiGraphics.fill(this.width - 165, 4, this.width - 4, 110, Integer.MIN_VALUE)
                  pGuiGraphics.drawString(this.font, this.stack.getHoverName(), this.width - 161, 6, 16777215, false)
                  pGuiGraphics.fill(
                     this.width - 163, 16, Math.min(this.width + this.font.width(this.stack.getHoverName() as FormattedText) - 159, this.width - 6), 17, -1
                  )
                  val posX1: Int = this.width - 163
                  val posX2: Int = this.width - 85
                  val posY3: Int = 80
                  RenderSystem.disableDepthTest()
                  RenderSystem.depthMask(false)
                  RenderSystem.enableBlend()
                  RenderSystem.setShader({ 
                     GameRenderer.getPositionTexShader()
                  })
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
                  val data: GunData = GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null)
                  RenderHelper.preciseBlit(pGuiGraphics, BARREL, (float)posX1, (float)20, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  if (!(item as GunItem).hasCustomBarrel(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, (float)posX1, (float)20, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, SCOPE, (float)posX2, (float)20, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  if (!(item as GunItem).hasCustomScope(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, (float)posX2, (float)20, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, GRIP, (float)posX1, (float)50, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  if (!(item as GunItem).hasCustomGrip(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, (float)posX1, (float)50, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, STOCK, (float)posX2, (float)50, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  if (!(item as GunItem).hasCustomStock(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, (float)posX2, (float)50, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, MAGAZINE, (float)posX1, (float)80, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  if (!(item as GunItem).hasCustomMagazine(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, (float)posX1, (float)80, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  }

                  val var21: GunData.Companion = GunData.Companion
                  val currentData: GunData = GunData.Companion.from$default(var21, itemStack, null, 2, null)
                  RenderHelper.preciseBlit(pGuiGraphics, AMMO_TYPE, (float)posX2, (float)80, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  if (currentData.get(GunProp.AMMO_CONSUMER).size() <= 1) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, (float)posX2, (float)80, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F)
                  } else {
                     val size: Int = currentData.get(GunProp.AMMO_CONSUMER).size()
                     val offset: Float = 35.0F
                     val tempPos: Float = if (size % 2 == 0) this.width - size / 2 * 6 + 1 else this.width - size / 2 * 6 - 2

                     repeat(size) { i ->
                        RenderHelper.preciseBlit(
                           pGuiGraphics,
                           if (i == currentData.selectedAmmoType.get()) CHOSEN else NOT_CHOSEN,
                           tempPos - offset + (float)(6 * i),
                           (float)posY3,
                           0.0F,
                           0.0F,
                           4.0F,
                           4.0F,
                           4.0F,
                           4.0F
                        )
                     }
                  }

                  RenderSystem.depthMask(true)
                  RenderSystem.defaultBlendFunc()
                  RenderSystem.enableDepthTest()
                  RenderSystem.disableBlend()
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                  pose.popPose()
               }
            }
         }
      }
   }

   protected open fun init() {
      super.init()
      val posX1: Int = this.width - 133
      val posX2: Int = this.width - 55
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX1, 26, 16, 16, 0, true) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX1 + 24, 26, 16, 16, 0, false) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX2, 26, 16, 16, 1, true) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX2 + 24, 26, 16, 16, 1, false) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX1, 56, 16, 16, 2, true) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX1 + 24, 56, 16, 16, 2, false) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX2, 56, 16, 16, 3, true) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX2 + 24, 56, 16, 16, 3, false) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX1, 86, 16, 16, 4, true) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX1 + 24, 86, 16, 16, 4, false) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX2, 86, 16, 16, 5, true) as GuiEventListener)
      this.addRenderableWidget(WeaponEditScreen.EditButton(posX2 + 24, 86, 16, 16, 5, false) as GuiEventListener)
   }

   public open fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
      if (pMouseX < this.width - 165 || pMouseY < 4.0 || pMouseX > this.width - 4 || pMouseY > 110.0) {
         this.onClose()
      }

      return super.mouseClicked(pMouseX, pMouseY, pButton)
   }

   public open fun onClose() {
      super.onClose()
      ClientEventHandler.onCloseEditScreen()
   }

   public open fun keyPressed(pKeyCode: Int, pScanCode: Int, pModifiers: Int): Boolean {
      if (pKeyCode == ModKeyMappings.EDIT_MODE.getKey().getValue()) {
         this.onClose()
         return true
      } else {
         return super.keyPressed(pKeyCode, pScanCode, pModifiers)
      }
   }

   public companion object {
      private final val BARREL: ResourceLocation
      private final val SCOPE: ResourceLocation
      private final val GRIP: ResourceLocation
      private final val STOCK: ResourceLocation
      private final val MAGAZINE: ResourceLocation
      private final val AMMO_TYPE: ResourceLocation
      private final val INVALID: ResourceLocation
      private final val BUTTON_LEFT: ResourceLocation
      private final val BUTTON_RIGHT: ResourceLocation
      private final val BUTTON_LEFT_HOVERED: ResourceLocation
      private final val BUTTON_RIGHT_HOVERED: ResourceLocation
      private final val CHOSEN: ResourceLocation
      private final val NOT_CHOSEN: ResourceLocation
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class EditButton(pX: Int, pY: Int, pWidth: Int, pHeight: Int, type: Int, left: Boolean) : AbstractButton(
         pX, pY, pWidth, pHeight, Component.empty() as Component
      ) {
      public final var type: Int
         internal set

      public final var left: Boolean
         internal set

      init {
         this.type = type
         this.left = left
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.pose().pushPose()
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.setShader({ 
            GameRenderer.getPositionTexShader()
         })
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         if (this.isHovered && this.isActive()) {
            pGuiGraphics.blit(
               if (this.left) WeaponEditScreen.BUTTON_LEFT_HOVERED else WeaponEditScreen.BUTTON_RIGHT_HOVERED,
               this.getX(),
               this.getY(),
               0.0F,
               0.0F,
               16,
               16,
               16,
               16
            )
         } else {
            pGuiGraphics.blit(
               if (this.left) WeaponEditScreen.BUTTON_LEFT else WeaponEditScreen.BUTTON_RIGHT, this.getX(), this.getY(), 0.0F, 0.0F, 16, 16, 16, 16
            )
         }

         RenderSystem.depthMask(true)
         RenderSystem.defaultBlendFunc()
         RenderSystem.enableDepthTest()
         RenderSystem.disableBlend()
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         pGuiGraphics.pose().popPose()
      }

      public open fun onPress() {
         if (this.isActive()) {
            MinecraftUtil.sendPacketToServer(EditMessage(this.type, !this.left, false))
            ClientEventHandler.editModelShake()
         }
      }

      public open fun isActive(): Boolean {
         val stack: ItemStack = WeaponEditScreen.this.stack
         val item: Item = stack.getItem()
         if (item !is GunItem) {
            return false
         } else {
            val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
var var10000: Boolean
            when (this.type) {
               0 -> var10000 = (item as GunItem).hasCustomBarrel(data)
               1 -> var10000 = (item as GunItem).hasCustomScope(data)
               2 -> var10000 = (item as GunItem).hasCustomGrip(data)
               3 -> var10000 = (item as GunItem).hasCustomStock(data)
               4 -> var10000 = (item as GunItem).hasCustomMagazine(data)
               5 -> var10000 = data.get(GunProp.AMMO_CONSUMER).size() > 1
               else -> var10000 = false
            }

            return var10000
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}
