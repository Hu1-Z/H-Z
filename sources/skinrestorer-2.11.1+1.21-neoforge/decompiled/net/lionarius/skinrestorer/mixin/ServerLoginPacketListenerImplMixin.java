package net.lionarius.skinrestorer.mixin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.config.AutoFetchConfig;
import net.lionarius.skinrestorer.skin.SkinStorage;
import net.lionarius.skinrestorer.skin.SkinValue;
import net.lionarius.skinrestorer.skin.provider.SkinProvider;
import net.lionarius.skinrestorer.skin.provider.SkinProviderContext;
import net.lionarius.skinrestorer.skin.provider.SkinProviderParameterType;
import net.lionarius.skinrestorer.util.PlayerUtils;
import net.lionarius.skinrestorer.util.Result;
import net.lionarius.skinrestorer.util.SkinExecutor;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginPacketListenerImplMixin {
   @Shadow
   @Nullable
   private GameProfile authenticatedProfile;
   @Unique
   private CompletableFuture<Void> skinrestorer$pendingSkin;

   @Inject(
      method = "verifyLoginAndFinishConnectionSetup",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/players/PlayerList;canPlayerLogin(Ljava/net/SocketAddress;Lcom/mojang/authlib/GameProfile;)Lnet/minecraft/network/chat/Component;"
      ),
      cancellable = true
   )
   public void waitForSkin(CallbackInfo ci) {
      if (this.skinrestorer$pendingSkin == null) {
         this.skinrestorer$pendingSkin = CompletableFuture.<Void>supplyAsync(
               () -> {
                  GameProfile profile = this.authenticatedProfile;
                  assert profile != null;
                  Property originalSkin = PlayerUtils.getPlayerSkin(profile);
                  if (SkinRestorer.getSkinStorage().hasSavedSkin(profile.getId())) {
                     if (originalSkin != null) {
                        SkinValue value = SkinRestorer.getSkinStorage().getSkin(profile.getId());
                        SkinRestorer.getSkinStorage().setSkin(profile.getId(), value.setOriginalValue(originalSkin));
                     }

                     if (SkinRestorer.getConfig().join().refreshSkin()) {
                        SkinValue currentSkin = SkinRestorer.getSkinStorage().getSkin(profile.getId());
                        if (skinrestorer$shouldRefresh(currentSkin.provider())) {
                           SkinProviderContext context = currentSkin.toProviderContext();
                           skinrestorer$fetchSkin(profile, context);
                        }
                     }

                     return null;
                  } else {
                     AutoFetchConfig autoFetchConfig = SkinRestorer.getConfig().join().autoFetchConfig();
                     List<String> providerNames = autoFetchConfig.providers();
                     boolean shouldFetch = originalSkin == null && autoFetchConfig.enabled() || originalSkin != null && autoFetchConfig.overrideExisting();
                     if (!shouldFetch) {
                        return null;
                     }

                     for (String providerName : providerNames) {
                        SkinProvider provider = SkinRestorer.getProvider(providerName).orElse(null);
                        if (provider != null && provider.getParameterType() == SkinProviderParameterType.USERNAME) {
                           SkinProviderContext context = new SkinProviderContext(providerName, profile.getName(), null);
                           boolean skinFetched = skinrestorer$fetchSkin(profile, context);
                           if (!skinFetched) {
                              continue;
                           }
                           break;
                        } else {
                           SkinRestorer.LOGGER
                              .warn(
                                 "Skipping first join skin fetch for '{}': provider '{}' does not accept username parameter", profile.getName(), providerName
                              );
                        }
                     }

                     return null;
                  }
               },
               SkinExecutor.FETCH_EXECUTOR
            )
            .exceptionally(exception -> {
               GameProfile profile = this.authenticatedProfile;
               SkinRestorer.LOGGER
                  .error("Unexpected error while preparing {}'s skin during login", profile != null ? profile.getName() : "<unknown>", exception);
               return null;
            });
      }

      if (!this.skinrestorer$pendingSkin.isDone()) {
         ci.cancel();
      }
   }

   @Inject(method = "onDisconnect", at = @At("HEAD"))
   private void onDisconnect(DisconnectionDetails details, CallbackInfo ci) {
      CompletableFuture<Void> pendingSkin = this.skinrestorer$pendingSkin;
      GameProfile profile = this.authenticatedProfile;
      if (pendingSkin != null && profile != null) {
         pendingSkin.whenComplete((ignored, ignoredError) -> {
            SkinStorage storage = SkinRestorer.getSkinStorage();
            if (storage != null) {
               storage.removeSkin(profile.getId());
            }
         });
      }
   }

   @Unique
   private static boolean skinrestorer$shouldRefresh(String providerName) {
      return SkinRestorer.getConfig().join().skipRefreshProviders().contains(providerName)
         ? false
         : SkinRestorer.getProvider(providerName).map(SkinProvider::isRefreshable).orElse(true);
   }

   @Unique
   private static boolean skinrestorer$fetchSkin(GameProfile profile, SkinProviderContext context) {
      SkinRestorer.LOGGER.debug("Fetching {}'s skin", profile.getName());
      Result<Optional<Property>, Exception> result = SkinRestorer.getProvider(context.name())
         .map(provider -> provider.fetchSkin(context.argument(), context.variant()))
         .orElseGet(() -> Result.error(new IllegalArgumentException("Skin provider is not registered: " + context.name())));
      if (!result.isError()) {
         SkinValue value = SkinValue.fromProviderContextWithValue(context, result.getSuccessValue().orElse(null));
         SkinRestorer.getSkinStorage().setSkin(profile.getId(), value);
      } else {
         SkinRestorer.LOGGER.warn("Failed to fetch skin '{}:{}'", new Object[]{context.name(), context.argument(), result.getErrorValue()});
      }

      return !result.isError();
   }
}
