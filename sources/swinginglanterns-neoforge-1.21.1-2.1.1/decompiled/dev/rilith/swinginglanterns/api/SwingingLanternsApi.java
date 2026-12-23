package dev.rilith.swinginglanterns.api;

import dev.rilith.swinginglanterns.registry.AddonActions;
import dev.rilith.swinginglanterns.registry.AddonRegistry;

public final class SwingingLanternsApi {
   public static final String FABRIC_ENTRYPOINT = "swinginglanterns";

   private SwingingLanternsApi() {
   }

   public static int apiVersion() {
      return 1;
   }

   public static void registerAddon(SwingingLanternsAddon addon) {
      AddonRegistry.enqueue(addon);
   }

   public static boolean physicsAvailable() {
      return AddonRegistry.physicsAvailable();
   }

   public static boolean serverActionAvailable(String actionId) {
      return AddonActions.serverOffers(actionId);
   }

   public static boolean requestServerAction(String actionId, long blockPos, int data) {
      return AddonActions.request(actionId, blockPos, data);
   }
}
