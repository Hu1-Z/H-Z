package com.copycatsplus.copycats.neoforge;

import com.copycatsplus.copycats.CCKeys;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = "copycats", bus = Bus.MOD, value = Dist.CLIENT)
public class CCKeysImpl {
   public static void register() {
   }

   @SubscribeEvent
   public static void register(RegisterKeyMappingsEvent event) {
      for (CCKeys key : CCKeys.values()) {
         key.keybind = new KeyMapping(key.description, key.key, "Copycats");
         if (key.modifiable) {
            event.register(key.keybind);
         }
      }
   }
}
