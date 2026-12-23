package org.apache.bcel.generic;

import org.apache.bcel.ExceptionConst;

public class IDIV extends ArithmeticInstruction implements ExceptionThrower {
   public IDIV() {
      super((short)108);
   }

   @Override
   public void accept(Visitor v) {
      v.visitExceptionThrower(this);
      v.visitTypedInstruction(this);
      v.visitStackProducer(this);
      v.visitStackConsumer(this);
      v.visitArithmeticInstruction(this);
      v.visitIDIV(this);
   }

   @Override
   public Class<?>[] getExceptions() {
      return new Class[]{ExceptionConst.ARITHMETIC_EXCEPTION};
   }
}
