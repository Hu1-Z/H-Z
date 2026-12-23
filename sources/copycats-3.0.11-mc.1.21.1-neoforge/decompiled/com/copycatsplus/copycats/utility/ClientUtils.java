package com.copycatsplus.copycats.utility;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ClientUtils {
   public static boolean sendSystemMessage(String message) {
      if (Minecraft.getInstance().player == null) {
         return false;
      }

      Minecraft.getInstance().player.sendSystemMessage(Component.literal(message));
      return true;
   }
}
