package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlException;
import java.lang.reflect.InvocationTargetException;

public final class DuckSetExecutor extends AbstractExecutor.Set {
   private final Object property;
   private final Class<?> valueClass;

   public static DuckSetExecutor discover(Introspector is, Class<?> clazz, Object key, Object value) {
      java.lang.reflect.Method method = is.getMethod(clazz, "set", key, value);
      if (method == null) {
         method = is.getMethod(clazz, "put", makeArgs(key, value));
      }

      return method == null ? null : new DuckSetExecutor(clazz, method, key, value);
   }

   private DuckSetExecutor(Class<?> clazz, java.lang.reflect.Method method, Object key, Object value) {
      super(clazz, method);
      this.property = key;
      this.valueClass = classOf(value);
   }

   @Override
   public Object getTargetProperty() {
      return this.property;
   }

   @Override
   public Object invoke(Object obj, Object value) throws IllegalAccessException, InvocationTargetException {
      Object[] pargs = new Object[]{this.property, value};
      if (this.method != null) {
         this.method.invoke(obj, pargs);
      }

      return value;
   }

   @Override
   public Object tryInvoke(Object obj, Object key, Object value) {
      if (obj != null
         && this.objectClass.equals(obj.getClass())
         && this.method != null
         && (this.property != null && this.property.equals(key) || this.property == null && key == null)
         && this.valueClass.equals(classOf(value))) {
         try {
            Object[] args = new Object[]{this.property, value};
            this.method.invoke(obj, args);
            return value;
         } catch (IllegalAccessException | IllegalArgumentException xill) {
            return TRY_FAILED;
         } catch (InvocationTargetException xinvoke) {
            throw JexlException.tryFailed(xinvoke);
         }
      } else {
         return TRY_FAILED;
      }
   }
}
