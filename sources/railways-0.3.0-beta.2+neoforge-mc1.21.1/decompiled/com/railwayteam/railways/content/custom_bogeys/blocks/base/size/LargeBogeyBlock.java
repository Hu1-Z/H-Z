package com.railwayteam.railways.content.custom_bogeys.blocks.base.size;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class LargeBogeyBlock extends CRBogeyBlock {
   protected LargeBogeyBlock(Properties props, BogeyStyle defaultStyle, BogeySize size) {
      super(props, defaultStyle, size);
   }

   @Override
   public double getWheelRadius() {
      return 0.78125;
   }
}
