package dev.rilith.swinginglanterns.client.ui.layout;

import dev.rilith.swinginglanterns.client.ui.core.Rect;

public final class RowLayout {
   public static final int PAD_X = 8;
   public static final int PAD_TOP = 6;
   public static final int LABEL_GAP = 6;
   public static final int DESCRIPTION_Y = 18;
   public static final int STACKED_DESCRIPTION_Y = 34;
   public static final int STACKED_CONTROL_Y = 17;
   public static final int STACKED_CONTROL_BAND = 16;
   public static final int SIDE_BY_SIDE_BASE_H = 25;
   public static final int STACKED_BASE_H = 41;
   public static final int SLIDER_MIN_W = 88;
   public static final int SLIDER_MAX_W = 170;
   public static final int VALUE_GAP = 4;
   public static final int MIN_TRACK_W = 32;
   public static final int SECTION_GAP_ABOVE = 8;
   public static final int SECTION_HEADER_H = 16;
   public static final int PRESET_CAPTION_H = 12;
   public static final int PRESET_GAP_BELOW = 4;
   public static final int PRESET_CARD_GAP = 4;
   public static final int PRESET_ROW_GAP = 4;
   public static final int PRESET_NAME_PAD = 4;
   public static final int PRESET_MAX_ROWS = 2;

   private RowLayout() {
   }

   public static int sliderWidth(int contentWidth) {
      int s = (4 * Math.max(0, contentWidth) + 5) / 10;
      return Math.max(88, Math.min(170, s));
   }

   public static int valueReserve(int widestValueWidth) {
      return widestValueWidth <= 0 ? 0 : widestValueWidth + 4;
   }

   public static int segmentedWidth(int contentWidth, int measuredWidth) {
      return Math.max(0, Math.min(measuredWidth, Math.max(0, contentWidth) / 2));
   }

   public static int controlWidth(RowLayout.Control kind, int contentWidth, int measuredSegmentedWidth) {
      switch (kind) {
         case TOGGLE:
            return 48;
         case SLIDER:
            return sliderWidth(contentWidth);
         case SEGMENTED:
            return segmentedWidth(contentWidth, measuredSegmentedWidth);
         default:
            return 0;
      }
   }

   public static int controlHeight(RowLayout.Control kind) {
      switch (kind) {
         case TOGGLE:
            return 12;
         case SLIDER:
            return 12;
         case SEGMENTED:
            return 16;
         default:
            return 0;
      }
   }

   public static boolean stacks(int labelWidth, int contentWidth, int controlWidth) {
      return labelWidth > contentWidth - 16 - 6 - controlWidth;
   }

   public static int height(boolean stacked, int descriptionLines) {
      int lines = Math.max(0, descriptionLines);
      return (stacked ? 41 : 25) + 10 * lines;
   }

   public static int descriptionWidth(int contentWidth) {
      return Math.max(0, contentWidth - 16);
   }

   public static int sectionHeaderHeight() {
      return 24;
   }

   public static Rect sectionHeader(int contentWidth) {
      return new Rect(8, 8, contentWidth - 16, 16);
   }

   public static int presetRowHeight(int cardHeight) {
      return presetRowHeight(cardHeight, 1);
   }

   public static int presetRowHeight(int cardHeight, int rows) {
      return 12 + presetCardsHeight(cardHeight, rows) + 4;
   }

   public static int presetCardsHeight(int cardHeight, int rows) {
      int r = Math.max(1, rows);
      return r * Math.max(0, cardHeight) + (r - 1) * 4;
   }

   public static Rect presetCaption(int span) {
      return new Rect(0, 0, Math.max(0, span), 12);
   }

   public static int presetCardMinWidth(int span, int count, int rows) {
      int n = Math.max(1, rows <= 1 ? count : (Math.max(1, count) + 1) / 2);
      return Math.max(0, span - (n - 1) * 4) / n;
   }

   public static boolean presetNamesFit(int span, int count, int rows, int widestNameWidth) {
      return widestNameWidth + 8 <= presetCardMinWidth(span, count, rows);
   }

   public static RowLayout.PresetGrid presetGrid(int span, int count, int widestNameWidth, int maxRows) {
      if (presetNamesFit(span, count, 1, widestNameWidth)) {
         return RowLayout.PresetGrid.ONE_ROW;
      } else {
         return maxRows >= 2 && count > 1 && presetNamesFit(span, count, 2, widestNameWidth) ? RowLayout.PresetGrid.TWO_ROWS : RowLayout.PresetGrid.PIPS_ONLY;
      }
   }

