package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.inventory.menu.AbstractVehicleContainerMenu
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory

public abstract class AbstractVehicleContainerScreen<T extends AbstractVehicleContainerMenu> : AbstractContainerScreen<T> {
   open fun AbstractVehicleContainerScreen(menu: T, inventory: Inventory, title: Component) {
      super(menu, inventory, title)
      this.imageWidth = 176
      this.imageHeight = 114 + (this.menu as AbstractVehicleContainerMenu).getRows() * 18
   }

   protected open fun renderLabels(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int) {
      pGuiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false)
   }

   public open fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
      super.render(guiGraphics, mouseX, mouseY, partialTick)
      this.renderTooltip(guiGraphics, mouseX, mouseY)
   }

   public companion object {
      public final val INV: ResourceLocation
   }
}
