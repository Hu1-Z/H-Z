package fi.dy.masa.malilib.mixin.server;

import fi.dy.masa.malilib.event.ServerHandler;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer {
   @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;initServer()Z"), method = "runServer()V")
   private void onServerStarting(CallbackInfo ci) {
      ((ServerHandler)ServerHandler.getInstance()).onServerStarting((MinecraftServer)this);
   }

   @Inject(
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/MinecraftServer;buildServerStatus()Lnet/minecraft/network/protocol/status/ServerStatus;",
         ordinal = 0
      ),
      method = "runServer()V"
   )
   private void onServerStarted(CallbackInfo ci) {
      ((ServerHandler)ServerHandler.getInstance()).onServerStarted((MinecraftServer)this);
   }

   @Inject(at = @At("HEAD"), method = "stopServer()V")
   private void onServerStopping(CallbackInfo info) {
      ((ServerHandler)ServerHandler.getInstance()).onServerStopping((MinecraftServer)this);
   }

   @Inject(at = @At("TAIL"), method = "stopServer()V")
   private void onServerStopped(CallbackInfo info) {
      ((ServerHandler)ServerHandler.getInstance()).onServerStopped((MinecraftServer)this);
   }
}
