package bin.cnpcplus.perf.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.apache.logging.log4j.LogManager;

@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT, bus = Bus.MOD)
public final class RenderResourceCaches {
   private static final WeakInvalidationRegistry MODELS = new WeakInvalidationRegistry();
   private static final AtomicBoolean RESET = new AtomicBoolean();
   private static Object world;
   public static volatile boolean outlineCacheEnabled = true;
   public static volatile boolean blueprintCacheEnabled = true;
   public static volatile int outlineCapacity = 2048;
   public static volatile int blueprintMaxBlocks = 2048;
   public static volatile long blueprintBudgetNanos = 2000000L;

   private RenderResourceCaches() {
   }

   public static void register(WeakInvalidationRegistry.Resettable model) {
      MODELS.register(model);
   }

   public static void requestReset() {
      RESET.set(true);
   }

   @SubscribeEvent
   public static void registerReload(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener((ResourceManagerReloadListener)manager -> {
         requestReset();
         flushReset();
      });
   }

   public static void tick(Object currentWorld) {
      if (world != currentWorld) {
         world = currentWorld;
         requestReset();
      }

      flushReset();
   }

   public static void flushReset() {
      if (RenderSystem.isOnRenderThreadOrInit()) {
         if (RESET.getAndSet(false)) {
            Model2DOutlineCache.setCapacity(outlineCapacity);
            Model2DOutlineCache.invalidateAll();
            BlueprintPreviewCache.discard();
            FontWidthCache.clear();

            try {
               MODELS.resetAll();
            } catch (RuntimeException e) {
               LogManager.getLogger("CNPCOptimization").error("Reset render cache failed", e);
            }
         }
      }
   }
}
