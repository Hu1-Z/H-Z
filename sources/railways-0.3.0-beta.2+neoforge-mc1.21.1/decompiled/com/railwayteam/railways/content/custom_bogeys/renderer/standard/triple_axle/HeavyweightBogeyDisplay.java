package com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle.base.TripleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;

public class HeavyweightBogeyDisplay extends TripleAxleBogeyDisplay {
   public HeavyweightBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.HEAVYWEIGHT_FRAME, CRBlockPartials.LONG_SHAFTED_WHEELS, true);
   }
}
