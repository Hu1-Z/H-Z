package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@OnlyIn(Dist.CLIENT)
public class RefitKey {
   public static final KeyMapping REFIT_KEY = new KeyMapping(
      "key.tacz.refit.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 90, "key.category.tacz"
   );

   public static void onRefitPress() {
      if (InputExtraCheck.isInGame()) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         if (player != null && !player.isSpectator() && IGun.mainHandHoldGun(player)) {
            if (!IClientPlayerGunOperator.fromLocalPlayer(player).isCharging()) {
               IGun iGun = IGun.getIGunOrNull(player.getMainHandItem());
               if (iGun == null || !iGun.hasAttachmentLock(player.getMainHandItem())) {
                  mc.setScreen(new GunRefitScreen());
               }
            }
         }
      }
   }
}
