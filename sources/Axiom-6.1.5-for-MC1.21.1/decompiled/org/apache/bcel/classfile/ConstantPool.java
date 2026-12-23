package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;
import org.apache.bcel.Const;

public class ConstantPool implements Cloneable, Node, Iterable<Constant> {
   private Constant[] constantPool;

   private static String escape(String str) {
      int len = str.length();
      StringBuilder buf = new StringBuilder(len + 5);
      char[] ch = str.toCharArray();

      for (int i = 0; i < len; i++) {
         switch (ch[i]) {
            case '\b':
               buf.append("\\b");
               break;
            case '\t':
               buf.append("\\t");
               break;
            case '\n':
               buf.append("\\n");
               break;
            case '\r':
               buf.append("\\r");
               break;
            case '"':
               buf.append("\\\"");
               break;
            default:
               buf.append(ch[i]);
         }
      }

      return buf.toString();
   }

   public ConstantPool(Constant[] constantPool) {
      this.constantPool = constantPool;
   }

   public ConstantPool(DataInput input) throws IOException {
      int constantPoolCount = input.readUnsignedShort();
      this.constantPool = new Constant[constantPoolCount];

      for (int i = 1; i < constantPoolCount; i++) {
         this.constantPool[i] = Constant.readConstant(input);
         byte tag = this.constantPool[i].getTag();
         if (tag == 6 || tag == 5) {
            i++;
         }
      }
   }

   @Override
   public void accept(Visitor v) {
      v.visitConstantPool(this);
   }

   public String constantToString(Constant c) throws IllegalArgumentException {
      byte tag = c.getTag();
      String str;
      switch (tag) {
         case 1:
            str = ((ConstantUtf8)c).getBytes();
            break;
         case 2:
         case 13:
         case 14:
         default:
            throw new IllegalArgumentException("Unknown constant type " + tag);
         case 3:
            str = String.valueOf(((ConstantInteger)c).getBytes());
            break;
         case 4:
            str = String.valueOf(((ConstantFloat)c).getBytes());
            break;
         case 5:
            str = String.valueOf(((ConstantLong)c).getBytes());
            break;
         case 6:
            str = String.valueOf(((ConstantDouble)c).getBytes());
            break;
         case 7: {
            int i = ((ConstantClass)c).getNameIndex();
            c = this.getConstantUtf8(i);
            str = Utility.compactClassName(((ConstantUtf8)c).getBytes(), false);
            break;
         }
         case 8: {
            int i = ((ConstantString)c).getStringIndex();
            c = this.getConstantUtf8(i);
            str = "\"" + escape(((ConstantUtf8)c).getBytes()) + "\"";
            break;
         }
         case 9:
         case 10:
         case 11:
            str = this.constantToString(((ConstantCP)c).getClassIndex(), (byte)7)
               + "."
               + this.constantToString(((ConstantCP)c).getNameAndTypeIndex(), (byte)12);
            break;
         case 12:
            str = this.constantToString(((ConstantNameAndType)c).getNameIndex(), (byte)1)
               + " "
               + this.constantToString(((ConstantNameAndType)c).getSignatureIndex(), (byte)1);
            break;
         case 15:
            ConstantMethodHandle cmh = (ConstantMethodHandle)c;
            str = Const.getMethodHandleName(cmh.getReferenceKind())
               + " "
               + this.constantToString(cmh.getReferenceIndex(), this.<Constant>getConstant(cmh.getReferenceIndex()).getTag());
            break;
         case 16:
            ConstantMethodType cmt = (ConstantMethodType)c;
            str = this.constantToString(cmt.getDescriptorIndex(), (byte)1);
            break;
         case 17:
            ConstantDynamic cd = (ConstantDynamic)c;
            str = cd.getBootstrapMethodAttrIndex() + ":" + this.constantToString(cd.getNameAndTypeIndex(), (byte)12);
            break;
         case 18:
            ConstantInvokeDynamic cid = (ConstantInvokeDynamic)c;
            str = cid.getBootstrapMethodAttrIndex() + ":" + this.constantToString(cid.getNameAndTypeIndex(), (byte)12);
            break;
         case 19: {
            int i = ((ConstantModule)c).getNameIndex();
            c = this.getConstantUtf8(i);
            str = Utility.compactClassName(((ConstantUtf8)c).getBytes(), false);
            break;
         }
         case 20: {
            int i = ((ConstantPackage)c).getNameIndex();
            c = this.getConstantUtf8(i);
            str = Utility.compactClassName(((ConstantUtf8)c).getBytes(), false);
         }
      }

      return str;
   }

