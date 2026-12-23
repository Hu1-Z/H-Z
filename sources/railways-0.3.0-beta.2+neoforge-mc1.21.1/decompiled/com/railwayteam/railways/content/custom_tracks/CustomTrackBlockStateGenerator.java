package com.railwayteam.railways.content.custom_tracks;

import com.railwayteam.railways.content.custom_tracks.neoforge.CustomTrackBlockStateGeneratorImpl;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CustomTrackBlockStateGenerator extends SpecialBlockStateGen {
   public static CustomTrackBlockStateGenerator create() {
      return CustomTrackBlockStateGeneratorImpl.create();
   }

   protected int getXRotation(BlockState state) {
      return 0;
   }

   protected int getYRotation(BlockState state) {
      return ((TrackShape)state.getValue(TrackBlock.SHAPE)).getModelRotation();
   }
}
