package org.apache.bcel.generic;

public class DNEG extends ArithmeticInstruction {
   public DNEG() {
      super((short)119);
   }

   @Override
   public void accept(Visitor v) {
      v.visitTypedInstruction(this);
      v.visitStackProducer(this);
      v.visitStackConsumer(this);
      v.visitArithmeticInstruction(this);
      v.visitDNEG(this);
   }
}
