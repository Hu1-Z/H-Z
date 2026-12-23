package fi.dy.masa.litematica.util;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.Minecraft;

public class CompatUtils {
   public static boolean isKeyHeld(Key key) {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key.getValue());
   }
}
