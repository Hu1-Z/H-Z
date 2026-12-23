package net.mehvahdjukaar.supplementaries.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.BannerPatternTooltip;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;

public class BannerPatternTooltipComponent implements ClientTooltipComponent {
   private final int size = ClientConfigs.Tweaks.TOOLTIP_IMAGE_SIZE.get();
   private final Material material;

   public BannerPatternTooltipComponent(BannerPatternTooltip tooltip) {
      this.material = Sheets.getBannerMaterial(tooltip.pattern());
   }

   public int getHeight() {
      return this.size + 2;
   }

   public int getWidth(Font pFont) {
      return this.size;
   }

   public void renderImage(Font pFont, int x, int y, GuiGraphics graphics) {
      graphics.pose().pushPose();
      TextureAtlasSprite sprite = this.material.sprite();
      RenderSystem.enableBlend();
      SpriteContents contents = sprite.contents();
      int width = contents.width();
      int height = contents.height();
      RenderUtil.blitSpriteSection(
         graphics, x, y, this.size, this.size, 1.0F / width, 1.0F / height * 12.0F, (int)(0.3125F * width), (int)(0.3125F * height), sprite
      );
      graphics.pose().popPose();
   }
}
