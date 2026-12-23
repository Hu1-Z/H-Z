package dev.rilith.swinginglanterns.client.ui.addons;

import java.util.List;

public record OfficialAddon(String modId, String typeId, String icon, List<String> fallbackItems, String langPrefix, String modrinthPage, String curseforgePage) {
   public OfficialAddon {
      fallbackItems = List.copyOf(fallbackItems);
   }

   public String key(String part) {
      return this.langPrefix + "." + part;
   }
}
