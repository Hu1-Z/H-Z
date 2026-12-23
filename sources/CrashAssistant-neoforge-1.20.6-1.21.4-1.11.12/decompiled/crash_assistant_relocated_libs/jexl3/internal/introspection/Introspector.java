package crash_assistant_relocated_libs.jexl3.internal.introspection;

import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import crash_assistant_relocated_libs.logging.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class Introspector {
   private static final Constructor<?> CTOR_MISS = Introspector.CacheMiss.class.getConstructors()[0];
   private final Log logger;
   private final JexlPermissions permissions;
   private final ReadWriteLock lock = new ReentrantReadWriteLock();
   private final Map<Class<?>, ClassMap> classMethodMaps = new HashMap<>();
   private final Map<MethodKey, Constructor<?>> constructorsMap = new HashMap<>();
   private final Map<String, Class<?>> constructibleClasses = new HashMap<>();
   private volatile ClassLoader loader;

   private static boolean isLoadedBy(ClassLoader loader, Class<?> clazz) {
      if (loader != null) {
         for (ClassLoader cloader = clazz.getClassLoader(); cloader != null; cloader = cloader.getParent()) {
            if (cloader.equals(loader)) {
               return true;
            }
         }
      }

      return false;
   }

   public Introspector(Log log, ClassLoader cloader) {
      this(log, cloader, null);
   }

   public Introspector(Log log, ClassLoader loader, JexlPermissions perms) {
      this.logger = log;
      this.loader = loader != null ? loader : JexlUberspect.class.getClassLoader();
      this.permissions = perms == null ? JexlPermissions.RESTRICTED : perms;
   }

   public Class<?> getClassByName(String className) {
      try {
         ClassLoader classLoader = this.loader;
         Class<?> clazz = Class.forName(className, false, classLoader);
         return this.permissions.allow(clazz) ? clazz : null;
      } catch (ClassNotFoundException xignore) {
         return null;
      }
   }

   public Constructor<?> getConstructor(Class<?> c, MethodKey key) {
      this.lock.readLock().lock();

      try {
         Constructor<?> ctor = this.constructorsMap.get(key);
         if (ctor != null) {
            return CTOR_MISS.equals(ctor) ? null : ctor;
         }
      } finally {
         this.lock.readLock().unlock();
      }

      this.lock.writeLock().lock();

      try {
         Constructor<?> var24 = this.constructorsMap.get(key);
         if (var24 != null) {
            return CTOR_MISS.equals(var24) ? null : var24;
         }

         String constructorName = key.getMethod();
         Class<?> clazz = this.constructibleClasses.get(constructorName);

         try {
            if (clazz == null) {
               if (c != null && c.getName().equals(key.getMethod())) {
                  clazz = c;
               } else {
                  clazz = this.loader.loadClass(constructorName);
               }

               this.constructibleClasses.put(constructorName, clazz);
            }

            List<Constructor<?>> constructors = new ArrayList<>();

            for (Constructor<?> ictor : clazz.getConstructors()) {
               if (this.permissions.allow(ictor)) {
                  constructors.add(ictor);
               }
            }

            var24 = key.getMostSpecificConstructor(constructors.toArray(new Constructor[0]));
            if (var24 != null) {
               this.constructorsMap.put(key, var24);
            } else {
               this.constructorsMap.put(key, CTOR_MISS);
            }
         } catch (ClassNotFoundException xnotfound) {
            if (this.logger != null && this.logger.isDebugEnabled()) {
               this.logger.debug("unable to find class: " + constructorName + "." + key.debugString(), xnotfound);
            }
         } catch (MethodKey.AmbiguousException xambiguous) {
            if (this.logger != null && xambiguous.isSevere() && this.logger.isInfoEnabled()) {
               this.logger.info("ambiguous constructor invocation: " + constructorName + "." + key.debugString(), xambiguous);
            }

            var24 = null;
         }

         return var24;
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   public Constructor<?> getConstructor(MethodKey key) {
      return this.getConstructor(null, key);
   }

   public Field getField(Class<?> c, String key) {
      return this.getMap(c).getField(key);
   }

   public String[] getFieldNames(Class<?> c) {
      if (c == null) {
         return new String[0];
      }

      ClassMap classMap = this.getMap(c);
      return classMap.getFieldNames();
   }

   public ClassLoader getLoader() {
      return this.loader;
   }

   private ClassMap getMap(Class<?> c) {
      this.lock.readLock().lock();

      ClassMap classMap;
      try {
         classMap = this.classMethodMaps.get(c);
      } finally {
         this.lock.readLock().unlock();
      }

      if (classMap == null) {
         this.lock.writeLock().lock();

         try {
            classMap = this.classMethodMaps.get(c);
            if (classMap == null) {
               classMap = this.permissions.allow(c) ? new ClassMap(c, this.permissions, this.logger) : ClassMap.empty();
               this.classMethodMaps.put(c, classMap);
            }
         } finally {
            this.lock.writeLock().unlock();
         }
      }

      return classMap;
   }

   public Method getMethod(Class<?> c, MethodKey key) {
      try {
         return this.getMap(c).getMethod(key);
      } catch (MethodKey.AmbiguousException xambiguous) {
         if (this.logger != null && xambiguous.isSevere() && this.logger.isInfoEnabled()) {
            this.logger.info("ambiguous method invocation: " + c.getName() + "." + key.debugString(), xambiguous);
         }

         return null;
      }
   }

   public Method getMethod(Class<?> c, String name, Object... params) {
      return this.getMethod(c, new MethodKey(name, params));
   }

   public String[] getMethodNames(Class<?> c) {
      if (c == null) {
         return new String[0];
      }

      ClassMap classMap = this.getMap(c);
      return classMap.getMethodNames();
   }

   public Method[] getMethods(Class<?> c, String methodName) {
      if (c == null) {
         return null;
      }

      ClassMap classMap = this.getMap(c);
      return classMap.getMethods(methodName);
   }

   public void setLoader(ClassLoader classLoader) {
      ClassLoader current = classLoader == null ? JexlUberspect.class.getClassLoader() : classLoader;
      this.lock.writeLock().lock();

      try {
         ClassLoader previous = this.loader;
         if (!current.equals(previous)) {
            Iterator<Entry<MethodKey, Constructor<?>>> constructors = this.constructorsMap.entrySet().iterator();

            while (constructors.hasNext()) {
               Entry<MethodKey, Constructor<?>> entry = constructors.next();
               Class<?> clazz = entry.getValue().getDeclaringClass();
               if (isLoadedBy(previous, clazz)) {
                  constructors.remove();
                  if (!CTOR_MISS.equals(entry.getValue())) {
                     this.constructibleClasses.remove(entry.getKey().getMethod());
                  }
               }
            }

            Iterator<Entry<Class<?>, ClassMap>> methods = this.classMethodMaps.entrySet().iterator();

            while (methods.hasNext()) {
               Entry<Class<?>, ClassMap> entry = methods.next();
               Class<?> clazz = entry.getKey();
               if (isLoadedBy(previous, clazz)) {
                  methods.remove();
               }
            }

            this.loader = current;
         }
      } finally {
         this.lock.writeLock().unlock();
      }
   }

   private static final class CacheMiss {
      public CacheMiss() {
      }
   }
}
