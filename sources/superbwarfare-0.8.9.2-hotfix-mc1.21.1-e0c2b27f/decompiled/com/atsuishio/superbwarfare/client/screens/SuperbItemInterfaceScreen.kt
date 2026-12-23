package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.inventory.menu.SuperbItemInterfaceMenu
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class SuperbItemInterfaceScreen(menu: SuperbItemInterfaceMenu, playerInventory: Inventory, title: Component) : AbstractContainerScreen(
      menu, playerInventory, title
   ) {
   init {
      this.imageHeight = 133
      this.inventoryLabelY = this.imageHeight - 94
   }

   public open fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
      super.render(guiGraphics, mouseX, mouseY, partialTick)
      this.renderTooltip(guiGraphics, mouseX, mouseY)
   }

   protected open fun renderBg(guiGraphics: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
      guiGraphics.blit(HOPPER_LOCATION, (this.width - this.imageWidth) / 2, (this.height - this.imageHeight) / 2, 0, 0, this.imageWidth, this.imageHeight)
   }

   public companion object {
      private final val HOPPER_LOCATION: ResourceLocation
   }
}
