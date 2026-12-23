package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@OnlyIn(Dist.CLIENT)
public class UnloadKey {
   public static final KeyMapping UNLOAD_KEY = new KeyMapping(
      "key.tacz.unload.desc", KeyConflictContext.IN_GAME, KeyModifier.ALT, Type.KEYSYM, 82, "key.category.tacz"
   );

   public static void onUnloadPress() {
      if (InputExtraCheck.isInGame()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && player.isAlive() && !player.isSpectator()) {
            IClientPlayerGunOperator.fromLocalPlayer(player).unloadAmmo();
         }
      }
   }
}
