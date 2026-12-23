package org.luaj.vm2.lib.jse;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.luaj.vm2.LuaDouble;
import org.luaj.vm2.LuaInteger;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaValue;

public class CoerceJavaToLua {
   static final Map COERCIONS = Collections.synchronizedMap(new HashMap());
   static final CoerceJavaToLua.Coercion instanceCoercion = new CoerceJavaToLua.InstanceCoercion();
   static final CoerceJavaToLua.Coercion arrayCoercion = new CoerceJavaToLua.ArrayCoercion();
   static final CoerceJavaToLua.Coercion luaCoercion = new CoerceJavaToLua.LuaCoercion();

   public static LuaValue coerce(Object o) {
      if (o == null) {
         return LuaValue.NIL;
      }

      Class clazz = o.getClass();
      CoerceJavaToLua.Coercion c = (CoerceJavaToLua.Coercion)COERCIONS.get(clazz);
      if (c == null) {
         c = clazz.isArray() ? arrayCoercion : (o instanceof LuaValue ? luaCoercion : instanceCoercion);
         COERCIONS.put(clazz, c);
      }

      return c.coerce(o);
   }

   static {
      CoerceJavaToLua.Coercion boolCoercion = new CoerceJavaToLua.BoolCoercion();
      CoerceJavaToLua.Coercion intCoercion = new CoerceJavaToLua.IntCoercion();
      CoerceJavaToLua.Coercion charCoercion = new CoerceJavaToLua.CharCoercion();
      CoerceJavaToLua.Coercion doubleCoercion = new CoerceJavaToLua.DoubleCoercion();
      CoerceJavaToLua.Coercion stringCoercion = new CoerceJavaToLua.StringCoercion();
      CoerceJavaToLua.Coercion bytesCoercion = new CoerceJavaToLua.BytesCoercion();
      CoerceJavaToLua.Coercion classCoercion = new CoerceJavaToLua.ClassCoercion();
      COERCIONS.put(Boolean.class, boolCoercion);
      COERCIONS.put(Byte.class, intCoercion);
      COERCIONS.put(Character.class, charCoercion);
      COERCIONS.put(Short.class, intCoercion);
      COERCIONS.put(Integer.class, intCoercion);
      COERCIONS.put(Long.class, doubleCoercion);
      COERCIONS.put(Float.class, doubleCoercion);
      COERCIONS.put(Double.class, doubleCoercion);
      COERCIONS.put(String.class, stringCoercion);
      COERCIONS.put(byte[].class, bytesCoercion);
      COERCIONS.put(Class.class, classCoercion);
   }

   private static final class ArrayCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         return new JavaArray(javaValue);
      }
   }

   private static final class BoolCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         Boolean b = (Boolean)javaValue;
         return b ? LuaValue.TRUE : LuaValue.FALSE;
      }
   }

   private static final class BytesCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         return LuaValue.valueOf((byte[])javaValue);
      }
   }

   private static final class CharCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         Character c = (Character)javaValue;
         return LuaInteger.valueOf(c);
      }
   }

   private static final class ClassCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         return JavaClass.forClass((Class)javaValue);
      }
   }

   interface Coercion {
      LuaValue coerce(Object var1);
   }

   private static final class DoubleCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         Number n = (Number)javaValue;
         return LuaDouble.valueOf(n.doubleValue());
      }
   }

   private static final class InstanceCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         return new JavaInstance(javaValue);
      }
   }

   private static final class IntCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         Number n = (Number)javaValue;
         return LuaInteger.valueOf(n.intValue());
      }
   }

   private static final class LuaCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         return (LuaValue)javaValue;
      }
   }

   private static final class StringCoercion implements CoerceJavaToLua.Coercion {
      @Override
      public LuaValue coerce(Object javaValue) {
         return LuaString.valueOf(javaValue.toString());
      }
   }
}
