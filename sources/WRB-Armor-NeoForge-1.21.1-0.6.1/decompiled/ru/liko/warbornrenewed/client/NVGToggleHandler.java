package ru.liko.warbornrenewed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.network.NVGTogglePacket;
import ru.liko.warbornrenewed.network.NetworkHandler;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "warbornrenewed", value = Dist.CLIENT)
public class NVGToggleHandler {
   @SubscribeEvent
   public static void onKeyInput(Key event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         if (KeyBindings.NVG_TOGGLE.consumeClick()) {
            handleVisionToggle(player);
         }
      }
   }

   private static void handleVisionToggle(Player player) {
      ItemStack helmet = player.getInventory().getArmor(3);
      if (!helmet.isEmpty() && helmet.getItem() instanceof WarbornArmorItem armorItem) {
         boolean var7 = armorItem.hasVisionCapability("nvg");
         boolean supportsThermal = armorItem.hasVisionCapability("thermal");
         if (var7 || supportsThermal) {
            boolean currentState = WarbornArmorItem.isNVGDown(helmet);
            boolean newState = !currentState;
            WarbornArmorItem.setNVGDown(helmet, newState);
            NetworkHandler.sendToServer(new NVGTogglePacket(newState));
         }
      }
   }
}
