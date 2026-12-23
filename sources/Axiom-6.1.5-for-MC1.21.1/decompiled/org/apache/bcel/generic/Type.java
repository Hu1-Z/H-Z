package org.apache.bcel.generic;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.apache.bcel.classfile.ClassFormatException;
import org.apache.bcel.classfile.Utility;

public abstract class Type {
   public static final BasicType VOID = new BasicType((byte)12);
   public static final BasicType BOOLEAN = new BasicType((byte)4);
   public static final BasicType INT = new BasicType((byte)10);
   public static final BasicType SHORT = new BasicType((byte)9);
   public static final BasicType BYTE = new BasicType((byte)8);
   public static final BasicType LONG = new BasicType((byte)11);
   public static final BasicType DOUBLE = new BasicType((byte)7);
   public static final BasicType FLOAT = new BasicType((byte)6);
   public static final BasicType CHAR = new BasicType((byte)5);
   public static final ObjectType OBJECT = new ObjectType("java.lang.Object");
   public static final ObjectType CLASS = new ObjectType("java.lang.Class");
   public static final ObjectType STRING = new ObjectType("java.lang.String");
   public static final ObjectType STRINGBUFFER = new ObjectType("java.lang.StringBuffer");
   public static final ObjectType THROWABLE = new ObjectType("java.lang.Throwable");
   public static final Type[] NO_ARGS = new Type[0];
   public static final ReferenceType NULL = new ReferenceType() {};
   public static final Type UNKNOWN = new Type((byte)15, "<unknown object>") {};
   private static final ThreadLocal<Integer> CONSUMED_CHARS = ThreadLocal.withInitial(() -> 0);
   @Deprecated
   protected byte type;
   @Deprecated
   protected String signature;

   static int consumed(int coded) {
      return coded >> 2;
   }

   static int encode(int size, int consumed) {
      return consumed << 2 | size;
   }

   public static Type[] getArgumentTypes(String signature) {
      List<Type> vec = new ArrayList<>();

      try {
         int index = signature.indexOf(40) + 1;
         if (index <= 0) {
            throw new ClassFormatException("Invalid method signature: " + signature);
         }

         while (signature.charAt(index) != ')') {
            vec.add(getType(signature.substring(index)));
            index += unwrap(CONSUMED_CHARS);
         }
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }

      Type[] types = new Type[vec.size()];
      vec.toArray(types);
      return types;
   }

   static int getArgumentTypesSize(String signature) {
      int res = 0;

      try {
         int index = signature.indexOf(40) + 1;
         if (index <= 0) {
            throw new ClassFormatException("Invalid method signature: " + signature);
         }

         while (signature.charAt(index) != ')') {
            int coded = getTypeSize(signature.substring(index));
            res += size(coded);
            index += consumed(coded);
         }

         return res;
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }
   }

   public static String getMethodSignature(Type returnType, Type[] argTypes) {
      StringBuilder buf = new StringBuilder("(");
      if (argTypes != null) {
         for (Type argType : argTypes) {
            buf.append(argType.getSignature());
         }
      }

      buf.append(')');
      buf.append(returnType.getSignature());
      return buf.toString();
   }

   public static Type getReturnType(String signature) {
      try {
         int index = signature.lastIndexOf(41) + 1;
         return getType(signature.substring(index));
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }
   }

   static int getReturnTypeSize(String signature) {
      int index = signature.lastIndexOf(41) + 1;
      return size(getTypeSize(signature.substring(index)));
   }

   public static String getSignature(Method meth) {
      StringBuilder sb = new StringBuilder("(");
      Class<?>[] params = meth.getParameterTypes();

      for (Class<?> param : params) {
         sb.append(getType(param).getSignature());
      }

      sb.append(")");
      sb.append(getType(meth.getReturnType()).getSignature());
      return sb.toString();
   }

   public static Type getType(Class<?> cls) {
      Objects.requireNonNull(cls, "cls");
      if (cls.isArray()) {
         return getType(cls.getName());
      } else if (!cls.isPrimitive()) {
         return ObjectType.getInstance(cls.getName());
      } else if (cls == int.class) {
         return INT;
      } else if (cls == void.class) {
         return VOID;
      } else if (cls == double.class) {
         return DOUBLE;
      } else if (cls == float.class) {
         return FLOAT;
      } else if (cls == boolean.class) {
         return BOOLEAN;
      } else if (cls == byte.class) {
         return BYTE;
      } else if (cls == short.class) {
         return SHORT;
      } else if (cls == long.class) {
         return LONG;
      } else if (cls == char.class) {
         return CHAR;
      } else {
         throw new IllegalStateException("Unknown primitive type " + cls);
      }
   }

   public static Type getType(String signature) throws StringIndexOutOfBoundsException {
      byte type = Utility.typeOfSignature(signature);
      if (type <= 12) {
         wrap(CONSUMED_CHARS, 1);
         return BasicType.getType(type);
      }

      if (type != 13) {
         String parsedSignature = Utility.typeSignatureToString(signature, false);
         wrap(CONSUMED_CHARS, parsedSignature.length() + 2);
         return ObjectType.getInstance(Utility.pathToPackage(parsedSignature));
      }

      int dim = 0;

      while (signature.charAt(++dim) == '[') {
      }

      Type t = getType(signature.substring(dim));
      int temp = unwrap(CONSUMED_CHARS) + dim;
      wrap(CONSUMED_CHARS, temp);
      return new ArrayType(t, dim);
   }

   public static Type[] getTypes(Class<?>[] classes) {
      Type[] ret = new Type[classes.length];
      Arrays.setAll(ret, i -> getType(classes[i]));
      return ret;
   }

   static int getTypeSize(String signature) throws StringIndexOutOfBoundsException {
      byte type = Utility.typeOfSignature(signature);
      if (type <= 12) {
         return encode(BasicType.getType(type).getSize(), 1);
      }

      if (type != 13) {
         int index = signature.indexOf(59);
         if (index < 0) {
            throw new ClassFormatException("Invalid signature: " + signature);
         } else {
            return encode(1, index + 1);
         }
      } else {
         int dim = 0;

         while (signature.charAt(++dim) == '[') {
         }

         int consumed = consumed(getTypeSize(signature.substring(dim)));
         return encode(1, dim + consumed);
      }
   }

   static int size(int coded) {
      return coded & 3;
   }

   private static int unwrap(ThreadLocal<Integer> tl) {
      return tl.get();
   }

   private static void wrap(ThreadLocal<Integer> tl, int value) {
      tl.set(value);
   }

   protected Type(byte t, String s) {
      this.type = t;
      this.signature = s;
   }

   @Override
   public boolean equals(Object o) {
      if (!(o instanceof Type)) {
         return false;
      }

      Type t = (Type)o;
      return this.type == t.type && this.signature.equals(t.signature);
   }

   public String getSignature() {
      return this.signature;
   }

   public int getSize() {
      switch (this.type) {
         case 7:
         case 11:
            return 2;
         case 12:
            return 0;
         default:
            return 1;
      }
   }

   public byte getType() {
      return this.type;
   }

   @Override
   public int hashCode() {
      return this.type ^ this.signature.hashCode();
   }

   public Type normalizeForStackOrLocal() {
      return this != BOOLEAN && this != BYTE && this != SHORT && this != CHAR ? this : INT;
   }

   void setSignature(String signature) {
      this.signature = signature;
   }

   @Override
   public String toString() {
      return !this.equals(NULL) && this.type < 15 ? Utility.signatureToString(this.signature, false) : this.signature;
   }
}
