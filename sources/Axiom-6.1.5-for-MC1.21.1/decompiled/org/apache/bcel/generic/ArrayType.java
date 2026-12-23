package org.apache.bcel.generic;

public final class ArrayType extends ReferenceType {
   private final int dimensions;
   private final Type basicType;

   public ArrayType(byte type, int dimensions) {
      this(BasicType.getType(type), dimensions);
   }

   public ArrayType(String className, int dimensions) {
      this(ObjectType.getInstance(className), dimensions);
   }

   public ArrayType(Type type, int dimensions) {
      super((byte)13, "<dummy>");
      if (dimensions >= 1 && dimensions <= 255) {
         switch (type.getType()) {
            case 12:
               throw new ClassGenException("Invalid type: void[]");
            case 13:
               ArrayType array = (ArrayType)type;
               this.dimensions = dimensions + array.dimensions;
               this.basicType = array.basicType;
               break;
            default:
               this.dimensions = dimensions;
               this.basicType = type;
         }

         StringBuilder buf = new StringBuilder();

         for (int i = 0; i < this.dimensions; i++) {
            buf.append('[');
         }

         buf.append(this.basicType.getSignature());
         super.setSignature(buf.toString());
      } else {
         throw new ClassGenException("Invalid number of dimensions: " + dimensions);
      }
   }

   @Override
   public boolean equals(Object type) {
      if (!(type instanceof ArrayType)) {
         return false;
      }

      ArrayType array = (ArrayType)type;
      return array.dimensions == this.dimensions && array.basicType.equals(this.basicType);
   }

   public Type getBasicType() {
      return this.basicType;
   }

   public int getDimensions() {
      return this.dimensions;
   }

   public Type getElementType() {
      return this.dimensions == 1 ? this.basicType : new ArrayType(this.basicType, this.dimensions - 1);
   }

   @Override
   public int hashCode() {
      return this.basicType.hashCode() ^ this.dimensions;
   }
}
