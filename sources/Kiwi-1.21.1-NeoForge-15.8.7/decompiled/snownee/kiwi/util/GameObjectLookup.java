package snownee.kiwi.util;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import snownee.kiwi.KiwiGO;
import snownee.kiwi.KiwiModule;
import snownee.kiwi.KiwiModules;

public interface GameObjectLookup {
   static <T> Stream<T> all(ResourceKey<Registry<T>> registryKey, String modId) {
      return allHolders(registryKey, modId).map(Holder::value);
   }

   static <T> Stream<Reference<T>> allHolders(ResourceKey<Registry<T>> registryKey, String modId) {
      Registry<T> registry = Objects.requireNonNull((Registry<T>)BuiltInRegistries.REGISTRY.get(registryKey.location()));
      return registry.holders().filter($ -> $.key().location().getNamespace().equals(modId));
   }

   static <T> Stream<GameObjectLookup.OptionalEntry<T>> fromModules(ResourceKey<Registry<T>> registryKey, String... ids) {
      return Stream.of(ids)
         .<ResourceLocation>map(ResourceLocation::parse)
         .map(KiwiModules::get)
         .mapMulti(
            ($, consumer) -> {
               boolean optional = $.module.getClass().getDeclaredAnnotation(KiwiModule.Optional.class) != null;
               $.getRegistryEntries(registryKey)
                  .map($$ -> new GameObjectLookup.OptionalEntry((KiwiGO<T>)$$, optional))
                  .forEach((Consumer<? super GameObjectLookup.OptionalEntry>)consumer);
            }
         );
   }

   record OptionalEntry<T>(KiwiGO<T> holder, boolean optional) {
   }
}
