package com.concorddeco.dugout;

import com.concorddeco.network.DugoutNetwork;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent.UnWatch;
import net.neoforged.neoforge.event.level.ChunkWatchEvent.Watch;
import net.neoforged.neoforge.event.level.ExplosionEvent.Detonate;

@EventBusSubscriber(modid = "concord_deco")
public final class DugoutEvents {
   private DugoutEvents() {
   }

   @SubscribeEvent
   public static void onWatch(Watch event) {
      List<Lining> linings = DugoutData.get(event.getLevel()).in(event.getPos());
      if (!linings.isEmpty()) {
         DugoutNetwork.sendChunk(event.getPlayer(), event.getPos(), linings);
      }
   }

   @SubscribeEvent
   public static void onUnwatch(UnWatch event) {
      if (!DugoutData.get(event.getLevel()).in(event.getPos()).isEmpty()) {
         DugoutNetwork.forget(event.getPlayer(), event.getPos());
      }
   }

   @SubscribeEvent
   public static void onBreak(BreakEvent event) {
      if (event.getLevel() instanceof ServerLevel level) {
         DugoutData.get(level).broken(event.getPos());
      }
   }

   @SubscribeEvent
   public static void onExplosion(Detonate event) {
      if (event.getLevel() instanceof ServerLevel level) {
         DugoutData data = DugoutData.get(level);

         for (BlockPos pos : event.getAffectedBlocks()) {
            data.broken(pos);
         }
      }
   }
}
