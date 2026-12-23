package net.mehvahdjukaar.supplementaries;

import net.mehvahdjukaar.supplementaries.client.screens.widgets.ISlider;
import net.mehvahdjukaar.supplementaries.platform.SuppClientPlatformStuffImpl;
import net.minecraft.network.chat.Component;

public class SuppClientPlatformStuff {
   public static ISlider createSlider(
      int var0, int var1, int var2, int var3, Component var4, Component var5, double var6, double var8, double var10, double var12, int var14, boolean var15
   ) {
      return SuppClientPlatformStuffImpl.createSlider(var0, var1, var2, var3, var4, var5, var6, var8, var10, var12, var14, var15);
   }

   public static boolean hasFixedAO() {
      return SuppClientPlatformStuffImpl.hasFixedAO();
   }
}
