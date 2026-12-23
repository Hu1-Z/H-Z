package com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.base.CrossShaftDoubleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;

public class Y25BogeyDisplay extends CrossShaftDoubleAxleBogeyDisplay {
   public Y25BogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.Y25_FRAME, CRBlockPartials.LONG_SHAFTED_WHEELS, true);
   }
}
