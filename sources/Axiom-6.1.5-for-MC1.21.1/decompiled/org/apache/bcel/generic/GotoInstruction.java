package org.apache.bcel.generic;

public abstract class GotoInstruction extends BranchInstruction implements UnconditionalBranch {
   GotoInstruction() {
   }

   GotoInstruction(short opcode, InstructionHandle target) {
      super(opcode, target);
   }
}
