package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import glitchcore.event.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;

@EventBusSubscriber(bus = Bus.GAME)
public class InteractionEventHandler {
   @SubscribeEvent
   public static void onRightClickBlock(RightClickBlock event) {
      PlayerInteractEvent.UseBlock gcEvent = new PlayerInteractEvent.UseBlock(event.getEntity(), event.getHand(), event.getHitVec());
      EventManager.fire(gcEvent);
      if (gcEvent.isCancelled()) {
         event.setCancellationResult(gcEvent.getCancelResult().getResult());
         event.setCanceled(true);
      }
   }
}
