package starlight_lnk.tacz_x_guns_lights_addon.core;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.Config;
import starlight_lnk.tacz_x_guns_lights_addon.internal.LightManager;

@EventBusSubscriber(modid = "tacz_x_guns_lights_addon", value = Dist.CLIENT)
public final class ClientTickHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int DEBUG_STATS_INTERVAL_TICKS = 200;
   private static int statsCounter = 0;

   private ClientTickHandler() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      LightManager.get().tick();
      if ((Boolean)Config.DEBUG_LOG_STATS.get() && ++statsCounter >= 200) {
         statsCounter = 0;
         LOGGER.info(
            "[GunLights] stats: activeSources={} registryEntries={}",
            LightManager.get().activeCount(),
            LightPositionRegistry.permanentCount() + LightPositionRegistry.sparkCount()
         );
      }
   }
}
