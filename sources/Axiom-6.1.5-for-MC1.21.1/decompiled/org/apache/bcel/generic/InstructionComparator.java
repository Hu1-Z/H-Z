package org.apache.bcel.generic;

public interface InstructionComparator {
   InstructionComparator DEFAULT = (i1, i2) -> {
      if (i1.getOpcode() == i2.getOpcode()) {
         if (i1 instanceof BranchInstruction) {
            return false;
         } else if (i1 instanceof ConstantPushInstruction) {
            return ((ConstantPushInstruction)i1).getValue().equals(((ConstantPushInstruction)i2).getValue());
         } else if (i1 instanceof IndexedInstruction) {
            return ((IndexedInstruction)i1).getIndex() == ((IndexedInstruction)i2).getIndex();
         } else {
            return i1 instanceof NEWARRAY ? ((NEWARRAY)i1).getTypecode() == ((NEWARRAY)i2).getTypecode() : true;
         }
      } else {
         return false;
      }
   };

   boolean equals(Instruction var1, Instruction var2);
}