   public String constantToString(int index, byte tag) {
      return this.constantToString(this.getConstant(index, tag));
   }

   public ConstantPool copy() {
      ConstantPool c = null;

      try {
         c = (ConstantPool)this.clone();
         c.constantPool = new Constant[this.constantPool.length];

         for (int i = 1; i < this.constantPool.length; i++) {
            if (this.constantPool[i] != null) {
               c.constantPool[i] = this.constantPool[i].copy();
            }
         }
      } catch (CloneNotSupportedException var3) {
      }

      return c;
   }

   public void dump(DataOutputStream file) throws IOException {
      int size = Math.min(this.constantPool.length, 65535);
      file.writeShort(size);

      for (int i = 1; i < size; i++) {
         if (this.constantPool[i] != null) {
            this.constantPool[i].dump(file);
         }
      }
   }

   public <T extends Constant> T getConstant(int index) throws ClassFormatException {
      return this.getConstant(index, (Class<T>)Constant.class);
   }

   public <T extends Constant> T getConstant(int index, byte tag) throws ClassFormatException {
      return this.getConstant(index, tag, (Class<T>)Constant.class);
   }

   public <T extends Constant> T getConstant(int index, byte tag, Class<T> castTo) throws ClassFormatException {
      T c = this.getConstant(index);
      if (c.getTag() != tag) {
         throw new ClassFormatException("Expected class `" + Const.getConstantName(tag) + "' at index " + index + " and got " + c);
      } else {
         return c;
      }
   }

   public <T extends Constant> T getConstant(int index, Class<T> castTo) throws ClassFormatException {
      if (index < this.constantPool.length && index >= 0) {
         T c = (T)castTo.cast(this.constantPool[index]);
         if (c == null && index != 0) {
            Constant prev = this.constantPool[index - 1];
            if (prev == null || prev.getTag() != 6 && prev.getTag() != 5) {
               throw new ClassFormatException("Constant pool at index " + index + " is null.");
            }
         }

         return c;
      } else {
         throw new ClassFormatException("Invalid constant pool reference: " + index + ". Constant pool size is: " + this.constantPool.length);
      }
   }

   public ConstantInteger getConstantInteger(int index) {
      return this.getConstant(index, (byte)3, ConstantInteger.class);
   }

   public Constant[] getConstantPool() {
      return this.constantPool;
   }

   public String getConstantString(int index, byte tag) throws IllegalArgumentException {
      int i;
      switch (tag) {
         case 1:
            return this.getConstantUtf8(index).getBytes();
         case 7:
            i = this.getConstant(index, ConstantClass.class).getNameIndex();
            break;
         case 8:
            i = this.getConstant(index, ConstantString.class).getStringIndex();
            break;
         case 19:
            i = this.getConstant(index, ConstantModule.class).getNameIndex();
            break;
         case 20:
            i = this.getConstant(index, ConstantPackage.class).getNameIndex();
            break;
         default:
            throw new IllegalArgumentException("getConstantString called with illegal tag " + tag);
      }

      return this.getConstantUtf8(i).getBytes();
   }

   public ConstantUtf8 getConstantUtf8(int index) throws ClassFormatException {
      return this.getConstant(index, (byte)1, ConstantUtf8.class);
   }

   public int getLength() {
      return this.constantPool == null ? 0 : this.constantPool.length;
   }

   @Override
   public Iterator<Constant> iterator() {
      return Arrays.stream(this.constantPool).iterator();
   }

   public void setConstant(int index, Constant constant) {
      this.constantPool[index] = constant;
   }

   public void setConstantPool(Constant[] constantPool) {
      this.constantPool = constantPool;
   }

   @Override
   public String toString() {
      StringBuilder buf = new StringBuilder();

      for (int i = 1; i < this.constantPool.length; i++) {
         buf.append(i).append(")").append(this.constantPool[i]).append("\n");
      }

      return buf.toString();
   }
}
