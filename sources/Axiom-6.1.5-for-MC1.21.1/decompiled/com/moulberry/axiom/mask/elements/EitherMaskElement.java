package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;

public class EitherMaskElement implements MaskElement {
   private final MaskElement child1;
   private final MaskElement child2;

   public EitherMaskElement(MaskElement child1, MaskElement child2) {
      this.child1 = child1;
      this.child2 = child2;
   }

   @Override
   public boolean test(MaskContext context) {
      return this.child1.test(context) || this.child2.test(context);
   }

   public MaskElement getChild1() {
      return this.child1;
   }

   public MaskElement getChild2() {
      return this.child2;
   }
}
