package org.apache.bcel.generic;

public abstract class StoreInstruction extends LocalVariableInstruction implements PopInstruction {
   StoreInstruction(short canonTag, short cTag) {
      super(canonTag, cTag);
   }

   protected StoreInstruction(short opcode, short cTag, int n) {
      super(opcode, cTag, n);
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackConsumer(this);
      v.visitPopInstruction(this);
      v.visitTypedInstruction(this);
      v.visitLocalVariableInstruction(this);
      v.visitStoreInstruction(this);
   }
}
