package com.macatmovie.livingwind.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public final class SableClientInstrumentResolver {
   private SableClientInstrumentResolver() {
   }

   public static void install() {
      InstrumentSpatialContext.setClientResolver(SableClientInstrumentResolver::at);
   }

   private static InstrumentSpatialContext.Frame at(Level world, BlockPos pos, float partialTick) {
      if (world instanceof ClientLevel level) {
         SubLevelContainer container = SubLevelContainer.getContainer(level);
         if (container == null) {
            return InstrumentSpatialContext.Frame.stationary(pos);
         }

         LevelPlot plot = container.getPlot(new ChunkPos(pos));
         return plot != null && plot.getSubLevel() instanceof ClientSubLevel subLevel
            ? SableInstrumentFrame.from(subLevel.renderPose(partialTick), pos)
            : InstrumentSpatialContext.Frame.stationary(pos);
      } else {
         return InstrumentSpatialContext.Frame.stationary(pos);
      }
   }
}
