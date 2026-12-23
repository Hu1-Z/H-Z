package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import net.minecraft.class_2350.class_2351;

public class CoordMaskElement implements MaskElement {
   private final class_2351 axis;
   private final int value;
   private final int comparison;

   public CoordMaskElement(class_2351 axis, int value, int comparison) {
      this.axis = axis;
      this.value = value;
      this.comparison = comparison;
   }

   @Override
   public boolean test(MaskContext context) {
      int coord = this.axis.method_10173(context.getX(), context.getY(), context.getZ());

      return switch (this.comparison) {
         case 0 -> coord == this.value;
         case 1 -> coord != this.value;
         case 2 -> coord < this.value;
         case 3 -> coord > this.value;
         case 4 -> coord <= this.value;
         case 5 -> coord >= this.value;
         default -> throw new FaultyImplementationError();
      };
   }

   public int getComparison() {
      return this.comparison;
   }

   public int getValue() {
      return this.value;
   }

   public class_2351 getAxis() {
      return this.axis;
   }
}
