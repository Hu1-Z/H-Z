package com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.triple_axle.base.TripleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;

public class RadialBogeyDisplay extends TripleAxleBogeyDisplay {
   public RadialBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.RADIAL_FRAME, AllPartialModels.SMALL_BOGEY_WHEELS, false);
   }
}
