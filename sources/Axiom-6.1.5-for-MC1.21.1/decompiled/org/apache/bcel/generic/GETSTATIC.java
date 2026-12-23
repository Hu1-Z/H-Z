package org.apache.bcel.generic;

import org.apache.bcel.ExceptionConst;

public class GETSTATIC extends FieldInstruction implements PushInstruction, ExceptionThrower {
   GETSTATIC() {
   }

   public GETSTATIC(int index) {
      super((short)178, index);
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackProducer(this);
      v.visitPushInstruction(this);
      v.visitExceptionThrower(this);
      v.visitTypedInstruction(this);
      v.visitLoadClass(this);
      v.visitCPInstruction(this);
      v.visitFieldOrMethod(this);
      v.visitFieldInstruction(this);
      v.visitGETSTATIC(this);
   }

   @Override
   public Class<?>[] getExceptions() {
      return ExceptionConst.createExceptions(ExceptionConst.EXCS.EXCS_FIELD_AND_METHOD_RESOLUTION, ExceptionConst.INCOMPATIBLE_CLASS_CHANGE_ERROR);
   }

   @Override
   public int produceStack(ConstantPoolGen cpg) {
      return this.getFieldSize(cpg);
   }
}
