package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.utils.BlockHelper;

public class SurfaceMaskElement implements MaskElement, GenericSingleMaskElement {
   @Override
   public boolean test(MaskContext context) {
      return !BlockHelper.hasCollision(context.getBlockState()) ? false : !context.allNeighborsHaveCollision();
   }

   @Override
   public String cmdStringName() {
      return "surface";
   }
}
