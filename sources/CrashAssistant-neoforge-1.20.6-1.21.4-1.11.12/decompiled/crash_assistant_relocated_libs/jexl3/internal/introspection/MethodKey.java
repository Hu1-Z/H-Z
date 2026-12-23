package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;

public final class MethodKey {
   private static final int PRIMITIVE_SIZE = 11;
   private static final Class<?>[] NOARGS = new Class[0];
   private static final int HASH = 37;
   private static final Map<Class<?>, Class<?>[]> CONVERTIBLES = new HashMap<>(11);
   private static final Map<Class<?>, Class<?>[]> STRICT_CONVERTIBLES = new HashMap<>(11);
   private static final int MORE_SPECIFIC = 0;
   private static final int LESS_SPECIFIC = 1;
   private static final int INCOMPARABLE = 2;
   private final int hashCode;
   private final String method;
   private final Class<?>[] params;

   private static <T extends Executable> MethodKey.AmbiguousException ambiguousException(Class<?>[] classes, Iterable<T> applicables) {
      boolean severe = false;
      int instanceArgCount = 0;

      for (int c = 0; c < classes.length; c++) {
         Class<?> argClazz = classes[c];
         if (Void.class.equals(argClazz)) {
            int objectParmCount = 0;

            for (T app : applicables) {
               Class<?>[] parmClasses = app.getParameterTypes();
               Class<?> parmClass = parmClasses[c];
               if (Object.class.equals(parmClass) && objectParmCount++ == 2) {
                  severe = true;
                  break;
               }
            }
         } else {
            instanceArgCount++;
         }
      }

      return new MethodKey.AmbiguousException(severe || instanceArgCount == classes.length);
   }

   private static Class<?>[] asArray(Class<?>... args) {
      return args;
   }

   private static <T extends Executable> Deque<T> getApplicables(T[] methods, Class<?>[] classes) {
      Deque<T> list = new LinkedList<>();

      for (T method : methods) {
         if (isApplicable(method, classes)) {
            list.add(method);
         }
      }

      return list;
   }

