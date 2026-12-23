package bin.cnpcplus.perf;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;

public final class ResourceLocationCache {
   private static final int MAX_ENTRIES = 4096;
   private static final Map<String, ResourceLocation> CACHE = new ConcurrentHashMap<>(64);

   private ResourceLocationCache() {
   }

   public static ResourceLocation get(String raw) {
      if (raw != null && !raw.isEmpty()) {
         ResourceLocation cached = CACHE.get(raw);
         if (cached != null) {
            return cached;
         }

         ResourceLocation created = ResourceLocation.parse(raw);
         if (CACHE.size() < 4096) {
            CACHE.put(raw, created);
         }

         return created;
      } else {
         return null;
      }
   }

   public static ResourceLocation getOrNull(String raw) {
      if (raw != null && !raw.isEmpty()) {
         ResourceLocation cached = CACHE.get(raw);
         if (cached != null) {
            return cached;
         }

         ResourceLocation created = ResourceLocation.tryParse(raw);
         if (created != null && CACHE.size() < 4096) {
            CACHE.put(raw, created);
         }

         return created;
      } else {
         return null;
      }
   }
}
