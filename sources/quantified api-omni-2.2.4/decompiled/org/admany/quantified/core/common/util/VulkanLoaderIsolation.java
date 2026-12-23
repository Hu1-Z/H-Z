package org.admany.quantified.core.common.util;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.win32.StdCallLibrary;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Supplier;
import org.slf4j.Logger;

public final class VulkanLoaderIsolation {
   private static final Object LOCK = new Object();
   private static final String DISABLE_KEY = "VK_LOADER_LAYERS_DISABLE";
   private static final String DISABLE_IMPLICIT_VALUE = "~implicit~";
   private static final String[] CLEAR_KEYS = new String[]{"VK_INSTANCE_LAYERS", "VK_LOADER_LAYERS_ENABLE", "VK_LOADER_LAYERS_ALLOW"};

   private VulkanLoaderIsolation() {
   }

   public static <T> T runWithImplicitLayersDisabled(Logger logger, String reason, Supplier<T> action) {
      Objects.requireNonNull(action, "action");
      if (!isSupportedPlatform()) {
         return action.get();
      }

      synchronized (LOCK) {
         Map<String, String> previous = new LinkedHashMap<>();
         boolean applied = false;

         Object var7;
         try {
            previous.put("VK_LOADER_LAYERS_DISABLE", System.getenv("VK_LOADER_LAYERS_DISABLE"));
            String disableValue = mergeDisableValue(previous.get("VK_LOADER_LAYERS_DISABLE"));
            if (setEnv("VK_LOADER_LAYERS_DISABLE", disableValue)) {
               for (String key : CLEAR_KEYS) {
                  previous.put(key, System.getenv(key));
                  if (!clearEnv(key) && logger != null) {
                     logger.warn("[Vulkan] Failed to clear {} for {}", key, reason);
                  }
               }

               applied = true;
               if (logger != null) {
                  logger.info("[Vulkan] Suppressing implicit Vulkan layers for {} using {}={}", new Object[]{reason, "VK_LOADER_LAYERS_DISABLE", disableValue});
               }

               return action.get();
            }

            if (logger != null) {
               logger.warn("[Vulkan] Failed to set {} for {}", "VK_LOADER_LAYERS_DISABLE", reason);
            }

            var7 = action.get();
         } finally {
            if (applied) {
               restore(previous, logger, reason);
            }
         }

         return (T)var7;
      }
   }

   private static void restore(Map<String, String> previous, Logger logger, String reason) {
      for (Entry<String, String> entry : previous.entrySet()) {
         boolean restored = entry.getValue() == null ? clearEnv(entry.getKey()) : setEnv(entry.getKey(), entry.getValue());
         if (!restored && logger != null) {
            logger.warn("[Vulkan] Failed to restore {} after {}", entry.getKey(), reason);
         }
      }
   }

   private static String mergeDisableValue(String existing) {
      if (existing != null && !existing.isBlank()) {
         String trimmed = existing.trim();
         return trimmed.contains("~implicit~") ? trimmed : "~implicit~," + trimmed;
      } else {
         return "~implicit~";
      }
   }

   private static boolean isSupportedPlatform() {
      return Platform.isWindows() || Platform.isLinux() || Platform.isMac();
   }

   private static boolean setEnv(String key, String value) {
      return Platform.isWindows()
         ? VulkanLoaderIsolation.WindowsKernel32.INSTANCE.SetEnvironmentVariableW(key, value)
         : VulkanLoaderIsolation.PosixLib.INSTANCE.setenv(key, value, 1) == 0;
   }

   private static boolean clearEnv(String key) {
      return Platform.isWindows()
         ? VulkanLoaderIsolation.WindowsKernel32.INSTANCE.SetEnvironmentVariableW(key, null)
         : VulkanLoaderIsolation.PosixLib.INSTANCE.unsetenv(key) == 0;
   }

   private interface PosixLib extends Library {
      VulkanLoaderIsolation.PosixLib INSTANCE = (VulkanLoaderIsolation.PosixLib)Native.load(Platform.C_LIBRARY_NAME, VulkanLoaderIsolation.PosixLib.class);

      int setenv(String var1, String var2, int var3);

      int unsetenv(String var1);
   }

   private interface WindowsKernel32 extends StdCallLibrary {
      VulkanLoaderIsolation.WindowsKernel32 INSTANCE = (VulkanLoaderIsolation.WindowsKernel32)Native.load(
         "kernel32", VulkanLoaderIsolation.WindowsKernel32.class
      );

      boolean SetEnvironmentVariableW(String var1, String var2);
   }
}
