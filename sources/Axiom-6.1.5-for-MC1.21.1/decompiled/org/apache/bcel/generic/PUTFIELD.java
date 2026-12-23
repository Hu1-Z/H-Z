package org.apache.bcel.generic;

import org.apache.bcel.ExceptionConst;

public class PUTFIELD extends FieldInstruction implements PopInstruction, ExceptionThrower {
   PUTFIELD() {
   }

   public PUTFIELD(int index) {
      super((short)181, index);
   }

   @Override
   public void accept(Visitor v) {
      v.visitExceptionThrower(this);
      v.visitStackConsumer(this);
      v.visitPopInstruction(this);
      v.visitTypedInstruction(this);
      v.visitLoadClass(this);
      v.visitCPInstruction(this);
      v.visitFieldOrMethod(this);
      v.visitFieldInstruction(this);
      v.visitPUTFIELD(this);
   }

   @Override
   public int consumeStack(ConstantPoolGen cpg) {
      return this.getFieldSize(cpg) + 1;
   }

   @Override
   public Class<?>[] getExceptions() {
      return ExceptionConst.createExceptions(
         ExceptionConst.EXCS.EXCS_FIELD_AND_METHOD_RESOLUTION, ExceptionConst.NULL_POINTER_EXCEPTION, ExceptionConst.INCOMPATIBLE_CLASS_CHANGE_ERROR
      );
   }
}
