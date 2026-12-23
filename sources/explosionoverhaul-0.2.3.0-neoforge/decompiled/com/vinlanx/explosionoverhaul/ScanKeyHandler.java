package com.vinlanx.explosionoverhaul;

import com.mojang.blaze3d.platform.InputConstants;
import com.vinlanx.explosionoverhaul.client.ModKeyMappings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent.Key;

@EventBusSubscriber(Dist.CLIENT)
public class ScanKeyHandler {
   @SubscribeEvent
   public static void onKeyInput(Key event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.screen == null) {
         if (mc.player.hasPermissions(2) || mc.hasSingleplayerServer()) {
            if (event.getAction() == 1) {
               com.mojang.blaze3d.platform.InputConstants.Key key = InputConstants.getKey(event.getKey(), event.getScanCode());
               if (ScanLoadPromptHUD.isVisible()) {
                  if (key.equals(ModKeyMappings.ACCEPT_SCAN.getKey())) {
                     PacketHandler.INSTANCE.sendToServer(new ScanLoadControlPacket(true));
                     ScanLoadPromptHUD.setVisible(false);
                     ScanLoadInfoHUD.setVisible(false);
                     if (event.getKey() != 49 && event.getKey() != 50) {
                        consumeKey(event.getKey());
                     }
                  } else if (key.equals(ModKeyMappings.DECLINE_SCAN.getKey())) {
                     PacketHandler.INSTANCE.sendToServer(new ScanLoadControlPacket(false));
                     ScanLoadPromptHUD.setVisible(false);
                     ScanLoadInfoHUD.setVisible(false);
                     if (event.getKey() != 49 && event.getKey() != 50) {
                        consumeKey(event.getKey());
                     }
                  } else if (key.equals(ModKeyMappings.INFO_SCAN.getKey())) {
                     boolean currentlyVisible = ScanLoadInfoHUD.isVisible();
                     ScanLoadInfoHUD.setVisible(!currentlyVisible);
                     consumeKey(event.getKey());
                  }
               } else {
                  if (ScanPromptHUD.isVisible()) {
                     if (key.equals(ModKeyMappings.ACCEPT_SCAN.getKey())) {
                        PacketHandler.INSTANCE.sendToServer(new ScanControlPacket(true));
                        ScanPromptHUD.setVisible(false);
                        ScanInfoHUD.setVisible(false);
                        if (event.getKey() != 49 && event.getKey() != 50) {
                           consumeKey(event.getKey());
                        }
                     } else if (key.equals(ModKeyMappings.DECLINE_SCAN.getKey())) {
                        PacketHandler.INSTANCE.sendToServer(new ScanControlPacket(false));
                        ScanPromptHUD.setVisible(false);
                        ScanInfoHUD.setVisible(false);
                        if (event.getKey() != 49 && event.getKey() != 50) {
                           consumeKey(event.getKey());
                        }
                     } else if (key.equals(ModKeyMappings.INFO_SCAN.getKey())) {
                        boolean currentlyVisible = ScanInfoHUD.isVisible();
                        ScanInfoHUD.setVisible(!currentlyVisible);
                        consumeKey(event.getKey());
                     }
                  }
               }
            }
         }
      }
   }

   private static void consumeKey(int keyCode) {
      Minecraft mc = Minecraft.getInstance();

      for (KeyMapping mapping : mc.options.keyMappings) {
         if (mapping.getKey().getValue() == keyCode) {
            while (mapping.consumeClick()) {
            }
         }
      }
   }
}
