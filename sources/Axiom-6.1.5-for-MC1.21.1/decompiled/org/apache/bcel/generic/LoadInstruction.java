package org.apache.bcel.generic;

public abstract class LoadInstruction extends LocalVariableInstruction implements PushInstruction {
   LoadInstruction(short canonTag, short cTag) {
      super(canonTag, cTag);
   }

   protected LoadInstruction(short opcode, short cTag, int n) {
      super(opcode, cTag, n);
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackProducer(this);
      v.visitPushInstruction(this);
      v.visitTypedInstruction(this);
      v.visitLocalVariableInstruction(this);
      v.visitLoadInstruction(this);
   }
}
