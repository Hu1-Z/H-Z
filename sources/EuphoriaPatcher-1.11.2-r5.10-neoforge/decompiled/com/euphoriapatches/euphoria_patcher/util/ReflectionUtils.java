package com.euphoriapatches.euphoria_patcher.util;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

public class ReflectionUtils {
   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ReflectionUtils] " + message);
   }

   public static Method accessible(Method method) {
      try {
         method.setAccessible(true);
      } catch (RuntimeException e) {
         debugLog("Could not make " + method.getName() + " accessible: " + e);
      }

      return method;
   }

   public static Field accessible(Field field) {
      try {
         field.setAccessible(true);
      } catch (RuntimeException e) {
         debugLog("Could not make " + field.getName() + " accessible: " + e);
      }

      return field;
   }

   public static boolean checkClassExists(String className) {
      try {
         String resourceName = className.replace('.', '/') + ".class";
         boolean exists = ReflectionUtils.class.getClassLoader().getResource(resourceName) != null;
         debugLog("Class check for " + className + ": " + (exists ? "found" : "not found"));
         return exists;
      } catch (Exception e) {
         debugLog("Exception checking class " + className + ": " + e.getMessage());
         return false;
      }
   }

   public static Constructor<?> findConstructor(Class<?> clazz, int parameterCount) {
      for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
         if (constructor.getParameterCount() == parameterCount) {
            constructor.setAccessible(true);
            return constructor;
         }
      }

      return null;
   }

   public static Object invokeBySignature(Object target, Class<?> returnType, Class<?>[] parameterTypes, Object... args) {
      for (Method method : target.getClass().getDeclaredMethods()) {
         if (method.getReturnType() == returnType && parametersMatch(method.getParameterTypes(), parameterTypes)) {
            try {
               method.setAccessible(true);
               return method.invoke(target, args);
            } catch (Exception e) {
               debugLog("Error invoking " + method.getName() + ": " + e.getMessage());
               return null;
            }
         }
      }

      debugLog("No " + returnType.getSimpleName() + " method " + Arrays.toString(parameterTypes) + " on " + target.getClass().getName());
      return null;
   }

   private static boolean parametersMatch(Class<?>[] actual, Class<?>[] wanted) {
      if (actual.length != wanted.length) {
         return false;
      }

      for (int i = 0; i < wanted.length; i++) {
         if (actual[i] != wanted[i] && (actual[i].isPrimitive() || wanted[i].isPrimitive() || !actual[i].isAssignableFrom(wanted[i]))) {
            return false;
         }
      }

      return true;
   }

   public static Object enumConstant(Class<?> enumClass, String name) {
      Object[] constants = enumClass.getEnumConstants();
      if (constants == null) {
         return null;
      }

      for (Object constant : constants) {
         if (((Enum)constant).name().equals(name)) {
            return constant;
         }
      }

      return null;
   }

   public static boolean hasDeclaredMethod(String className, String methodName) {
      try {
         for (Method method : Class.forName(className).getDeclaredMethods()) {
            if (method.getName().equals(methodName)) {
               return true;
            }
         }
      } catch (ClassNotFoundException | LinkageError e) {
         debugLog("Class " + className + " not available: " + e.getMessage());
      }

      return false;
   }

   public static Class<?> firstClass(String... classNames) {
      for (String className : classNames) {
         try {
            return Class.forName(className);
         } catch (ClassNotFoundException var6) {
         }
      }

      return null;
   }

   public static Method findMethodForInstance(Class<?> declaringClass, String methodName, Object argInstance) throws NoSuchMethodException {
      for (Method method : declaringClass.getMethods()) {
         if (method.getName().equals(methodName) && method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(argInstance.getClass())) {
            return method;
         }
      }

      throw new NoSuchMethodException(declaringClass.getName() + "." + methodName + "(" + argInstance.getClass().getName() + ")");
   }

   public static Method tryMethods(Class<?> declaringClass, String... methodNames) throws NoSuchMethodException {
      return tryMethods(declaringClass, new Class[0], methodNames);
   }

   public static Method tryMethods(Class<?> declaringClass, Class<?>[] parameterTypes, String... methodNames) throws NoSuchMethodException {
      NoSuchMethodException lastFailure = null;

      for (String methodName : methodNames) {
         try {
            return declaringClass.getMethod(methodName, parameterTypes);
         } catch (NoSuchMethodException e) {
            lastFailure = e;
         }
      }

      throw lastFailure != null ? lastFailure : new NoSuchMethodException(declaringClass.getName() + ": no candidate method names provided");
   }

   public static Method tryDeclaredMethods(Class<?> declaringClass, Class<?>[] parameterTypes, String... methodNames) throws NoSuchMethodException {
      NoSuchMethodException lastFailure = null;

      for (String methodName : methodNames) {
         try {
            Method method = declaringClass.getDeclaredMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method;
         } catch (NoSuchMethodException e) {
            lastFailure = e;
         }
      }

      throw lastFailure != null ? lastFailure : new NoSuchMethodException(declaringClass.getName() + ": no candidate method names provided");
   }

   public static Field tryFields(Class<?> declaringClass, String... fieldNames) throws NoSuchFieldException {
      for (Class<?> clazz = declaringClass; clazz != null; clazz = clazz.getSuperclass()) {
         for (String fieldName : fieldNames) {
            try {
               Field field = clazz.getDeclaredField(fieldName);
               field.setAccessible(true);
               return field;
            } catch (NoSuchFieldException var8) {
            }
         }
      }

      throw new NoSuchFieldException(declaringClass.getName() + ": none of " + String.join(", ", fieldNames));
   }

   public static Object getFieldValue(Object target, String fieldName) {
      if (target == null) {
         return null;
      }

      Object instance = target;

      try {
         Class<?> clazz;
         if (target instanceof String) {
            clazz = Class.forName((String)target);
            instance = null;
         } else if (target instanceof Class) {
            clazz = (Class<?>)target;
            instance = null;
         } else {
            clazz = target.getClass();
         }

         while (clazz != null) {
            try {
               Field field = clazz.getDeclaredField(fieldName);
               field.setAccessible(true);
               return field.get(instance);
            } catch (NoSuchFieldException e) {
               clazz = clazz.getSuperclass();
            }
         }
      } catch (ClassNotFoundException e) {
         debugLog("Class not found: " + target);
         return null;
      } catch (Exception e) {
         debugLog("Error accessing field " + fieldName + ": " + e.getMessage());
         return null;
      }

      debugLog("Field " + fieldName + " not found in class hierarchy");
      return null;
   }

   public static boolean setFieldValue(Object target, String fieldName, Object value) {
      if (target == null) {
         return false;
      }

      Object instance = target;

      try {
         Class<?> clazz;
         if (target instanceof String) {
            clazz = Class.forName((String)target);
            instance = null;
         } else if (target instanceof Class) {
            clazz = (Class<?>)target;
            instance = null;
         } else {
            clazz = target.getClass();
         }

         while (clazz != null) {
            try {
               Field field = clazz.getDeclaredField(fieldName);
               field.setAccessible(true);
               field.set(instance, value);
               return true;
            } catch (NoSuchFieldException e) {
               clazz = clazz.getSuperclass();
            }
         }
      } catch (ClassNotFoundException e) {
         debugLog("Class not found: " + target);
         return false;
      } catch (Exception e) {
         debugLog("Error setting field " + fieldName + ": " + e.getMessage());
         return false;
      }

      debugLog("Field " + fieldName + " not found in class hierarchy");
      return false;
   }

   public static Object getFieldValue(Object target, String... fieldNames) {
      for (String fieldName : fieldNames) {
         Object value = getFieldValue(target, fieldName);
         if (value != null) {
            return value;
         }
      }

      return null;
   }

   public static Object invokeMethod(Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
      if (target == null) {
         return null;
      }

      Object instance = target;

      Class<?> clazz;
      try {
         if (target instanceof String) {
            clazz = Class.forName((String)target);
            instance = null;
         } else if (target instanceof Class) {
            clazz = (Class<?>)target;
            instance = null;
         } else {
            clazz = target.getClass();
         }
      } catch (ClassNotFoundException e) {
         debugLog("Class not found: " + target);
         return null;
      }

      while (clazz != null) {
         try {
            Method method = clazz.getDeclaredMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method.invoke(instance, args);
         } catch (NoSuchMethodException e) {
            clazz = clazz.getSuperclass();
         } catch (Exception e) {
            debugLog("Error invoking " + methodName + ": " + e.getMessage());
            return null;
         }
      }

      debugLog("Method " + methodName + " not found in class hierarchy");
      return null;
   }

   public static Object invokeMethod(Object target, String methodName) {
      return invokeMethod(target, methodName, new Class[0]);
   }

   public static Object invokeMethod(Object target, String[] methodNames, Class<?>[] parameterTypes, Object... args) {
      for (String methodName : methodNames) {
         Object result = invokeMethod(target, methodName, parameterTypes, args);
         if (result != null) {
            return result;
         }
      }

      return null;
   }

   public static Object invokePublicMethod(Object target, String[] methodNames, Class<?>[] parameterTypes, Object... args) {
      if (target == null) {
         return null;
      }

      try {
         return tryMethods(target.getClass(), parameterTypes, methodNames).invoke(target, args);
      } catch (ReflectiveOperationException e) {
         debugLog("Could not call " + methodNames[0] + " on " + target.getClass().getName() + ": " + e);
         return null;
      }
   }
}
