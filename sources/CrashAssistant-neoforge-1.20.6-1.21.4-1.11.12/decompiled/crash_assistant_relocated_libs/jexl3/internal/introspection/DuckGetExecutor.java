package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlException;
import java.lang.reflect.InvocationTargetException;

public final class DuckGetExecutor extends AbstractExecutor.Get {
   private final Object property;

   public static DuckGetExecutor discover(Introspector is, Class<?> clazz, Object identifier) {
      java.lang.reflect.Method method = is.getMethod(clazz, "get", identifier);
      return method == null ? null : new DuckGetExecutor(clazz, method, identifier);
   }

   private DuckGetExecutor(Class<?> clazz, java.lang.reflect.Method method, Object identifier) {
      super(clazz, method);
      this.property = identifier;
   }

   @Override
   public Object getTargetProperty() {
      return this.property;
   }

   @Override
   public Object invoke(Object obj) throws IllegalAccessException, InvocationTargetException {
      Object[] args = new Object[]{this.property};
      return this.method == null ? null : this.method.invoke(obj, args);
   }

   @Override
   public Object tryInvoke(Object obj, Object key) {
      if (obj != null
         && this.objectClass.equals(obj.getClass())
         && this.method != null
         && (this.property == null && key == null || this.property != null && this.property.equals(key))) {
         try {
            Object[] args = new Object[]{this.property};
            return this.method.invoke(obj, args);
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
