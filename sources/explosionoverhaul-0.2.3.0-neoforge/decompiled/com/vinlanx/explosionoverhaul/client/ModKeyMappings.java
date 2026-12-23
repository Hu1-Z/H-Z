package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public class ModKeyMappings {
   public static final String KEY_CATEGORY = "key.categories.explosionoverhaul";
   public static final KeyMapping ACCEPT_SCAN = new KeyMapping("key.explosionoverhaul.accept_scan", Type.KEYSYM, 49, "key.categories.explosionoverhaul");
   public static final KeyMapping DECLINE_SCAN = new KeyMapping("key.explosionoverhaul.decline_scan", Type.KEYSYM, 50, "key.categories.explosionoverhaul");
   public static final KeyMapping INFO_SCAN = new KeyMapping("key.explosionoverhaul.info_scan", Type.KEYSYM, 51, "key.categories.explosionoverhaul");

   public static void register(RegisterKeyMappingsEvent event) {
      event.register(ACCEPT_SCAN);
      event.register(DECLINE_SCAN);
      event.register(INFO_SCAN);
   }
}
