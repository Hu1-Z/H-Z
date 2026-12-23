package tocraft.craftedcore;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tocraft.craftedcore.config.ConfigLoader;
import tocraft.craftedcore.data.PlayerDataSynchronizer;
import tocraft.craftedcore.event.common.PlayerEvents;
import tocraft.craftedcore.network.ModernNetworking;
import tocraft.craftedcore.patched.CEntity;
import tocraft.craftedcore.patched.Identifier;
import tocraft.craftedcore.patched.TComponent;
import tocraft.craftedcore.platform.PlatformData;
import tocraft.craftedcore.platform.PlayerProfile;
import tocraft.craftedcore.platform.VersionChecker;
import tocraft.craftedcore.registration.SynchronizedReloadListenerRegistry;

public class CraftedCore {
   @Internal
   public static final Logger LOGGER = LoggerFactory.getLogger(CraftedCore.class);
   @Internal
   public static final Path CACHE_DIR = PlatformData.getConfigPath().resolve("craftedcore" + File.separatorChar + "cache");
   @Internal
   public static final ResourceLocation CLEAR_CACHE_PACKET = id("clear_cache");
   public static final String MODID = "craftedcore";
   private static boolean hasReportedNoInternet = false;

   public void initialize() {
      MixinExtrasBootstrap.init();
      ModernNetworking.registerType(ConfigLoader.CONFIG_SYNC);
      ModernNetworking.registerType(PlayerDataSynchronizer.PLAYER_DATA_SYNC_ID);
      CompletableFuture.runAsync(VIPs::cachePatreons);
      PlayerEvents.PLAYER_JOIN.register(ConfigLoader::sendConfigSyncPackages);
      PlayerEvents.PLAYER_JOIN.register(player -> {
         for (ServerPlayer serverPlayer : ((ServerLevel)CEntity.level(player)).players()) {
            PlayerDataSynchronizer.sync(serverPlayer);
         }
      });
      SynchronizedReloadListenerRegistry.initialize();
      VersionChecker.registerModrinthChecker("craftedcore", "crafted-core", TComponent.literal("CraftedCore"));
      ModernNetworking.registerType(CLEAR_CACHE_PACKET);
      PlayerProfile.initialize();
      CraftedCoreCommand.initialize();
      if (PlatformData.getEnv() == Dist.CLIENT) {
         PlatformData.registerConfigScreen(CraftedCoreConfig.INSTANCE.getName());
      }
   }

   public static void reportMissingInternet(Throwable cause) {
      if (!hasReportedNoInternet) {
         LOGGER.error("No internet connection!", cause);
         hasReportedNoInternet = true;
      }
   }

   @Internal
   public static ResourceLocation id(String name) {
      return Identifier.parse("craftedcore", name);
   }

   @Internal
   public static void clearCache() {
      PlayerProfile.clearCache();
      VIPs.clearCache();
      forceDeleteFile(CACHE_DIR.toFile());
      CompletableFuture.runAsync(VIPs::cachePatreons);
   }

   @Internal
   public static void forceDeleteFile(File element) {
      if (element.exists()) {
         if (element.isDirectory()) {
            File[] subFiles = element.listFiles();
            if (subFiles != null) {
               for (File sub : subFiles) {
                  forceDeleteFile(sub);
               }
            }
         }

         element.delete();
      }
   }
}
