package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(bus = Bus.GAME)
public class RegisterCommandsEventHandler {
   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      EventManager.fire(new glitchcore.event.server.RegisterCommandsEvent(event.getDispatcher(), event.getCommandSelection(), event.getBuildContext()));
   }
}
