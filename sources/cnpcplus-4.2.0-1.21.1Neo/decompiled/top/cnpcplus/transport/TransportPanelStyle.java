package top.cnpcplus.transport;

import net.minecraft.nbt.CompoundTag;

public final class TransportPanelStyle {
   public static final String NBT_KEY = "cnpcplusPanel";
   public static final String TAB_TEXT = "TabText";
   public static final String TAB_ICON = "TabIcon";
   public static final String CUR_ICON = "CurIcon";
   public static final String ROW_SIZE = "RowSize";
   public static final String CUR_SIZE = "CurSize";
   public static final String INTRO_SIZE = "IntroSize";
   public static final String TAB_SIZE = "TabSize";
   public static final String ROW_COLOR = "RowColor";
   public static final String CUR_COLOR = "CurColor";
   public static final String INTRO_COLOR = "IntroColor";
   public static final String TAB_COLOR = "TabColor";
   public static final String TAB_SPANS = "TabSpans";
   public static final String ROW_X = "RowX";
   public static final String ROW_Y = "RowY";
   public static final String CUR_X = "CurX";
   public static final String CUR_Y = "CurY";
   public static final String INTRO_X = "IntroX";
   public static final String INTRO_Y = "IntroY";
   public static final String TAB_X = "TabX";
   public static final String TAB_Y = "TabY";
   public static final String TAB_ICON_SIZE = "TabIconSize";
   public static final String CUR_ICON_SIZE = "CurIconSize";
   public static final int DEFAULT_ROW_COLOR = 16777215;
   public static final int DEFAULT_CUR_COLOR = 16777215;
   public static final int DEFAULT_INTRO_COLOR = 14737632;
   public static final int DEFAULT_TAB_COLOR = 16777215;
   public static final int MIN_OFFSET = -120;
   public static final int MAX_OFFSET = 120;
   public static final int MIN_ICON_PCT = 25;
   public static final int MAX_ICON_PCT = 400;
   public static final int DEFAULT_ICON_PCT = 100;
   public static final String DEFAULT_TAB_TEXT = "传送";
   public static final int DEFAULT_ROW_SIZE = 12;
   public static final int DEFAULT_CUR_SIZE = 15;
   public static final int DEFAULT_INTRO_SIZE = 13;
   public static final int DEFAULT_TAB_SIZE = 15;
   public static final int MIN_SIZE = 6;
   public static final int MAX_SIZE = 48;
   public static final int MAX_TAB_TEXT = 16;

   private TransportPanelStyle() {
   }

   public static int clampSize(int v) {
      return Math.max(6, Math.min(48, v));
   }

   public static int size(CompoundTag tag, String key, int def) {
      if (tag != null && tag.contains(key)) {
         int v = tag.getInt(key);
         return v >= 6 && v <= 48 ? v : def;
      } else {
         return def;
      }
   }

   public static void putSize(CompoundTag tag, String key, int v) {
      if (tag != null) {
         tag.putInt(key, clampSize(v));
      }
   }

   public static String str(CompoundTag tag, String key, String def) {
      if (tag != null && tag.contains(key)) {
         String v = tag.getString(key);
         return v == null ? def : v;
      } else {
         return def;
      }
   }

   public static String tabText(CompoundTag tag) {
      String v = str(tag, "TabText", "传送");
      return v.length() > 16 ? v.substring(0, 16) : v;
   }

   public static String tabIcon(CompoundTag tag) {
      return TransportKeys.sanitize(str(tag, "TabIcon", ""));
   }

   public static String curIcon(CompoundTag tag) {
      return TransportKeys.sanitize(str(tag, "CurIcon", ""));
   }

   public static int rowSize(CompoundTag tag) {
      return size(tag, "RowSize", 12);
   }

   public static int curSize(CompoundTag tag) {
      return size(tag, "CurSize", 15);
   }

   public static int introSize(CompoundTag tag) {
      return size(tag, "IntroSize", 13);
   }

