package dev.hz.undead;

import com.mojang.logging.LogUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/** Visual-only path independent of the client-side raid pose/prop subscriber. */
final class RaidEffects {
    private static boolean warned;
    static void burst(ServerLevel level,Vec3 center,float power){
        // Move only the visual center a little above the contact surface, never the damage origin.
        Vec3 visual=center.add(0,.15,0);
        // Vanilla server particles provide a visible fallback even if the optional effect API
        // is missing, disabled in config, or a client effect handler is not initialized.
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,visual.x,visual.y,visual.z,1,0,0,0,0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE,visual.x,visual.y,visual.z,
            Math.min(42,(int)(power*8)),power*.18,power*.12,power*.18,.035);
        if(ModList.get().isLoaded("explosionoverhaul")){
            try { Native.send(level,visual,power); }
            catch(RuntimeException|LinkageError error){
                if(!warned){warned=true;LogUtils.getLogger().warn("HZUndead: native Explosion Overhaul visual delivery failed; vanilla particles retained",error);}
            }
        }
    }
    private static final class Native {
        static void send(ServerLevel level,Vec3 center,float power){
            for(ServerPlayer p:level.players()){
                if(p.connection==null||p.distanceToSqr(center)>128*128)continue;
                PacketDistributor.sendToPlayer(p,new com.vinlanx.explosionoverhaul.ExplosionVisualsPacket(center,power));
                PacketDistributor.sendToPlayer(p,new com.vinlanx.explosionoverhaul.FlashEffectPacket(center,power));
                if(power>=5){
                    PacketDistributor.sendToPlayer(p,new com.vinlanx.explosionoverhaul.SpawnShockwavePacket(center,power));
                    PacketDistributor.sendToPlayer(p,new com.vinlanx.explosionoverhaul.SpawnDustCloudPacket(center,power));
                }
            }
        }
    }
}
