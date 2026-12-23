package dev.imb11.fog.client.util.world;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.NotNull;

public class ClientWorldUtil {
   public static boolean isFogDenseAtPosition(@NotNull ClientLevel clientWorld, @NotNull BlockPos blockPosition) {
      return clientWorld.effects().isFoggyAt(blockPosition.getX(), blockPosition.getZ()) || Minecraft.getInstance().gui.getBossOverlay().shouldCreateWorldFog();
   }
}
