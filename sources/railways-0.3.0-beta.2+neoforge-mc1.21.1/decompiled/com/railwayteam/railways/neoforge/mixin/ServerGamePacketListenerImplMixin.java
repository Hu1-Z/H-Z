package com.railwayteam.railways.neoforge.mixin;

import com.railwayteam.railways.multiloader.PacketSet;
import com.railwayteam.railways.multiloader.neoforge.CustomPayloadWrapper;
import com.railwayteam.railways.multiloader.neoforge.PacketSetImpl;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
   @Shadow
   public ServerPlayer player;

   @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
   private void railways$handleC2S(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
      if (packet.payload() instanceof CustomPayloadWrapper wrapper) {
         PacketSet handler = PacketSetImpl.HANDLERS.get(wrapper.id());
         if (handler != null) {
            handler.handleC2SPacket(this.player, wrapper.data());
            ci.cancel();
         }
      }
   }
}
