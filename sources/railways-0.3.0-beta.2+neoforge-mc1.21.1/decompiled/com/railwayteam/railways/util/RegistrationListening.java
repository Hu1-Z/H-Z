package com.railwayteam.railways.util;

import com.railwayteam.railways.util.neoforge.RegistrationListeningImpl;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public class RegistrationListening {
   public static <T> void whenRegistered(Registry<T> registry, ResourceLocation id, Consumer<T> consumer) {
      addListener(new RegistrationListening.Listener<>(registry, id, consumer));
   }

   public static <T> void whenBothRegistered(Registry<T> registry, ResourceLocation id1, ResourceLocation id2, BiConsumer<T, T> consumer) {
      whenBothRegistered(registry, id1, registry, id2, consumer);
   }

   public static <T, U> void whenBothRegistered(
      Registry<T> registry1, ResourceLocation id1, Registry<U> registry2, ResourceLocation id2, BiConsumer<T, U> consumer
   ) {
      RegistrationListening.DualListener<T, U> dual = new RegistrationListening.DualListener<>(registry1, id1, registry2, id2, consumer);
      addListener(dual.listener1);
      addListener(dual.listener2);
   }

   public static <T> void addListener(RegistrationListening.Listener<T> listener) {
      RegistrationListeningImpl.addListener(listener);
   }

   public static class DualListener<T, U> {
      public final RegistrationListening.Listener<T> listener1;
      public final RegistrationListening.Listener<U> listener2;
      private final BiConsumer<T, U> consumer;
      private T first;
      private U second;

      public DualListener(Registry<T> registry1, ResourceLocation id1, Registry<U> registry2, ResourceLocation id2, BiConsumer<T, U> consumer) {
         this.consumer = consumer;
         this.listener1 = new RegistrationListening.Listener<>(registry1, id1, this::firstRegistered);
         this.listener2 = new RegistrationListening.Listener<>(registry2, id2, this::secondRegistered);
      }

      private void firstRegistered(T first) {
         this.first = first;
         if (this.second != null) {
            this.bothRegistered();
         }
      }

      private void secondRegistered(U second) {
         this.second = second;
         if (this.first != null) {
            this.bothRegistered();
         }
      }

      private void bothRegistered() {
         this.consumer.accept(this.first, this.second);
      }
   }

   public record Listener<T>(Registry<T> registry, ResourceLocation id, Consumer<T> consumer) {
      public void onRegister(T obj) {
         this.consumer.accept(obj);
      }
   }
}
