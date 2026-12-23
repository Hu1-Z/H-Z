package net.conczin.immersive_furniture.client.gui.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class LegacyImageButton extends ImageButton {
   private static final Component EMPTY = Component.literal("");
   private final ResourceLocation resourceLocation;
   private final int xTexStart;
   private final int yTexStart;
   private final int yDiffTex;
   private final int textureWidth;
   private final int textureHeight;

   public LegacyImageButton(
      int x,
      int y,
      int width,
      int height,
      int xTexStart,
      int yTexStart,
      int yDiffTex,
      ResourceLocation resourceLocation,
      int textureWidth,
      int textureHeight,
      OnPress onPress
   ) {
      this(x, y, width, height, xTexStart, yTexStart, yDiffTex, resourceLocation, textureWidth, textureHeight, onPress, EMPTY);
   }

   public LegacyImageButton(
      int x,
      int y,
      int width,
      int height,
      int xTexStart,
      int yTexStart,
      int yDiffTex,
      ResourceLocation resourceLocation,
      int textureWidth,
      int textureHeight,
      OnPress onPress,
      Component message
   ) {
      super(x, y, width, height, new WidgetSprites(resourceLocation, resourceLocation), onPress, message);
      this.resourceLocation = resourceLocation;
      this.xTexStart = xTexStart;
      this.yTexStart = yTexStart;
      this.yDiffTex = yDiffTex;
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
   }

   public void renderTexture(
      GuiGraphics guiGraphics,
      ResourceLocation texture,
      int x,
      int y,
      int uOffset,
      int vOffset,
      int textureDifference,
      int width,
      int height,
      int textureWidth,
      int textureHeight
   ) {
      int i = vOffset;
      if (this.isHoveredOrFocused()) {
         i += textureDifference;
      }

      RenderSystem.enableDepthTest();
      guiGraphics.blit(texture, x, y, uOffset, i, width, height, textureWidth, textureHeight);
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTexture(
         guiGraphics,
         this.resourceLocation,
         this.getX(),
         this.getY(),
         this.xTexStart,
         this.yTexStart,
         this.yDiffTex,
         this.width,
         this.height,
         this.textureWidth,
         this.textureHeight
      );
   }
}
