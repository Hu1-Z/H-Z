package dev.rilith.swinginglanterns.client.util;

public final class MovingBlockDrawRouting {
   public static final String FORGIFIED_RENDERER_API_MOD_ID = "fabric_renderer_api_v1";
   private static volatile boolean redrawnByRendererApi;

   private MovingBlockDrawRouting() {
   }

   public static void markRedrawnByRendererApi() {
      redrawnByRendererApi = true;
   }

   public static boolean isRedrawnByRendererApi() {
      return redrawnByRendererApi;
   }
}
