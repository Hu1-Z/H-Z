package net.lionarius.skinrestorer.skin.provider;

import it.unimi.dsi.fastutil.Pair;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

public final class SkinProviderRegistry {
   private final Map<String, SkinProviderRegistry.Entry> registry = new HashMap<>();

   public SkinProvider get(String name) {
      SkinProviderRegistry.Entry entry = this.registry.get(name);
      return entry == null ? null : entry.provider;
   }

   public Collection<Pair<String, SkinProvider>> getProviders() {
      return this.registry.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue().provider)).toList();
   }

   public Collection<Pair<String, SkinProvider>> getPublicProviders() {
      return this.registry
         .entrySet()
         .stream()
         .filter(entry -> entry.getValue().isPublic)
         .map(entry -> Pair.of(entry.getKey(), entry.getValue().provider))
         .toList();
   }

   public void register(@NotNull String name, @NotNull SkinProvider provider) {
      this.register(name, provider, true);
   }

   public void register(@NotNull String name, @NotNull SkinProvider provider, boolean isPublic) {
      if (!this.registry.containsKey(name)) {
         this.registry.put(name, new SkinProviderRegistry.Entry(provider, isPublic));
      }
   }

   public void reload() {
      for (Map.Entry<String, SkinProviderRegistry.Entry> entry : this.registry.entrySet()) {
         entry.getValue().provider.reload();
      }
   }

   private record Entry(SkinProvider provider, boolean isPublic) {
   }
}
