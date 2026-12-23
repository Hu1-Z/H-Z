package dev.rilith.swinginglanterns.client.ui.layout;

import dev.rilith.swinginglanterns.client.ui.anim.Embers;

public final class Breakpoints {
   public static final int COMPACT_BELOW = 400;
   public static final int RAIL_BELOW = 560;
   public static final int WIDE_FROM = 800;
   public static final int NARROW_BELOW = 480;
   public static final int HEADER_LANTERNS_FROM = 640;
   public static final int MIN_WIDTH = 280;
   public static final int MIN_HEIGHT = 160;
   public static final int TINY_BELOW = 200;
   public static final int SMALL_BELOW = 240;
   public static final int SHORT_BELOW = 270;
   public static final int PAGE_DESCRIPTION_FROM = 300;
   public static final int TALL_FROM = 360;
   public static final int RAIL_NARROW_W = 24;
   public static final int RAIL_W = 28;
   public static final int SIDEBAR_W = 96;
   public static final int SIDEBAR_WIDE_W = 112;
   public static final int SIDEBAR_MIN_CONTENT = 300;
   public static final int CONTENT_MAX = 440;
   public static final int PREVIEW_MIN = 120;
   public static final int PREVIEW_MAX = 420;
   public static final int FRAME_MAX = 1012;
   public static final int PREVIEW_HANDLE_W = 14;
   public static final int PREVIEW_TITLE_H = 12;
   public static final int PREVIEW_TOOLBAR_H = 16;
   public static final int PREVIEW_GAP = 4;
   public static final int PREVIEW_BORDER = 1;
   public static final int PREVIEW_PAD_X = 3;
   public static final int PREVIEW_SKY_W = 64;
   public static final int PREVIEW_TOOL_W = 16;
   public static final int PREVIEW_TOOL_GAP = 3;
   public static final int TOOLBAR_LABELS_MIN_W = 170;
   public static final int RESET_VIEW_MIN_W = 150;
   public static final int PEEK_W = 96;
   public static final int PEEK_H = 72;
   public static final int STRIP_H = 64;
   public static final int STRIP_H_TINY = 56;
   public static final int SEARCH_FIELD_W = 150;
   public static final int SEARCH_FIELD_WIDE_W = 180;
   public static final int HEADER_CONTROL = 16;
   public static final int CANCEL_W = 56;
   public static final int CANCEL_W_NARROW = 48;
   public static final int DONE_W = 80;
   public static final int DONE_W_NARROW = 64;
   public static final int PRESET_CARD_H = 30;
   public static final int PRESET_CARD_H_SHORT = 24;
   public static final int HEADER_LANTERNS = 3;
   public static final int ZOOM_STEP_W = 800;
   public static final int ZOOM_STEP_H = 450;

   private Breakpoints() {
   }

   public static int margin(int width) {
      if (width < 480) {
         return 6;
      } else {
         return width < 800 ? 8 : 12;
      }
   }

   public static int gap(int width) {
      if (width < 480) {
         return 4;
      } else {
         return width < 800 ? 6 : 8;
      }
   }

   public static int headerHeight(int height) {
      if (height < 200) {
         return 20;
      } else if (height < 240) {
         return 22;
      } else if (height < 270) {
         return 24;
      } else {
         return height < 360 ? 28 : 34;
      }
   }

   public static int footerHeight(int height) {
      if (height < 240) {
         return 20;
      } else if (height < 270) {
         return 22;
      } else {
         return height < 360 ? 24 : 28;
      }
   }

   public static int buttonHeight(int height) {
      return height < 270 ? 16 : 20;
   }

   public static int iconButtonSize(int height) {
      return height < 240 ? 16 : 18;
   }

   public static int cancelWidth(int width) {
      return width < 480 ? 48 : 56;
   }

   public static int doneWidth(int width) {
      return width < 480 ? 64 : 80;
   }

   public static int searchFieldWidth(int width) {
      if (width < 560) {
         return 0;
      } else {
         return width < 800 ? 150 : 180;
      }
   }

   public static boolean eyeButton(int width) {
      return width < 400;
   }

   public static int navWidth(int width) {
      if (width < 400) {
         return 24;
      }

      if (width < 560) {
         return 28;
      }

      if (width >= 800) {
         return 112;
      }

      int columns = width - 2 * margin(width) - 96 - gap(width);
      return contentWidth(columns, gap(width)) >= 300 ? 96 : 28;
   }

   public static boolean sidebar(int navWidth) {
      return navWidth >= 96;
   }

   public static int previewWidth(int sharedWidth) {
      int p = (36 * Math.max(0, sharedWidth) + 50) / 100;
      return Math.max(120, Math.min(420, p));
   }

   public static int contentWidth(int columns, int gap) {
      int shared = columns - gap;
      return Math.min(440, shared - previewWidth(shared));
   }

   public static int previewInnerWidth(int columnWidth) {
      return Math.max(0, columnWidth - 6);
   }

   public static int previewToolbarRows(int columnWidth) {
      int row = 121 + (columnWidth >= 150 ? 19 : 0);
      return row > previewInnerWidth(columnWidth) ? 2 : 1;
   }

   public static int previewToolbarHeight(int columnWidth) {
      int rows = previewToolbarRows(columnWidth);
      return rows * 16 + (rows - 1) * 4;
   }

   public static int viewportHeight(int columnHeight, int columnWidth) {
      int interior = columnHeight - 2;
      int chrome = 20 + previewToolbarHeight(columnWidth);
      return Math.max(0, Math.min(interior - chrome, 14 * previewInnerWidth(columnWidth) / 10));
   }

   public static int descriptionLines(int width, int height) {
      return width >= 400 && height >= 270 ? 2 : 1;
   }

   public static int pageDescriptionLines(int width, int height) {
      if (height >= 300 && width >= 400) {
         return width >= 800 ? 2 : 1;
      } else {
         return 0;
      }
   }

   public static int pageTitleHeight(int height) {
      return height < 270 ? 14 : 18;
   }

   public static int pageHeaderHeight(int width, int height) {
      int lines = pageDescriptionLines(width, height);
      int description = lines == 0 ? 0 : 2 + 10 * lines;
      return pageTitleHeight(height) + description;
   }

   public static float headingScale(int height, float physicalScale) {
      if (height < 270) {
         return 1.0F;
      }

      float p = Math.max(1.0F, physicalScale);
      return Math.round(1.5F * p) / p;
   }

   public static int presetCardHeight(int height) {
      return height < 270 ? 24 : 30;
   }

   public static int headerLanterns(int width) {
      return width >= 640 ? 3 : 0;
   }

   public static int embers(int width) {
      return Embers.countFor(width);
   }

   public static int stripHeight(int height) {
      return height < 200 ? 56 : 64;
   }

   public static boolean footerStatusText(int width) {
      return width >= 400;
   }

   public static boolean tooSmall(int width, int height) {
      return width < 280 || height < 160;
   }

   public static int autoZoom(int realWidth, int realHeight, boolean supported) {
      return !supported ? 1 : Math.max(1, Math.min(realWidth / 800, realHeight / 450));
   }

   public static int layoutSize(int realSize, int zoom) {
      return realSize / Math.max(1, zoom);
   }

   public static double toLayout(double realCoordinate, int zoom) {
      return realCoordinate / Math.max(1, zoom);
   }
}
