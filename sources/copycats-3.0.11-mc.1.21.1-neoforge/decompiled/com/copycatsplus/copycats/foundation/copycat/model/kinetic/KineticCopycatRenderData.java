package com.copycatsplus.copycats.foundation.copycat.model.kinetic;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public record KineticCopycatRenderData(ICopycatPartialModel partialModel, PartialModelState state, BlockState material) {
   public static KineticCopycatRenderData of(ICopycatPartialModel partialModel, ICopycatBlockEntity be) {
      BlockState material = be.getMaterial();
      return of(partialModel, be, material);
   }

   public static KineticCopycatRenderData of(ICopycatPartialModel partialModel, IMultiStateCopycatBlockEntity be, String property) {
      BlockState material = be.getMaterialItemStorage().getMaterialItem(property).material();
      return of(partialModel, be, material);
   }

   private static KineticCopycatRenderData of(ICopycatPartialModel partialModel, ICopycatBlockEntity be, BlockState material) {
      return new KineticCopycatRenderData(partialModel, PartialModelState.fromBlockState(be.getBlockState(), partialModel.getProperties()), material);
   }
}
