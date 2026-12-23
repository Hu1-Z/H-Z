package org.apache.bcel.generic;

import org.apache.bcel.classfile.Constant;
import org.apache.bcel.classfile.ConstantDouble;
import org.apache.bcel.classfile.ConstantLong;

public class LDC2_W extends CPInstruction implements PushInstruction {
   LDC2_W() {
   }

   public LDC2_W(int index) {
      super((short)20, index);
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackProducer(this);
      v.visitPushInstruction(this);
      v.visitTypedInstruction(this);
      v.visitCPInstruction(this);
      v.visitLDC2_W(this);
   }

   @Override
   public Type getType(ConstantPoolGen cpg) {
      switch (cpg.getConstantPool().<Constant>getConstant(super.getIndex()).getTag()) {
         case 5:
            return Type.LONG;
         case 6:
            return Type.DOUBLE;
         default:
            throw new IllegalArgumentException("Unknown constant type " + super.getOpcode());
      }
   }

   public Number getValue(ConstantPoolGen cpg) {
      Constant c = cpg.getConstantPool().getConstant(super.getIndex());
      switch (c.getTag()) {
         case 5:
            return ((ConstantLong)c).getBytes();
         case 6:
            return ((ConstantDouble)c).getBytes();
         default:
            throw new IllegalArgumentException("Unknown or invalid constant type at " + super.getIndex());
      }
   }
}
