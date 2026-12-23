package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import net.mehvahdjukaar.moonlight.api.client.gui.AnchoredPopup;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class ClockPickerPopup extends AnchoredPopup {
   private static final int PAD = 4;
   private static final int FACE = 77;
   private static final int SLOT_W = 15;
   private static final int SLOT_H = 11;
   private static final int MODE_H = 12;
   private final NumberPickerFieldWidget field;
   private ClockPickerPopup.Mode mode = ClockPickerPopup.Mode.HOUR;

   public ClockPickerPopup(NumberPickerFieldWidget field) {
      super(field, 85, 100);
      this.field = field;
   }

   @Override
   protected void onOpened() {
      this.mode = ClockPickerPopup.Mode.HOUR;
   }

   private int modeTop(int y) {
      return y + 4 + 77 + 3;
   }

   private static int slotLeft(int centerX, int slot) {
      return centerX + (int)Math.round(Math.sin(Math.toRadians(slot * 30)) * 29.0) - 7;
   }

   private static int slotTop(int centerY, int slot) {
      return centerY - (int)Math.round(Math.cos(Math.toRadians(slot * 30)) * 29.0) - 5;
   }

   private static int slotAt(double mouseX, double mouseY, int centerX, int centerY) {
      for (int slot = 0; slot < 12; slot++) {
         if (GuiHelper.isMouseOver(mouseX, mouseY, slotLeft(centerX, slot), slotTop(centerY, slot), 15, 11)) {
            return slot;
         }
      }

      return -1;
   }

   private String slotLabel(int slot) {
      return this.mode == ClockPickerPopup.Mode.MINUTE ? NumberPickerFieldWidget.twoDigits(slot * 5) : String.valueOf(slot == 0 ? 12 : slot);
   }

   private static ClockPickerPopup.TimeStripPos modeStrip(Font font, int centerX) {
      int digitsW = font.width("00");
      int colonW = font.width(":");
      int amW = font.width("AM");
      int total = digitsW + 2 + colonW + 2 + digitsW + 6 + amW;
      int start = centerX - (total - 1) / 2;
      return new ClockPickerPopup.TimeStripPos(start, start + digitsW + 2, start + digitsW + 2 + colonW + 2, start + total - amW);
   }

   @Override
   protected void renderContent(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
      Font font = Minecraft.getInstance().font;
      int hour = this.field.firstValue();
      int minute = this.field.secondValue();
      int centerX = x + this.width / 2;
      int centerY = y + 4 + 38;
      graphics.blitSprite(MoonlightIcons.CLOCK_FACE, x + 4, y + 4, 77, 77);
      int handLength = 21;
      double handAngle = Math.toRadians(this.mode == ClockPickerPopup.Mode.HOUR ? hour % 12 * 30 : minute * 6);
      GuiHelper.renderLine(
         graphics,
         centerX,
         centerY,
         centerX + (int)Math.round(Math.sin(handAngle) * handLength),
         centerY - (int)Math.round(Math.cos(handAngle) * handLength),
         ConfigGuiColors.TEXT
      );
      graphics.fill(centerX, centerY, centerX + 1, centerY + 1, ConfigGuiColors.TEXT);
      int selectedSlot = this.mode == ClockPickerPopup.Mode.HOUR ? hour % 12 : minute / 5;
      boolean onFiveMinuteMark = this.mode == ClockPickerPopup.Mode.HOUR || minute % 5 == 0;
      int hovered = slotAt(mouseX, mouseY, centerX, centerY);

      for (int slot = 0; slot < 12; slot++) {
         int sx = slotLeft(centerX, slot);
         int sy = slotTop(centerY, slot);
         boolean selected = slot == selectedSlot && onFiveMinuteMark;
         if (slot == hovered) {
            graphics.fill(sx, sy, sx + 15, sy + 11, 1090519039);
         }

         GuiHelper.renderTextCenteredIn(graphics, font, this.slotLabel(slot), sx, sy, 15, 11, selected ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION);
      }

      int modeY = this.modeTop(y);
      int textY = modeY + (12 - 9) / 2 + 1;
      ClockPickerPopup.TimeStripPos strip = modeStrip(font, centerX);
      String hh = NumberPickerFieldWidget.twoDigits(hour);
      String mm = NumberPickerFieldWidget.twoDigits(minute);
      String meridiem = hour < 12 ? "AM" : "PM";
      graphics.drawString(font, hh, strip.hourX(), textY, this.mode == ClockPickerPopup.Mode.HOUR ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION, false);
      graphics.drawString(font, ":", strip.colonX(), textY, ConfigGuiColors.DESCRIPTION, false);
      graphics.drawString(
         font, mm, strip.minuteX(), textY, this.mode == ClockPickerPopup.Mode.MINUTE ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION, false
      );
      boolean overMeridiem = GuiHelper.isMouseOver(mouseX, mouseY, strip.meridiemX(), modeY, font.width(meridiem), 12);
      graphics.drawString(font, meridiem, strip.meridiemX(), textY, overMeridiem ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION, false);
      int underlineX = this.mode == ClockPickerPopup.Mode.HOUR ? strip.hourX() : strip.minuteX();
      graphics.fill(underlineX, modeY + 12 - 1, underlineX + font.width(hh), modeY + 12, ConfigGuiColors.TEXT);
   }

   @Override
   protected void clickContent(double mouseX, double mouseY, int x, int y) {
      Font font = Minecraft.getInstance().font;
      int hour = this.field.firstValue();
      int minute = this.field.secondValue();
      int centerX = x + this.width / 2;
      int centerY = y + 4 + 38;
      int slot = slotAt(mouseX, mouseY, centerX, centerY);
      if (slot >= 0) {
         GuiHelper.playClickSound();
         if (this.mode == ClockPickerPopup.Mode.HOUR) {
            this.field.setValues(slot + (hour < 12 ? 0 : 12), minute);
            this.mode = ClockPickerPopup.Mode.MINUTE;
         } else {
            this.field.setValues(hour, slot * 5);
            this.close();
         }
      } else {
         int modeY = this.modeTop(y);
         if (!(mouseY < modeY) && !(mouseY >= modeY + 12)) {
            ClockPickerPopup.TimeStripPos strip = modeStrip(font, centerX);
            int digits = font.width("00");
            if (mouseX >= strip.hourX() && mouseX < strip.hourX() + digits) {
               this.mode = ClockPickerPopup.Mode.HOUR;
            } else if (mouseX >= strip.minuteX() && mouseX < strip.minuteX() + digits) {
               this.mode = ClockPickerPopup.Mode.MINUTE;
            } else if (mouseX >= strip.meridiemX() && mouseX < strip.meridiemX() + font.width("AM")) {
               GuiHelper.playClickSound();
               this.field.setValues((hour + 12) % 24, minute);
            }
         }
      }
   }

   private enum Mode {
      HOUR,
      MINUTE;
   }

   private record TimeStripPos(int hourX, int colonX, int minuteX, int meridiemX) {
   }
}
