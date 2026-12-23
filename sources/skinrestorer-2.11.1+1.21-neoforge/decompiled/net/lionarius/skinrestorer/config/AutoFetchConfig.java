package net.lionarius.skinrestorer.config;

import java.util.List;
import java.util.Locale;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.util.gson.GsonPostProcessable;

public final class AutoFetchConfig implements GsonPostProcessable {
   private boolean enabled = true;
   private boolean overrideExisting = false;
   private List<String> providers = List.of("mojang");

   public boolean enabled() {
      return this.enabled;
   }

   public boolean overrideExisting() {
      return this.overrideExisting;
   }

   public List<String> providers() {
      return this.providers;
   }

   @Override
   public void gsonPostProcess() {
      if (this.providers != null && !this.providers.isEmpty()) {
         List<String> normalized = this.providers
            .stream()
            .filter(p -> p != null && !p.isBlank())
            .map(AutoFetchConfig::normalizeProvider)
            .filter(p -> !p.isEmpty())
            .toList();
         if (normalized.isEmpty()) {
            SkinRestorer.LOGGER.warn("AutoFetch providers config is empty after normalization, defaulting to MOJANG");
            this.providers = List.of("mojang");
         } else {
            this.providers = normalized;
         }
      } else {
         SkinRestorer.LOGGER.warn("AutoFetch providers config is null/empty, defaulting to MOJANG");
         this.providers = List.of("mojang");
      }
   }

   private static String normalizeProvider(String value) {
      String normalized = value.trim().toLowerCase(Locale.ROOT);

      return switch (normalized) {
         case "mojang" -> "mojang";
         case "ely.by", "ely_by" -> "ely.by";
         case "collection" -> "collection";
         default -> value.trim();
      };
   }
}
