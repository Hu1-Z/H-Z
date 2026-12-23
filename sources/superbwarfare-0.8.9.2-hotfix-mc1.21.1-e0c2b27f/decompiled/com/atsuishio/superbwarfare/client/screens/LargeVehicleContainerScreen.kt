package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.inventory.menu.LargeVehicleContainerMenu
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory

public class LargeVehicleContainerScreen(menu: LargeVehicleContainerMenu, inventory: Inventory, title: Component) : AbstractVehicleContainerScreen(
      menu, inventory, title
   ) {
   protected open fun init() {
      super.init()
      this.imageWidth = 248
      this.leftPos = (this.width - this.imageWidth) / 2 + 36
      this.titleLabelX = -28
   }

   protected open fun renderBg(guiGraphics: GuiGraphics, pPartialTick: Float, pMouseX: Int, pMouseY: Int) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      guiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0, 0, this.imageWidth, this.imageHeight)
      guiGraphics.blit(AbstractVehicleContainerScreen.Companion.INV, i + 36, j + 23 + (this.menu as LargeVehicleContainerMenu).getRows() * 18, 0, 0, 176, 90)
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}
