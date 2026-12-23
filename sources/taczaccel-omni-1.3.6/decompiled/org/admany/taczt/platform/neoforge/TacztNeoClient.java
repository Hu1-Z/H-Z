package org.admany.taczt.platform.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.admany.taczt.platform.v21.client.gpu.GpuGunRenderer;

@EventBusSubscriber(modid = "taczaccelerated", value = Dist.CLIENT)
public final class TacztNeoClient {
   @SubscribeEvent
   public static void flush(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         GpuGunRenderer.flush();
      }
   }
}
