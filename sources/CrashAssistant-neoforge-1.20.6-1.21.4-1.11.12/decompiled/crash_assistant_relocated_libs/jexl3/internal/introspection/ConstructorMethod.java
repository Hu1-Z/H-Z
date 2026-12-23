package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlException;
import crash_assistant_relocated_libs.jexl3.introspection.JexlMethod;
import java.beans.IntrospectionException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public final class ConstructorMethod implements JexlMethod {
   private final Constructor<?> ctor;

   public static ConstructorMethod discover(Introspector is, Object ctorHandle, Object... args) {
      Class<?> clazz = null;
      String className;
      if (ctorHandle instanceof Class) {
         clazz = (Class<?>)ctorHandle;
         className = clazz.getName();
      } else {
         if (ctorHandle == null) {
            return null;
         }

         className = ctorHandle.toString();
      }

      Constructor<?> ctor = is.getConstructor(clazz, new MethodKey(className, args));
      return ctor != null ? new ConstructorMethod(ctor) : null;
   }

   ConstructorMethod(Constructor<?> theCtor) {
      this.ctor = theCtor;
   }

   @Override
   public Class<?> getReturnType() {
      return this.ctor.getDeclaringClass();
   }

   @Override
   public Object invoke(Object obj, Object... params) throws Exception {
      Class<?> ctorClass = this.ctor.getDeclaringClass();
      boolean invoke = true;
      if (obj != null) {
         if (obj instanceof Class) {
            invoke = ctorClass.equals(obj);
         } else {
            invoke = ctorClass.getName().equals(obj.toString());
         }
      }

      if (invoke) {
         return this.ctor.newInstance(params);
      } else {
         throw new IntrospectionException("constructor resolution error");
      }
   }

   @Override
   public boolean isCacheable() {
      return true;
   }

   @Override
   public boolean tryFailed(Object rval) {
      return rval == Uberspect.TRY_FAILED;
   }

   @Override
   public Object tryInvoke(String name, Object obj, Object... args) {
      if (this.ctor.getParameterCount() > 0 || args.length == 0) {
         try {
            Class<?> ctorClass = this.ctor.getDeclaringClass();
            boolean invoke = true;
            if (obj != null) {
               if (obj instanceof Class) {
                  invoke = ctorClass.equals(obj);
               } else {
                  invoke = ctorClass.getName().equals(obj.toString());
               }
            }

            invoke &= name == null || ctorClass.getName().equals(name);
            if (invoke) {
               return this.ctor.newInstance(args);
            }
         } catch (InstantiationException | IllegalArgumentException | IllegalAccessException xinstance) {
            return Uberspect.TRY_FAILED;
         } catch (InvocationTargetException xinvoke) {
            throw JexlException.tryFailed(xinvoke);
         }
      }

      return Uberspect.TRY_FAILED;
   }
}
