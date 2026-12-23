package team.creative.ambientsounds.condition;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

class BiomeMatchCache {
   private static final int MAX_LOCATIONS_PER_PATTERN = 256;
   private static final ThreadLocal<Map<Pattern, Map<ResourceLocation, Boolean>>> CACHE = ThreadLocal.withInitial(WeakHashMap::new);

   static boolean matches(Pattern pattern, ResourceLocation location) {
      Map<Pattern, Map<ResourceLocation, Boolean>> patterns = CACHE.get();
      Map<ResourceLocation, Boolean> locations = patterns.get(pattern);
      if (locations == null) {
         locations = new HashMap<>();
         patterns.put(pattern, locations);
      }

      Boolean result = locations.get(location);
      if (result != null) {
         return result;
      }

      boolean matches = pattern.matcher(location.toString()).matches();
      if (locations.size() < 256) {
         locations.put(location, matches);
      }

      return matches;
   }
}
