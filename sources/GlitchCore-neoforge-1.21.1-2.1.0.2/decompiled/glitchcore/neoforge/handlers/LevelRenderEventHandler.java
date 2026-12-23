package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import glitchcore.event.client.LevelRenderEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.GAME)
public class LevelRenderEventHandler {
   @SubscribeEvent
   public static void onRender(RenderLevelStageEvent event) {
      if (event.getStage().equals(Stage.AFTER_PARTICLES)) {
         fireStage(LevelRenderEvent.Stage.AFTER_PARTICLES, event);
      }
   }

   private static void fireStage(LevelRenderEvent.Stage stage, RenderLevelStageEvent event) {
      EventManager.fire(
         new LevelRenderEvent(
            stage,
            event.getLevelRenderer(),
            event.getPoseStack(),
            event.getProjectionMatrix(),
            event.getRenderTick(),
            event.getPartialTick(),
            event.getCamera(),
            event.getFrustum()
         )
      );
   }
}
