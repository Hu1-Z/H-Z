package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public abstract class WidgetBase {
   protected final Minecraft mc;
   protected final Font textRenderer;
   protected final int fontHeight;
   protected int x;
   protected int y;
   protected int width;
   protected int height;
   protected int zLevel;

   public WidgetBase(int x, int y, int width, int height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.mc = Minecraft.getInstance();
      this.textRenderer = this.mc.font;
      this.fontHeight = 9;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public void setPosition(int x, int y) {
      this.x = x;
      this.y = y;
   }

   public void setX(int x) {
      this.x = x;
   }

   public void setY(int y) {
      this.y = y;
   }

   public void setZLevel(int zLevel) {
      this.zLevel = zLevel;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public void setWidth(int width) {
      this.width = width;
   }

   public void setHeight(int height) {
      this.height = height;
   }

   public boolean isMouseOver(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
   }

   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      return this.isMouseOver(mouseX, mouseY) ? this.onMouseClickedImpl(mouseX, mouseY, mouseButton) : false;
   }

   protected boolean onMouseClickedImpl(int mouseX, int mouseY, int mouseButton) {
      return false;
   }

   public void onMouseReleased(int mouseX, int mouseY, int mouseButton) {
      this.onMouseReleasedImpl(mouseX, mouseY, mouseButton);
   }

   public void onMouseReleasedImpl(int mouseX, int mouseY, int mouseButton) {
   }

   public boolean onMouseScrolled(int mouseX, int mouseY, double horizontalAmount, double verticalAmount) {
      return this.isMouseOver(mouseX, mouseY) ? this.onMouseScrolledImpl(mouseX, mouseY, horizontalAmount, verticalAmount) : false;
   }

   public boolean onMouseScrolledImpl(int mouseX, int mouseY, double horizontalAmount, double verticalAmount) {
      return false;
   }

   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      return this.onKeyTypedImpl(keyCode, scanCode, modifiers);
   }

   protected boolean onKeyTypedImpl(int keyCode, int scanCode, int modifiers) {
      return false;
   }

   public boolean onCharTyped(char charIn, int modifiers) {
      return this.onCharTypedImpl(charIn, modifiers);
   }

   protected boolean onCharTypedImpl(char charIn, int modifiers) {
      return false;
   }

   public boolean canSelectAt(int mouseX, int mouseY, int mouseButton) {
      return this.isMouseOver(mouseX, mouseY);
   }

   public void bindTexture(ResourceLocation texture) {
      RenderUtils.bindTexture(texture);
   }

   public int getStringWidth(String text) {
      return this.textRenderer.width(text);
   }

   public void drawString(int x, int y, int color, String text, GuiGraphics drawContext) {
      drawContext.drawString(this.textRenderer, text, x, y, color, false);
   }

   public void drawCenteredString(int x, int y, int color, String text, GuiGraphics drawContext) {
      drawContext.drawString(this.textRenderer, text, x - this.getStringWidth(text) / 2, y, color, false);
   }

   public void drawStringWithShadow(int x, int y, int color, String text, GuiGraphics drawContext) {
      drawContext.drawString(this.textRenderer, text, x, y, color);
   }

   public void drawCenteredStringWithShadow(int x, int y, int color, String text, GuiGraphics drawContext) {
      drawContext.drawCenteredString(this.textRenderer, text, x, y, color);
   }

   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
   }

   public void postRenderHovered(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
   }
}
