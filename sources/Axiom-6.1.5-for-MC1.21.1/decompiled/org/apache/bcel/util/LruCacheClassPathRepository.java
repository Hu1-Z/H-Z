package org.apache.bcel.util;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import org.apache.bcel.classfile.JavaClass;

public class LruCacheClassPathRepository extends AbstractClassPathRepository {
   private final LinkedHashMap<String, JavaClass> loadedClasses;

   public LruCacheClassPathRepository(ClassPath path, int cacheSize) {
      super(path);
      if (cacheSize < 1) {
         throw new IllegalArgumentException("cacheSize must be a positive number.");
      }

      int initialCapacity = (int)(0.75 * cacheSize);
      boolean accessOrder = true;
      this.loadedClasses = new LinkedHashMap<String, JavaClass>(initialCapacity, cacheSize, true) {
         private static final long serialVersionUID = 1L;

         @Override
         protected boolean removeEldestEntry(Entry<String, JavaClass> eldest) {
            return this.size() > cacheSize;
         }
      };
   }

   @Override
   public void clear() {
      this.loadedClasses.clear();
   }

   @Override
   public JavaClass findClass(String className) {
      return this.loadedClasses.get(className);
   }

   @Override
   public void removeClass(JavaClass javaClass) {
      this.loadedClasses.remove(javaClass.getClassName());
   }

   @Override
   public void storeClass(JavaClass javaClass) {
      this.loadedClasses.put(javaClass.getClassName(), javaClass);
      javaClass.setRepository(this);
   }
}
