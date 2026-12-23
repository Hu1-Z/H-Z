package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.client.KeyConfig;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre;

@EventBusSubscriber(Dist.CLIENT)
public class ReloadKey {
   public static final KeyMapping RELOAD_KEY = new KeyMapping(
      "key.tacz.reload.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 82, "key.category.tacz"
   );

   public static boolean onReloadPress() {
      if (InputExtraCheck.isInGame()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null || player.isSpectator()) {
            return false;
         }

         if (player.getMainHandItem().getItem() instanceof IGun iGun) {
            if (iGun.useInventoryAmmo(player.getMainHandItem())) {
               return false;
            }

            IClientPlayerGunOperator.fromLocalPlayer(player).reload();
            return true;
         }
      }

      return false;
   }

   public static boolean onReloadControllerPress(boolean isPress) {
      return isPress && onReloadPress();
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public static void autoReload(Pre event) {
      if (event.getEntity() instanceof LocalPlayer) {
         if ((Boolean)KeyConfig.AUTO_RELOAD.get()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && !player.isSpectator() && player.tickCount % 5 == 0) {
               if (!IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder().autoReloadSuppressed) {
                  ItemStack currentGunItem = player.getMainHandItem();
                  if (player.getMainHandItem().getItem() instanceof IGun iGun) {
                     if (iGun.useInventoryAmmo(player.getMainHandItem())) {
                        return;
                     }

                     boolean flag = TimelessAPI.getCommonGunIndex(iGun.getGunId(currentGunItem))
                        .map(gunIndex -> gunIndex.getGunData().getBolt() != Bolt.OPEN_BOLT)
                        .orElse(false);
                     int ammoCount = iGun.getCurrentAmmoCount(currentGunItem) + (iGun.hasBulletInBarrel(currentGunItem) && flag ? 1 : 0);
                     if (ammoCount > 0) {
                        return;
                     }

                     IClientPlayerGunOperator.fromLocalPlayer(player).reload();
                  }
               }
            }
         }
      }
   }
}
