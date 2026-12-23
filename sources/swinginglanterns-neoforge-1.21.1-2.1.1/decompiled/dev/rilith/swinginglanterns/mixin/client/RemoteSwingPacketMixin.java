package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.LanternAttackHooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class RemoteSwingPacketMixin {
   @Inject(method = "onEntityAnimation(Lnet/minecraft/network/packet/s2c/play/EntityAnimationS2CPacket;)V", at = @At("TAIL"))
   private void swinginglanterns$swingLanternsFromRemoteHit(ClientboundAnimatePacket packet, CallbackInfo ci) {
      if (packet != null) {
         ClientLevel world = ((ClientPacketListener)this).getLevel();
         if (world != null) {
            LanternAttackHooks.onRemoteSwing(world, packet.getId(), packet.getAction());
         }
      }
   }
}
