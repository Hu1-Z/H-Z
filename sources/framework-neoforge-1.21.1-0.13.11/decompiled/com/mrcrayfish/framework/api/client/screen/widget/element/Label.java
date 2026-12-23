package com.mrcrayfish.framework.api.client.screen.widget.element;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

public abstract class Label {
   public static final Label EMPTY = constant(CommonComponents.EMPTY);

   public abstract Component text();

   public abstract int width();

   public abstract int height();

   public abstract void draw(GuiGraphics var1, int var2, int var3, int var4, boolean var5);

   public static Label constant(Component text) {
      return new Label.Impl(text);
   }

   public static Label dynamic(Supplier<Component> text) {
      return new Label.Impl(text);
   }

   private static final class Impl extends Label {
      private final Supplier<Component> text;
      private final Font font;

      private Impl(Component text) {
         this(() -> text);
      }

      private Impl(Supplier<Component> text) {
         this.text = text;
         this.font = Minecraft.getInstance().font;
      }

      @Override
      public Component text() {
         return this.text.get();
      }

      @Override
      public int width() {
         return this.font.width((FormattedText)this.text.get());
      }

      @Override
      public int height() {
         return 9;
      }

      @Override
      public void draw(GuiGraphics graphics, int x, int y, int colour, boolean shadow) {
         graphics.drawString(this.font, this.text.get(), x, y, colour, shadow);
      }
   }
}
