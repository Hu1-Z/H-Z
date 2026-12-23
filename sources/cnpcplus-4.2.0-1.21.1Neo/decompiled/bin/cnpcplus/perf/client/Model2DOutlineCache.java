package bin.cnpcplus.perf.client;

import net.minecraft.resources.ResourceLocation;
import noppes.npcs.shared.client.model.util.Polygon;

public final class Model2DOutlineCache {
   private static final BoundedLru<Model2DOutlineCache.Key, Polygon[]> OUTLINES = new BoundedLru<>(2048);

   private Model2DOutlineCache() {
   }

   public static Polygon[] get(Model2DOutlineCache.Key key) {
      return OUTLINES.get(key);
   }

   public static void put(Model2DOutlineCache.Key key, Polygon[] polygons) {
      if (polygons != null) {
         OUTLINES.put(key, polygons);
      }
   }

   public static void setCapacity(int capacity) {
      OUTLINES.setCapacity(capacity);
   }

   public static void invalidateAll() {
      OUTLINES.clear();
   }

   public record Key(
      ResourceLocation location, int texX, int texY, int width, int height, float textureWidth, float textureHeight, float x1, float x2, float y1, float y2
   ) {
   }
}
