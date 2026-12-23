package fi.dy.masa.malilib.util;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public class InputUtils {
   public static int getMouseX() {
      Minecraft mc = Minecraft.getInstance();
      Window window = mc.getWindow();
      return (int)(mc.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
   }

   public static int getMouseY() {
      Minecraft mc = Minecraft.getInstance();
      Window window = mc.getWindow();
      return (int)(mc.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
   }
}
