package fi.dy.masa.malilib.mixin.server;

import fi.dy.masa.malilib.event.ServerHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
public class MixinIntegratedServer {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(method = "initServer()Z", at = @At("RETURN"))
   private void setupServer(CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         ((ServerHandler)ServerHandler.getInstance()).onServerIntegratedSetup(this.minecraft.getSingleplayerServer());
      }
   }

   @Inject(method = "publishServer(Lnet/minecraft/world/level/GameType;ZI)Z", at = @At("RETURN"))
   private void checkOpenToLan(GameType gameMode, boolean cheatsAllowed, int port, CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         ((ServerHandler)ServerHandler.getInstance()).onServerOpenToLan(this.minecraft.getSingleplayerServer());
      }
   }
}
