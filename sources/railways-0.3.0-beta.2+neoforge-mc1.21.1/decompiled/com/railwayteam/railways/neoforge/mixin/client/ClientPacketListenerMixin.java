package com.railwayteam.railways.neoforge.mixin.client;

import com.railwayteam.railways.multiloader.PacketSet;
import com.railwayteam.railways.multiloader.neoforge.CustomPayloadWrapper;
import com.railwayteam.railways.multiloader.neoforge.PacketSetImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
   @Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V", at = @At("HEAD"), cancellable = true)
   private void railways$handleS2C(CustomPacketPayload payload, CallbackInfo ci) {
      if (payload instanceof CustomPayloadWrapper wrapper) {
         PacketSet handler = PacketSetImpl.HANDLERS.get(wrapper.id());
         if (handler != null) {
            handler.handleS2CPacket(Minecraft.getInstance(), wrapper.data());
            ci.cancel();
         }
      }
   }
}
