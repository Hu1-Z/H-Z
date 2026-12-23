package com.alcatrazescapee.primalwinter.platform;

import com.alcatrazescapee.primalwinter.ForgePrimalWinter;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.VisibleForTesting;

public final class ForgeRegistryInterface<T> implements RegistryInterface<T> {
   @VisibleForTesting
   public final DeferredRegister<T> deferred;

   public ForgeRegistryInterface(Registry<T> registry) {
      this.deferred = DeferredRegister.create(registry.key(), "primalwinter");
   }

   @Override
   public void earlySetup() {
      this.deferred.register(ForgePrimalWinter.EVENT_BUS);
   }

   @Override
   public <V extends T> RegistryHolder<V> register(String name, Supplier<? extends V> factory) {
      return new ForgeRegistryInterface.Holder<>(this.deferred.register(name, factory));
   }

   record Holder<T, V extends T>(DeferredHolder<T, V> obj) implements RegistryHolder<V> {
      @Override
      public V get() {
         return (V)this.obj.value();
      }

      @Override
      public ResourceLocation id() {
         return this.obj.getId();
      }
   }
}
