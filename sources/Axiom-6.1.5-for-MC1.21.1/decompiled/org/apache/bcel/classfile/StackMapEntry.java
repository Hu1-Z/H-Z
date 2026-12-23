package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;

public final class StackMapEntry implements Node, Cloneable {
   private static final StackMapType[] EMPTY_STACK_MAP_TYPE_ARRAY = new StackMapType[0];
   private int frameType;
   private int byteCodeOffset;
   private StackMapType[] typesOfLocals;
   private StackMapType[] typesOfStackItems;
   private ConstantPool constantPool;

   StackMapEntry(DataInput input, ConstantPool constantPool) throws IOException {
      this(input.readByte() & 255, -1, null, null, constantPool);
      if (this.frameType >= 0 && this.frameType <= 63) {
         this.byteCodeOffset = this.frameType - 0;
      } else if (this.frameType >= 64 && this.frameType <= 127) {
         this.byteCodeOffset = this.frameType - 64;
         this.typesOfStackItems = new StackMapType[1];
         this.typesOfStackItems[0] = new StackMapType(input, constantPool);
      } else if (this.frameType == 247) {
         this.byteCodeOffset = input.readShort();
         this.typesOfStackItems = new StackMapType[1];
         this.typesOfStackItems[0] = new StackMapType(input, constantPool);
      } else if (this.frameType >= 248 && this.frameType <= 250) {
         this.byteCodeOffset = input.readShort();
      } else if (this.frameType == 251) {
         this.byteCodeOffset = input.readShort();
      } else if (this.frameType >= 252 && this.frameType <= 254) {
         this.byteCodeOffset = input.readShort();
         int numberOfLocals = this.frameType - 251;
         this.typesOfLocals = new StackMapType[numberOfLocals];

         for (int i = 0; i < numberOfLocals; i++) {
            this.typesOfLocals[i] = new StackMapType(input, constantPool);
         }
      } else {
         if (this.frameType != 255) {
            throw new ClassFormatException("Invalid frame type found while parsing stack map table: " + this.frameType);
         }

         this.byteCodeOffset = input.readShort();
         int numberOfLocals = input.readShort();
         this.typesOfLocals = new StackMapType[numberOfLocals];

         for (int i = 0; i < numberOfLocals; i++) {
            this.typesOfLocals[i] = new StackMapType(input, constantPool);
         }

         int numberOfStackItems = input.readShort();
         this.typesOfStackItems = new StackMapType[numberOfStackItems];

         for (int i = 0; i < numberOfStackItems; i++) {
            this.typesOfStackItems[i] = new StackMapType(input, constantPool);
         }
      }
   }

   @java.lang.Deprecated
   public StackMapEntry(
      int byteCodeOffset, int numberOfLocals, StackMapType[] typesOfLocals, int numberOfStackItems, StackMapType[] typesOfStackItems, ConstantPool constantPool
   ) {
      this.byteCodeOffset = byteCodeOffset;
      this.typesOfLocals = typesOfLocals != null ? typesOfLocals : EMPTY_STACK_MAP_TYPE_ARRAY;
      this.typesOfStackItems = typesOfStackItems != null ? typesOfStackItems : EMPTY_STACK_MAP_TYPE_ARRAY;
      this.constantPool = constantPool;
      if (numberOfLocals < 0) {
         throw new IllegalArgumentException("numberOfLocals < 0");
      }

      if (numberOfStackItems < 0) {
         throw new IllegalArgumentException("numberOfStackItems < 0");
      }
   }

   public StackMapEntry(int tag, int byteCodeOffset, StackMapType[] typesOfLocals, StackMapType[] typesOfStackItems, ConstantPool constantPool) {
      this.frameType = tag;
      this.byteCodeOffset = byteCodeOffset;
      this.typesOfLocals = typesOfLocals != null ? typesOfLocals : EMPTY_STACK_MAP_TYPE_ARRAY;
      this.typesOfStackItems = typesOfStackItems != null ? typesOfStackItems : EMPTY_STACK_MAP_TYPE_ARRAY;
      this.constantPool = constantPool;
   }

