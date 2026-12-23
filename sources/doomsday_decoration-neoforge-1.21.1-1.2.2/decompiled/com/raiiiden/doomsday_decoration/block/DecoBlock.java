package com.raiiiden.doomsday_decoration.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DecoBlock extends DecoBlockBase {
   public DecoBlock(Properties props, ShapeProvider shape, boolean transparent, int light) {
      super(props, false, shape, transparent, light);
   }
}
