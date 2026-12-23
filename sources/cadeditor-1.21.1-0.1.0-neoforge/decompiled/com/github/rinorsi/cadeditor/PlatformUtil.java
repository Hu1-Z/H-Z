package com.github.rinorsi.cadeditor;

import com.github.rinorsi.cadeditor.common.network.NetworkHandler;
import com.github.rinorsi.cadeditor.neoforge.PlatformUtilImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;

public final class PlatformUtil {
   @ExpectPlatform
   @Transformed
   public static Path getConfigDir() {
      return PlatformUtilImpl.getConfigDir();
   }

   @ExpectPlatform
   @Transformed
   public static <P> void sendToServer(NetworkHandler.Server<P> handler, P packet) {
      PlatformUtilImpl.sendToServer(handler, packet);
   }

   @ExpectPlatform
   @Transformed
   public static <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
      PlatformUtilImpl.sendToClient(player, handler, packet);
   }

   @ExpectPlatform
   @Transformed
   public static <P> void registerServerHandler(NetworkHandler.Server<P> handler) {
      PlatformUtilImpl.registerServerHandler(handler);
   }

   @ExpectPlatform
   @Transformed
   public static <P> void registerClientHandler(NetworkHandler.Client<P> handler) {
      PlatformUtilImpl.registerClientHandler(handler);
   }
}
