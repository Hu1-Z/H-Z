package com.macatmovie.livingwind.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public final class SableServerInstrumentResolver {
   private SableServerInstrumentResolver() {
   }

   public static void install() {
      InstrumentSpatialContext.setServerResolver(SableServerInstrumentResolver::at);
   }

   private static InstrumentSpatialContext.Frame at(Level world, BlockPos pos, float unusedPartial) {
      if (world instanceof ServerLevel level) {
         SubLevelContainer container = SubLevelContainer.getContainer(level);
         if (container == null) {
            return InstrumentSpatialContext.Frame.stationary(pos);
         }

         LevelPlot plot = container.getPlot(new ChunkPos(pos));
         return plot != null && plot.getSubLevel() != null
            ? SableInstrumentFrame.from(plot.getSubLevel().logicalPose(), pos)
            : InstrumentSpatialContext.Frame.stationary(pos);
      } else {
         return InstrumentSpatialContext.Frame.stationary(pos);
      }
   }
}
