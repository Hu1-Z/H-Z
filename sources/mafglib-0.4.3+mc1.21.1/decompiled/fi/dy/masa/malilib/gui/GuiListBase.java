package fi.dy.masa.malilib.gui;

import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class GuiListBase<TYPE, WIDGET extends WidgetListEntryBase<TYPE>, WIDGETLIST extends WidgetListBase<TYPE, WIDGET>> extends GuiBase {
   private int listX;
   private int listY;
   private WIDGETLIST widget;

   protected GuiListBase(int listX, int listY) {
      this.setListPosition(listX, listY);
   }

   protected void setListPosition(int listX, int listY) {
      this.listX = listX;
      this.listY = listY;
   }

   protected int getListX() {
      return this.listX;
   }

   protected int getListY() {
      return this.listY;
   }

   protected abstract WIDGETLIST createListWidget(int var1, int var2);

   protected abstract int getBrowserWidth();

   protected abstract int getBrowserHeight();

   @Nullable
   protected ISelectionListener<TYPE> getSelectionListener() {
      return null;
   }

   @Nullable
   protected WIDGETLIST getListWidget() {
      if (this.widget == null) {
         this.reCreateListWidget();
      }

      return this.widget;
   }

   protected void reCreateListWidget() {
      this.widget = this.createListWidget(this.listX, this.listY);
   }

   @Override
   public void initGui() {
      super.initGui();
      if (this.getListWidget() != null) {
         this.getListWidget().setSize(this.getBrowserWidth(), this.getBrowserHeight());
         this.getListWidget().initGui();
      }
   }

   public void removed() {
      super.removed();
      if (this.getListWidget() != null) {
         this.getListWidget().removed();
      }
   }

   @Override
   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      return super.onMouseClicked(mouseX, mouseY, mouseButton)
         ? true
         : this.getListWidget() != null && this.getListWidget().onMouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public boolean onMouseReleased(int mouseX, int mouseY, int mouseButton) {
      return super.onMouseReleased(mouseX, mouseY, mouseButton)
         ? true
         : this.getListWidget() != null && this.getListWidget().onMouseReleased(mouseX, mouseY, mouseButton);
   }

   @Override
   public boolean onMouseScrolled(int mouseX, int mouseY, double horizontalAmount, double verticalAmount) {
      return super.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
         ? true
         : this.getListWidget() != null && this.getListWidget().onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   @Override
   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 256 && super.onKeyTyped(keyCode, scanCode, modifiers)) {
         return true;
      } else {
         return this.getListWidget() != null && this.getListWidget().onKeyTyped(keyCode, scanCode, modifiers)
            ? true
            : keyCode == 256 && super.onKeyTyped(keyCode, scanCode, modifiers);
      }
   }

   @Override
   public boolean onCharTyped(char charIn, int modifiers) {
      if (super.onCharTyped(charIn, modifiers)) {
         return true;
      } else {
         return this.getListWidget() != null && this.getListWidget().onCharTyped(charIn, modifiers) ? true : super.onCharTyped(charIn, modifiers);
      }
   }

   @Override
   public void resize(Minecraft mc, int width, int height) {
      super.resize(mc, width, height);
      if (this.getListWidget() != null) {
         this.getListWidget().resize(mc, width, height);
      }
   }

   @Override
   public void drawContents(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      if (this.getListWidget() != null) {
         this.getListWidget().drawContents(drawContext, mouseX, mouseY, partialTicks);
      }
   }

   @Override
   protected void drawHoveredWidget(int mouseX, int mouseY, GuiGraphics drawContext) {
      super.drawHoveredWidget(mouseX, mouseY, drawContext);
      if (this.getListWidget() != null && this.shouldRenderHoverStuff()) {
         this.getListWidget().drawHoveredWidget(mouseX, mouseY, drawContext);
         this.getListWidget().drawButtonHoverTexts(mouseX, mouseY, 0.0F, drawContext);
      }
   }
}
