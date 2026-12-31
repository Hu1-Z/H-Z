package dev.fieldmed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.player.tabs.InventoryTabFactions;
import noppes.npcs.client.gui.player.tabs.InventoryTabQuests;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;

final class Links {
   static void open(String var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         boolean var2 = var0.equals("curios");
         String var3 = var2 ? "curios" : "customnpcs";
         if (!ModList.get().isLoaded(var3)) {
            var1.player.displayClientMessage(Component.literal("Мод " + var3 + " отсутствует"), true);
         } else {
            try {
               if (var2) {
                  Links.Curios.open();
               } else {
                  Links.Npcs.open(var0.equals("quests"));
               }
            } catch (LinkageError var4) {
               var1.player.displayClientMessage(Component.literal("Проверьте совместимость версии " + var3), false);
            }
         }
      }
   }

   private static final class Curios {
      static void open() {
         PacketDistributor.sendToServer(new CPacketOpenCurios(ItemStack.EMPTY), new CustomPacketPayload[0]);
      }
   }

   private static final class Npcs {
      static void open(boolean var0) {
         if (var0) {
            new InventoryTabQuests().onTabClicked();
         } else {
            new InventoryTabFactions().onTabClicked();
         }
      }
   }
}
