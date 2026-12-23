package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;

public class CanSeeSkyMaskElement implements MaskElement, GenericSingleMaskElement {
   @Override
   public boolean test(MaskContext context) {
      return context.getY() >= context.getHighestBlock();
   }

   @Override
   public String cmdStringName() {
      return "sky";
   }
}
