package com.railwayteam.railways.registry.neoforge;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public class CRKeysImpl {
   private static final List<KeyMapping> KEYBINDS = new ArrayList<>();

   public static void registerKeyBinding(KeyMapping keyMapping) {
      KEYBINDS.add(keyMapping);
   }

   public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
      for (KeyMapping keyMapping : KEYBINDS) {
         event.register(keyMapping);
      }
   }

   public static int getBoundCode(KeyMapping keyMapping) {
      return keyMapping.getKey().getValue();
   }
}
