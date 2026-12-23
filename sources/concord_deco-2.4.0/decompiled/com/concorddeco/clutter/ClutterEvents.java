package com.concorddeco.clutter;

import com.concorddeco.network.ClutterNetwork;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent.UnWatch;
import net.neoforged.neoforge.event.level.ChunkWatchEvent.Watch;
import net.neoforged.neoforge.event.level.ExplosionEvent.Detonate;

@EventBusSubscriber(modid = "concord_deco")
public final class ClutterEvents {
   private ClutterEvents() {
   }

   @SubscribeEvent
   public static void onWatch(Watch event) {
      List<Decal> decals = ClutterData.get(event.getLevel()).in(event.getPos());
      if (!decals.isEmpty()) {
         ClutterNetwork.sendChunk(event.getPlayer(), event.getPos(), decals);
      }
   }

   @SubscribeEvent
   public static void onUnwatch(UnWatch event) {
      if (!ClutterData.get(event.getLevel()).in(event.getPos()).isEmpty()) {
         ClutterNetwork.forget(event.getPlayer(), event.getPos());
      }
   }

   @SubscribeEvent
   public static void onBreak(BreakEvent event) {
      if (event.getLevel() instanceof ServerLevel level) {
         ClutterData.get(level).broken(event.getPos());
      }
   }

   @SubscribeEvent
   public static void onPlace(EntityPlaceEvent event) {
      if (event.getLevel() instanceof ServerLevel level) {
         ClutterData.get(level).filled(event.getPos());
      }
   }

   @SubscribeEvent
   public static void onExplosion(Detonate event) {
      if (event.getLevel() instanceof ServerLevel level) {
         ClutterData data = ClutterData.get(level);

         for (BlockPos pos : event.getAffectedBlocks()) {
            data.broken(pos);
         }
      }
   }
}
