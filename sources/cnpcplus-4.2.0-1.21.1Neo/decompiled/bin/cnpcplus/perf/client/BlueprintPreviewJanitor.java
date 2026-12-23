package bin.cnpcplus.perf.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT)
public final class BlueprintPreviewJanitor {
   private static final long GRACE_NANOS = 1000000000L;

   private BlueprintPreviewJanitor() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      RenderResourceCaches.tick(Minecraft.getInstance().level);
      if (BlueprintPreviewCache.hasCache()) {
         if (Minecraft.getInstance().level == null) {
            BlueprintPreviewCache.discard();
         } else {
            if (BlueprintPreviewCache.sinceLastDraw() > 1000000000L) {
               BlueprintPreviewCache.discard();
            }
         }
      }
   }
}
