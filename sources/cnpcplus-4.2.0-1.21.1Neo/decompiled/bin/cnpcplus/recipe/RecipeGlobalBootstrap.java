package bin.cnpcplus.recipe;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.recipe.services.RecipeServices;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import noppes.npcs.controllers.RecipeController;

public final class RecipeGlobalBootstrap {
   private RecipeGlobalBootstrap() {
   }

   @SubscribeEvent
   public static void onServerStarting(ServerStartingEvent event) {
      reinject("ServerStarting");
   }

   @SubscribeEvent
   public static void onServerStarted(ServerStartedEvent event) {
      reinject("ServerStarted");
   }

   private static void reinject(String phase) {
      if (RecipeController.instance != null) {
         try {
            RecipeServices.reloadGlobalIntoRecipeManager(RecipeController.instance);
         } catch (Throwable t) {
            CnpcPlus.LOGGER.error("[RecipeGlobalBootstrap] {} failed", phase, t);
         }
      }
   }
}
