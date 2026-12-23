package fi.dy.masa.malilib.mixin.network;

import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.malilib.event.WorldLoadHandler;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConfigurationPacketListenerImpl.class)
public class MixinClientConfigurationNetworkHandler {
   @Inject(
      method = "handleConfigurationFinished(Lnet/minecraft/network/protocol/configuration/ClientboundFinishConfigurationPacket;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/Connection;setupInboundProtocol(Lnet/minecraft/network/ProtocolInfo;Lnet/minecraft/network/PacketListener;)V",
         shift = Shift.BEFORE
      )
   )
   private void malilib_onPlayLogin(ClientboundFinishConfigurationPacket packet, CallbackInfo ci, @Local Frozen immutable) {
      ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadImmutable(immutable);
   }
}
