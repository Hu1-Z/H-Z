package net.luckystudio.cozyhome.registry;

import java.util.List;
import java.util.function.Supplier;
import net.luckystudio.cozyhome.CozyHome;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class ModRegistries {
   private ModRegistries() {
   }

   public static <T> T queue(List<ModRegistries.Entry<T>> entries, String name, T value) {
      entries.add(new ModRegistries.Entry<>(name, value));
      return value;
   }

   public static <T> ModRegistries.LazyEntry<T> queueLazy(List<ModRegistries.LazyEntry<T>> entries, String name, Supplier<? extends T> supplier) {
      ModRegistries.LazyEntry<T> entry = new ModRegistries.LazyEntry<>(name, supplier);
      entries.add(entry);
      return entry;
   }

   public static <T> void registerAll(RegisterEvent event, ResourceKey<? extends Registry<T>> registryKey, List<ModRegistries.Entry<T>> entries) {
      event.register(registryKey, helper -> {
         for (ModRegistries.Entry<T> entry : entries) {
            helper.register(CozyHome.id(entry.name()), entry.value());
         }
      });
   }

   public static <T> void registerAllLazy(RegisterEvent event, ResourceKey<? extends Registry<T>> registryKey, List<ModRegistries.LazyEntry<T>> entries) {
      event.register(registryKey, helper -> {
         for (ModRegistries.LazyEntry<T> entry : entries) {
            helper.register(CozyHome.id(entry.name()), entry.value());
         }
      });
   }

   public record Entry<T>(String name, T value) {
   }

   public static final class LazyEntry<T> {
      private final String name;
      private final Supplier<? extends T> supplier;
      private T value;

      public LazyEntry(String name, Supplier<? extends T> supplier) {
         this.name = name;
         this.supplier = supplier;
      }

      public String name() {
         return this.name;
      }

      public T value() {
         if (this.value == null) {
            this.value = (T)this.supplier.get();
         }

         return this.value;
      }
   }
}
