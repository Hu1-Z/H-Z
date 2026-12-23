package fi.dy.masa.malilib.interfaces;

import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;

public interface IServerListener {
   default void onServerStarting(MinecraftServer server) {
   }

   default void onServerStarted(MinecraftServer server) {
   }

   default void onServerIntegratedSetup(IntegratedServer server) {
   }

   default void onServerOpenToLan(IntegratedServer server) {
   }

   default void onServerStopping(MinecraftServer server) {
   }

   default void onServerStopped(MinecraftServer server) {
   }
}
