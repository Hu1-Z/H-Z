package net.lionarius.skinrestorer;

import com.mojang.brigadier.CommandDispatcher;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import net.lionarius.skinrestorer.command.SkinCommand;
import net.lionarius.skinrestorer.config.Config;
import net.lionarius.skinrestorer.config.provider.BuiltInProviderConfig;
import net.lionarius.skinrestorer.config.provider.custom.CustomProviderConfig;
import net.lionarius.skinrestorer.mineskin.MineskinService;
import net.lionarius.skinrestorer.platform.Services;
import net.lionarius.skinrestorer.skin.SkinIO;
import net.lionarius.skinrestorer.skin.SkinStorage;
import net.lionarius.skinrestorer.skin.provider.SkinProvider;
import net.lionarius.skinrestorer.skin.provider.SkinProviderParameterType;
import net.lionarius.skinrestorer.skin.provider.SkinProviderRegistry;
import net.lionarius.skinrestorer.translation.Translation;
import net.lionarius.skinrestorer.util.Result;
import net.lionarius.skinrestorer.util.TickedScheduler;
import net.lionarius.skinrestorer.util.WebUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SkinRestorer {
   public static final String MOD_ID = "skinrestorer";
   public static final Logger LOGGER = LoggerFactory.getLogger("SkinRestorer");
   private static final String GLOBAL_SKIN_DIRECTORY_NAME = "saved_skins";
   private static final SkinProviderRegistry providersRegistry = new SkinProviderRegistry();
   private static SkinStorage skinStorage;
   private static Path configDir;
   private static Config config;
   private static TickedScheduler tickedScheduler;
   private static MinecraftServer minecraftServer;

   private SkinRestorer() {
   }

   public static SkinStorage getSkinStorage() {
      return skinStorage;
   }

   public static Path getConfigDir() {
      return configDir;
   }

   public static Config getConfig() {
      return config;
   }

   public static SkinProviderRegistry getProvidersRegistry() {
      return providersRegistry;
   }

   public static TickedScheduler getTickedScheduler() {
      return tickedScheduler;
   }

   @Nullable
   public static MinecraftServer getMinecraftServer() {
      return minecraftServer;
   }

   public static Optional<SkinProvider> getProvider(String name) {
      return Optional.ofNullable(providersRegistry.get(name));
   }

   public static ResourceLocation resourceLocation(String name) {
      return ResourceLocation.fromNamespaceAndPath("skinrestorer", name);
   }

   public static String assetPath(String name) {
      return String.format("/assets/%s/%s", "skinrestorer", name);
   }

   public static void onInitialize() {
      configDir = Services.PLATFORM.getConfigDirectory().resolve("skinrestorer");
      reloadConfig(true);
      providersRegistry.register("empty", SkinProvider.EMPTY, false);
      providersRegistry.register("skinshuffle", SkinProvider.SKIN_SHUFFLE, false);
      registerDefaultSkinProvider("mojang", SkinProvider.MOJANG, getConfig().providers().mojang());
      registerDefaultSkinProvider("ely.by", SkinProvider.ELY_BY, getConfig().providers().ely_by());
      registerDefaultSkinProvider("web", SkinProvider.MINESKIN, getConfig().providers().mineskin());
      registerDefaultSkinProvider("collection", SkinProvider.COLLECTION, getConfig().providers().collection());
      registerCustomProviders(getConfig().providers().custom());
      providersRegistry.reload();
      validateAutoFetchProvider();
   }

   private static void validateAutoFetchProvider() {
      for (String providerName : config.join().autoFetchConfig().providers()) {
         SkinProvider provider = providersRegistry.get(providerName);
         if (provider == null) {
            LOGGER.warn("AutoFetch provider '{}' is not registered. Auto fetch skin fetching will be skipped.", providerName);
         } else if (provider.getParameterType() != SkinProviderParameterType.USERNAME) {
            LOGGER.warn(
               "AutoFetch provider '{}' has parameter type {}, but only USERNAME providers are supported. Auto fetch skin fetching will be skipped.",
               providerName,
               provider.getParameterType()
            );
         }
      }
   }

   private static void registerDefaultSkinProvider(String defaultName, SkinProvider provider, BuiltInProviderConfig config) {
      boolean isDefaultName = config.name().equals(defaultName);
      providersRegistry.register(defaultName, provider, config.enabled() && isDefaultName);
      if (!isDefaultName && !SkinProvider.BUILTIN_PROVIDER_NAMES.contains(config.name())) {
         providersRegistry.register(config.name(), provider, config.enabled());
      }
   }

   private static void registerCustomProviders(Collection<CustomProviderConfig> customProviders) {
      for (CustomProviderConfig customProvider : customProviders) {
         String providerName = customProvider.name();
         if (providerName.isEmpty()) {
            LOGGER.warn("Skipping custom provider with empty name");
         } else if (SkinProvider.BUILTIN_PROVIDER_NAMES.contains(providerName)) {
            LOGGER.warn("Skipping custom provider '{}' because it conflicts with a built-in provider name", providerName);
         } else if (providersRegistry.get(providerName) != null) {
            LOGGER.warn("Skipping custom provider '{}' because this name is already registered", providerName);
         } else {
            Result<SkinProvider, String> providerResult = customProvider.createSkinProvider(MineskinService.INSTANCE);
            if (providerResult.isError()) {
               LOGGER.warn("Skipping custom provider '{}' because {}", providerName, providerResult.getErrorValue());
            } else {
               providersRegistry.register(providerName, providerResult.getSuccessValue(), customProvider.enabled());
            }
         }
      }
   }

   public static void reloadConfig() {
      reloadConfig(false);
   }

   public static void reloadConfig(boolean initial) {
      config = Config.load(getConfigDir());
      Translation.reloadTranslations();
      WebUtils.recreateHttpClient();
      MineskinService.INSTANCE.reload();
      providersRegistry.reload();
      if (!initial) {
         validateAutoFetchProvider();
      }
   }

   public static class Events {
      private Events() {
      }

      public static void onServerStarted(MinecraftServer server) {
         Path skinDirectory = switch (SkinRestorer.getConfig().storage().location()) {
            case WORLD -> server.getWorldPath(LevelResource.ROOT).resolve("skinrestorer");
            case GLOBAL -> SkinRestorer.getConfigDir().resolve("saved_skins");
         };
         SkinRestorer.skinStorage = new SkinStorage(new SkinIO(skinDirectory));
         SkinRestorer.tickedScheduler = new TickedScheduler(server);
         server.addTickable(SkinRestorer.tickedScheduler);
         SkinRestorer.minecraftServer = server;
      }

      public static void onServerStopped(MinecraftServer server) {
         SkinRestorer.skinStorage = null;
         SkinRestorer.tickedScheduler = null;
         SkinRestorer.minecraftServer = null;
      }

      public static void onCommandRegister(CommandDispatcher<CommandSourceStack> dispatcher) {
         SkinCommand.register(dispatcher);
      }

      public static void onPlayerDisconnect(ServerPlayer player) {
         SkinRestorer.getSkinStorage().removeSkin(player.getUUID());
      }
   }
}
