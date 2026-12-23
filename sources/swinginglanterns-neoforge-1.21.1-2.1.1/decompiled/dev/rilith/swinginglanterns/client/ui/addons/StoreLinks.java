package dev.rilith.swinginglanterns.client.ui.addons;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

public final class StoreLinks {
   static final String MODRINTH = "https://modrinth.com/";
   static final String CURSEFORGE = "https://www.curseforge.com/";
   private static final Set<String> LOADERS = Set.of("fabric", "neoforge", "forge");
   private static final Pattern GAME_VERSION = Pattern.compile("[0-9A-Za-z._-]+");

   private StoreLinks() {
   }

   public static Optional<String> modrinth(OfficialAddon addon, String mcVersion, String loaderName) {
      return !official(addon) ? Optional.empty() : modrinthLink(addon.modrinthPage(), mcVersion, loaderName, true);
   }

   public static Optional<String> curseforge(OfficialAddon addon) {
      return !official(addon) ? Optional.empty() : curseforgeLink(addon.curseforgePage());
   }

   public static boolean comingSoon(OfficialAddon addon) {
      return modrinth(addon, null, null).isEmpty() && curseforge(addon).isEmpty();
   }

   public static Optional<String> swingingLanternsModrinth(String mcVersion, String loaderName) {
      return modrinthLink("", mcVersion, loaderName, true);
   }

   public static Optional<String> swingingLanternsCurseforge() {
      return curseforgeLink("");
   }

   private static boolean official(OfficialAddon addon) {
      return addon != null && OfficialAddons.all().contains(addon);
   }

   static Optional<String> modrinthLink(String page, String mcVersion, String loaderName, boolean versionFilter) {
      if (!isPageOn(page, "https://modrinth.com/")) {
         return Optional.empty();
      }

      String loader = loaderName == null ? null : loaderName.toLowerCase(Locale.ROOT);
      if (versionFilter
         && loader != null
         && LOADERS.contains(loader)
         && mcVersion != null
         && GAME_VERSION.matcher(mcVersion).matches()
         && page.indexOf(63) < 0
         && page.indexOf(35) < 0) {
         String base = page.endsWith("/") ? page.substring(0, page.length() - 1) : page;
         if (!base.endsWith("/versions")) {
            base = base + "/versions";
         }

         return Optional.of(base + "?g=" + mcVersion + "&l=" + loader);
      } else {
         return Optional.of(page);
      }
   }

   static Optional<String> curseforgeLink(String page) {
      return isPageOn(page, "https://www.curseforge.com/") ? Optional.of(page) : Optional.empty();
   }

   static boolean isStorePage(String url) {
      return isPageOn(url, "https://modrinth.com/") || isPageOn(url, "https://www.curseforge.com/");
   }

   static boolean isPageOn(String url, String store) {
      if (url != null && url.startsWith(store) && url.length() != store.length()) {
         try {
            return new URI(url).getHost() != null;
         } catch (URISyntaxException malformed) {
            return false;
         }
      } else {
         return false;
      }
   }
}
