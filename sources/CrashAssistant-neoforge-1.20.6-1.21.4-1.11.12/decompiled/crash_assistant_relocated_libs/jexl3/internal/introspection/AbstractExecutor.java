package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertySet;

abstract class AbstractExecutor {
   public static final Object TRY_FAILED = JexlEngine.TRY_FAILED;
   protected final Class<?> objectClass;
   protected final java.lang.reflect.Method method;

   static Integer castInteger(Object arg) {
      return arg instanceof Number ? ((Number)arg).intValue() : null;
   }

   static String castString(Object arg) {
      return !(arg instanceof CharSequence) && !(arg instanceof Integer) ? null : arg.toString();
   }

   static Class<?> classOf(Object instance) {
      return instance == null ? Object.class : instance.getClass();
   }

   static java.lang.reflect.Method initMarker(Class<?> clazz, String name, Class<?>... parms) {
      try {
         return clazz.getMethod(name, parms);
      } catch (Exception e) {
         throw new IllegalArgumentException(e);
      }
   }

   static Object[] makeArgs(Object... args) {
      return args;
   }

   protected AbstractExecutor(Class<?> theClass, java.lang.reflect.Method theMethod) {
      this.objectClass = theClass;
      this.method = theMethod;
   }

   public boolean equals(AbstractExecutor arg) {
      if (!this.getClass().equals(arg.getClass())) {
         return false;
      } else if (!this.getMethod().equals(arg.getMethod())) {
         return false;
      } else if (!this.getTargetClass().equals(arg.getTargetClass())) {
         return false;
      } else {
         Object lhsp = this.getTargetProperty();
         Object rhsp = arg.getTargetProperty();
         if (lhsp == null && rhsp == null) {
            return true;
         } else {
            return lhsp != null && rhsp != null ? lhsp.equals(rhsp) : false;
         }
      }
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof AbstractExecutor && this.equals((AbstractExecutor)obj);
   }

   public final java.lang.reflect.Method getMethod() {
      return this.method;
   }

   public final String getMethodName() {
      return this.method.getName();
   }

   public final Class<?> getTargetClass() {
      return this.objectClass;
   }

   public Object getTargetProperty() {
      return null;
   }

   @Override
   public int hashCode() {
      return this.method.hashCode();
   }

   public final boolean isAlive() {
      return this.method != null;
   }

   public boolean isCacheable() {
      return this.method != null;
   }

   public final boolean tryFailed(Object exec) {
      return exec == JexlEngine.TRY_FAILED;
   }

   public abstract static class Get extends AbstractExecutor implements JexlPropertyGet {
      protected Get(Class<?> theClass, java.lang.reflect.Method theMethod) {
         super(theClass, theMethod);
      }
   }

   public abstract static class Method extends AbstractExecutor implements JexlMethod {
      protected final MethodKey key;

      protected Method(Class<?> c, java.lang.reflect.Method m, MethodKey k) {
         super(c, m);
         this.key = k;
      }

      @Override
      public final Class<?> getReturnType() {
         return this.method.getReturnType();
      }

      @Override
      public Object getTargetProperty() {
         return this.key;
      }
   }

   public abstract static class Set extends AbstractExecutor implements JexlPropertySet {
      protected Set(Class<?> theClass, java.lang.reflect.Method theMethod) {
         super(theClass, theMethod);
      }
   }
}
