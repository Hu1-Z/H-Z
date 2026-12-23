package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.client.ui.core.UiItem;

public enum PageId {
   QUICK("quick", UiItem.LANTERN),
   SWING("swing", UiItem.FEATHER),
   WEATHER("weather", UiItem.WATER_BUCKET),
   PHYSICS("physics", UiItem.SLIME_BALL),
   PERFORMANCE("performance", UiItem.REDSTONE),
   ADDONS("addons", UiItem.BELL);

   private static final String PAGE_PREFIX = "gui.swinginglanterns.page.";
   private final String id;
   private final UiItem icon;
   private final String titleKey;
   private final String descKey;
   private final String foldKey;

   PageId(String id, UiItem icon) {
      this.id = id;
      this.icon = icon;
      this.titleKey = "gui.swinginglanterns.page." + id;
      this.descKey = this.titleKey + ".desc";
      this.foldKey = id + ".advanced";
   }

   public String id() {
      return this.id;
   }

   public UiItem icon() {
      return this.icon;
   }

   public String titleKey() {
      return this.titleKey;
   }

   public String descKey() {
      return this.descKey;
   }

   public String foldKey() {
      return this.foldKey;
   }

   public static PageId byId(String id) {
      for (PageId page : values()) {
         if (page.id.equals(id)) {
            return page;
         }
      }

      return null;
   }
}
