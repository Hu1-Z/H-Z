package xaero.map.gui.util;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import xaero.lib.client.controls.util.KeyMappingUtils;

public class GuiUtils {
   public static Component getBoundKeyComponent(String keyName) {
      return Component.literal(keyName).withStyle(ChatFormatting.DARK_GREEN);
   }

   public static Component getBoundKeyComponent(KeyMapping keyMapping) {
      return getBoundKeyComponent(KeyMappingUtils.getKeyName(keyMapping));
   }
}
