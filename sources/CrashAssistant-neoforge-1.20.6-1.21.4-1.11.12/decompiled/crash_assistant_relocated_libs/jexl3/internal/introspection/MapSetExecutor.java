package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.util.Map;

public final class MapSetExecutor extends AbstractExecutor.Set {
   private static final java.lang.reflect.Method MAP_SET = initMarker(Map.class, "put", Object.class, Object.class);
   private final Object property;
   private final Class<?> valueClass;

   public static MapSetExecutor discover(Introspector is, Class<?> clazz, Object identifier, Object value) {
      return Map.class.isAssignableFrom(clazz) && is.getMethod(clazz, "put", identifier, value) != null
         ? new MapSetExecutor(clazz, MAP_SET, identifier, value)
         : null;
   }

   private MapSetExecutor(Class<?> clazz, java.lang.reflect.Method method, Object key, Object value) {
      super(clazz, method);
      this.property = key;
      this.valueClass = classOf(value);
   }

   @Override
   public Object getTargetProperty() {
      return this.property;
   }

   @Override
   public Object invoke(Object obj, Object value) {
      Map<Object, Object> map = (Map<Object, Object>)obj;
      map.put(this.property, value);
      return value;
   }

   @Override
   public Object tryInvoke(Object obj, Object key, Object value) {
      if (obj != null
         && this.method != null
         && this.objectClass.equals(obj.getClass())
         && (this.property == null && key == null || this.property != null && key != null && this.property.getClass().equals(key.getClass()))
         && this.valueClass.equals(classOf(value))) {
         Map<Object, Object> map = (Map<Object, Object>)obj;
         map.put(key, value);
         return value;
      } else {
         return TRY_FAILED;
      }
   }
}
