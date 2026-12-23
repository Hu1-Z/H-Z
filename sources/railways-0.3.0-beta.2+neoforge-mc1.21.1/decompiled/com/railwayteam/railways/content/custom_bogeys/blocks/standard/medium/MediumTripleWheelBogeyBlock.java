package com.railwayteam.railways.content.custom_bogeys.blocks.standard.medium;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;

public class MediumTripleWheelBogeyBlock extends CRBogeyBlock {
   public MediumTripleWheelBogeyBlock(Properties props) {
      super(props, CRBogeyStyles.MEDIUM_TRIPLE_WHEEL, BogeySizes.SMALL);
   }

   @Override
   public Vec3 getConnectorAnchorOffset() {
      return new Vec3(0.0, 0.21875, 1.5);
   }

   @Override
   public double getWheelPointSpacing() {
      return 2.0;
   }
}
