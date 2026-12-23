package com.atsuishio.superbwarfare.client.screens.component

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Button.OnPress
import net.minecraft.network.chat.Component

public class ScaleButton(x: Int, y: Int, uOffset: Int, vOffset: Int, onPress: OnPress) : Button(
      x, y, 9, 9, Component.empty() as Component, onPress, Button.DEFAULT_NARRATION
   ) {
   private final val uOffset: Int
   private final val vOffset: Int

   init {
      this.uOffset = uOffset
      this.vOffset = vOffset
   }

   protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      if (this.isHovered()) {
         pGuiGraphics.blit(
            VehicleAssemblingScreen.Companion.TEXTURE,
            this.getX(),
            this.getY(),
            (float)this.uOffset,
            (float)(this.vOffset + 10),
            this.width,
            this.height,
            356,
            356
         )
      } else {
         pGuiGraphics.blit(
            VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), (float)this.uOffset, (float)this.vOffset, this.width, this.height, 356, 356
         )
      }
   }
}
