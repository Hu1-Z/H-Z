package top.cnpcplus.drop.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import top.cnpcplus.client.gui.SubGuiQuestSettings;
import top.cnpcplus.drop.DropRecipeData;

public final class DropClientSync {
   private DropClientSync() {
   }

   public static void accept(List<DropRecipeData> data) {
      DropClientData.set(data);
      SubGuiQuestSettings.refreshCraftRecipes();
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen instanceof GuiDropRecipes gui) {
         gui.refreshFromServer();
      }
   }
}
