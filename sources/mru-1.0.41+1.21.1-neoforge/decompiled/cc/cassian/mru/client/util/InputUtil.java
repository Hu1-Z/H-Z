package cc.cassian.mru.client.util;

import net.minecraft.client.gui.screens.Screen;

public class InputUtil {
   public static boolean hasShiftDown() {
      return Screen.hasShiftDown();
   }

   public static boolean hasControlDown() {
      return Screen.hasControlDown();
   }

   public static boolean hasAltDown() {
      return Screen.hasAltDown();
   }
}
