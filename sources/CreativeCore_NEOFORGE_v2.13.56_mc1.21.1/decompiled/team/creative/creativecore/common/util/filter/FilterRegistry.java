package team.creative.creativecore.common.util.filter;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import team.creative.creativecore.common.util.CompoundSerializer;
import team.creative.creativecore.common.util.registry.NamedTypeRegistry;
import team.creative.creativecore.common.util.registry.exception.RegistryException;

public class FilterRegistry<T extends CompoundSerializer> {
   private final NamedTypeRegistry<T> REGISTRY = new NamedTypeRegistry<T>().addConstructorPattern(CompoundTag.class);
   private final Map<String, T> STATIC_ENTRIES = new Object2ObjectArrayMap();

   public <F extends T> void register(String id, Class<F> clazz, Function<CompoundTag, F> factory) {
      this.REGISTRY.register(id, clazz);
   }

   public <F extends T> void registerStatic(String id, Class<F> clazz, F entry) {
      this.REGISTRY.register(id, clazz);
      this.STATIC_ENTRIES.put(id, (T)entry);
   }

   public String getId(T filter) throws RegistryException {
      return this.REGISTRY.getId(filter);
   }

   public T read(CompoundTag tag) throws RegistryException {
      String id = tag.getString("t");
      T entry = this.STATIC_ENTRIES.get(id);
      return entry != null ? entry : this.REGISTRY.create(id, tag);
   }
}
