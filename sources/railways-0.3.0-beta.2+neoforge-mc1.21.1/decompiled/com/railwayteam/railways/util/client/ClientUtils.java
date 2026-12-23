package com.railwayteam.railways.util.client;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.railwayteam.railways.util.client.neoforge.ClientUtilsImpl;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientUtils {
   public static boolean isActiveAndMatches(KeyMapping mapping, Key keyCode) {
      return ClientUtilsImpl.isActiveAndMatches(mapping, keyCode);
   }
}
