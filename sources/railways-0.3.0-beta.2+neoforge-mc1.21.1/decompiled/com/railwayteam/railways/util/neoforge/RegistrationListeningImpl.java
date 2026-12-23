package com.railwayteam.railways.util.neoforge;

import com.railwayteam.railways.util.RegistrationListening;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

@EventBusSubscriber(bus = Bus.MOD)
public class RegistrationListeningImpl {
   private static final Set<RegistrationListening.Listener<?>> listeners = new HashSet<>();

   public static <T> void addListener(RegistrationListening.Listener<T> listener) {
      listeners.add(listener);
   }

   @SubscribeEvent
   public static void afterRegistration(InterModEnqueueEvent event) {
      event.enqueueWork(() -> listeners.forEach(RegistrationListeningImpl::handle));
   }

   private static <T> void handle(RegistrationListening.Listener<T> listener) {
      ResourceLocation id = listener.id();
      T obj = (T)listener.registry().get(id);
      if (obj != null) {
         listener.onRegister(obj);
      }
   }
}
