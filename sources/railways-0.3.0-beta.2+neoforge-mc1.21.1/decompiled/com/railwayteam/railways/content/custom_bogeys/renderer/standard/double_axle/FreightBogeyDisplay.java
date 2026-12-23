package com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.base.CrossShaftDoubleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;

public class FreightBogeyDisplay extends CrossShaftDoubleAxleBogeyDisplay {
   public FreightBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.FREIGHT_FRAME, CRBlockPartials.LONG_SHAFTED_WHEELS, true);
   }
}
