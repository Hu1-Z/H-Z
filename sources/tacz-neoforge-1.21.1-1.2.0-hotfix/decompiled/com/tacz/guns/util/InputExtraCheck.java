package com.tacz.guns.util;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class InputExtraCheck {
   public static boolean isInGame() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getOverlay() != null) {
         return false;
      } else if (mc.screen != null) {
         return false;
      } else {
         return !mc.mouseHandler.isMouseGrabbed() ? false : mc.isWindowActive();
      }
   }
}
