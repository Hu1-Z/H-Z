package cc.cassian.mru.client.util;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;

public class ClientVersionedUtil {
   public static void registerKeyMapping(KeyMapping keyMapping) {
      KeyBindingHelper.registerKeyBinding(keyMapping);
   }

   public static void registerOverlay(ResourceLocation id, Overlay overlay) {
      HudRenderCallback.EVENT.register(overlay::render);
   }
}
