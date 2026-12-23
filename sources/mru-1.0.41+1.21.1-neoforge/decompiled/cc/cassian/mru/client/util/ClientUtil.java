package cc.cassian.mru.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

public class ClientUtil {
   public static String registerKeyMappingCategory(ResourceLocation location) {
      return location.toLanguageKey("key.category");
   }

   public static float getOverworldTime() {
      ClientLevel level = Minecraft.getInstance().level;
      return (float)level.getDayTime();
   }
}
