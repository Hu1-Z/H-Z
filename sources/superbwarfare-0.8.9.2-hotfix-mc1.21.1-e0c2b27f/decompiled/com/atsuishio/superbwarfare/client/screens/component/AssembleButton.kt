package com.atsuishio.superbwarfare.client.screens.component

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Button.OnPress
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

public class AssembleButton(x: Int, y: Int, onPress: OnPress) : Button(x, y, 56, 13, Component.empty() as Component, onPress, Button.DEFAULT_NARRATION) {
   protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      pGuiGraphics.pose().pushPose()
      RenderSystem.enableDepthTest()
      if (this.isHovered()) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 295.0F, 196.0F, this.width, this.height, 356, 356)
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 295.0F, 182.0F, this.width, this.height, 356, 356)
      }

      val var10000: MutableComponent = Component.translatable("container.superbwarfare.vehicle_assembling_table.assemble")
      Button.renderScrollingString(pGuiGraphics, mc.font, var10000 as Component, this.getX() + 13, this.getY() + 3, this.getX() + 56, this.getY() + 10, -1)
      pGuiGraphics.pose().popPose()
   }
}
