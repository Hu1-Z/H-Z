package bin.cnpcplus.perf.client;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;

public final class FontWidthCache {
   private static final int MAX_ENTRIES = 4096;
   private static final Map<FormattedText, Integer> CACHE = new WeakHashMap<>(64);

   private FontWidthCache() {
   }

   public static int width(Font font, FormattedText text) {
      Integer cached = CACHE.get(text);
      if (cached != null) {
         return cached;
      }

      int computed = font.width(text);
      if (CACHE.size() >= 4096) {
         CACHE.clear();
      }

      CACHE.put(text, computed);
      return computed;
   }

   public static void clear() {
      CACHE.clear();
   }
}
