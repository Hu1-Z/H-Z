package org.apache.bcel.generic;

public abstract class JsrInstruction extends BranchInstruction implements UnconditionalBranch, TypedInstruction, StackProducer {
   JsrInstruction() {
   }

   JsrInstruction(short opcode, InstructionHandle target) {
      super(opcode, target);
   }

   @Override
   public Type getType(ConstantPoolGen cp) {
      return new ReturnaddressType(this.physicalSuccessor());
   }

   public InstructionHandle physicalSuccessor() {
      InstructionHandle ih = super.getTarget();

      while (ih.getPrev() != null) {
         ih = ih.getPrev();
      }

      while (ih.getInstruction() != this) {
         ih = ih.getNext();
      }

      InstructionHandle toThis = ih;

      while (ih != null) {
         ih = ih.getNext();
         if (ih != null && ih.getInstruction() == this) {
            throw new IllegalStateException("physicalSuccessor() called on a shared JsrInstruction.");
         }
      }

      return toThis.getNext();
   }
}
