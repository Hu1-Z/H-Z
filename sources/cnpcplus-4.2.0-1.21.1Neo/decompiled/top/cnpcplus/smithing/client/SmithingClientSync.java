package top.cnpcplus.smithing.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import top.cnpcplus.client.gui.SubGuiQuestSettings;
import top.cnpcplus.smithing.SmithingRecipeData;

public final class SmithingClientSync {
   private SmithingClientSync() {
   }

   public static void accept(List<SmithingRecipeData> data) {
      SmithingClientData.set(data);
      SubGuiQuestSettings.refreshCraftRecipes();
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen instanceof GuiNpcSmithingRecipes gui) {
         gui.refreshFromServer();
      }
   }
}
