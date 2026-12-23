package com.railwayteam.railways.compat.tracks;

import com.railwayteam.railways.compat.tracks.neoforge.CompatTrackBlockStateGeneratorImpl;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CompatTrackBlockStateGenerator extends SpecialBlockStateGen {
   public static CompatTrackBlockStateGenerator create() {
      return CompatTrackBlockStateGeneratorImpl.create();
   }

   protected int getXRotation(BlockState state) {
      return 0;
   }

   protected int getYRotation(BlockState state) {
      return ((TrackShape)state.getValue(TrackBlock.SHAPE)).getModelRotation();
   }
}
