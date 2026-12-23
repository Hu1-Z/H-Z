package com.raiiiden.packengine.client;

import com.raiiiden.packengine.common.item.PackEngineItem;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ViewBob {
   private static final List<Supplier<ItemStack>> SOURCES = new CopyOnWriteArrayList<>();

   private ViewBob() {
   }

   static void addSource(Supplier<ItemStack> source) {
      SOURCES.add(source);
   }

   public static boolean suppressed() {
      Player player = Minecraft.getInstance().player;
      if (player == null) {
         return false;
      }

      if (!still(player.getMainHandItem()) && !still(player.getOffhandItem())) {
         for (Supplier<ItemStack> source : SOURCES) {
            if (still(source.get())) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static boolean still(ItemStack stack) {
      return stack != null && stack.getItem() instanceof PackEngineItem item && !item.getDefinition().viewBobbing();
   }
}
