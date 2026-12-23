package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import glitchcore.event.TickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Pre;

@EventBusSubscriber(bus = Bus.GAME)
public class TickEventHandler {
   @SubscribeEvent
   public static void onLevelTick(Pre event) {
      EventManager.fire(new TickEvent.Level(TickEvent.Phase.START, event.getLevel()));
   }

   @SubscribeEvent
   public static void onLevelTick(Post event) {
      EventManager.fire(new TickEvent.Level(TickEvent.Phase.END, event.getLevel()));
   }
}