   @Override
   public void accept(Visitor v) {
      v.visitStackMapEntry(this);
   }

   public StackMapEntry copy() {
      StackMapEntry e;
      try {
         e = (StackMapEntry)this.clone();
      } catch (CloneNotSupportedException ex) {
         throw new Error("Clone Not Supported");
      }

      e.typesOfLocals = new StackMapType[this.typesOfLocals.length];
      Arrays.setAll(e.typesOfLocals, i -> this.typesOfLocals[i].copy());
      e.typesOfStackItems = new StackMapType[this.typesOfStackItems.length];
      Arrays.setAll(e.typesOfStackItems, i -> this.typesOfStackItems[i].copy());
      return e;
   }

   public void dump(DataOutputStream file) throws IOException {
      file.write(this.frameType);
      if (this.frameType >= 64 && this.frameType <= 127) {
         this.typesOfStackItems[0].dump(file);
      } else if (this.frameType == 247) {
         file.writeShort(this.byteCodeOffset);
         this.typesOfStackItems[0].dump(file);
      } else if (this.frameType >= 248 && this.frameType <= 250) {
         file.writeShort(this.byteCodeOffset);
      } else if (this.frameType == 251) {
         file.writeShort(this.byteCodeOffset);
      } else if (this.frameType >= 252 && this.frameType <= 254) {
         file.writeShort(this.byteCodeOffset);

         for (StackMapType type : this.typesOfLocals) {
            type.dump(file);
         }
      } else if (this.frameType == 255) {
         file.writeShort(this.byteCodeOffset);
         file.writeShort(this.typesOfLocals.length);

         for (StackMapType type : this.typesOfLocals) {
            type.dump(file);
         }

         file.writeShort(this.typesOfStackItems.length);

         for (StackMapType type : this.typesOfStackItems) {
            type.dump(file);
         }
      } else if (this.frameType < 0 || this.frameType > 63) {
         throw new ClassFormatException("Invalid Stack map table tag: " + this.frameType);
      }
   }

   public int getByteCodeOffset() {
      return this.byteCodeOffset;
   }

   public ConstantPool getConstantPool() {
      return this.constantPool;
   }

   public int getFrameType() {
      return this.frameType;
   }

   int getMapEntrySize() {
      if (this.frameType >= 0 && this.frameType <= 63) {
         return 1;
      }

      if (this.frameType >= 64 && this.frameType <= 127) {
         return 1 + (this.typesOfStackItems[0].hasIndex() ? 3 : 1);
      }

      if (this.frameType == 247) {
         return 3 + (this.typesOfStackItems[0].hasIndex() ? 3 : 1);
      }

      if ((this.frameType < 248 || this.frameType > 250) && this.frameType != 251) {
         if (this.frameType >= 252 && this.frameType <= 254) {
            int len = 3;

            for (StackMapType typesOfLocal : this.typesOfLocals) {
               len += typesOfLocal.hasIndex() ? 3 : 1;
            }

            return len;
         } else {
            if (this.frameType != 255) {
               throw new IllegalStateException("Invalid StackMap frameType: " + this.frameType);
            }

            int len = 7;

            for (StackMapType typesOfLocal : this.typesOfLocals) {
               len += typesOfLocal.hasIndex() ? 3 : 1;
            }

            for (StackMapType typesOfStackItem : this.typesOfStackItems) {
               len += typesOfStackItem.hasIndex() ? 3 : 1;
            }

            return len;
         }
      } else {
         return 3;
      }
   }

   public int getNumberOfLocals() {
      return this.typesOfLocals.length;
   }

   public int getNumberOfStackItems() {
      return this.typesOfStackItems.length;
   }

   public StackMapType[] getTypesOfLocals() {
      return this.typesOfLocals;
   }

   public StackMapType[] getTypesOfStackItems() {
      return this.typesOfStackItems;
   }

