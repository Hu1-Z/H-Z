package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import java.time.Month;
import java.time.format.TextStyle;
import net.mehvahdjukaar.moonlight.api.client.gui.AnchoredPopup;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class DatePickerPopup extends AnchoredPopup {
   private static final int PAD = 4;
   private static final int COLS = 7;
   private static final int CELL_W = 13;
   private static final int CELL_H = 11;
   private static final int HEADER_H = 14;
   private final NumberPickerFieldWidget field;

   public DatePickerPopup(NumberPickerFieldWidget field) {
      super(field, 99, 80);
      this.field = field;
   }

   private Month month() {
      return Month.of(this.field.firstValue());
   }

   private int gridTop(int y) {
      return y + 4 + 14 + 3;
   }

   private boolean overArrow(double mouseX, double mouseY, int x, int y, boolean next) {
      int arrowX = next ? x + this.width - 4 - 13 : x + 4;
      return GuiHelper.isMouseOver(mouseX, mouseY, arrowX, y + 4, 13, 14);
   }

   private int dayAt(double mouseX, double mouseY, int x, int y, Month month) {
      int gridX = x + 4;
      int gridY = this.gridTop(y);
      if (!(mouseX < gridX) && !(mouseX >= gridX + 91) && !(mouseY < gridY)) {
         int col = (int)(mouseX - gridX) / 13;
         int row = (int)(mouseY - gridY) / 11;
         int day = row * 7 + col + 1;
         return day <= month.maxLength() ? day : 0;
      } else {
         return 0;
      }
   }

   @Override
   protected void renderContent(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
      Font font = Minecraft.getInstance().font;
      Month month = this.month();
      int day = this.field.secondValue();
      int hovered = this.dayAt(mouseX, mouseY, x, y, month);
      int textY = y + 4 + (14 - 9) / 2 + 1;
      boolean overPrev = this.overArrow(mouseX, mouseY, x, y, false);
      boolean overNext = this.overArrow(mouseX, mouseY, x, y, true);
      graphics.drawCenteredString(font, "<", x + 4 + 6, textY, overPrev ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION);
      graphics.drawCenteredString(font, ">", x + this.width - 4 - 6, textY, overNext ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION);
      graphics.drawCenteredString(font, month.getDisplayName(TextStyle.FULL, GuiHelper.currentLocale()), x + this.width / 2, textY, ConfigGuiColors.TEXT);
      int gridX = x + 4;
      int gridY = this.gridTop(y);

      for (int d = 1; d <= month.maxLength(); d++) {
         int cx = gridX + (d - 1) % 7 * 13;
         int cy = gridY + (d - 1) / 7 * 11;
         if (d == hovered) {
            graphics.fill(cx, cy, cx + 13, cy + 11, 1090519039);
         }

         GuiHelper.renderTextCenteredIn(graphics, font, String.valueOf(d), cx, cy, 13, 11, d == day ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION);
      }
   }

   @Override
   protected void clickContent(double mouseX, double mouseY, int x, int y) {
      Month month = this.month();
      int day = this.field.secondValue();
      if (this.overArrow(mouseX, mouseY, x, y, false)) {
         this.shiftMonth(month.minus(1L), day);
      } else if (this.overArrow(mouseX, mouseY, x, y, true)) {
         this.shiftMonth(month.plus(1L), day);
      } else {
         int picked = this.dayAt(mouseX, mouseY, x, y, month);
         if (picked == 0) {
            return;
         }

         GuiHelper.playClickSound();
         this.field.setValues(month.getValue(), picked);
         this.close();
      }
   }

   private void shiftMonth(Month month, int day) {
      GuiHelper.playClickSound();
      this.field.setValues(month.getValue(), Math.min(day, month.maxLength()));
   }
}
