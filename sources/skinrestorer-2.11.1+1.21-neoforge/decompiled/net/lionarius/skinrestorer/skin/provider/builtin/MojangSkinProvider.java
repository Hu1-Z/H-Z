package net.lionarius.skinrestorer.skin.provider.builtin;

import com.mojang.authlib.Environment;
import com.mojang.authlib.EnvironmentParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.YggdrasilEnvironment;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.UUID;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.config.provider.CacheConfig;
import net.lionarius.skinrestorer.exception.TransparentException;
import net.lionarius.skinrestorer.skin.provider.SkinProviderContext;
import net.lionarius.skinrestorer.skin.provider.base.YggdrasilSkinProvider;
import net.minecraft.server.players.GameProfileCache;

public final class MojangSkinProvider extends YggdrasilSkinProvider {
   public static final String PROVIDER_NAME = "mojang";
   public static final String PROFILE_CACHE_FILENAME = "mojang_profile_cache.json";
   private static final Environment ENVIRONMENT;
   private static final URI SERVICES_SERVER_URI;
   private static final URI SESSION_SERVER_URI;
   private final GameProfileCache profileCache = new GameProfileCache((names, callback) -> {
      for (String name : names) {
         try {
            GameProfile profile = this.getProfile(name);
            callback.onProfileLookupSucceeded(profile);
         } catch (IOException e) {
            throw new TransparentException(e);
         }
      }
   }, SkinRestorer.getConfigDir().resolve("mojang_profile_cache.json").toFile());

   @Override
   public String getProviderName() {
      return "mojang";
   }

   @Override
   public void reload() {
      this.createSkinCache();
   }

   @Override
   protected CacheConfig getCacheConfig() {
      return SkinRestorer.getConfig().providers().mojang().cache();
   }

   public static SkinProviderContext skinProviderContextFromProfile(GameProfile gameProfile) {
      return new SkinProviderContext("mojang", gameProfile.getName(), null);
   }

   @Override
   protected UUID resolveUuid(String username) throws Exception {
      Optional<GameProfile> cachedProfile = this.profileCache.get(username);
      if (cachedProfile.isEmpty()) {
         throw new IllegalArgumentException("no profile found for " + username);
      } else {
         return cachedProfile.get().getId();
      }
   }

   @Override
   protected URI baseSessionServerUrl() {
      return SESSION_SERVER_URI;
   }

   @Override
   protected URI baseServicesServerUrl() {
      return SERVICES_SERVER_URI;
   }

   static {
      try {
         ENVIRONMENT = EnvironmentParser.getEnvironmentFromProperties().orElse(YggdrasilEnvironment.PROD.getEnvironment());
         SERVICES_SERVER_URI = new URI(ENVIRONMENT.servicesHost());
         SESSION_SERVER_URI = new URI(ENVIRONMENT.sessionHost());
      } catch (URISyntaxException e) {
         throw new IllegalArgumentException(e);
      }
   }
}
