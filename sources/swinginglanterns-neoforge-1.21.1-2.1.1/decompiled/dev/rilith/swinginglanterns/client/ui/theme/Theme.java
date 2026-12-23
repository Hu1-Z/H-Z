package dev.rilith.swinginglanterns.client.ui.theme;

public final class Theme {
   public static final int BG_TOP = -267120885;
   public static final int BG_BOTTOM = -133560571;
   public static final int BG_TOP_IN_WORLD = -938209525;
   public static final int BG_BOTTOM_IN_WORLD = -670431483;
   public static final int PANEL = -300083695;
   public static final int SURFACE_2 = -14016487;
   public static final int SURFACE_3 = -12964830;
   public static final int INSET = -15528437;
   public static final int BORDER_SUBTLE = -12899037;
   public static final int BORDER_STRONG = -10730187;
   public static final int TEXT_PRIMARY = -529187;
   public static final int TEXT_SECONDARY = -4018534;
   public static final int TEXT_MUTED = -8031649;
   public static final int TEXT_ON_ACCENT = -13953531;
   public static final int GOLD = -999876;
   public static final int AMBER = -1467874;
   public static final int AMBER_HI = -14502;
   public static final int AMBER_LO = -4691438;
   public static final int AMBER_TOP = -874182;
   public static final int ORANGE = -3643892;
   public static final int RUST = -8047606;
   public static final int OUTLINE = -15857660;
   public static final int GREEN = -6567090;
   public static final int GREEN_HI = -3740018;
   public static final int GREEN_LO = -11568606;
   public static final int DANGER = -1748163;
   public static final int DANGER_LO = -7460322;
   public static final int FOCUS = -8054;
   public static final int GLOW = 1442820935;
   public static final int SHADOW = 1610612736;
   public static final int SCRIM = -1610087165;
   public static final int WHITE = -1;
   public static final int STORE_MODRINTH = -14952086;
   public static final int STORE_MODRINTH_TEXT = -16375537;
   public static final int STORE_CURSEFORGE = -957386;
   public static final int STORE_CURSEFORGE_TEXT = -1;
   public static final int ROW_HOVER = -1289084903;
   public static final int PIP_OFF = -11912660;
   public static final int CARD_SELECTED = -12965354;
   public static final int THUMB = -2846;
   public static final int SCROLLBAR = -2132174306;
   public static final int TOOLTIP_BG = -267055349;
   public static final int BADGE_INSTALLED_BG = 811503406;
   public static final int BADGE_AMBER_BG = 870947358;
   public static final int BADGE_DANGER_BG = 870667069;
   public static final int DEMO_BACKDROP = 1929379840;
   public static final int RIBBON_BG = -651487739;
   public static final int SEARCH_MATCH = 1525258782;
   public static final int SKY_DAY_TOP = -13215366;
   public static final int SKY_DAY_BOTTOM = -6639425;
   public static final int SKY_RAIN_TOP = -12958126;
   public static final int SKY_RAIN_BOTTOM = -9536378;
   public static final int SKY_STORM_TOP = -14933463;
   public static final int SKY_STORM_BOTTOM = -12958900;
   public static final int SKY_SNOW_TOP = -10721160;
   public static final int SKY_SNOW_BOTTOM = -4668208;
   public static final int SKY_NIGHT_TOP = -16052190;
   public static final int SKY_NIGHT_BOTTOM = -14736320;
   public static final int STAR = -1056967460;
   public static final int WALL_TOP = -13951209;
   public static final int WALL_BOTTOM = -12899552;
   public static final int WALL_SEAM = 805306368;
   public static final int HALO = -20416;
   public static final int RAIN = 1621674224;
   public static final int SNOW = -1056964609;
   public static final int STORM_FLASH = 1358954495;
   public static final int VIGNETTE = 1610612736;

   private Theme() {
   }

   public static int alpha(int argb) {
      return argb >>> 24;
   }

   public static int red(int argb) {
      return argb >> 16 & 0xFF;
   }

   public static int green(int argb) {
      return argb >> 8 & 0xFF;
   }

   public static int blue(int argb) {
      return argb & 0xFF;
   }

   public static int withAlpha(int argb, int alpha) {
      int a = alpha < 0 ? 0 : Math.min(alpha, 255);
      return a << 24 | argb & 16777215;
   }

   public static int withAlpha(int argb, float alpha) {
      return withAlpha(argb, Math.round(alpha * 255.0F));
   }

   public static int mulAlpha(int argb, float factor) {
      if (factor >= 1.0F) {
         return argb;
      } else {
         return factor <= 0.0F ? argb & 16777215 : withAlpha(argb, Math.round(alpha(argb) * factor));
      }
   }

   public static int transparent(int argb) {
      return argb & 16777215;
   }

   public static int lerpArgb(int a, int b, float t) {
      if (t <= 0.0F) {
         return a;
      }

      if (t >= 1.0F) {
         return b;
      }

      int alpha = lerpChannel(a >>> 24, b >>> 24, t);
      int r = lerpChannel(a >> 16 & 0xFF, b >> 16 & 0xFF, t);
      int g = lerpChannel(a >> 8 & 0xFF, b >> 8 & 0xFF, t);
      int bl = lerpChannel(a & 0xFF, b & 0xFF, t);
      return alpha << 24 | r << 16 | g << 8 | bl;
   }

   public static int brighten(int argb, float amount) {
      return scaleRgb(argb, 1.0F + amount);
   }

