package com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle.base.SingleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;

public class CoilspringBogeyDisplay extends SingleAxleBogeyDisplay {
   public CoilspringBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.COILSPRING_FRAME);
   }
}
