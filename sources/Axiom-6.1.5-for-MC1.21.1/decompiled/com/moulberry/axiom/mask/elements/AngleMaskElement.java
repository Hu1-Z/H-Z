package com.moulberry.axiom.mask.elements;

import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import net.minecraft.class_243;

public class AngleMaskElement implements MaskElement {
   private final int angle;
   private final int comparison;

   public AngleMaskElement(int angle, int comparison) {
      this.angle = angle;
      this.comparison = comparison;
   }

   @Override
   public boolean test(MaskContext context) {
      class_243 vec = context.getAngleVector();
      if (vec == class_243.field_1353) {
         return false;
      }

      double horz = Math.sqrt(vec.field_1352 * vec.field_1352 + vec.field_1350 * vec.field_1350);
      int angle = (int)Math.round(Math.toDegrees(Math.atan2(vec.field_1351, horz)));

      return switch (this.comparison) {
         case 0 -> angle == this.angle;
         case 1 -> angle != this.angle;
         case 2 -> angle < this.angle;
         case 3 -> angle > this.angle;
         case 4 -> angle <= this.angle;
         case 5 -> angle >= this.angle;
         default -> throw new FaultyImplementationError();
      };
   }

   public int getComparison() {
      return this.comparison;
   }

   public int getAngle() {
      return this.angle;
   }
}