   public static int darken(int argb, float amount) {
      return scaleRgb(argb, 1.0F - amount);
   }

   private static int scaleRgb(int argb, float factor) {
      int r = clampChannel(Math.round((argb >> 16 & 0xFF) * factor));
      int g = clampChannel(Math.round((argb >> 8 & 0xFF) * factor));
      int b = clampChannel(Math.round((argb & 0xFF) * factor));
      return argb & 0xFF000000 | r << 16 | g << 8 | b;
   }

   private static int lerpChannel(int a, int b, float t) {
      return clampChannel(Math.round(a + (b - a) * t));
   }

   private static int clampChannel(int v) {
      return v < 0 ? 0 : Math.min(v, 255);
   }

   public static final class Metrics {
      public static final int LINE_HEIGHT = 9;
      public static final int LINE_ADVANCE = 10;
      public static final int TEXT_ALPHA_FLOOR = 8;
      public static final int SECTION_HEADER_H = 16;
      public static final int NAV_ITEM_H = 22;
      public static final int NAV_ITEM_RAIL_H = 20;
      public static final int BUTTON_H = 20;
      public static final int BUTTON_H_SMALL = 16;
      public static final int ICON_BUTTON = 18;
      public static final int ICON_BUTTON_SMALL = 16;
      public static final int TOGGLE_W = 22;
      public static final int TOGGLE_H = 12;
      public static final int TOGGLE_CONTROL_W = 48;
      public static final int SLIDER_TRACK_H = 4;
      public static final int SLIDER_HIT_H = 12;
      public static final int SEGMENTED_H = 16;
      public static final int BADGE_H = 10;
      public static final int BADGE_PAD_X = 5;
      public static final int TOOLTIP_MAX_W = 200;
      public static final int TOOLTIP_PAD = 5;
      public static final int SPRITE = 8;
      public static final int ITEM = 16;
      public static final int RADIUS_CHIP = 1;
      public static final int RADIUS_CONTROL = 2;
      public static final int RADIUS_PANEL = 3;

      private Metrics() {
      }
   }

   public static final class Motion {
      public static final float HOVER_TAU_MS = 30.0F;
      public static final float PRESS_RETURN_MS = 80.0F;
      public static final float TOGGLE_OMEGA = 28.0F;
      public static final float TOGGLE_ZETA = 0.7F;
      public static final float TOGGLE_COLOUR_MS = 120.0F;
      public static final float TOGGLE_RING_MS = 220.0F;
      public static final float TOGGLE_SPARKS_MS = 250.0F;
      public static final float VALUE_ROLL_MS = 350.0F;
      public static final float VALUE_ROLL_STAGGER_MS = 25.0F;
      public static final float BUBBLE_IN_MS = 120.0F;
      public static final float BUBBLE_OUT_MS = 150.0F;
      public static final float SNAP_FLASH_MS = 200.0F;
      public static final float NAV_OMEGA = 30.0F;
      public static final float NAV_ZETA = 1.0F;
      public static final float PAGE_SLIDE_MS = 160.0F;
      public static final int PAGE_SLIDE_PX = 10;
      public static final float PRESET_FLASH_MS = 300.0F;
      public static final float ROW_GLOW_MS = 500.0F;
      public static final float PRESET_HOVER_DELAY_MS = 150.0F;
      public static final float RIBBON_FADE_MS = 100.0F;
      public static final float PREVIEW_BLEND_MS = 250.0F;
      public static final float FOLD_MS = 180.0F;
      public static final float ROW_FLASH_MS = 300.0F;
      public static final float CANCEL_WIDEN_MS = 120.0F;
      public static final float CANCEL_REVERT_MS = 3000.0F;
      public static final float DIRTY_PULSE_HZ = 1.2F;
      public static final float LOGO_BREATH_MS = 4500.0F;
      public static final float INTRO_MS = 420.0F;
      public static final float INTRO_STAGGER_MS = 30.0F;
      public static final float DISABLED_SHAKE_MS = 150.0F;
      public static final int DISABLED_SHAKE_PX = 2;
      public static final float TOOLTIP_DELAY_MS = 350.0F;
      public static final float TOOLTIP_FADE_MS = 100.0F;
      public static final float TOAST_IN_MS = 150.0F;
      public static final float TOAST_HOLD_MS = 1800.0F;
      public static final float TOAST_HOLD_ACTION_MS = 3000.0F;
      public static final float TOAST_OUT_MS = 200.0F;
      public static final int TOAST_RISE_PX = 6;
      public static final float SKY_FADE_MS = 600.0F;
      public static final float GET_CARD_BOB_MS = 2400.0F;
      public static final float SHIMMER_MS = 600.0F;
      public static final float DONE_GLOW_MS = 2400.0F;

      private Motion() {
      }
   }

   public static final class Spacing {
      public static final int S1 = 2;
      public static final int S2 = 4;
      public static final int S3 = 6;
      public static final int S4 = 8;
      public static final int S6 = 12;
      public static final int S8 = 16;
      public static final int ROW_PAD_X = 8;
      public static final int ROW_PAD_TOP = 6;
      public static final int SECTION_GAP = 8;
      public static final int CARD_PAD = 8;
      public static final int CARD_GAP = 6;
      public static final int CHIP_GAP = 4;
      public static final int ICON_GAP = 4;
      public static final int BUTTON_PAD_X = 8;

      private Spacing() {
      }
   }
}
