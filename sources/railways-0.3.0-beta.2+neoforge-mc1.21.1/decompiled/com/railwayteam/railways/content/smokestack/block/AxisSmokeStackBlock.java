package com.railwayteam.railways.content.smokestack.block;

import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.SmokeEmissionParams;
import com.railwayteam.railways.util.ShapeWrapper;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class AxisSmokeStackBlock extends SmokeStackBlock {
   public AxisSmokeStackBlock(
      Properties properties, RotationType rotationType, SmokeEmissionParams emissionParams, ShapeWrapper shape, boolean createsStationarySmoke
   ) {
      super(properties, rotationType, emissionParams, shape, createsStationarySmoke);
   }
}
