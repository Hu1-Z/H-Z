package top.cnpcplus.smithing.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import top.cnpcplus.smithing.SmithingMenuAccess;

@EventBusSubscriber(modid = "cnpcplus", bus = Bus.GAME, value = Dist.CLIENT)
public class SmithingClientRegistry {
   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      SmithingClientData.set(List.of());
   }

   @SubscribeEvent
   public static void onRecipesUpdated(RecipesUpdatedEvent event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && player.containerMenu instanceof SmithingMenuAccess menu) {
         menu.cnpcplus$refreshRecipes();
      }
   }
}
