package com.atsuishio.superbwarfare.client.screens.component

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Button.OnPress
import net.minecraft.network.chat.Component

public class PageButton(x: Int, y: Int, left: Boolean, onPress: OnPress) : Button(
      x, y, 10, 15, Component.empty() as Component, onPress, Button.DEFAULT_NARRATION
   ) {
   private final val left: Boolean

   init {
      this.left = left
   }

   protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      pGuiGraphics.pose().pushPose()
      RenderSystem.enableDepthTest()
      val vOffset: Int = if (this.left) 212 else 196
      pGuiGraphics.pose().translate(0.0F, 0.25F, 0.0F)
      if (!this.active) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 109.0F, (float)vOffset, this.width, this.height, 356, 356)
      } else if (this.isHoveredOrFocused()) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 98.0F, (float)vOffset, this.width, this.height, 356, 356)
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 87.0F, (float)vOffset, this.width, this.height, 356, 356)
      }

      pGuiGraphics.pose().popPose()
   }
}
