package bin.cnpcplus.recipe.sync;

import bin.cnpcplus.recipe.id.RecipeIds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.NoppesUtilServer;

public final class RecipeSync {
   private RecipeSync() {
   }

   public static void sendRecipeList(ServerPlayer player, int size) {
      Map<String, Integer> map;
      if (size == 3) {
         map = RecipeIds.INSTANCE.scrollMapGlobal();
      } else {
         map = RecipeIds.INSTANCE.scrollMapAnvil();
      }

      NoppesUtilServer.sendScrollData(player, new HashMap<>(map));
   }
}
