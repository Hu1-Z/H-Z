package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.lang.reflect.Array;
import java.util.List;

public final class ListGetExecutor extends AbstractExecutor.Get {
   private static final java.lang.reflect.Method ARRAY_GET = initMarker(Array.class, "get", Object.class, int.class);
   private static final java.lang.reflect.Method LIST_GET = initMarker(List.class, "get", int.class);
   private final Integer property;

   public static ListGetExecutor discover(Introspector is, Class<?> clazz, Integer index) {
      if (index != null) {
         if (clazz.isArray()) {
            return new ListGetExecutor(clazz, ARRAY_GET, index);
         }

         if (List.class.isAssignableFrom(clazz) && is.getMethod(clazz, "get", index) != null) {
            return new ListGetExecutor(clazz, LIST_GET, index);
         }
      }

      return null;
   }

   private ListGetExecutor(Class<?> clazz, java.lang.reflect.Method method, Integer index) {
      super(clazz, method);
      this.property = index;
   }

   @Override
   public Object getTargetProperty() {
      return this.property;
   }

   @Override
   public Object invoke(Object obj) {
      return this.method == ARRAY_GET ? Array.get(obj, this.property) : ((List)obj).get(this.property);
   }

   @Override
   public Object tryInvoke(Object obj, Object identifier) {
      Integer index = castInteger(identifier);
      if (obj == null || this.method == null || !this.objectClass.equals(obj.getClass()) || index == null) {
         return TRY_FAILED;
      } else {
         return this.method == ARRAY_GET ? Array.get(obj, index) : ((List)obj).get(index);
      }
   }
}
