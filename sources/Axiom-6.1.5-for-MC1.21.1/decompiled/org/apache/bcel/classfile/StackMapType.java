package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.DataOutputStream;
import java.io.IOException;
import org.apache.bcel.Const;

public final class StackMapType implements Cloneable {
   private byte type;
   private int index = -1;
   private ConstantPool constantPool;

   public StackMapType(byte type, int index, ConstantPool constantPool) {
      if (type >= 0 && type <= 8) {
         this.type = type;
         this.index = index;
         this.constantPool = constantPool;
      } else {
         throw new IllegalArgumentException("Illegal type for StackMapType: " + type);
      }
   }

   StackMapType(DataInput file, ConstantPool constantPool) throws IOException {
      this(file.readByte(), -1, constantPool);
      if (this.hasIndex()) {
         this.index = file.readShort();
      }

      this.constantPool = constantPool;
   }

   public StackMapType copy() {
      try {
         return (StackMapType)this.clone();
      } catch (CloneNotSupportedException var2) {
         return null;
      }
   }

   public void dump(DataOutputStream file) throws IOException {
      file.writeByte(this.type);
      if (this.hasIndex()) {
         file.writeShort(this.getIndex());
      }
   }

   public ConstantPool getConstantPool() {
      return this.constantPool;
   }

   public int getIndex() {
      return this.index;
   }

   public byte getType() {
      return this.type;
   }

   public boolean hasIndex() {
      return this.type == 7 || this.type == 8;
   }

   private String printIndex() {
      if (this.type == 7) {
         return this.index < 0 ? ", class=<unknown>" : ", class=" + this.constantPool.constantToString(this.index, (byte)7);
      } else {
         return this.type == 8 ? ", offset=" + this.index : "";
      }
   }

   public void setConstantPool(ConstantPool constantPool) {
      this.constantPool = constantPool;
   }

   public void setIndex(int t) {
      this.index = t;
   }

   public void setType(byte t) {
      if (t >= 0 && t <= 8) {
         this.type = t;
      } else {
         throw new IllegalArgumentException("Illegal type for StackMapType: " + t);
      }
   }

   @Override
   public String toString() {
      return "(type=" + Const.getItemName(this.type) + this.printIndex() + ")";
   }
}
