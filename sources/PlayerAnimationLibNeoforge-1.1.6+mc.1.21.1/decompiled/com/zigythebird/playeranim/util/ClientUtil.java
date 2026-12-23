package com.zigythebird.playeranim.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;

public final class ClientUtil {
   public static LocalPlayer getClientPlayer() {
      return Minecraft.getInstance().player;
   }

   public static Level getLevel() {
      return Minecraft.getInstance().level;
   }
}
