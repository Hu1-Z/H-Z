package dev.hz.undead.mixin;

import dev.hz.undead.RaidRespawn;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class RaidRespawnServerMixin {
    @Shadow public ServerPlayer player;
    @Unique private RaidRespawn.Bed hzundead$bed;
    @Inject(method="handleClientCommand",at=@At("HEAD"),cancellable=true)
    private void hzundead$before(ServerboundClientCommandPacket packet,CallbackInfo ci){
        if(!player.serverLevel().getServer().isSameThread()||packet.getAction()!=ServerboundClientCommandPacket.Action.PERFORM_RESPAWN||player.isAlive())return;
        if(RaidRespawn.blocked(player)){RaidRespawn.remind(player);ci.cancel();return;}
        if(RaidRespawn.worldChoice(player)){
            hzundead$bed=RaidRespawn.Bed.capture(player);
            player.setRespawnPosition(Level.OVERWORLD,null,0,false,false);
        }
    }
    @Inject(method="handleClientCommand",at=@At("RETURN"))
    private void hzundead$after(ServerboundClientCommandPacket packet,CallbackInfo ci){
        if(hzundead$bed!=null){hzundead$bed.restore(player);hzundead$bed=null;}
    }
}
