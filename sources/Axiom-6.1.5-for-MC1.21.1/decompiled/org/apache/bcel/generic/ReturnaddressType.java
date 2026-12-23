package org.apache.bcel.generic;

public class ReturnaddressType extends Type {
   public static final ReturnaddressType NO_TARGET = new ReturnaddressType();
   private InstructionHandle returnTarget;

   private ReturnaddressType() {
      super((byte)16, "<return address>");
   }

   public ReturnaddressType(InstructionHandle returnTarget) {
      super((byte)16, "<return address targeting " + returnTarget + ">");
      this.returnTarget = returnTarget;
   }

   @Override
   public boolean equals(Object rat) {
      if (!(rat instanceof ReturnaddressType)) {
         return false;
      }

      ReturnaddressType that = (ReturnaddressType)rat;
      return this.returnTarget != null && that.returnTarget != null ? that.returnTarget.equals(this.returnTarget) : that.returnTarget == this.returnTarget;
   }

   public InstructionHandle getTarget() {
      return this.returnTarget;
   }

   @Override
   public int hashCode() {
      return this.returnTarget == null ? 0 : this.returnTarget.hashCode();
   }
}
