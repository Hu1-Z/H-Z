package dev.fieldmed;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Periodic authoritative snapshot, including creative and frost where normal ticks stop.
 * Keep packet schema and health/damage logic unchanged. */
@EventBusSubscriber(modid="fieldmed")
public final class HudSync {
    private HudSync(){}
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer player && !player.isSpectator()
            && player.tickCount%5==0)HealthNetwork.sync(player,player.tickCount%40==0);
    }
}
