package org.admany.taczt.platform.v21;

import com.mojang.logging.LogUtils;

public final class TacztForge {
   public static final String MOD_ID = "taczaccelerated";

   public static void logBenchmark(String message) {
      LogUtils.getLogger().info("[TaCZ:Accel] benchmark result {}", message);
   }
}
