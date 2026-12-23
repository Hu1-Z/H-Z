package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.utils.BlockHelper;

public class SolidMaskElement implements MaskElement {
   @Override
   public boolean test(MaskContext context) {
      return BlockHelper.hasCollision(context.getBlockState());
   }
}
