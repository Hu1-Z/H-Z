package org.apache.bcel.generic;

public class FCONST extends Instruction implements ConstantPushInstruction {
   private float value;

   FCONST() {
   }

   public FCONST(float f) {
      super((short)11, (short)1);
      if (f == 0.0) {
         super.setOpcode((short)11);
      } else if (f == 1.0) {
         super.setOpcode((short)12);
      } else {
         if (f != 2.0) {
            throw new ClassGenException("FCONST can be used only for 0.0, 1.0 and 2.0: " + f);
         }

         super.setOpcode((short)13);
      }

      this.value = f;
   }

   @Override
   public void accept(Visitor v) {
      v.visitPushInstruction(this);
      v.visitStackProducer(this);
      v.visitTypedInstruction(this);
      v.visitConstantPushInstruction(this);
      v.visitFCONST(this);
   }

   @Override
   public Type getType(ConstantPoolGen cp) {
      return Type.FLOAT;
   }

   @Override
   public Number getValue() {
      return this.value;
   }
}
