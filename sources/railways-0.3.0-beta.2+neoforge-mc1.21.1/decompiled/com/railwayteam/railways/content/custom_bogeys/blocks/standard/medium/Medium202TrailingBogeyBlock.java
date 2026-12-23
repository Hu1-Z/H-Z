package com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;

public class Medium202TrailingBogeyBlock extends CRBogeyBlock {
   public Medium202TrailingBogeyBlock(Properties props) {
      super(props, CRBogeyStyles.MEDIUM_2_0_2_TRAILING, BogeySizes.SMALL);
   }

   @Override
   public Vec3 getConnectorAnchorOffset() {
      return new Vec3(0.0, 0.21875, 0.9375);
   }

   @Override
   public double getWheelPointSpacing() {
      return 2.0;
   }
}
