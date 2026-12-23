package net.petemc.mutantszombies.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

public class GameEvents {
   @EventBusSubscriber(modid = "mutantszombies")
   public static class ForgeGameEvents {
      @SubscribeEvent
      public static void onEntityJoinWorld(EntityJoinLevelEvent event) {
      }
   }
}
