package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.ProjectileImpactHooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ExplosionPacketMixin {
   @Inject(method = "onExplosion(Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;)V", at = @At("TAIL"))
   private void swinginglanterns$shakeLanternsFromExplosion(ClientboundExplodePacket packet, CallbackInfo ci) {
      ProjectileImpactHooks.reportExplosionPacket("ricevuto");
      ClientLevel world = ((ClientPacketListener)this).getLevel();
      if (world != null && packet != null) {
         ProjectileImpactHooks.applyExplosionBurst(world, packet.getX(), packet.getY(), packet.getZ(), packet.getPower());
      }
   }
}
