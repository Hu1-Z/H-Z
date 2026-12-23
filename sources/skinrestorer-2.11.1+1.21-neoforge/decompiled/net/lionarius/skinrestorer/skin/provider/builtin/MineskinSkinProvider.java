package net.lionarius.skinrestorer.skin.provider.builtin;

import com.mojang.authlib.properties.Property;
import it.unimi.dsi.fastutil.Pair;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.config.provider.CacheConfig;
import net.lionarius.skinrestorer.mineskin.MineskinService;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.skin.provider.SkinProviderParameterType;
import net.lionarius.skinrestorer.skin.provider.base.AbstractSkinProvider;

public final class MineskinSkinProvider extends AbstractSkinProvider<Pair<URI, SkinVariant>> {
   public static final String PROVIDER_NAME = "web";
   private final MineskinService skinSigner;

   public MineskinSkinProvider(MineskinService skinSigner) {
      this.skinSigner = skinSigner;
   }

   @Override
   public void reload() {
      this.createSkinCache();
   }

   @Override
   public String getProviderName() {
      return "web";
   }

   @Override
   public SkinProviderParameterType getParameterType() {
      return SkinProviderParameterType.URL;
   }

   @Override
   public String getArgumentName() {
      return "url";
   }

   @Override
   public boolean hasVariantSupport() {
      return true;
   }

   @Override
   protected CacheConfig getCacheConfig() {
      return SkinRestorer.getConfig().providers().mineskin().cache();
   }

   @Override
   protected void validate(String argument, SkinVariant variant) throws Exception {
      super.validate(argument, variant);
      URI uri = new URI(argument);
      String scheme = uri.getScheme();
      if (("http".equals(scheme) || "https".equals(scheme)) && uri.getHost() != null) {
         List<String> allowedDomains = SkinRestorer.getConfig().providers().mineskin().allowedDomains();
         if (!allowedDomains.isEmpty()) {
            if (!isDomainAllowed(uri.getHost(), allowedDomains)) {
               throw new IllegalArgumentException("domain '" + uri.getHost() + "' is not allowed");
            }
         }
      } else {
         throw new IllegalArgumentException("only http(s) urls are allowed");
      }
   }

   private static boolean isDomainAllowed(String host, List<String> allowedDomains) {
      String normalizedHost = host.toLowerCase(Locale.ROOT);

      for (String domain : allowedDomains) {
         if (domain.startsWith("*.")) {
            if (normalizedHost.endsWith(domain.substring(1))) {
               return true;
            }
         } else if (normalizedHost.equals(domain)) {
            return true;
         }
      }

      return false;
   }

   protected Pair<URI, SkinVariant> getCacheKey(String argument, SkinVariant variant) throws Exception {
      return Pair.of(new URI(argument), variant);
   }

   protected Optional<Property> loadSkin(Pair<URI, SkinVariant> key) throws Exception {
      return this.skinSigner.signSkin((URI)key.first(), (SkinVariant)key.second());
   }
}
