package starlight_lnk.tacz_x_guns_lights_addon;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.api.GunsLightsAPI;
import starlight_lnk.tacz_x_guns_lights_addon.client.ClientConfigRegistration;
import starlight_lnk.tacz_x_guns_lights_addon.core.LightApiBootstrap;
import starlight_lnk.tacz_x_guns_lights_addon.core.LightPositionRegistry;
import starlight_lnk.tacz_x_guns_lights_addon.integration.tacz.BulletLightTracker;
import starlight_lnk.tacz_x_guns_lights_addon.integration.tacz.MuzzleFlashHandler;

@Mod("tacz_x_guns_lights_addon")
public final class TaczXGunsLightsAddon {
   public static final String MOD_ID = "tacz_x_guns_lights_addon";
   private static final String STARLIGHT_MOD_ID = "starlight";
   private static final Logger LOGGER = LogUtils.getLogger();

   public TaczXGunsLightsAddon(IEventBus modEventBus, ModContainer container) {
      Config.register(container);
      if (FMLEnvironment.dist == Dist.CLIENT) {
         NeoForge.EVENT_BUS.register(TaczXGunsLightsAddon.LifecycleHandler.class);
         modEventBus.addListener(event -> onClientSetup(event, container));
         ClientConfigRegistration.register(container);
      }

      LOGGER.info("[{}] initialized (dist={})", "tacz_x_guns_lights_addon", FMLEnvironment.dist);
   }

   private static void onClientSetup(FMLClientSetupEvent event, ModContainer container) {
      event.enqueueWork(() -> {
         if (!LightApiBootstrap.isInitialized()) {
            LightApiBootstrap.init();
            LOGGER.info("[{}] GunsLightsAPI ready: {}", "tacz_x_guns_lights_addon", GunsLightsAPI.isReady());
         }
      });
      warnIfStarlightPresent();
      LOGGER.info("[{}] client setup complete", "tacz_x_guns_lights_addon");
   }

   private static void warnIfStarlightPresent() {
      if (ModList.get().isLoaded("starlight")) {
         String message = Component.translatable("message.tacz_x_guns_lights_addon.starlight_incompatible").getString();
         LOGGER.warn("[{}] {}", "tacz_x_guns_lights_addon", message);
      }
   }

   public static final class LifecycleHandler {
      private LifecycleHandler() {
      }

      @SubscribeEvent
      public static void onLevelUnload(Unload event) {
         if (event.getLevel().isClientSide()) {
            wipeAll("level unload");
         }
      }

      @SubscribeEvent
      public static void onClientLoggingOut(LoggingOut event) {
         wipeAll("client logout");
      }

      private static void wipeAll(String reason) {
         if (GunsLightsAPI.isReady()) {
            GunsLightsAPI.clear();
         }

         MuzzleFlashHandler.clearAll();
         BulletLightTracker.clearAll();
         LightPositionRegistry.clear();
         TaczXGunsLightsAddon.LOGGER.debug("[{}] state wiped ({})", "tacz_x_guns_lights_addon", reason);
      }
   }
}
