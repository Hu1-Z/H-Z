package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.introspection.JexlPropertyGet;
import java.beans.IntrospectionException;
import java.lang.reflect.Method;

public final class IndexedType implements JexlPropertyGet {
   final String container;
   final Class<?> clazz;
   private final Method[] getters;
   private volatile Method get;
   private final Method[] setters;
   private volatile Method set;

   public static JexlPropertyGet discover(Introspector is, Object object, String name) {
      if (object != null && name != null && !name.isEmpty()) {
         String base = name.substring(0, 1).toUpperCase() + name.substring(1);
         Class<?> clazz = object.getClass();
         Method[] getters = is.getMethods(object.getClass(), "get" + base);
         Method[] setters = is.getMethods(object.getClass(), "set" + base);
         if (getters != null) {
            return new IndexedType(name, clazz, getters, setters);
         }
      }

      return null;
   }

   private IndexedType(String name, Class<?> c, Method[] gets, Method[] sets) {
      this.container = name;
      this.clazz = c;
      this.getters = gets;
      this.setters = sets;
   }

   @Override
   public Object invoke(Object obj) throws Exception {
      if (obj != null && this.clazz.equals(obj.getClass())) {
         return new IndexedType.IndexedContainer(this, obj);
      } else {
         throw new IntrospectionException("property resolution error");
      }
   }

   Object invokeGet(Object object, Object key) throws Exception {
      if (this.getters != null && this.getters.length > 0) {
         Method jm = this.get;
         if (jm != null) {
            Class<?>[] types = jm.getParameterTypes();
            if (types[0].isAssignableFrom(key.getClass())) {
               return jm.invoke(object, key);
            }
         }

         Object[] args = new Object[]{key};
         String methodName = this.getters[0].getName();
         MethodKey km = new MethodKey(methodName, args);
         jm = km.getMostSpecificMethod(this.getters);
         if (jm != null) {
            Object invoked = jm.invoke(object, args);
            this.get = jm;
            return invoked;
         }
      }

      throw new IntrospectionException("property get error: " + object.getClass() + "@" + key.toString());
   }

   Object invokeSet(Object object, Object key, Object value) throws Exception {
      if (this.setters != null && this.setters.length > 0) {
         Method jm = this.set;
         if (jm != null) {
            Class<?>[] types = jm.getParameterTypes();
            if (types[0].isAssignableFrom(key.getClass()) && (value == null || types[1].isAssignableFrom(value.getClass()))) {
               return jm.invoke(object, key, value);
            }
         }

         Object[] args = new Object[]{key, value};
         String methodName = this.setters[0].getName();
         MethodKey km = new MethodKey(methodName, args);
         jm = km.getMostSpecificMethod(this.setters);
         if (jm != null) {
            Object invoked = jm.invoke(object, args);
            this.set = jm;
            return invoked;
         }
      }

      throw new IntrospectionException("property set error: " + object.getClass() + "@" + key.toString());
   }

   @Override
   public boolean isCacheable() {
      return true;
   }

   @Override
   public boolean tryFailed(Object val) {
      return val == Uberspect.TRY_FAILED;
   }

   @Override
   public Object tryInvoke(Object obj, Object key) {
      return obj != null && key != null && this.clazz.equals(obj.getClass()) && this.container.equals(key.toString())
         ? new IndexedType.IndexedContainer(this, obj)
         : Uberspect.TRY_FAILED;
   }

   public static final class IndexedContainer {
      final Object container;
      final IndexedType type;

      IndexedContainer(IndexedType theType, Object theContainer) {
         this.type = theType;
         this.container = theContainer;
      }

      public Object get(Object key) throws Exception {
         return this.type.invokeGet(this.container, key);
      }

      public Class<?> getContainerClass() {
         return this.type.clazz;
      }

      public String getContainerName() {
         return this.type.container;
      }

      public Object set(Object key, Object value) throws Exception {
         return this.type.invokeSet(this.container, key, value);
      }
   }
}