   public static int tabSize(CompoundTag tag) {
      return size(tag, "TabSize", 15);
   }

   public static int color(CompoundTag tag, String key, int def) {
      return tag != null && tag.contains(key) ? tag.getInt(key) & 16777215 : def;
   }

   public static void putColor(CompoundTag tag, String key, int rgb) {
      if (tag != null) {
         tag.putInt(key, rgb & 16777215);
      }
   }

   public static int rowColor(CompoundTag t) {
      return color(t, "RowColor", 16777215);
   }

   public static int curColor(CompoundTag t) {
      return color(t, "CurColor", 16777215);
   }

   public static int introColor(CompoundTag t) {
      return color(t, "IntroColor", 14737632);
   }

   public static int tabColor(CompoundTag t) {
      return color(t, "TabColor", 16777215);
   }

   public static int offset(CompoundTag tag, String key) {
      if (tag != null && tag.contains(key)) {
         int v = tag.getInt(key);
         return v >= -120 && v <= 120 ? v : 0;
      } else {
         return 0;
      }
   }

   public static void putOffset(CompoundTag tag, String key, int v) {
      if (tag != null) {
         tag.putInt(key, Math.max(-120, Math.min(120, v)));
      }
   }

   public static int rowX(CompoundTag t) {
      return offset(t, "RowX");
   }

   public static int rowY(CompoundTag t) {
      return offset(t, "RowY");
   }

   public static int curX(CompoundTag t) {
      return offset(t, "CurX");
   }

   public static int curY(CompoundTag t) {
      return offset(t, "CurY");
   }

   public static int introX(CompoundTag t) {
      return offset(t, "IntroX");
   }

   public static int introY(CompoundTag t) {
      return offset(t, "IntroY");
   }

   public static int tabX(CompoundTag t) {
      return offset(t, "TabX");
   }

   public static int tabY(CompoundTag t) {
      return offset(t, "TabY");
   }

   public static int iconPct(CompoundTag tag, String key) {
      if (tag != null && tag.contains(key)) {
         int v = tag.getInt(key);
         return v >= 25 && v <= 400 ? v : 100;
      } else {
         return 100;
      }
   }

   public static void putIconPct(CompoundTag tag, String key, int v) {
      if (tag != null) {
         tag.putInt(key, Math.max(25, Math.min(400, v)));
      }
   }

   public static int tabIconSize(CompoundTag t) {
      return iconPct(t, "TabIconSize");
   }

   public static int curIconSize(CompoundTag t) {
      return iconPct(t, "CurIconSize");
   }

   public static void merge(CompoundTag target, CompoundTag src) {
      if (target != null && src != null) {
         target.putString("TabText", tabText(src));
         target.putString("TabIcon", tabIcon(src));
         target.putString("CurIcon", curIcon(src));
         putSize(target, "RowSize", rowSize(src));
         putSize(target, "CurSize", curSize(src));
         putSize(target, "IntroSize", introSize(src));
         putSize(target, "TabSize", tabSize(src));
         putColor(target, "RowColor", rowColor(src));
         putColor(target, "CurColor", curColor(src));
         putColor(target, "IntroColor", introColor(src));
         putColor(target, "TabColor", tabColor(src));
         putOffset(target, "RowX", rowX(src));
         putOffset(target, "RowY", rowY(src));
         putOffset(target, "CurX", curX(src));
         putOffset(target, "CurY", curY(src));
         putOffset(target, "IntroX", introX(src));
         putOffset(target, "IntroY", introY(src));
         putOffset(target, "TabX", tabX(src));
         putOffset(target, "TabY", tabY(src));
         putIconPct(target, "TabIconSize", tabIconSize(src));
         putIconPct(target, "CurIconSize", curIconSize(src));
         target.putString("TabSpans", src.contains("TabSpans") ? src.getString("TabSpans") : "");
         if (src.contains("EntryOrder")) {
            target.putIntArray("EntryOrder", src.getIntArray("EntryOrder"));
         }
      }
   }
}