   public static Rect presetCard(int span, int count, int index, int cardHeight, RowLayout.PresetGrid grid) {
      int row = grid.rowOf(count, index);
      int first = row == 0 ? 0 : grid.cardsInRow(count, 0);
      int n = Math.max(1, grid.cardsInRow(count, row));
      int i = index - first;
      int usable = Math.max(0, span - (n - 1) * 4);
      int base = usable / n;
      int wider = usable - base * n;
      int narrow = n - wider;
      int x = i * (base + 4) + Math.max(0, i - narrow);
      int w = base + (i >= narrow ? 1 : 0);
      int h = Math.max(0, cardHeight);
      return new Rect(x, row * (h + 4), w, h);
   }

   public static RowLayout.Row layout(
      RowLayout.Control kind, int contentWidth, int labelWidth, int widestValueWidth, int measuredSegmentedWidth, int descriptionLines
   ) {
      int c = Math.max(0, contentWidth);
      int lines = Math.max(0, descriptionLines);
      int inner = c - 16;
      int controlW = controlWidth(kind, c, measuredSegmentedWidth);
      int controlH = controlHeight(kind);
      int reserve = kind == RowLayout.Control.SLIDER ? valueReserve(widestValueWidth) : 0;
      int valueTextW = Math.max(0, Math.min(inner, reserve - 4));
      boolean stacked = kind != RowLayout.Control.NONE && stacks(labelWidth, c, controlW);
      if (kind == RowLayout.Control.SLIDER && controlW - reserve < 32) {
         stacked = true;
      }

      Rect track = Rect.EMPTY;
      Rect value = Rect.EMPTY;
      Rect label;
      Rect control;
      if (kind == RowLayout.Control.NONE) {
         label = new Rect(8, 6, inner, 9);
         control = Rect.EMPTY;
      } else if (!stacked) {
         int cy = Math.max(0, Math.min(6 + (9 - controlH) / 2, 18 - controlH));
         control = new Rect(c - 8 - controlW, cy, controlW, controlH);
         label = new Rect(8, 6, control.x() - 6 - 8, 9);
         if (kind == RowLayout.Control.SLIDER) {
            track = new Rect(control.x(), cy, controlW - reserve, controlH);
            value = new Rect(control.right() - valueTextW, 6, valueTextW, 9);
         }
      } else {
         int cy = 17 + (16 - controlH) / 2;
         if (kind == RowLayout.Control.TOGGLE) {
            control = new Rect(c - 8 - controlW, cy, controlW, controlH);
         } else {
            control = new Rect(8, cy, inner, controlH);
         }

         int labelRight = c - 8;
         if (kind == RowLayout.Control.SLIDER) {
            track = control;
            value = new Rect(c - 8 - valueTextW, 6, valueTextW, 9);
            if (valueTextW > 0) {
               labelRight = value.x() - 6;
            }
         }

         label = new Rect(8, 6, labelRight - 8, 9);
      }

      int descriptionY = stacked ? 34 : 18;
      int descriptionH = lines == 0 ? 0 : 10 * lines - 1;
      Rect description = new Rect(8, descriptionY, inner, descriptionH);
      return new RowLayout.Row(kind, stacked, height(stacked, lines), label, control, track, value, description, lines);
   }

   public enum Control {
      NONE,
      TOGGLE,
      SLIDER,
      SEGMENTED;
   }

   public record PresetGrid(int rows, boolean names) {
      public static final RowLayout.PresetGrid ONE_ROW = new RowLayout.PresetGrid(1, true);
      public static final RowLayout.PresetGrid TWO_ROWS = new RowLayout.PresetGrid(2, true);
      public static final RowLayout.PresetGrid PIPS_ONLY = new RowLayout.PresetGrid(1, false);

      public int cardsInRow(int count, int row) {
         int n = Math.max(0, count);
         if (this.rows <= 1) {
            return row == 0 ? n : 0;
         }

         int first = (n + 1) / 2;
         return row == 0 ? first : (row == 1 ? n - first : 0);
      }

      public int rowOf(int count, int index) {
         return this.rows > 1 && index >= (Math.max(0, count) + 1) / 2 ? 1 : 0;
      }
   }

   public record Row(
      RowLayout.Control kind, boolean stacked, int height, Rect label, Rect control, Rect track, Rect value, Rect description, int descriptionLines
   ) {
   }
}
