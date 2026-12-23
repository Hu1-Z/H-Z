package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.DataOutputStream;
import java.io.IOException;

public final class ConstantValue extends Attribute {
   private int constantValueIndex;

   public ConstantValue(ConstantValue c) {
      this(c.getNameIndex(), c.getLength(), c.getConstantValueIndex(), c.getConstantPool());
   }

   ConstantValue(int nameIndex, int length, DataInput input, ConstantPool constantPool) throws IOException {
      this(nameIndex, length, input.readUnsignedShort(), constantPool);
   }

   public ConstantValue(int nameIndex, int length, int constantValueIndex, ConstantPool constantPool) {
      super((byte)1, nameIndex, length, constantPool);
      this.constantValueIndex = constantValueIndex;
   }

   @Override
   public void accept(Visitor v) {
      v.visitConstantValue(this);
   }

   @Override
   public Attribute copy(ConstantPool constantPool) {
      ConstantValue c = (ConstantValue)this.clone();
      c.setConstantPool(constantPool);
      return c;
   }

   @Override
   public void dump(DataOutputStream file) throws IOException {
      super.dump(file);
      file.writeShort(this.constantValueIndex);
   }

   public int getConstantValueIndex() {
      return this.constantValueIndex;
   }

   public void setConstantValueIndex(int constantValueIndex) {
      this.constantValueIndex = constantValueIndex;
   }

   @Override
   public String toString() {
      Constant c = super.getConstantPool().getConstant(this.constantValueIndex);
      String buf;
      switch (c.getTag()) {
         case 3:
            buf = String.valueOf(((ConstantInteger)c).getBytes());
            break;
         case 4:
            buf = String.valueOf(((ConstantFloat)c).getBytes());
            break;
         case 5:
            buf = String.valueOf(((ConstantLong)c).getBytes());
            break;
         case 6:
            buf = String.valueOf(((ConstantDouble)c).getBytes());
            break;
         case 7:
         default:
            throw new IllegalStateException("Type of ConstValue invalid: " + c);
         case 8:
            int i = ((ConstantString)c).getStringIndex();
            Constant var4 = super.getConstantPool().getConstantUtf8(i);
            buf = "\"" + Utility.convertString(var4.getBytes()) + "\"";
      }

      return buf;
   }
}
