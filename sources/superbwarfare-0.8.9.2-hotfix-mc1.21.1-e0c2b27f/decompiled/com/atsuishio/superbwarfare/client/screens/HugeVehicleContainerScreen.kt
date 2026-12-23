package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.inventory.menu.HugeVehicleContainerMenu
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory

public class HugeVehicleContainerScreen(menu: HugeVehicleContainerMenu, inventory: Inventory, title: Component) : AbstractVehicleContainerScreen(
      menu, inventory, title
   ) {
   protected open fun init() {
      super.init()
      this.imageWidth = 320
      this.imageHeight = 222
      this.leftPos = (this.width - this.imageWidth) / 2 + 72
      this.titleLabelX = -64
   }

   protected open fun renderBg(guiGraphics: GuiGraphics, pPartialTick: Float, pMouseX: Int, pMouseY: Int) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      guiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 328, 328)
      guiGraphics.blit(AbstractVehicleContainerScreen.Companion.INV, i + 72, j + 23 + (this.menu as HugeVehicleContainerMenu).getRows() * 18, 0, 0, 176, 90)
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}
