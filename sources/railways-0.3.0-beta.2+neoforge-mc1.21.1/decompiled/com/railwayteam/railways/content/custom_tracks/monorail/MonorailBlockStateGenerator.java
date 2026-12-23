package com.railwayteam.railways.content.custom_tracks.monorail;

import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.monorail.neoforge.MonorailBlockStateGeneratorImpl;

public abstract class MonorailBlockStateGenerator extends CustomTrackBlockStateGenerator {
   public static MonorailBlockStateGenerator create() {
      return MonorailBlockStateGeneratorImpl.create();
   }
}
