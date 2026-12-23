package com.atsuishio.superbwarfare.client.screens.component

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe.Category
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Button.OnPress
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component

public class CategoryButton(x: Int, y: Int, category: Category, onPress: OnPress) : Button(
      x, y, 20, 22, Component.empty() as Component, onPress, Button.DEFAULT_NARRATION
   ) {
   public final var category: Category
      internal set

   private final var isSelected: Boolean

   init {
      this.category = category
   }

   protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      pGuiGraphics.pose().pushPose()
      RenderSystem.enableDepthTest()
      if (this.isSelected) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 179.0F, 182.0F, 23, this.height, 356, 356)
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.TEXTURE, this.getX(), this.getY(), 179.0F, 205.0F, 20, this.height, 356, 356)
      }

      RenderSystem.depthMask(false)
RenderSystem.enableBlend()
RenderSystem.setShader({ 
   GameRenderer.getPositionTexShader()
})
RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
var var10000: Int
      when (CategoryButton.WhenMappings.$EnumSwitchMapping$0[this.category.ordinal()]) {
         1 -> var10000 = 182
         2 -> var10000 = 198
         3 -> var10000 = 214
         4 -> var10000 = 230
         5 -> var10000 = 246
         else -> var10000 = 262
      }

      pGuiGraphics.blit(
         VehicleAssemblingScreen.Companion.TEXTURE,
         this.getX() + 3,
         this.getY() + 3,
         (float)(if (this.isSelected) 203 else 221),
         (float)var10000,
         16,
         16,
         356,
         356
      )
      RenderSystem.depthMask(true)
      RenderSystem.defaultBlendFunc()
      RenderSystem.disableBlend()
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      pGuiGraphics.pose().popPose()
   }

   public open fun onPress() {
      this.isSelected = true
      this.onPress.onPress(this)
   }

   public fun setSelected(selected: Boolean) {
      this.isSelected = selected
   }

   public fun renderTooltips(pGuiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
      if (this.isHovered()) {
         pGuiGraphics.renderTooltip(mc.font, Component.translatable("tips.superbwarfare.category.${this.category.typeName}") as Component, mouseX, mouseY)
      }
   }
}
