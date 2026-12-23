package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.client.KeyConfig;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@EventBusSubscriber(Dist.CLIENT)
public class AimKey {
   public static final KeyMapping AIM_KEY = new KeyMapping(
      "key.tacz.aim.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.MOUSE, 1, "key.category.tacz"
   );
   private static boolean controllerAimDown;

   public static boolean onAimPress() {
      return onAimInput(true);
   }

   @SubscribeEvent
   public static void onAimHoldingPreInput(Post event) {
      if ((Boolean)KeyConfig.HOLD_TO_AIM.get()) {
         onAimInput(false);
      }
   }

   public static boolean onAimControllerPress(boolean isPress) {
      controllerAimDown = isPress;
      return onAimInput(isPress);
   }

   public static void setControllerAimDown(boolean isDown) {
      controllerAimDown = isDown;
   }

   private static boolean onAimInput(boolean isPress) {
      if (!InputExtraCheck.isInGame()) {
         return false;
      } else {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null || player.isSpectator()) {
            return false;
         } else if (!(player instanceof IClientPlayerGunOperator operator)) {
            return false;
         } else {
            if (!IGun.mainHandHoldGun(player)) {
               return false;
            }

            boolean holdToAim = (Boolean)KeyConfig.HOLD_TO_AIM.get();
            if (!isPress && !holdToAim) {
               return false;
            }

            boolean aim = holdToAim ? AIM_KEY.isDown() || controllerAimDown : !operator.isAim();
            if (operator.isAim() != aim) {
               operator.aim(aim);
            }

            return true;
         }
      }
   }

   @SubscribeEvent
   public static void cancelAim(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!InputExtraCheck.isInGame()) {
         controllerAimDown = false;
      }

      LocalPlayer player = mc.player;
      if (player instanceof IClientPlayerGunOperator operator) {
         if (operator.isAim() && (!InputExtraCheck.isInGame() || player.isSpectator())) {
            IClientPlayerGunOperator.fromLocalPlayer(player).aim(false);
         }
      }
   }
}
