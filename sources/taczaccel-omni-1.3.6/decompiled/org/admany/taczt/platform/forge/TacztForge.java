package org.admany.taczt.platform.forge;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod("taczaccelerated")
public final class TacztForge {
   public static final String MOD_ID = "taczaccelerated";
   private static final Logger LOGGER = LogUtils.getLogger();

   public static void logBenchmark(String summary) {
      LOGGER.info("[TaCZ:Accel] benchmark result {}", summary);
   }

   public TacztForge() {
      if (ModList.get().isLoaded("taczexpands")) {
         LOGGER.info(
            "[TaCZ:Accel] Arcana detected. Shared geometry, transform, lookup, and allocation optimizations remain active. Arcana-owned model and attachment rewrites are left untouched."
         );
      } else {
         LOGGER.info("[TaCZ:Accel] Shared geometry, transform, lookup, and allocation optimizations active.");
      }
   }
}
