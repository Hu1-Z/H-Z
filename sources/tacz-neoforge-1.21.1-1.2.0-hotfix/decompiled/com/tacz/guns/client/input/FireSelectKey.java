package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@OnlyIn(Dist.CLIENT)
public class FireSelectKey {
   public static final KeyMapping FIRE_SELECT_KEY = new KeyMapping(
      "key.tacz.fire_select.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 71, "key.category.tacz"
   );

   public static boolean onFireSelectControllerPress(boolean isPress) {
      return isPress && onFireSelectPress();
   }

   public static boolean onFireSelectPress() {
      if (!InputExtraCheck.isInGame()) {
         return false;
      } else {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null || player.isSpectator()) {
            return false;
         } else if (IGun.mainHandHoldGun(player)) {
            IClientPlayerGunOperator.fromLocalPlayer(player).fireSelect();
            return true;
         } else {
            return false;
         }
      }
   }
}
