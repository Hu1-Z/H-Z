package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.CCCompatImpl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CCCompat {
   public static void setup() {
      CCCompatImpl.setup();
   }

   public static void init() {
      CCCompatImpl.init();
   }

   public static boolean isPrintedBook(Item var0) {
      return CCCompatImpl.isPrintedBook(var0);
   }

   public static int getPages(ItemStack var0) {
      return CCCompatImpl.getPages(var0);
   }

   public static String[] getText(ItemStack var0) {
      return CCCompatImpl.getText(var0);
   }
}
