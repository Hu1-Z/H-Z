package dev.hz.undead.mixin;

import com.vinlanx.explosionoverhaul.PacketHandler;
import dev.hz.undead.RaidExplosion;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The native server handler still sends sounds, shake and concussion. Only
 * its duplicated visual packets for manually-accounted HZ explosions are replaced. */
@Pseudo
@Mixin(targets="com.vinlanx.explosionoverhaul.ServerExplosionHandler",remap=false)
abstract class ExplosionOverhaulVisualMixin {
    @Redirect(method="onExplosion",at=@At(value="INVOKE",
        target="Lcom/vinlanx/explosionoverhaul/PacketHandler;send(Lcom/vinlanx/explosionoverhaul/PacketHandler$PacketTarget;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"),remap=false)
    private void hz$visualPackets(PacketHandler handler,PacketHandler.PacketTarget target,CustomPacketPayload payload){
        if(RaidExplosion.manualStructures()){
            var id=payload.type().id();
            if("explosionoverhaul".equals(id.getNamespace())&&switch(id.getPath()){
                case "explosion_visuals","flash_effect","spawn_shockwave","spawn_dust_cloud" -> true;
                default -> false;
            })return;
        }
        handler.send(target,payload);
    }
}
