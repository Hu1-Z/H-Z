package com.concorddeco.platform;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Registrar<T> {
   private final DeferredRegister<T> register;

   private Registrar(ResourceKey<? extends Registry<T>> registry) {
      this.register = DeferredRegister.create(registry, "concord_deco");
   }

   public static <T> Registrar<T> of(ResourceKey<? extends Registry<T>> registry) {
      return new Registrar<>(registry);
   }

   public <I extends T> Reg<I> register(String name, Supplier<? extends I> factory) {
      DeferredHolder<T, ? extends I> holder = this.register.register(name, factory);
      return new Reg<>(holder.getId(), holder);
   }

   public void attach(IEventBus modEventBus) {
      this.register.register(modEventBus);
   }
}
