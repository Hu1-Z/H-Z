package com.railwayteam.railways.compat.tracks;

import com.railwayteam.railways.compat.tracks.neoforge.NarrowGaugeCompatTrackBlockStateGeneratorImpl;
import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;

public abstract class NarrowGaugeCompatTrackBlockStateGenerator extends CustomTrackBlockStateGenerator {
   public static NarrowGaugeCompatTrackBlockStateGenerator create() {
      return NarrowGaugeCompatTrackBlockStateGeneratorImpl.create();
   }
}
