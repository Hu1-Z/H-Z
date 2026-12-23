package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.addon.AddonServerSwings;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraSwingEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class BlockEventPacketMixin {
   @Inject(method = "onBlockEvent(Lnet/minecraft/network/packet/s2c/play/BlockEventS2CPacket;)V", at = @At("TAIL"))
   private void swinginglanterns$swingAuroraWallLantern(ClientboundBlockEventPacket packet, CallbackInfo ci) {
      ClientLevel world = Minecraft.getInstance().level;
      if (world != null && packet != null) {
         AuroraSwingEvents.onBlockEvent(world, packet.getPos(), packet.getBlock(), packet.getB0(), packet.getB1());
         AddonServerSwings.onBlockEvent(world, packet.getPos(), packet.getBlock(), packet.getB0(), packet.getB1());
      }
   }
}
