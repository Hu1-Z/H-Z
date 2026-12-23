package com.railwayteam.railways.neoforge.datagen;

import com.simibubi.create.api.registry.CreateRegistries;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

public class RailwaysGeneratedEntriesProvider extends DatapackBuiltinEntriesProvider {
   private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
      .add(CreateRegistries.POTATO_PROJECTILE_TYPE, RailwaysPotatoProjectileTypes::bootstrap);

   public RailwaysGeneratedEntriesProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, BUILDER, Set.of("railways"));
   }

   public String getName() {
      return "Railways' Generated Registry Entries";
   }
}
