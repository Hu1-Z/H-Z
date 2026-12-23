package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;

public class SelectedMaskElement implements MaskElement, GenericSingleMaskElement {
   @Override
   public boolean test(MaskContext context) {
      return Selection.contains(context.getX(), context.getY(), context.getZ());
   }

   @Override
   public String cmdStringName() {
      return "selected";
   }
}
