package com.concorddeco.camonet;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent.Detonate;

@EventBusSubscriber(modid = "concord_deco")
public final class CamoNetEvents {
   private CamoNetEvents() {
   }

   @SubscribeEvent
   public static void onBreak(BreakEvent event) {
      if (event.getLevel() instanceof ServerLevel level && !CamoNetData.get(level).nets().isEmpty()) {
         CamoNetData.get(level).broken(List.of(event.getPos()));
      }
   }

   @SubscribeEvent
   public static void onExplosion(Detonate event) {
      if (event.getLevel() instanceof ServerLevel level && !event.getAffectedBlocks().isEmpty() && !CamoNetData.get(level).nets().isEmpty()) {
         CamoNetData.get(level).broken(event.getAffectedBlocks());
      }
   }
}
