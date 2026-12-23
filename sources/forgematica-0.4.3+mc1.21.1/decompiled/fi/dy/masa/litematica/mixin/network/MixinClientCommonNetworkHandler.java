package fi.dy.masa.litematica.mixin.network;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.data.DataManager;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public class MixinClientCommonNetworkHandler {
   @Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/ClientboundCustomPayloadPacket;)V", at = @At("HEAD"))
   private void litematica_onCustomPayload(ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
      if (packet.payload().type().id().equals(DataManager.CARPET_HELLO)) {
         Litematica.debugLog("ClientCommonNetworkHandler#litematica_onCustomPayload(): received carpet hello packet");
         DataManager.setIsCarpetServer(true);
      } else if (packet.payload().type().id().getNamespace().equals("servux")) {
         DataManager.setHasServuxServer(true);
      }
   }
}
