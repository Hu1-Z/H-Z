package com.sk89q.worldedit.world.biome;

import com.sk89q.worldedit.registry.Category;
import com.sk89q.worldedit.registry.Keyed;
import com.sk89q.worldedit.registry.NamespacedRegistry;
import java.util.Set;
import java.util.function.Supplier;

public class BiomeCategory extends Category<BiomeType> implements Keyed {
   public static final NamespacedRegistry<BiomeCategory> REGISTRY = new NamespacedRegistry<>("biome tag", true);

   public BiomeCategory(final String id) {
      super(id, Set::of);
   }

   public BiomeCategory(final String id, final Supplier<Set<BiomeType>> contentSupplier) {
      super(id, contentSupplier);
   }
}
