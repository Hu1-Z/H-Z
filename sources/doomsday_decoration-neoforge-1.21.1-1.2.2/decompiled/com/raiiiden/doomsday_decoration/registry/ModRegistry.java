package com.raiiiden.doomsday_decoration.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class ModRegistry<T> {
   private final ResourceKey<Registry<T>> key;
   private final List<RegistryEntry<? extends T>> entries = new ArrayList<>();

   public ModRegistry(ResourceKey<Registry<T>> key) {
      this.key = key;
   }

   public ResourceKey<Registry<T>> key() {
      return this.key;
   }

   public List<RegistryEntry<? extends T>> entries() {
      return Collections.unmodifiableList(this.entries);
   }

   public <I extends T> RegistryEntry<I> register(String name, Supplier<? extends I> factory) {
      RegistryEntry<I> entry = new RegistryEntry<>(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", name), factory);
      this.entries.add(entry);
      return entry;
   }

   public void registerAll(BiConsumer<ResourceLocation, T> sink) {
      for (RegistryEntry<? extends T> entry : this.entries) {
         sink.accept(entry.getId(), (T)entry.create());
      }
   }
}
