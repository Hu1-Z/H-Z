package bin.cnpcplus.perf.client;

import bin.cnpcplus.config.CnpcPlusConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;

@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT, bus = Bus.MOD)
public final class PerfConfigBridge {
   private PerfConfigBridge() {
   }

   @SubscribeEvent
   public static void onLoad(Loading event) {
      if (isOurs(event)) {
         apply();
      }
   }

   @SubscribeEvent
   public static void onReload(Reloading event) {
      if (isOurs(event)) {
         apply();
      }
   }

   private static boolean isOurs(ModConfigEvent event) {
      return event.getConfig().getSpec() == CnpcPlusConfig.SPEC;
   }

   private static void apply() {
      ShadowRadiusLimit.setMax(((Double)CnpcPlusConfig.SHADOW_RADIUS_MAX.get()).floatValue());
      RenderResourceCaches.outlineCacheEnabled = (Boolean)CnpcPlusConfig.OUTLINE_CACHE_ENABLED.get();
      RenderResourceCaches.outlineCapacity = (Integer)CnpcPlusConfig.OUTLINE_CACHE_ENTRIES.get();
      RenderResourceCaches.blueprintCacheEnabled = (Boolean)CnpcPlusConfig.BLUEPRINT_CACHE_ENABLED.get();
      RenderResourceCaches.blueprintBudgetNanos = (long)((Double)CnpcPlusConfig.BLUEPRINT_BUDGET_MILLIS.get() * 1000000.0);
      RenderResourceCaches.blueprintMaxBlocks = (Integer)CnpcPlusConfig.BLUEPRINT_MAX_BLOCKS_PER_FRAME.get();
      RenderResourceCaches.requestReset();
   }
}