   private boolean invalidFrameType(int f) {
      return f != 247 && (f < 248 || f > 250) && f != 251 && (f < 252 || f > 254) && f != 255;
   }

   public void setByteCodeOffset(int newOffset) {
      if (newOffset >= 0 && newOffset <= 32767) {
         if (this.frameType >= 0 && this.frameType <= 63) {
            if (newOffset > 63) {
               this.frameType = 251;
            } else {
               this.frameType = newOffset;
            }
         } else if (this.frameType >= 64 && this.frameType <= 127) {
            if (newOffset > 63) {
               this.frameType = 247;
            } else {
               this.frameType = 64 + newOffset;
            }
         } else if (this.invalidFrameType(this.frameType)) {
            throw new IllegalStateException("Invalid StackMap frameType: " + this.frameType);
         }

         this.byteCodeOffset = newOffset;
      } else {
         throw new IllegalArgumentException("Invalid StackMap offset: " + newOffset);
      }
   }

   public void setConstantPool(ConstantPool constantPool) {
      this.constantPool = constantPool;
   }

   public void setFrameType(int ft) {
      if (ft >= 0 && ft <= 63) {
         this.byteCodeOffset = ft - 0;
      } else if (ft >= 64 && ft <= 127) {
         this.byteCodeOffset = ft - 64;
      } else if (this.invalidFrameType(ft)) {
         throw new IllegalArgumentException("Invalid StackMap frameType");
      }

      this.frameType = ft;
   }

   @java.lang.Deprecated
   public void setNumberOfLocals(int n) {
   }

   @java.lang.Deprecated
   public void setNumberOfStackItems(int n) {
   }

   public void setTypesOfLocals(StackMapType[] types) {
      this.typesOfLocals = types != null ? types : EMPTY_STACK_MAP_TYPE_ARRAY;
   }

   public void setTypesOfStackItems(StackMapType[] types) {
      this.typesOfStackItems = types != null ? types : EMPTY_STACK_MAP_TYPE_ARRAY;
   }

   @Override
   public String toString() {
      StringBuilder buf = new StringBuilder(64);
      buf.append("(");
      if (this.frameType >= 0 && this.frameType <= 63) {
         buf.append("SAME");
      } else if (this.frameType >= 64 && this.frameType <= 127) {
         buf.append("SAME_LOCALS_1_STACK");
      } else if (this.frameType == 247) {
         buf.append("SAME_LOCALS_1_STACK_EXTENDED");
      } else if (this.frameType >= 248 && this.frameType <= 250) {
         buf.append("CHOP ").append(String.valueOf(251 - this.frameType));
      } else if (this.frameType == 251) {
         buf.append("SAME_EXTENDED");
      } else if (this.frameType >= 252 && this.frameType <= 254) {
         buf.append("APPEND ").append(String.valueOf(this.frameType - 251));
      } else if (this.frameType == 255) {
         buf.append("FULL");
      } else {
         buf.append("UNKNOWN (").append(this.frameType).append(")");
      }

      buf.append(", offset delta=").append(this.byteCodeOffset);
      if (this.typesOfLocals.length > 0) {
         buf.append(", locals={");

         for (int i = 0; i < this.typesOfLocals.length; i++) {
            buf.append(this.typesOfLocals[i]);
            if (i < this.typesOfLocals.length - 1) {
               buf.append(", ");
            }
         }

         buf.append("}");
      }

      if (this.typesOfStackItems.length > 0) {
         buf.append(", stack items={");

         for (int i = 0; i < this.typesOfStackItems.length; i++) {
            buf.append(this.typesOfStackItems[i]);
            if (i < this.typesOfStackItems.length - 1) {
               buf.append(", ");
            }
         }

         buf.append("}");
      }

      buf.append(")");
      return buf.toString();
   }

   public void updateByteCodeOffset(int delta) {
      this.setByteCodeOffset(this.byteCodeOffset + delta);
   }
}
