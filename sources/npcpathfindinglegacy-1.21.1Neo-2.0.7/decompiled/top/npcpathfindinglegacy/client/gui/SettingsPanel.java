package top.npcpathfindinglegacy.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;

abstract class SettingsPanel extends GuiBasic {
   static final int TEXT = 15395562;
   static final int MUTED = 12105912;
   static final int SELECTED = 14730858;
   int descriptionScroll;

   SettingsPanel() {
      this.imageWidth = 420;
      this.imageHeight = 270;
      this.drawDefaultBackground = false;
      this.closeOnEsc = true;
   }

   public void init() {
      this.imageWidth = Math.min(420, Math.max(280, this.width - 12));
      this.imageHeight = Math.min(270, Math.max(220, this.height - 12));
      super.init();
   }

   int split() {
      return Math.min(142, this.imageWidth / 3 + 5);
   }

   int right() {
      return this.guiLeft + this.split() + 12;
   }

   int detailWidth() {
      return this.imageWidth - this.split() - 24;
   }

   GuiCustomScrollNop list(GuiCustomScrollNop scroll, int top, List<String> keys, String selected) {
      if (scroll == null) {
         scroll = new GuiCustomScrollNop(this, 30);
         scroll.disabledSearch();
      }

      scroll.setUnsortedList(new ArrayList<>(keys));
      scroll.guiLeft = this.guiLeft + 12;
      scroll.guiTop = top;
      scroll.setSize(this.split() - 20, this.guiTop + this.imageHeight - 40 - top);
      scroll.setSelected(selected);
      this.addScroll(scroll);
      return scroll;
   }

   void button(int id, int x, int y, int w, String key, boolean selected) {
      this.addButton(new GuiButtonNop(this, id, x, y, w, 20, key));
      if (selected) {
         this.getButton(id).setMessage(Component.translatable(key).withStyle(ChatFormatting.YELLOW));
      }
   }

   void number(int id, int x, int y, int value, int minimum, int maximum) {
      this.addTextField(new GuiTextFieldNop(id, this, x, y, 48, 18, Integer.toString(value)));
      this.getTextField(id).numbersOnly = true;
      this.getTextField(id).setMinMaxDefault(minimum, maximum, value);
   }

   void text(GuiGraphics graphics, String key, int x, int y, int color) {
      graphics.drawString(this.font, Component.translatable(key), x, y, color, false);
   }

   void comfortDistance(int id, int y, double value) {
      this.addTextField(new GuiTextFieldNop(id, this, this.guiLeft + this.imageWidth - 66, y, 48, 18, Float.toString((float)value)));
      this.getTextField(id).setFloatsOnly().setMinMaxDefault(0.0F, 8.0F, 1.4F);
   }

   int wrapped(GuiGraphics graphics, String key, int x, int y, int w, int color) {
      for (FormattedCharSequence line : this.font.split(Component.translatable(key), w)) {
         graphics.drawString(this.font, line, x, y, color, false);
         y += 11;
      }

      return y;
   }

   void description(GuiGraphics graphics, int top, int bottom, String... keys) {
      int total = 0;

      for (String key : keys) {
         total += this.font.split(Component.translatable(key), this.detailWidth()).size() * 11 + 7;
      }

      int visible = Math.max(11, bottom - top);
      boolean scrollable = total > visible;
      if (scrollable) {
         visible = Math.max(11, visible - 12);
      }

      this.descriptionScroll = Math.max(0, Math.min(this.descriptionScroll, Math.max(0, total - visible)));
      graphics.enableScissor(this.right(), top, this.right() + this.detailWidth(), top + visible);
      int y = top - this.descriptionScroll;

      for (int i = 0; i < keys.length; i++) {
         y = this.wrapped(graphics, keys[i], this.right(), y, this.detailWidth(), i == 0 ? 15395562 : 12105912) + 7;
      }

      graphics.disableScissor();
      if (scrollable) {
         this.text(graphics, "npcpathfindinglegacy.gui.scroll_hint", this.right(), top + visible + 2, 12105912);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double delta) {
      if (mouseX >= this.right() && mouseX < this.guiLeft + this.imageWidth - 8 && mouseY >= this.guiTop + 30 && mouseY < this.guiTop + this.imageHeight - 34) {
         this.descriptionScroll = Math.max(0, this.descriptionScroll - (int)(delta * 22.0));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontal, delta);
      }
   }

   void panel(GuiGraphics graphics, String title) {
      graphics.fill(0, 0, this.width, this.height, -1610612736);
      graphics.fill(this.guiLeft - 1, this.guiTop - 1, this.guiLeft + this.imageWidth + 1, this.guiTop + this.imageHeight + 1, -15658735);
      graphics.fill(this.guiLeft, this.guiTop, this.guiLeft + this.imageWidth, this.guiTop + this.imageHeight, -8947849);
      graphics.fill(this.guiLeft + 2, this.guiTop + 2, this.guiLeft + this.imageWidth - 2, this.guiTop + this.imageHeight - 2, -12040120);
      graphics.fill(this.guiLeft + 8, this.guiTop + 30, this.guiLeft + this.split() - 4, this.guiTop + this.imageHeight - 34, -13355980);
      graphics.fill(this.guiLeft + this.split() + 2, this.guiTop + 30, this.guiLeft + this.imageWidth - 8, this.guiTop + this.imageHeight - 34, -12829636);
      graphics.fill(this.guiLeft + 10, this.guiTop + this.imageHeight - 30, this.guiLeft + this.imageWidth - 10, this.guiTop + this.imageHeight - 29, -9605779);
      this.text(graphics, title, this.guiLeft + 12, this.guiTop + 11, 15395562);
   }
}
