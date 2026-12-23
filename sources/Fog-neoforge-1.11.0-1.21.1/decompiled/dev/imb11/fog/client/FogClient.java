package dev.imb11.fog.client;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.event.events.client.ClientPlayerEvent.ClientPlayerJoin;
import dev.architectury.event.events.client.ClientTickEvent.ClientLevel;
import dev.architectury.registry.ReloadListenerRegistry;
import dev.imb11.fog.client.command.FogClientCommands;
import dev.imb11.fog.client.registry.FogRegistry;
import dev.imb11.fog.client.resource.FogResourceReloader;
import dev.imb11.fog.client.util.FogKeybinds;
import dev.imb11.fog.config.FogConfig;
import java.nio.file.Path;
import net.minecraft.server.packs.PackType;
import net.neoforged.fml.loading.FMLLoader;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FogClient {
   @NotNull
   public static final String MOD_ID = "fog";
   @NotNull
   public static final String MOD_NAME = "Fog";
   @NotNull
   public static final Logger LOGGER = LoggerFactory.getLogger("fog");

   public static Path getConfigPath(String configFileName, String configExtension) {
      return FMLLoader.getGamePath().resolve("config").resolve("fog").resolve(configFileName + "." + configExtension);
   }

   public static boolean isModInstalled(String modid) {
      return FMLLoader.getLoadingModList().getModFileById(modid) != null;
   }

   public static Path getConfigFolder() {
      return FMLLoader.getGamePath().resolve("config").resolve("fog");
   }

   public static void initialize() {
      LOGGER.info("Loading {}.", "Fog");
      FogConfig.load();
      FogClientCommands.register();
      FogKeybinds.init();
      ReloadListenerRegistry.register(PackType.CLIENT_RESOURCES, new FogResourceReloader());
      ClientTickEvent.CLIENT_LEVEL_POST.register((ClientLevel)world -> FogManager.getInstance().onEndTick(world));
      ClientPlayerEvent.CLIENT_PLAYER_JOIN.register((ClientPlayerJoin)clientPlayerEntity -> {
         FogManager.INSTANCE = new FogManager();
         FogRegistry.resetCaches();
      });
   }
}
