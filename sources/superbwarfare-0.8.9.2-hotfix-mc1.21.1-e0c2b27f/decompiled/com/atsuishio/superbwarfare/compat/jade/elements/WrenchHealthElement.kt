package com.atsuishio.superbwarfare.compat.jade.elements

import com.atsuishio.superbwarfare.client.RenderHelper
import com.mojang.blaze3d.systems.RenderSystem
import java.util.Arrays
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec2
import snownee.jade.api.theme.IThemeHelper
import snownee.jade.api.ui.Element
import snownee.jade.overlay.DisplayHelper
import snownee.jade.overlay.OverlayRenderer

public class WrenchHealthElement(maxHealth: Float, health: Float) : Element {
   private final val text: String

   init {
      val var5: Array<Any> = arrayOf(DisplayHelper.dfCommas.format((double)health), DisplayHelper.dfCommas.format((double)maxHealth))
      val var10001: java.lang.String = java.lang.String.format("  %s/%s", Arrays.copyOf(var5, var5.length))
      this.text = var10001
   }

   public open fun getSize(): Vec2 {
      return Vec2(8.0F + Minecraft.getInstance().font.width(this.text), 10.0F)
   }

   public open fun render(guiGraphics: GuiGraphics?, x: Float, y: Float, maxX: Float, maxY: Float) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, OverlayRenderer.alpha)
      RenderSystem.setShaderTexture(0, WRENCH_ICON)
      RenderSystem.enableBlend()
      RenderSystem.defaultBlendFunc()
      RenderHelper.preciseBlit(guiGraphics, WRENCH_ICON, x + (float)2, y, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F)
      DisplayHelper.INSTANCE.drawText(guiGraphics, this.text, x + (float)6, y, IThemeHelper.get().getNormalColor())
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
   }

   public companion object {
      private final val WRENCH_ICON: ResourceLocation
   }
}
