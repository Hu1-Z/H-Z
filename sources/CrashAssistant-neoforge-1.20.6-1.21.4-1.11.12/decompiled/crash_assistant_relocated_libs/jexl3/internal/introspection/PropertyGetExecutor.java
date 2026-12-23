package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.JexlException;
import java.lang.reflect.InvocationTargetException;

public final class PropertyGetExecutor extends AbstractExecutor.Get {
   private static final Object[] EMPTY_PARAMS = new Object[0];
   private final String property;

   public static PropertyGetExecutor discover(Introspector is, Class<?> clazz, String property) {
      java.lang.reflect.Method method = discoverGet(is, "get", clazz, property);
      return method == null ? null : new PropertyGetExecutor(clazz, method, property);
   }

   static java.lang.reflect.Method discoverGet(Introspector is, String which, Class<?> clazz, String property) {
      if (property != null && !property.isEmpty()) {
         int start = which.length();
         StringBuilder sb = new StringBuilder(which);
         sb.append(property);
         char c = sb.charAt(start);
         sb.setCharAt(start, Character.toUpperCase(c));
         java.lang.reflect.Method method = is.getMethod(clazz, sb.toString(), EMPTY_PARAMS);
         if (method == null) {
            sb.setCharAt(start, Character.toLowerCase(c));
            method = is.getMethod(clazz, sb.toString(), EMPTY_PARAMS);
         }

         return method;
      } else {
         return null;
      }
   }

   private PropertyGetExecutor(Class<?> clazz, java.lang.reflect.Method method, String identifier) {
      super(clazz, method);
      this.property = identifier;
   }

   @Override
   public Object getTargetProperty() {
      return this.property;
   }

   @Override
   public Object invoke(Object o) throws IllegalAccessException, InvocationTargetException {
      return this.method == null ? null : this.method.invoke(o, (Object[])null);
   }

   @Override
   public Object tryInvoke(Object o, Object identifier) {
      if (o != null && this.method != null && this.property.equals(castString(identifier)) && this.objectClass.equals(o.getClass())) {
         try {
            return this.method.invoke(o, (Object[])null);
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
