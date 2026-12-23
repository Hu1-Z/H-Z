package com.raiiiden.doomsday_decoration.registry;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

public final class RegistryEntry<T> implements Supplier<T> {
   private final ResourceLocation id;
   private final Supplier<? extends T> factory;
   private T value;

   RegistryEntry(ResourceLocation id, Supplier<? extends T> factory) {
      this.id = id;
      this.factory = factory;
   }

   public ResourceLocation getId() {
      return this.id;
   }

   @Override
   public T get() {
      if (this.value == null) {
         throw new IllegalStateException("Registry entry " + this.id + " is not registered yet");
      } else {
         return this.value;
      }
   }

   T create() {
      this.value = (T)this.factory.get();
      return this.value;
   }
}
