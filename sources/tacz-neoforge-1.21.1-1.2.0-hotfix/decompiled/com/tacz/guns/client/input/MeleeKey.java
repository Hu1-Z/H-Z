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
public class MeleeKey {
   public static final KeyMapping MELEE_KEY = new KeyMapping(
      "key.tacz.melee.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 86, "key.category.tacz"
   );

   public static boolean onMeleeControllerPress(boolean isPress) {
      return isPress && onMeleePress();
   }

   public static boolean onMeleePress() {
      if (!InputExtraCheck.isInGame()) {
         return false;
      }

      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && !player.isSpectator()) {
         IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(player);
         if (!operator.isAim()) {
            operator.melee();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
