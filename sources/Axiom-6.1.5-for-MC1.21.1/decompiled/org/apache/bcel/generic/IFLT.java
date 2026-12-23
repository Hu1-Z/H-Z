package org.apache.bcel.generic;

public class IFLT extends IfInstruction {
   IFLT() {
   }

   public IFLT(InstructionHandle target) {
      super((short)155, target);
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackConsumer(this);
      v.visitBranchInstruction(this);
      v.visitIfInstruction(this);
      v.visitIFLT(this);
   }

   @Override
   public IfInstruction negate() {
      return new IFGE(super.getTarget());
   }
}
