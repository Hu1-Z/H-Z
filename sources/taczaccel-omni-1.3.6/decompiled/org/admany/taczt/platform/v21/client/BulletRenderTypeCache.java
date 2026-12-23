package org.admany.taczt.platform.v21.client;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class BulletRenderTypeCache {
   private static final int MAX_ENTRIES = 64;
   private static final Map<BulletRenderTypeCache.Key, RenderType> TRACER_TYPES = new LinkedHashMap<BulletRenderTypeCache.Key, RenderType>(16, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<BulletRenderTypeCache.Key, RenderType> eldest) {
         return this.size() > 64;
      }
   };

   private BulletRenderTypeCache() {
   }

   public static RenderType tracerEnergySwirl(ResourceLocation texture, float uOffset, float vOffset) {
      BulletRenderTypeCache.Key key = new BulletRenderTypeCache.Key(texture, Float.floatToIntBits(uOffset), Float.floatToIntBits(vOffset));
      synchronized (TRACER_TYPES) {
         RenderType cached = TRACER_TYPES.get(key);
         if (cached != null) {
            return cached;
         }

         RenderType created = RenderType.energySwirl(texture, uOffset, vOffset);
         TRACER_TYPES.put(key, created);
         return created;
      }
   }

   public static void clear() {
      synchronized (TRACER_TYPES) {
         TRACER_TYPES.clear();
      }
   }

   private record Key(ResourceLocation texture, int uOffset, int vOffset) {
   }
}
