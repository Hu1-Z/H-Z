package bin.cnpcplus.perf.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class HighlightVersion {
   private static int version;

   private HighlightVersion() {
   }

   public static int current() {
      return version;
   }

   public static void bump() {
      version++;
   }
}
