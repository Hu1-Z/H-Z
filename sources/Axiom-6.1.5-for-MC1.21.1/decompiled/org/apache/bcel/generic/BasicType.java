package org.apache.bcel.generic;

import org.apache.bcel.Const;

public final class BasicType extends Type {
   public static BasicType getType(byte type) {
      switch (type) {
         case 4:
            return BOOLEAN;
         case 5:
            return CHAR;
         case 6:
            return FLOAT;
         case 7:
            return DOUBLE;
         case 8:
            return BYTE;
         case 9:
            return SHORT;
         case 10:
            return INT;
         case 11:
            return LONG;
         case 12:
            return VOID;
         default:
            throw new ClassGenException("Invalid type: " + type);
      }
   }

   BasicType(byte type) {
      super(type, Const.getShortTypeName(type));
      if (type < 4 || type > 12) {
         throw new ClassGenException("Invalid type: " + type);
      }
   }

   @Override
   public boolean equals(Object type) {
      return type instanceof BasicType && ((BasicType)type).getType() == this.getType();
   }

   @Override
   public int hashCode() {
      return super.getType();
   }
}
