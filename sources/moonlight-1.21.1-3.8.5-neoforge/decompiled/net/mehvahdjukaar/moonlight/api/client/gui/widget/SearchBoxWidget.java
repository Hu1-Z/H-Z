package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class SearchBoxWidget extends EditBox {
   public static final int WIDTH = 110;
   public static final int HEIGHT = 14;
   private static final int ICON = 12;
   public static final int ICON_SPACE = 14;

   public SearchBoxWidget(Font font, int x, int y, String query, Consumer<String> onQuery) {
      super(font, x, y, 110, 14, Component.translatable("gui.moonlight.config.search"));
      this.setHint(this.getMessage().copy().withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
      this.setValue(query);
      this.setResponder(onQuery);
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderWidget(graphics, mouseX, mouseY, partialTick);
      graphics.blitSprite(MoonlightIcons.SEARCH, this.getX() - 14, this.getY() + 1, 12, 12);
   }
}
