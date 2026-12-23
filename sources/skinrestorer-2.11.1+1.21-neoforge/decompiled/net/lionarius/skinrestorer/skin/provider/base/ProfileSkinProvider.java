package net.lionarius.skinrestorer.skin.provider.base;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.lionarius.skinrestorer.config.provider.CacheConfig;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.util.PlayerUtils;
import org.jetbrains.annotations.NotNull;

public abstract class ProfileSkinProvider extends UsernameArgumentSkinProvider<UUID> {
   private LoadingCache<String, UUID> uuidCache;

   @Override
   protected void createSkinCache() {
      super.createSkinCache();
      CacheConfig config = this.getCacheConfig();
      long time = config.enabled() ? config.duration() : 0L;
      this.uuidCache = CacheBuilder.newBuilder().expireAfterWrite(time, TimeUnit.SECONDS).maximumSize(1000L).build(new CacheLoader<String, UUID>() {
         @NotNull
         public UUID load(@NotNull String username) throws Exception {
            return ProfileSkinProvider.this.lookupUuid(username);
         }
      });
   }

   protected UUID getCacheKey(String argument, SkinVariant variant) throws Exception {
      return this.resolveUuid(argument.toLowerCase(Locale.ROOT));
   }

   protected UUID resolveUuid(String username) throws Exception {
      return (UUID)this.uuidCache.get(username);
   }

   protected Optional<Property> loadSkin(UUID uuid) throws Exception {
      GameProfile profile = this.fetchProfileWithProperties(uuid);
      return this.extractSkin(profile);
   }

   protected abstract UUID lookupUuid(String var1) throws Exception;

   protected abstract GameProfile fetchProfileWithProperties(UUID var1) throws Exception;

   protected Optional<Property> extractSkin(GameProfile profile) throws Exception {
      return Optional.ofNullable(PlayerUtils.getPlayerSkin(profile));
   }
}
