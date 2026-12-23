package com.railwayteam.railways.content.custom_bogeys.blocks.wide;

import com.railwayteam.railways.registry.CRBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;

public class WideGaugeComicallyLargeBogeyBlock extends WideGaugeBogeyBlock {
   public WideGaugeComicallyLargeBogeyBlock(Properties props) {
      this(props, CRBogeyStyles.WIDE_COMICALLY_LARGE, BogeySizes.LARGE);
   }

   protected WideGaugeComicallyLargeBogeyBlock(Properties props, BogeyStyle style, BogeySize size) {
      super(props, style, size);
   }

   @Override
   public Vec3 getConnectorAnchorOffset() {
      return new Vec3(0.0, 0.21875, 1.125);
   }

   @Override
   public double getWheelRadius() {
      return 1.40625;
   }
}
