package net.lionarius.skinrestorer.config.provider;

import java.util.List;
import java.util.Locale;
import net.lionarius.skinrestorer.SkinRestorer;

public final class MineskinProviderConfig extends BuiltInProviderConfig {
   private static final CacheConfig DEFAULT_CACHE_VALUE = new CacheConfig(true, 300L);
   private String apiKey = "";
   private boolean proxyUrlUpload = false;
   private List<String> allowedDomains = List.of();

   public MineskinProviderConfig() {
      super("web", DEFAULT_CACHE_VALUE);
   }

   public String apiKey() {
      return this.apiKey;
   }

   public boolean proxyUrlUpload() {
      return this.proxyUrlUpload;
   }

   public List<String> allowedDomains() {
      return this.allowedDomains;
   }

   @Override
   public void gsonPostProcess() {
      super.validate("web", DEFAULT_CACHE_VALUE);
      if (this.apiKey == null) {
         SkinRestorer.LOGGER.warn("Mineskin API key is null, defaulting to an empty string");
         this.apiKey = "";
      }

      if (this.allowedDomains == null) {
         this.allowedDomains = List.of();
      } else {
         this.allowedDomains = this.allowedDomains
            .stream()
            .filter(domain -> domain != null && !domain.isBlank())
            .map(domain -> domain.trim().toLowerCase(Locale.ROOT))
            .toList();
      }
   }
}
