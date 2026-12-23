package glitchcore.neoforge.handlers;

import glitchcore.event.EventManager;
import glitchcore.event.RegistryEvent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(bus = Bus.MOD)
public class RegistryEventHandler {
   @SubscribeEvent
   private static void onRegister(RegisterEvent forgeEvent) {
      ResourceKey<? extends Registry<?>> registryKey = forgeEvent.getRegistryKey();
      EventManager.fire(new RegistryEvent(registryKey, (location, value) -> forgeEvent.register(registryKey, location, () -> value)));
   }
}
