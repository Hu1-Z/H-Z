package dev.rilith.swinginglanterns.client.ui.addons;

import java.util.List;
import java.util.Optional;

public final class OfficialAddons {
   public static final String SL_MODRINTH = "";
   public static final String SL_CURSEFORGE = "";
   public static final String BELLS_MODRINTH = "";
   public static final String BELLS_CURSEFORGE = "";
   public static final String SIGNS_MODRINTH = "";
   public static final String SIGNS_CURSEFORGE = "";
   public static final String CHAINS_MODRINTH = "";
   public static final String CHAINS_CURSEFORGE = "";
   public static final boolean MODRINTH_VERSION_FILTER = true;
   public static final boolean DEMO_BODIES = true;
   public static final int CATALOG_VERSION = 1;
   private static final String ICONS = "swinginglanterns:textures/gui/addon/";
   private static final String LANG = "addon.swinginglanterns.";
   public static final OfficialAddon BELLS = new OfficialAddon(
      "swingingbells",
      "swingingbells:bell",
      "swinginglanterns:textures/gui/addon/swingingbells.png",
      List.of("minecraft:bell"),
      "addon.swinginglanterns.swingingbells",
      "",
      ""
   );
   public static final OfficialAddon SIGNS = new OfficialAddon(
      "swingingsigns",
      "swingingsigns:hanging_sign",
      "swinginglanterns:textures/gui/addon/swingingsigns.png",
      List.of("minecraft:oak_hanging_sign"),
      "addon.swinginglanterns.swingingsigns",
      "",
      ""
   );
   public static final OfficialAddon CHAINS = new OfficialAddon(
      "swingingchains",
      "swingingchains:chain",
      "swinginglanterns:textures/gui/addon/swingingchains.png",
      List.of("minecraft:chain", "minecraft:iron_chain"),
      "addon.swinginglanterns.swingingchains",
      "",
      ""
   );
   private static final List<OfficialAddon> ALL = List.of(BELLS, SIGNS, CHAINS);

   private OfficialAddons() {
   }

   public static List<OfficialAddon> all() {
      return ALL;
   }

   public static Optional<OfficialAddon> byModId(String modId) {
      for (OfficialAddon addon : ALL) {
         if (addon.modId().equals(modId)) {
            return Optional.of(addon);
         }
      }

      return Optional.empty();
   }

   public static Optional<OfficialAddon> byTypeId(String typeId) {
      for (OfficialAddon addon : ALL) {
         if (addon.typeId().equals(typeId)) {
            return Optional.of(addon);
         }
      }

      return Optional.empty();
   }
}
