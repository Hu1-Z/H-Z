package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class ChatBubbleWidget extends AbstractWidget {
   private static final int HEIGHT = 12;
   private static final int TAIL_WIDTH = 7;
   private static final int TAIL_HEIGHT = 5;
   private static final int TIP_GAP = 1;
   private static final int PADDING = 6;
   private static final int CAP_INSET = 3;
   private static final int SCREEN_MARGIN = 3;
   private static final long BOB_PERIOD_MS = 2200L;
   private final Font font;
   private int textColor = -16777216;
   private boolean animated = false;

   public ChatBubbleWidget(int x, int y, Component message) {
      super(x, y, measureWidth(message), 12, message);
      this.font = Minecraft.getInstance().font;
   }

   private static int measureWidth(Component message) {
      return Minecraft.getInstance().font.width(message) + 12;
   }

   public void setText(Component message) {
      this.setMessage(message);
      this.setWidth(measureWidth(message));
   }

   public ChatBubbleWidget setAnimated(boolean animated) {
      this.animated = animated;
      return this;
   }

   public ChatBubbleWidget setTextColor(int textColor) {
      this.textColor = textColor;
      return this;
   }

   private int bobOffset() {
      if (!this.animated) {
         return 0;
      }

      double phase = Util.getMillis() % 2200L / 2200.0;
      return -((int)Math.round((1.0 - Math.cos(phase * 2.0 * Math.PI)) / 2.0));
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      graphics.blitSprite(MoonlightIcons.CHAT_BUBBLE_BODY, this.getX(), this.getY(), this.getWidth(), this.getHeight());
      int textX = this.getX() + 6;
      int textY = this.getY() + (this.getHeight() - 9) / 2 + 1;
      graphics.drawString(this.font, this.getMessage(), textX, textY, this.textColor, false);
   }

   public void renderPointingAt(GuiGraphics graphics, AbstractWidget target, int screenWidth, int mouseX, int mouseY, float partialTick) {
      this.renderPointingAt(graphics, target, screenWidth, false, mouseX, mouseY, partialTick);
   }

   public void renderPointingAt(GuiGraphics graphics, AbstractWidget target, int screenWidth, boolean below, int mouseX, int mouseY, float partialTick) {
      int bubbleW = this.getWidth();
      int centerX = target.getX() + target.getWidth() / 2;
      int bob = this.bobOffset();
      int tailY;
      int bubbleY;
      if (below) {
         tailY = target.getBottom() + 1 - 2 - bob;
         bubbleY = tailY + 5 - 1;
      } else {
         tailY = target.getY() - 5 + 1 + bob;
         bubbleY = tailY - 12 + 1;
      }

      int maxX = screenWidth - bubbleW - 3;
      int bubbleX = maxX < 3 ? 3 : Math.clamp(centerX - bubbleW / 2, 3, maxX);
      int tailMin = bubbleX + 3;
      int tailMax = bubbleX + bubbleW - 7 - 3;
      int tailX = tailMax < tailMin ? tailMin : Math.clamp(centerX - 3, tailMin, tailMax);
      this.setX(bubbleX);
      this.setY(bubbleY);
      this.renderWidget(graphics, mouseX, mouseY, partialTick);
      if (below) {
         graphics.pose().pushPose();
         graphics.pose().translate(tailX, tailY + 5, 0.0F);
         graphics.pose().scale(1.0F, -1.0F, 1.0F);
         RenderSystem.disableCull();
         graphics.blitSprite(MoonlightIcons.CHAT_BUBBLE_TAIL, 0, 0, 7, 5);
         RenderSystem.enableCull();
         graphics.pose().popPose();
      } else {
         graphics.blitSprite(MoonlightIcons.CHAT_BUBBLE_TAIL, tailX, tailY, 7, 5);
      }
   }

   protected void updateWidgetNarration(NarrationElementOutput output) {
      this.defaultButtonNarrationText(output);
   }
}
