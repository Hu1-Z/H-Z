package com.sk89q.worldedit.neoforge.mixin;

import com.sk89q.worldedit.neoforge.NeoForgeWorldEdit;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class MixinServerGamePacketListenerImpl {
   @Shadow
   public ServerPlayer player;
   @Unique
   private int ignoreSwingPackets;

   @Inject(method = "handleAnimate", at = @At("HEAD"))
   private void onAnimate(ServerboundSwingPacket packet, CallbackInfo ci) {
      if (!((AccessorServerPlayerGameMode)this.player.gameMode).isDestroyingBlock()) {
         if (this.ignoreSwingPackets > 0) {
            this.ignoreSwingPackets--;
         } else if (NeoForgeWorldEdit.inst != null) {
            NeoForgeWorldEdit.inst.onLeftClickAir(this.player, packet.getHand());
         }
      }
   }

   @Inject(method = "handlePlayerAction", at = @At("HEAD"))
   private void onAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
      switch (packet.getAction()) {
         case DROP_ITEM:
         case DROP_ALL_ITEMS:
         case START_DESTROY_BLOCK:
            this.ignoreSwingPackets++;
      }
   }
}
