package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu
import com.atsuishio.superbwarfare.network.message.send.GunReforgeMessage
import com.atsuishio.superbwarfare.network.message.send.SetPerkLevelMessage
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.Perk.Type
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class ReforgingTableScreen(pMenu: ReforgingTableMenu, pPlayerInventory: Inventory, pTitle: Component) : AbstractContainerScreen(
      pMenu, pPlayerInventory, pTitle
   ) {
   init {
      this.imageWidth = 176
      this.imageHeight = 177
   }

   protected open fun renderBg(guiGraphics: GuiGraphics, partialTicks: Float, gx: Int, gy: Int) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      RenderSystem.enableBlend()
      RenderSystem.defaultBlendFunc()
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 200, 200)
      RenderSystem.disableBlend()
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      val ammoPerkLevel: Int = (this.menu as ReforgingTableMenu).ammoPerkLevel.get()
      val funcPerkLevel: Int = (this.menu as ReforgingTableMenu).funcPerkLevel.get()
      val damagePerkLevel: Int = (this.menu as ReforgingTableMenu).damagePerkLevel.get()
      if (ammoPerkLevel > 0) {
         this.renderNumber(pGuiGraphics, this.leftPos + 136, this.topPos + 31, 1, 178, ammoPerkLevel)
      }

      if (funcPerkLevel > 0) {
         this.renderNumber(pGuiGraphics, this.leftPos + 146, this.topPos + 31, 1, 184, funcPerkLevel)
      }

      if (damagePerkLevel > 0) {
         this.renderNumber(pGuiGraphics, this.leftPos + 156, this.topPos + 31, 1, 190, damagePerkLevel)
      }

      this.renderNumber(pGuiGraphics, this.leftPos + 43, this.topPos + 20, 51, 178, (this.menu as ReforgingTableMenu).availableLevel())
      this.renderTooltip(pGuiGraphics, pMouseX, pMouseY)
   }

   private fun renderNumber(guiGraphics: GuiGraphics, x: Int, y: Int, u: Int, v: Int, number: Int) {
      val s: Int = number % 10
      guiGraphics.blit(TEXTURE, x, y, (float)(u + 5 * (number / 10)), (float)v, 5, 5, 200, 200)
      guiGraphics.blit(TEXTURE, x + 4, y, (float)(u + 5 * s), (float)v, 5, 5, 200, 200)
   }

   protected open fun init() {
      super.init()
      this.titleLabelX = 8
      this.titleLabelY = 2
      this.inventoryLabelX = 8
      this.inventoryLabelY = 85
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      val button: ReforgingTableScreen.ReforgeButton = ReforgingTableScreen.ReforgeButton(i + 124, (this.height - this.imageHeight) / 2 + 70)
      val ammoUpgrade: ReforgingTableScreen.UpgradeButton = ReforgingTableScreen.UpgradeButton(i + 98, j + 21, Perk.Type.AMMO)
      val ammoDowngrade: ReforgingTableScreen.DowngradeButton = ReforgingTableScreen.DowngradeButton(i + 69, j + 21, Perk.Type.AMMO)
      val funcUpgrade: ReforgingTableScreen.UpgradeButton = ReforgingTableScreen.UpgradeButton(i + 98, j + 41, Perk.Type.FUNCTIONAL)
      val funcDowngrade: ReforgingTableScreen.DowngradeButton = ReforgingTableScreen.DowngradeButton(i + 69, j + 41, Perk.Type.FUNCTIONAL)
      val damageUpgrade: ReforgingTableScreen.UpgradeButton = ReforgingTableScreen.UpgradeButton(i + 98, j + 61, Perk.Type.DAMAGE)
      val damageDowngrade: ReforgingTableScreen.DowngradeButton = ReforgingTableScreen.DowngradeButton(i + 69, j + 61, Perk.Type.DAMAGE)
      this.addRenderableWidget(button as GuiEventListener)
      this.addRenderableWidget(ammoUpgrade as GuiEventListener)
      this.addRenderableWidget(ammoDowngrade as GuiEventListener)
      this.addRenderableWidget(funcUpgrade as GuiEventListener)
      this.addRenderableWidget(funcDowngrade as GuiEventListener)
      this.addRenderableWidget(damageUpgrade as GuiEventListener)
      this.addRenderableWidget(damageDowngrade as GuiEventListener)
   }

   public companion object {
      private final val TEXTURE: ResourceLocation
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class DowngradeButton(pX: Int, pY: Int, type: Type) : AbstractButton(pX, pY, 12, 12, Component.empty() as Component) {
      public final var type: Type
         internal set

      init {
         this.type = type
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.blit(ReforgingTableScreen.TEXTURE, this.getX(), this.getY(), 177.0F, (float)(if (this.isHovered()) 10 else 0), 9, 9, 200, 200)
      }

      public open fun onPress() {
         if (!((ReforgingTableScreen.this.menu as ReforgingTableMenu).getPerkItemBySlot(this.type) == ItemStack.EMPTY)) {
            when (ReforgingTableScreen.DowngradeButton.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
               1 -> {
                  if ((ReforgingTableScreen.this.menu as ReforgingTableMenu).ammoPerkLevel.get() <= 1) {
                     return
                  }
               }
               2 -> {
                  if ((ReforgingTableScreen.this.menu as ReforgingTableMenu).funcPerkLevel.get() <= 1) {
                     return
                  }
               }
               3 -> {
                  if ((ReforgingTableScreen.this.menu as ReforgingTableMenu).damagePerkLevel.get() <= 1) {
                     return
                  }
               }
               else -> throw NoWhenBranchMatchedException()
            }

            MinecraftUtil.sendPacketToServer(SetPerkLevelMessage(this.type.ordinal(), false))
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   internal class ReforgeButton(pX: Int, pY: Int) : AbstractButton(pX, pY, 40, 16, Component.empty() as Component) {
      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.blit(ReforgingTableScreen.TEXTURE, this.getX(), this.getY(), (float)(if (this.isHovered()) 81 else 51), 184.0F, 29, 15, 200, 200)
      }

      public open fun onPress() {
         MinecraftUtil.sendPacketToServer(GunReforgeMessage.INSTANCE)
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class UpgradeButton(pX: Int, pY: Int, type: Type) : AbstractButton(pX, pY, 9, 9, Component.empty() as Component) {
      public final var type: Type
         internal set

      init {
         this.type = type
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.blit(ReforgingTableScreen.TEXTURE, this.getX(), this.getY(), 187.0F, (float)(if (this.isHovered()) 10 else 0), 9, 9, 200, 200)
      }

      public open fun onPress() {
         if (!((ReforgingTableScreen.this.menu as ReforgingTableMenu).getPerkItemBySlot(this.type) == ItemStack.EMPTY)) {
            when (ReforgingTableScreen.UpgradeButton.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
               1 -> {
                  if ((ReforgingTableScreen.this.menu as ReforgingTableMenu).ammoPerkLevel.get() >= 20) {
                     return
                  }
               }
               2 -> {
                  if ((ReforgingTableScreen.this.menu as ReforgingTableMenu).funcPerkLevel.get() >= 20) {
                     return
                  }
               }
               3 -> {
                  if ((ReforgingTableScreen.this.menu as ReforgingTableMenu).damagePerkLevel.get() >= 20) {
                     return
                  }
               }
               else -> throw NoWhenBranchMatchedException()
            }

            MinecraftUtil.sendPacketToServer(SetPerkLevelMessage(this.type.ordinal(), true))
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}
