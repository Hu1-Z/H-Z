package org.apache.bcel.util;

import java.io.IOException;
import java.io.InputStream;
import org.apache.bcel.classfile.ClassParser;
import org.apache.bcel.classfile.JavaClass;
import org.apache.bcel.classfile.Utility;

abstract class AbstractClassPathRepository implements Repository {
   private final ClassPath classPath;

   AbstractClassPathRepository(ClassPath classPath) {
      this.classPath = classPath;
   }

   @Override
   public abstract void clear();

   @Override
   public abstract JavaClass findClass(String var1);

   @Override
   public ClassPath getClassPath() {
      return this.classPath;
   }

   @Override
   public JavaClass loadClass(Class<?> clazz) throws ClassNotFoundException {
      String className = clazz.getName();
      JavaClass repositoryClass = this.findClass(className);
      if (repositoryClass != null) {
         return repositoryClass;
      }

      String name = className;
      int i = name.lastIndexOf(46);
      if (i > 0) {
         name = name.substring(i + 1);
      }

      try (InputStream clsStream = clazz.getResourceAsStream(name + ".class")) {
         return this.loadClass(clsStream, className);
      } catch (IOException e) {
         return null;
      }
   }

   private JavaClass loadClass(InputStream inputStream, String className) throws ClassNotFoundException {
      try {
         if (inputStream != null) {
            ClassParser parser = new ClassParser(inputStream, className);
            JavaClass clazz = parser.parse();
            this.storeClass(clazz);
            return clazz;
         }
      } catch (IOException e) {
         throw new ClassNotFoundException("Exception while looking for class " + className + ": " + e, e);
      }

      throw new ClassNotFoundException("ClassRepository could not load " + className);
   }

   @Override
   public JavaClass loadClass(String className) throws ClassNotFoundException {
      if (className != null && !className.isEmpty()) {
         className = Utility.pathToPackage(className);
         JavaClass clazz = this.findClass(className);
         if (clazz != null) {
            return clazz;
         }

         try (InputStream inputStream = this.classPath.getInputStream(className)) {
            return this.loadClass(inputStream, className);
         } catch (IOException e) {
            throw new ClassNotFoundException("Exception while looking for class " + className + ": " + e, e);
         }
      } else {
         throw new IllegalArgumentException("Invalid class name " + className);
      }
   }

   @Override
   public abstract void removeClass(JavaClass var1);

   @Override
   public abstract void storeClass(JavaClass var1);
}
