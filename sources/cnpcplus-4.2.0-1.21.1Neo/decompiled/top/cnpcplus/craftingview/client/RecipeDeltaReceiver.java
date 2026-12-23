package top.cnpcplus.craftingview.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import top.cnpcplus.client.gui.SubGuiQuestSettings;
import top.cnpcplus.craftingview.RecipeDeltaPacket;
import top.cnpcplus.craftingview.RecipeIndexUpdates;

public final class RecipeDeltaReceiver {
   private RecipeDeltaReceiver() {
   }

   public static void accept(RecipeDeltaPacket packet) {
      ClientPacketListener connection = Minecraft.getInstance().getConnection();
      if (connection != null) {
         RecipeIndexUpdates.replace(connection.getRecipeManager(), packet.id(), packet.recipe());
      }

      SubGuiQuestSettings.refreshCraftRecipes();
   }
}
