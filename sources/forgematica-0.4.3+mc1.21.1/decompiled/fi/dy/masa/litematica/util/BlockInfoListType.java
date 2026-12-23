package fi.dy.masa.litematica.util;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;

public enum BlockInfoListType implements IConfigOptionListEntry {
   ALL("all", "litematica.gui.label.block_info_list_type.all"),
   RENDER_LAYERS("render_layers", "litematica.gui.label.block_info_list_type.render_layers");

   private final String configString;
   private final String translationKey;

   BlockInfoListType(String configString, String translationKey) {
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

   public BlockInfoListType fromString(String name) {
      return fromStringStatic(name);
   }

   public static BlockInfoListType fromStringStatic(String name) {
      for (BlockInfoListType mode : values()) {
         if (mode.configString.equalsIgnoreCase(name)) {
            return mode;
         }
      }

      return ALL;
   }
}
