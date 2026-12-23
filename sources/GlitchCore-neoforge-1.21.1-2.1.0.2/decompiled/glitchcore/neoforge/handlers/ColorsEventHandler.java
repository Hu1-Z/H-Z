package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import glitchcore.event.client.RegisterColorsEvent;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class ColorsEventHandler {
   @SubscribeEvent
   public static void onRegisterBlockColors(Block event) {
      EventManager.fire(new RegisterColorsEvent.Block((x$0, xva$1) -> event.register(x$0, new net.minecraft.world.level.block.Block[]{xva$1})));
   }

   @SubscribeEvent
   public static void onRegisterItemColors(Item event) {
      EventManager.fire(new RegisterColorsEvent.Item((x$0, xva$1) -> event.register(x$0, new ItemLike[]{xva$1})));
   }
}
