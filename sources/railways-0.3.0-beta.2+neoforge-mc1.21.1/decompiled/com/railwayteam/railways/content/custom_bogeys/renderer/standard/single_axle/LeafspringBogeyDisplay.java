package com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.single_axle.base.SingleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;

public class LeafspringBogeyDisplay extends SingleAxleBogeyDisplay {
   public LeafspringBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.LEAFSPRING_FRAME);
   }
}
