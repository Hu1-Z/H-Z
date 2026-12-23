package com.railwayteam.railways.content.custom_tracks.wide_gauge;

import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.wide_gauge.neoforge.WideGaugeTrackBlockStateGeneratorImpl;

public abstract class WideGaugeTrackBlockStateGenerator extends CustomTrackBlockStateGenerator {
   public static WideGaugeTrackBlockStateGenerator create() {
      return WideGaugeTrackBlockStateGeneratorImpl.create();
   }
}
