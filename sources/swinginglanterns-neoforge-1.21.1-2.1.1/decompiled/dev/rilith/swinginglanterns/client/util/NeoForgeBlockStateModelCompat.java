package dev.rilith.swinginglanterns.client.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public final class NeoForgeBlockStateModelCompat {
   private static final String EXTENSION_CLASS = String.join(".", "net", "neoforged", "neoforge", "client", "extensions", "BlockStateModelExtension");

   private NeoForgeBlockStateModelCompat() {
   }

   public static boolean collectParts(Object model, Object view, Object pos, Object state, Object random, List<?> parts) {
      Method method = NeoForgeBlockStateModelCompat.ContextCollectParts.METHOD;
      Class<?> extension = NeoForgeBlockStateModelCompat.ContextCollectParts.EXTENSION;
      if (method != null && extension != null && model != null && extension.isInstance(model)) {
         try {
            method.invoke(model, view, pos, state, random, parts);
            return true;
         } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot invoke NeoForge's context-aware block model", e);
         } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
               throw runtimeException;
            } else if (cause instanceof Error error) {
               throw error;
            } else {
               throw new IllegalStateException("NeoForge's context-aware block model failed", cause);
            }
         }
      } else {
         return false;
      }
   }

   public static boolean isContextAware(Object model) {
      Class<?> extension = NeoForgeBlockStateModelCompat.ContextCollectParts.EXTENSION;
      return NeoForgeBlockStateModelCompat.ContextCollectParts.METHOD != null && extension != null && model != null && extension.isInstance(model)
         ? NeoForgeBlockStateModelCompat.ContextCollectParts.OVERRIDDEN.get(model.getClass())
         : false;
   }

   static boolean overrides(Class<?> type, Method method) {
      try {
         return type.getMethod(method.getName(), method.getParameterTypes()).getDeclaringClass() != method.getDeclaringClass();
      } catch (NoSuchMethodException e) {
         return true;
      }
   }

   private static final class ContextCollectParts {
      private static final Class<?> EXTENSION = loadExtension();
      private static final Method METHOD = findCollectParts(EXTENSION);
      private static final ClassValue<Boolean> OVERRIDDEN = new ClassValue<Boolean>() {
         protected Boolean computeValue(Class<?> type) {
            return NeoForgeBlockStateModelCompat.overrides(type, NeoForgeBlockStateModelCompat.ContextCollectParts.METHOD);
         }
      };

      private static Class<?> loadExtension() {
         try {
            return Class.forName(NeoForgeBlockStateModelCompat.EXTENSION_CLASS, false, NeoForgeBlockStateModelCompat.class.getClassLoader());
         } catch (ClassNotFoundException ignored) {
            return null;
         }
      }

      private static Method findCollectParts(Class<?> extension) {
         if (extension == null) {
            return null;
         }

         for (Method method : extension.getMethods()) {
            if (method.getName().equals("collectParts") && method.getParameterCount() == 5 && List.class.isAssignableFrom(method.getParameterTypes()[4])) {
               return method;
            }
         }

         return null;
      }
   }
}
