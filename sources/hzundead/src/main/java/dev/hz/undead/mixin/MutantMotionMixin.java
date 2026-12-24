package dev.hz.undead.mixin;

import dev.hz.undead.AttackVisual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ClientPacketListener.class,remap=false)
abstract class MutantMotionMixin {
    @Inject(method="handleEntityEvent(Lnet/minecraft/network/protocol/game/ClientboundEntityEventPacket;)V",
            at=@At("TAIL"),remap=false,require=1)
    private void hzundead$onEvent(ClientboundEntityEventPacket packet,CallbackInfo ci) {
        byte id=packet.getEventId();
        if(id < -96 || id > -89)return;
        var level=Minecraft.getInstance().level;
        if(level!=null) AttackVisual.play(packet.getEntity(level),id);
    }
}
