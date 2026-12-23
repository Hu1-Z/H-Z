package com.copycatsplus.copycats;

import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelModelCore;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatLargeCogWheelModelCore;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftModelCore;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatFoldingDoorModelCore;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlock;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.ICopycatPartialModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

public enum CCCopycatPartialModels implements ICopycatPartialModel {
   SHAFT(new CopycatShaftModelCore(), BlockStateProperties.AXIS),
   COGWHEEL(new CopycatCogWheelModelCore(), BlockStateProperties.AXIS),
   LARGE_COGWHEEL(new CopycatLargeCogWheelModelCore(), BlockStateProperties.AXIS),
   SLIDING_DOOR(
      new CopycatSlidingDoorModelCore(true),
      BlockStateProperties.DOUBLE_BLOCK_HALF,
      BlockStateProperties.HORIZONTAL_FACING,
      BlockStateProperties.OPEN,
      CopycatSlidingDoorBlock.CT
   ),
   FOLDING_DOOR_LEFT(
      new CopycatFoldingDoorModelCore(true, true),
      BlockStateProperties.DOUBLE_BLOCK_HALF,
      BlockStateProperties.HORIZONTAL_FACING,
      BlockStateProperties.OPEN,
      CopycatSlidingDoorBlock.CT
   ),
   FOLDING_DOOR_RIGHT(
      new CopycatFoldingDoorModelCore(false, true),
      BlockStateProperties.DOUBLE_BLOCK_HALF,
      BlockStateProperties.HORIZONTAL_FACING,
      BlockStateProperties.OPEN,
      CopycatSlidingDoorBlock.CT
   );

   private final BakedModel model;
   private final Property<?>[] properties;

   CCCopycatPartialModels(CopycatModelCore core, Property<?>... blockStateProperties) {
      this.model = ICopycatPartialModel.modelOf(core);
      this.properties = blockStateProperties;
   }

   @Override
   public BakedModel getModel() {
      return this.model;
   }

   @Override
   public Property<?>[] getProperties() {
      return this.properties;
   }
}
