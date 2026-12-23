package net.conczin.immersive_furniture.client.gui.widgets;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class TexturedColorSliderWidget extends ColorSliderWidget {
   private final ResourceLocation texture;

   public TexturedColorSliderWidget(int x, int y, int width, int height, double value, ResourceLocation texture, Consumer<Double> consumer) {
      super(x, y, width, height, value, consumer);
      this.texture = texture;
   }

   @Override
   protected void drawInnerWidget(GuiGraphics graphics) {
      graphics.blit(this.texture, this.getX(), this.getY(), 0.0F, 0.0F, this.width, this.height, this.width, this.height);
   }
}
