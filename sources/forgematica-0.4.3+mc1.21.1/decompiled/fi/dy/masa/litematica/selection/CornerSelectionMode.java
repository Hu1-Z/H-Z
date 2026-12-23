package fi.dy.masa.litematica.selection;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;

public enum CornerSelectionMode implements IConfigOptionListEntry {
   CORNERS("corners", "litematica.hud.area_selection.mode.corners"),
   EXPAND("expand", "litematica.hud.area_selection.mode.expand");

   private final String configString;
   private final String translationKey;

   CornerSelectionMode(String configString, String translationKey) {
      this.configString = configString;
      this.translationKey = translationKey;
   }

   public String getStringValue() {
      return this.configString;
   }

   public String getDisplayName() {
      return StringUtils.translate(this.translationKey, new Object[0]);
   }

   public IConfigOptionListEntry cycle(boolean forward) {
      int id = this.ordinal();
      if (forward) {
         if (++id >= values().length) {
            id = 0;
         }
      } else if (--id < 0) {
         id = values().length - 1;
      }

      return values()[id % values().length];
   }

   public CornerSelectionMode fromString(String name) {
      return fromStringStatic(name);
   }

   public static CornerSelectionMode fromStringStatic(String name) {
      for (CornerSelectionMode mode : values()) {
         if (mode.configString.equalsIgnoreCase(name)) {
            return mode;
         }
      }

      return CORNERS;
   }
}
