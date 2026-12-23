package com.railwayteam.railways.content.custom_tracks.narrow_gauge;

import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.narrow_gauge.neoforge.NarrowGaugeTrackBlockStateGeneratorImpl;

public abstract class NarrowGaugeTrackBlockStateGenerator extends CustomTrackBlockStateGenerator {
   public static NarrowGaugeTrackBlockStateGenerator create() {
      return NarrowGaugeTrackBlockStateGeneratorImpl.create();
   }
}
