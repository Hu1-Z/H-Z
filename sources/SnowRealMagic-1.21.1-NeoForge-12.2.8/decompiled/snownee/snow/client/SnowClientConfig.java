package snownee.snow.client;

import net.minecraft.client.Minecraft;
import snownee.kiwi.config.KiwiConfig;
import snownee.kiwi.config.KiwiConfig.ConfigType;
import snownee.kiwi.config.KiwiConfig.Listen;
import snownee.kiwi.config.KiwiConfig.PerformanceImpact;
import snownee.kiwi.config.KiwiConfig.PerformanceType;

@KiwiConfig(type = ConfigType.CLIENT)
public final class SnowClientConfig {
   @PerformanceImpact(PerformanceType.LOW)
   public static boolean particleThroughLeaves = true;
   @PerformanceImpact(PerformanceType.LOW)
   public static boolean snowVariants = true;

   @Listen("snowVariants")
   public static void toggleSnowVariants(String key) {
      if (Minecraft.getInstance().level != null) {
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }
}
