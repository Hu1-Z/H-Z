package noppes.npcs.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.world.entity.player.Player;

public class VersionChecker extends Thread {
   @Override
   public void run() {
      String name = "§2CustomNpcs§f";
      String link = "§9§nClick here";
      String text = name + " installed. For more info " + link;

      try {
         Player player = Minecraft.getInstance().player;
      } catch (NoSuchMethodError e) {
         return;
      }

      LocalPlayer var8;
      while ((var8 = Minecraft.getInstance().player) == null) {
         try {
            Thread.sleep(2000L);
         } catch (InterruptedException e) {
            e.printStackTrace();
         }
      }

      MutableComponent message = Component.translatable(text);
      message.setStyle(message.getStyle().withClickEvent(new ClickEvent(Action.OPEN_URL, "http://www.kodevelopment.nl/minecraft/customnpcs/")));
      var8.sendSystemMessage(message);
   }
}
