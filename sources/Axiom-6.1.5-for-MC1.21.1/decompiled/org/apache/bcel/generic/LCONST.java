package org.apache.bcel.generic;

public class LCONST extends Instruction implements ConstantPushInstruction {
   private long value;

   LCONST() {
   }

   public LCONST(long l) {
      super((short)9, (short)1);
      if (l == 0L) {
         super.setOpcode((short)9);
      } else {
         if (l != 1L) {
            throw new ClassGenException("LCONST can be used only for 0 and 1: " + l);
         }

         super.setOpcode((short)10);
      }

      this.value = l;
   }

   @Override
   public void accept(Visitor v) {
      v.visitPushInstruction(this);
      v.visitStackProducer(this);
      v.visitTypedInstruction(this);
      v.visitConstantPushInstruction(this);
      v.visitLCONST(this);
   }

   @Override
   public Type getType(ConstantPoolGen cp) {
      return Type.LONG;
   }

   @Override
   public Number getValue() {
      return this.value;
   }
}
