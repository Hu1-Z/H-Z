package snownee.kiwi;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.lang3.ClassUtils;

public class RegistryLookup {
   public final Map<Class<?>, ResourceKey<? extends Registry<?>>> registries = Maps.newConcurrentMap();
   public final Cache<Class<?>, Optional<ResourceKey<? extends Registry<?>>>> cache = CacheBuilder.newBuilder().build();

   public ResourceKey<? extends Registry<?>> findRegistry(Object o) {
      try {
         return (ResourceKey<? extends Registry<?>>)((Optional)this.cache.get(o.getClass(), () -> {
            for (Class<?> clazz = o.getClass(); clazz != Object.class; clazz = clazz.getSuperclass()) {
               ResourceKey<? extends Registry<?>> registry = this.registries.get(clazz);
               if (registry != null) {
                  return Optional.of(registry);
               }
            }

            for (Class<?> clazz : ClassUtils.getAllInterfaces(o.getClass())) {
               ResourceKey<? extends Registry<?>> registry = this.registries.get(clazz);
               if (registry != null) {
                  return Optional.of(registry);
               }
            }

            return Optional.empty();
         })).orElse(null);
      } catch (ExecutionException e) {
         return null;
      }
   }
}
