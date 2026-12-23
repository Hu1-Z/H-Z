package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.logging.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

final class ClassMap {
   static final Method CACHE_MISS = cacheMiss();
   private static final ClassMap EMPTY = new ClassMap();
   private final Map<MethodKey, Method> byKey;
   private final Map<String, Method[]> byName;
   private final Map<String, Field> fieldCache;

   public static Method cacheMiss() {
      try {
         return ClassMap.class.getMethod("cacheMiss");
      } catch (Exception xio) {
         return null;
      }
   }

   private static void create(ClassMap cache, JexlPermissions permissions, Class<?> clazz, Log log) {
      for (Class<?> superz = clazz; superz != null; superz = superz.getSuperclass()) {
         if (Modifier.isPublic(superz.getModifiers()) && ClassTool.isExported(superz)) {
            populateWithClass(clazz, cache, permissions, superz, log);
         }

         Class<?>[] interfaces = superz.getInterfaces();

         for (Class<?> anInterface : interfaces) {
            populateWithInterface(clazz, cache, permissions, anInterface, log);
         }
      }

      if (!cache.byKey.isEmpty()) {
         List<Method> lm = new ArrayList<>(cache.byKey.values());
         lm.sort(Comparator.comparing(Method::getName));
         int start = 0;

         while (start < lm.size()) {
            String name = lm.get(start).getName();

            int end;
            for (end = start + 1; end < lm.size(); end++) {
               String walk = lm.get(end).getName();
               if (!walk.equals(name)) {
                  break;
               }
            }

            Method[] lmn = lm.subList(start, end).toArray(new Method[0]);
            cache.byName.put(name, lmn);
            start = end;
         }
      }
   }

   static ClassMap empty() {
      return EMPTY;
   }

   private static void populateWithClass(Class<?> source, ClassMap cache, JexlPermissions permissions, Class<?> clazz, Log log) {
      try {
         Method[] methods = clazz.getDeclaredMethods();

         for (Method mi : methods) {
            if (Modifier.isPublic(mi.getModifiers())) {
               MethodKey key = new MethodKey(mi);
               Method pmi = cache.byKey.putIfAbsent(key, permissions.allow(source, mi) ? mi : CACHE_MISS);
               if (pmi != null && pmi != CACHE_MISS && log.isDebugEnabled() && !key.equals(new MethodKey(pmi))) {
                  log.debug("Method " + pmi + " is already registered, key: " + key.debugString());
               }
            }
         }
      } catch (SecurityException se) {
         if (log.isDebugEnabled()) {
            log.debug("While accessing methods of " + clazz + ": ", se);
         }
      }
   }

   private static void populateWithInterface(Class<?> source, ClassMap cache, JexlPermissions permissions, Class<?> iface, Log log) {
      if (Modifier.isPublic(iface.getModifiers())) {
         populateWithClass(source, cache, permissions, iface, log);
         Class<?>[] supers = iface.getInterfaces();

         for (Class<?> aSuper : supers) {
            populateWithInterface(source, cache, permissions, aSuper, log);
         }
      }
   }

   private ClassMap() {
      this.byKey = Collections.unmodifiableMap(new AbstractMap<MethodKey, Method>() {
         @Override
         public Set<Entry<MethodKey, Method>> entrySet() {
            return Collections.emptySet();
         }

         public Method get(Object name) {
            return ClassMap.CACHE_MISS;
         }

         @Override
         public String toString() {
            return "emptyClassMap{}";
         }
      });
      this.byName = Collections.emptyMap();
      this.fieldCache = Collections.emptyMap();
   }

   ClassMap(Class<?> aClass, JexlPermissions permissions, Log log) {
      this.byKey = new ConcurrentHashMap<>();
      this.byName = new HashMap<>();
      create(this, permissions, aClass, log);
      Field[] fields = aClass.getFields();
      if (fields.length > 0) {
         Map<String, Field> cache = new HashMap<>();

         for (Field field : fields) {
            if (permissions.allow(aClass, field)) {
               cache.put(field.getName(), field);
            }
         }

         this.fieldCache = cache;
      } else {
         this.fieldCache = Collections.emptyMap();
      }
   }

   Field getField(String fieldName) {
      return this.fieldCache.get(fieldName);
   }

   String[] getFieldNames() {
      return this.fieldCache.keySet().toArray(new String[0]);
   }

   Method getMethod(MethodKey methodKey) throws MethodKey.AmbiguousException {
      Method cacheEntry = this.byKey.get(methodKey);
      if (cacheEntry == CACHE_MISS) {
         return null;
      }

      if (cacheEntry == null) {
         try {
            Method[] methodList = this.byName.get(methodKey.getMethod());
            if (methodList != null) {
               cacheEntry = methodKey.getMostSpecificMethod(methodList);
            }

            this.byKey.put(methodKey, cacheEntry == null ? CACHE_MISS : cacheEntry);
         } catch (MethodKey.AmbiguousException ae) {
            this.byKey.put(methodKey, CACHE_MISS);
            throw ae;
         }
      }

      return cacheEntry;
   }

   String[] getMethodNames() {
      return this.byName.keySet().toArray(new String[0]);
   }

   Method[] getMethods(String methodName) {
      Method[] lm = this.byName.get(methodName);
      return lm != null && lm.length > 0 ? (Method[])lm.clone() : null;
   }
}
