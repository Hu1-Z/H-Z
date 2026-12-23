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
public class InspectKey {
   public static final KeyMapping INSPECT_KEY = new KeyMapping(
      "key.tacz.inspect.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 72, "key.category.tacz"
   );

   public static boolean onInspectPress() {
      if (InputExtraCheck.isInGame()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && !player.isSpectator()) {
            IClientPlayerGunOperator.fromLocalPlayer(player).inspect();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean onInspectControllerPress(boolean isPress) {
      return isPress && onInspectPress();
   }
}
