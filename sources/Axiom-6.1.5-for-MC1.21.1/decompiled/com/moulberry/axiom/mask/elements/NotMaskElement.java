package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;

public class NotMaskElement implements MaskElement {
   private final MaskElement child;

   public NotMaskElement(MaskElement child) {
      this.child = child;
   }

   @Override
   public boolean test(MaskContext context) {
      return !this.child.test(context);
   }

   public MaskElement getChild() {
      return this.child;
   }
}
