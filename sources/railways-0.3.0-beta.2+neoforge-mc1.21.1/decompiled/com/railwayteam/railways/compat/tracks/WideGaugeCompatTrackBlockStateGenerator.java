package com.railwayteam.railways.compat.tracks;

import com.railwayteam.railways.compat.tracks.neoforge.WideGaugeCompatTrackBlockStateGeneratorImpl;
import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;

public abstract class WideGaugeCompatTrackBlockStateGenerator extends CustomTrackBlockStateGenerator {
   public static WideGaugeCompatTrackBlockStateGenerator create() {
      return WideGaugeCompatTrackBlockStateGeneratorImpl.create();
   }
}
