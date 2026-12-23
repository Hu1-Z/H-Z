package com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.base.DoubleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;

public class ModernBogeyDisplay extends DoubleAxleBogeyDisplay {
   public ModernBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.MODERN_FRAME, CRBlockPartials.LONG_SHAFTED_WHEELS, true);
   }
}
