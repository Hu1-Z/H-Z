package top.cnpcplus.anvil.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import top.cnpcplus.anvil.AnvilRecipeData;
import top.cnpcplus.client.gui.SubGuiQuestSettings;

public final class AnvilClientSync {
   private AnvilClientSync() {
   }

   public static void accept(List<AnvilRecipeData> data) {
      AnvilClientData.set(data);
      SubGuiQuestSettings.refreshCraftRecipes();
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen instanceof GuiNpcAnvilRecipes gui) {
         gui.refreshFromServer();
      }
   }
}
