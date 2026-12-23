package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.BlockEntityRendererEvent;
import net.mehvahdjukaar.supplementaries.integration.platform.QuarkClientCompatImpl;

public class QuarkClientCompat {
   public static void initClient() {
      QuarkClientCompatImpl.initClient();
   }

   public static void registerEntityRenderers(BlockEntityRendererEvent var0) {
      QuarkClientCompatImpl.registerEntityRenderers(var0);
   }

   public static void setupClient() {
      QuarkClientCompatImpl.setupClient();
   }

   public static boolean canRenderBlackboardTooltip() {
      return QuarkClientCompatImpl.canRenderBlackboardTooltip();
   }

   public static boolean canRenderQuarkTooltip() {
      return QuarkClientCompatImpl.canRenderQuarkTooltip();
   }
}
