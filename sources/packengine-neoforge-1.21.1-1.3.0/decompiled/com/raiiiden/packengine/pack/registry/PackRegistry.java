package com.raiiiden.packengine.pack.registry;

import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public final class PackRegistry {
   public static final Map<ResourceLocation, ItemDefinition> ITEMS = new HashMap<>();

   private PackRegistry() {
   }

   public static void register(ResourceLocation id, ItemDefinition def) {
      if (ITEMS.containsKey(id)) {
         throw new IllegalStateException("[PackEngine] Duplicate item definition: " + id);
      }

      ITEMS.put(id, def);
   }

   public static ItemDefinition get(ResourceLocation id) {
      return ITEMS.get(id);
   }

   public static Collection<ItemDefinition> all() {
      return Collections.unmodifiableCollection(ITEMS.values());
   }
}
