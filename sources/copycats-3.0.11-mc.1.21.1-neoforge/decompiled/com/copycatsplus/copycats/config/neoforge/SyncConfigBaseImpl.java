package com.copycatsplus.copycats.config.neoforge;

import com.copycatsplus.copycats.config.CCConfigs;
import com.copycatsplus.copycats.config.SyncConfigBase;
import net.createmod.catnip.config.ConfigBase;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

@EventBusSubscriber(bus = Bus.GAME)
public abstract class SyncConfigBaseImpl extends SyncConfigBase {
   @SubscribeEvent
   public static void onPlayerJoin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer) {
         for (ConfigBase config : CCConfigs.CONFIGS.values()) {
            if (config instanceof SyncConfigBase syncConfig) {
               syncConfig.syncToPlayer((ServerPlayer)event.getEntity());
            }
         }
      }
   }
}