   private static <T extends Executable> boolean isApplicable(T method, Class<?>[] actuals) {
      Class<?>[] formals = method.getParameterTypes();
      if (formals.length == actuals.length) {
         for (int i = 0; i < actuals.length; i++) {
            if (!isConvertible(formals[i], actuals[i], false)) {
               if (i == actuals.length - 1 && formals[i].isArray()) {
                  return isConvertible(formals[i], actuals[i], true);
               }

               return false;
            }
         }

         return true;
      } else {
         if (!isVarArgs(method)) {
            return false;
         }

         if (formals.length > actuals.length) {
            if (formals.length - actuals.length > 1) {
               return false;
            }

            for (int i = 0; i < actuals.length; i++) {
               if (!isConvertible(formals[i], actuals[i], false)) {
                  return false;
               }
            }

            return true;
         } else if (formals.length > 0) {
            for (int i = 0; i < formals.length - 1; i++) {
               if (!isConvertible(formals[i], actuals[i], false)) {
                  return false;
               }
            }

            Class<?> vararg = formals[formals.length - 1].getComponentType();

            for (int i = formals.length - 1; i < actuals.length; i++) {
               if (!isConvertible(vararg, actuals[i], false)) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private static boolean isConvertible(Class<?> formal, Class<?> actual, boolean possibleVarArg) {
      return isInvocationConvertible(formal, actual.equals(Void.class) ? null : actual, possibleVarArg);
   }

   public static boolean isInvocationConvertible(Class<?> formal, Class<?> actual, boolean possibleVarArg) {
      return isInvocationConvertible(formal, actual, false, possibleVarArg);
   }

   private static boolean isInvocationConvertible(Class<?> formal, Class<?> type, boolean strict, boolean possibleVarArg) {
      Class<?> actual = type;
      if (actual == null && !formal.isPrimitive()) {
         return true;
      }

      if (actual != null && formal.isAssignableFrom(actual) && actual.isArray() == formal.isArray()) {
         return true;
      }

      if (!strict && formal == Object.class) {
         return true;
      }

      if (formal.isPrimitive()) {
         Class<?>[] clist = strict ? STRICT_CONVERTIBLES.get(formal) : CONVERTIBLES.get(formal);
         if (clist != null) {
            for (Class<?> aClass : clist) {
               if (actual == aClass) {
                  return true;
               }
            }
         }

         return false;
      } else if (possibleVarArg && formal.isArray()) {
         if (actual.isArray()) {
            actual = actual.getComponentType();
         }

         return isInvocationConvertible(formal.getComponentType(), actual, strict, false);
      } else {
         return false;
      }
   }

   private static boolean isPrimitive(Class<?> c, boolean possibleVarArg) {
      if (c != null) {
         if (c.isPrimitive()) {
            return true;
         }

         if (possibleVarArg) {
            Class<?> t = c.getComponentType();
            return t != null && t.isPrimitive();
         }
      }

      return false;
   }

   private static boolean isStrictConvertible(Class<?> formal, Class<?> actual, boolean possibleVarArg) {
      return isStrictInvocationConvertible(formal, actual.equals(Void.class) ? null : actual, possibleVarArg);
   }

   public static boolean isStrictInvocationConvertible(Class<?> formal, Class<?> actual, boolean possibleVarArg) {
      return isInvocationConvertible(formal, actual, true, possibleVarArg);
   }

   public static boolean isVarArgs(Executable method) {
      if (method == null) {
         return false;
      }

      if (method.isVarArgs()) {
         return true;
      }

      Class<?>[] ptypes = method.getParameterTypes();
      if (ptypes.length != 0 && ptypes[ptypes.length - 1].getComponentType() != null) {
         String methodName = method.getName();
         Class<?> clazz = method.getDeclaringClass();

         do {
            try {
               Method m = clazz.getMethod(methodName, ptypes);
               if (m.isVarArgs()) {
                  return true;
               }
            } catch (NoSuchMethodException var5) {
            }

            clazz = clazz.getSuperclass();
         } while (clazz != null);

         return false;
      } else {
         return false;
      }
   }

   private static int moreSpecific(Class<?>[] a, Class<?>[] c1, Class<?>[] c2) {
      if (c1.length > a.length) {
         return 1;
      }

      if (c2.length > a.length) {
         return 0;
      }

      if (c1.length > c2.length) {
         return 0;
      }

      if (c2.length > c1.length) {
         return 1;
      }

      int length = c1.length;
      int ultimate = c1.length - 1;

      for (int i = 0; i < length; i++) {
         if (c1[i] != c2[i]) {
            boolean last = i == ultimate;
            if (a[i] == Void.class) {
               if (c1[i] == Object.class && c2[i] != Object.class) {
                  return 0;
               }

               if (c1[i] != Object.class && c2[i] == Object.class) {
                  return 1;
               }
            }

            boolean c1s = isPrimitive(c1[i], last);
            boolean c2s = isPrimitive(c2[i], last);
            if (c1s != c2s) {
               return c1s == (a[i] != Void.class) ? 0 : 1;
            }

            c1s = isStrictConvertible(c2[i], c1[i], last);
            c2s = isStrictConvertible(c1[i], c2[i], last);
            if (c1s != c2s) {
               return c1s ? 0 : 1;
            }
         }
      }

      return 2;
   }

   static Class<?> primitiveClass(Class<?> parm) {
      Class<?>[] prim = CONVERTIBLES.get(parm);
      return prim == null ? parm : prim[0];
   }

   MethodKey(Executable aMethod) {
      this(aMethod.getName(), aMethod.getParameterTypes());
   }

   MethodKey(String aMethod, Class<?>[] args) {
      this.method = aMethod.intern();
      int hash = this.method.hashCode();
      int size;
      if (args != null && (size = args.length) > 0) {
         this.params = new Class[size];

         for (int p = 0; p < size; p++) {
            Class<?> parm = primitiveClass(args[p]);
            hash = 37 * hash + parm.hashCode();
            this.params[p] = parm;
         }
      } else {
         this.params = NOARGS;
      }

      this.hashCode = hash;
   }

   public MethodKey(String aMethod, Object... args) {
      this.method = aMethod;
      int hash = this.method.hashCode();
      int size;
      if (args != null && (size = args.length) > 0) {
         this.params = new Class[size];

         for (int p = 0; p < size; p++) {
            Object arg = args[p];
            Class<?> parm = arg == null ? Void.class : arg.getClass();
            hash = 37 * hash + parm.hashCode();
            this.params[p] = parm;
         }
      } else {
         this.params = NOARGS;
      }

      this.hashCode = hash;
   }

   public String debugString() {
      StringBuilder builder = new StringBuilder(this.method);
      builder.append('(');

      for (int i = 0; i < this.params.length; i++) {
         if (i > 0) {
            builder.append(", ");
         }

         builder.append(Void.class == this.params[i] ? "null" : this.params[i].getName());
      }

      builder.append(')');
      return builder.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof MethodKey)) {
         return false;
      }

      MethodKey key = (MethodKey)obj;
      return this.method.equals(key.method) && Arrays.equals(this.params, key.params);
   }

   String getMethod() {
      return this.method;
   }

   private <T extends Executable> T getMostSpecific(T[] methods) {
      Class<?>[] args = this.getParameters();
      Deque<T> applicables = getApplicables(methods, args);
      if (applicables.isEmpty()) {
         return null;
      }

      if (applicables.size() == 1) {
         return applicables.getFirst();
      }

      Deque<T> maximals = new LinkedList<>();

      for (T app : applicables) {
         Class<?>[] parms = app.getParameterTypes();
         boolean lessSpecific = false;
         Iterator<T> maximal = maximals.iterator();

         while (!lessSpecific && maximal.hasNext()) {
            T max = (T)maximal.next();
            switch (moreSpecific(args, parms, max.getParameterTypes())) {
               case 0:
                  maximal.remove();
                  break;
               case 1:
                  lessSpecific = true;
            }
         }

         if (!lessSpecific) {
            maximals.addLast(app);
         }
      }

      if (maximals.size() > 1) {
         throw ambiguousException(args, applicables);
      } else {
         return maximals.getFirst();
      }
   }

   public Constructor<?> getMostSpecificConstructor(Constructor<?>[] methods) {
      return this.getMostSpecific(methods);
   }

   public Method getMostSpecificMethod(Method[] methods) {
      return this.getMostSpecific(methods);
   }

   Class<?>[] getParameters() {
      return this.params;
   }

   @Override
   public int hashCode() {
      return this.hashCode;
   }

   @Override
   public String toString() {
      StringBuilder builder = new StringBuilder(this.method);

      for (Class<?> c : this.params) {
         builder.append(c == Void.class ? "null" : c.getName());
      }

      return builder.toString();
   }

   static {
      CONVERTIBLES.put(boolean.class, asArray(Boolean.class));
      CONVERTIBLES.put(char.class, asArray(Character.class));
      CONVERTIBLES.put(byte.class, asArray(Byte.class));
      CONVERTIBLES.put(short.class, asArray(Short.class, Byte.class));
      CONVERTIBLES.put(int.class, asArray(Integer.class, Short.class, Byte.class));
      CONVERTIBLES.put(long.class, asArray(Long.class, Integer.class, Short.class, Byte.class));
      CONVERTIBLES.put(float.class, asArray(Float.class, Long.class, Integer.class, Short.class, Byte.class));
      CONVERTIBLES.put(double.class, asArray(Double.class, Float.class, Long.class, Integer.class, Short.class, Byte.class));
      STRICT_CONVERTIBLES.put(short.class, asArray(byte.class));
      STRICT_CONVERTIBLES.put(int.class, asArray(short.class, byte.class));
      STRICT_CONVERTIBLES.put(long.class, asArray(int.class, short.class, byte.class));
      STRICT_CONVERTIBLES.put(float.class, asArray(long.class, int.class, short.class, byte.class));
      STRICT_CONVERTIBLES.put(double.class, asArray(float.class, long.class, int.class, short.class, byte.class));
   }

   public static class AmbiguousException extends RuntimeException {
      private static final long serialVersionUID = -201801091655L;
      private final boolean severe;

      AmbiguousException(boolean flag) {
         this.severe = flag;
      }

      public boolean isSevere() {
         return this.severe;
      }
   }
}
