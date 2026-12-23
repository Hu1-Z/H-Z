package org.apache.bcel.generic;

public class AASTORE extends ArrayInstruction implements StackConsumer {
   public AASTORE() {
      super((short)83);
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackConsumer(this);
      v.visitExceptionThrower(this);
      v.visitTypedInstruction(this);
      v.visitArrayInstruction(this);
      v.visitAASTORE(this);
   }
}
