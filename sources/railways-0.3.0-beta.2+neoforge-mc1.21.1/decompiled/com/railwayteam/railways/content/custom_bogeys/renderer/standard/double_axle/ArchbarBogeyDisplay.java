package com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle;

import com.railwayteam.railways.content.custom_bogeys.renderer.standard.double_axle.base.CrossShaftDoubleAxleBogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;

public class ArchbarBogeyDisplay extends CrossShaftDoubleAxleBogeyDisplay {
   public ArchbarBogeyDisplay(ElementProvider<?> prov) {
      super(prov, CRBlockPartials.ARCHBAR_FRAME, AllPartialModels.SMALL_BOGEY_WHEELS, false);
   }
}
