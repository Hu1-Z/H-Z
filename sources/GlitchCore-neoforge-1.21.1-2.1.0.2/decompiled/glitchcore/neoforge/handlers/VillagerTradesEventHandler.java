package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import java.util.List;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

@EventBusSubscriber(bus = Bus.GAME)
public class VillagerTradesEventHandler {
   @SubscribeEvent
   public static void onWandererTrades(WandererTradesEvent event) {
      glitchcore.event.village.WandererTradesEvent gcEvent = new glitchcore.event.village.WandererTradesEvent();
      EventManager.fire(gcEvent);
      event.getGenericTrades().addAll(gcEvent.getGenericTrades());
      event.getRareTrades().addAll(gcEvent.getRareTrades());
   }

   @SubscribeEvent
   public static void onVillagerTrades(VillagerTradesEvent event) {
      for (int level = 1; level <= 5; level++) {
         EventManager.fire(new glitchcore.event.village.VillagerTradesEvent(event.getType(), level, (List<ItemListing>)event.getTrades().get(level)));
      }
   }
}
