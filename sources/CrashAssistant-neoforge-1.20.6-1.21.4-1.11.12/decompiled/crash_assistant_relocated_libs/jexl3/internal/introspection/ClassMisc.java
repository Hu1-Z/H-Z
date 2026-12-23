package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

public class ClassMisc {
   private static void addSuperClasses(Set<Class<?>> superSet, Class<?> baseClass) {
      for (Class<?> clazz = baseClass.getSuperclass(); clazz != null && !Object.class.equals(clazz); clazz = clazz.getSuperclass()) {
         if (Modifier.isPublic(clazz.getModifiers())) {
            superSet.add(clazz);
         }
      }

      for (Class<?> clazz = baseClass; clazz != null && !Object.class.equals(clazz); clazz = clazz.getSuperclass()) {
         addSuperInterfaces(superSet, clazz);
      }
   }

   private static void addSuperInterfaces(Set<Class<?>> superSet, Class<?> clazz) {
      for (Class<?> inter : clazz.getInterfaces()) {
         superSet.add(inter);
         addSuperInterfaces(superSet, inter);
      }
   }

   public static Class<?> getCommonSuperClass(Class<?> baseClass, Class<?> other) {
      if (baseClass != null && other != null) {
         if (baseClass != Object.class && other != Object.class) {
            Set<Class<?>> superSet = new LinkedHashSet<>();
            addSuperClasses(superSet, baseClass);

            for (Class<?> superClass : superSet) {
               if (superClass.isAssignableFrom(other)) {
                  return superClass;
               }
            }
         }

         return Object.class;
      } else {
         return null;
      }
   }

   public static Set<Class<?>> getSuperClasses(Class<?> baseClass, Class<?>... otherClasses) {
      if (baseClass == null) {
         return Collections.emptySet();
      }

      Set<Class<?>> superSet = new LinkedHashSet<>();
      addSuperClasses(superSet, baseClass);
      if (otherClasses.length > 0) {
         for (Class<?> other : otherClasses) {
            Iterator<Class<?>> superClass = superSet.iterator();

            while (superClass.hasNext()) {
               if (!superClass.next().isAssignableFrom(other)) {
                  superClass.remove();
               }
            }

            if (superSet.isEmpty()) {
               return Collections.emptySet();
            }
         }
      }

      return superSet;
   }

   private ClassMisc() {
   }
}
