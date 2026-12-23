package com.railwayteam.railways.util.client.neoforge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientUtilsImpl {
   public static boolean isActiveAndMatches(KeyMapping mapping, Key keyCode) {
      return mapping.isActiveAndMatches(keyCode);
   }
}
