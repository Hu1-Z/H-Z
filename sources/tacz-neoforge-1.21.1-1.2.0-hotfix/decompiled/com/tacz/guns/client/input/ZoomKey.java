package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.network.message.ClientMessagePlayerZoom;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class ZoomKey {
   public static final KeyMapping ZOOM_KEY = new KeyMapping(
      "key.tacz.zoom.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 86, "key.category.tacz"
   );

   public static boolean onZoomControllerPress(boolean isPress) {
      return isPress && onZoomPress();
   }

   public static boolean onZoomPress() {
      if (!InputExtraCheck.isInGame()) {
         return false;
      }

      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && !player.isSpectator()) {
         IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(player);
         if (operator.isAim()) {
            PacketDistributor.sendToServer(ClientMessagePlayerZoom.INSTANCE, new CustomPacketPayload[0]);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
