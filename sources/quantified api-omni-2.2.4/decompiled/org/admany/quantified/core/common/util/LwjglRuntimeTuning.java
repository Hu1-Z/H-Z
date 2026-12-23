package org.admany.quantified.core.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.admany.quantified.core.common.threading.core.WorkerClassLoaderContext;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryStack;

public final class LwjglRuntimeTuning {
   private static final Logger LOGGER = Logger.getLogger(LwjglRuntimeTuning.class.getName());
   private static final int KIB = 1024;
   private static final int MIB = 1048576;
   private static final int DEFAULT_STACK_SIZE_BYTES = 1048576;
   private static final int DEFAULT_GPU_THREAD_STACK_BYTES = 4194304;
   private static final int DEFAULT_PROBE_THREAD_STACK_BYTES = 8388608;
   private static final AtomicBoolean CONFIGURED = new AtomicBoolean(false);
   private static final AtomicBoolean THREAD_STACK_REFLECTION_WARNING_LOGGED = new AtomicBoolean(false);
   private static volatile ThreadLocal<MemoryStack> memoryStackThreadLocal;

   private LwjglRuntimeTuning() {
   }

   private static void prefetchStackSizeProperties() {
      int stackSizeBytes = maxBytes(
         1048576,
         parseBytesProperty("quantified.lwjgl.stackSizeBytes"),
         parseKilobytesProperty("quantified.lwjgl.stackSizeKb"),
         parseKilobytesProperty("org.lwjgl.system.stackSize")
      );
      int stackSizeKb = bytesToKb(stackSizeBytes);
      System.setProperty("quantified.lwjgl.stackSizeBytes", Integer.toString(stackSizeBytes));
      System.setProperty("quantified.lwjgl.stackSizeKb", Integer.toString(stackSizeKb));
      System.setProperty("org.lwjgl.system.stackSize", Integer.toString(stackSizeKb));
   }

   public static MemoryStack pushMemoryStack() {
      ensureConfigured();
      ensureThreadLocalStack();
      return MemoryStack.stackPush();
   }

   public static int ensureConfigured() {
      int stackSizeBytes = maxBytes(
         1048576,
         parseBytesProperty("quantified.lwjgl.stackSizeBytes"),
         parseKilobytesProperty("quantified.lwjgl.stackSizeKb"),
         parseKilobytesProperty("org.lwjgl.system.stackSize")
      );
      if (!CONFIGURED.compareAndSet(false, true)) {
         return stackSizeBytes;
      }

      int stackSizeKb = bytesToKb(stackSizeBytes);
      System.setProperty("quantified.lwjgl.stackSizeBytes", Integer.toString(stackSizeBytes));
      System.setProperty("quantified.lwjgl.stackSizeKb", Integer.toString(stackSizeKb));
      System.setProperty("org.lwjgl.system.stackSize", Integer.toString(stackSizeKb));

      try {
         Configuration.STACK_SIZE.set(stackSizeKb);
      } catch (Throwable var3) {
      }

      LOGGER.info("[LwjglRuntimeTuning] Configured LWJGL stack size to " + stackSizeBytes / 1048576 + " MiB (" + stackSizeKb + " KiB)");
      return stackSizeBytes;
   }

   public static void ensureThreadLocalStack() {
      int desiredBytes = ensureConfigured();

      try {
         ThreadLocal<MemoryStack> threadLocal = memoryStackThreadLocal();
         MemoryStack current = threadLocal.get();
         if (current != null && current.getSize() >= desiredBytes) {
            return;
         }

         if (current != null && current.getFrameIndex() != 0) {
            if (THREAD_STACK_REFLECTION_WARNING_LOGGED.compareAndSet(false, true)) {
               LOGGER.warning(
                  "[LwjglRuntimeTuning] Cannot replace active LWJGL MemoryStack on thread '"
                     + Thread.currentThread().getName()
                     + "'; current="
                     + current.getSize()
                     + " bytes, desired="
                     + desiredBytes
                     + " bytes"
               );
            }

            return;
         }

         threadLocal.set(MemoryStack.create(desiredBytes));
         LOGGER.info(
            "[LwjglRuntimeTuning] Installed thread-local LWJGL MemoryStack for '"
               + Thread.currentThread().getName()
               + "' size="
               + desiredBytes / 1048576
               + " MiB"
         );
      } catch (Throwable throwable) {
         if (THREAD_STACK_REFLECTION_WARNING_LOGGED.compareAndSet(false, true)) {
            LOGGER.warning(
               "[LwjglRuntimeTuning] Failed to install thread-local LWJGL MemoryStack: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage()
            );
         }
      }
   }

   private static ThreadLocal<MemoryStack> memoryStackThreadLocal() throws ReflectiveOperationException {
      ThreadLocal<MemoryStack> cached = memoryStackThreadLocal;
      if (cached != null) {
         return cached;
      }

      Field field = MemoryStack.class.getDeclaredField("TLS");
      field.setAccessible(true);
      ThreadLocal<MemoryStack> resolved = (ThreadLocal<MemoryStack>)field.get(null);
      memoryStackThreadLocal = resolved;
      return resolved;
   }

   public static int gpuThreadStackSizeKb() {
      return maxBytes(
         4194304, parseBytesProperty("quantified.gpuThreadStackBytes"), parsePossiblyLegacyStackSize("quantified.gpuThreadStackKb"), ensureConfigured()
      );
   }

   public static int probeThreadStackSizeKb() {
      return maxBytes(
         8388608, parseBytesProperty("quantified.probeThreadStackBytes"), parsePossiblyLegacyStackSize("quantified.probeThreadStackKb"), gpuThreadStackSizeKb()
      );
   }

   public static Thread newDaemonThread(Runnable runnable, String name, int stackSizeBytes) {
      long resolvedStackSizeBytes = Math.max(262144L, Math.max((long)ensureConfigured(), (long)stackSizeBytes));
      LOGGER.info("[LwjglRuntimeTuning] Creating daemon thread '" + name + "' stack=" + resolvedStackSizeBytes / 1048576L + " MiB");
      Thread thread = new Thread(null, runnable, name, resolvedStackSizeBytes);
      thread.setDaemon(true);
      ClassLoader classLoader = WorkerClassLoaderContext.get();
      if (classLoader != null) {
         thread.setContextClassLoader(classLoader);
      }

      return thread;
   }

   private static int maxBytes(int baseline, Integer... candidates) {
      int value = baseline;
      if (candidates != null) {
         for (Integer candidate : candidates) {
            if (candidate != null) {
               value = Math.max(value, candidate);
            }
         }
      }

      return value;
   }

   private static Integer parseBytesProperty(String key) {
      String raw = System.getProperty(key);
      if (raw != null && !raw.isBlank()) {
         try {
            return Integer.parseInt(raw.trim());
         } catch (NumberFormatException ignored) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static Integer parseKilobytesProperty(String key) {
      Integer parsed = parseBytesProperty(key);
      return parsed == null ? null : (int)Math.min(2147483647L, Math.max(parsed.intValue(), 1L) * 1024L);
   }

   private static Integer parsePossiblyLegacyStackSize(String key) {
      Integer parsed = parseBytesProperty(key);
      if (parsed == null) {
         return null;
      } else {
         return parsed < 1048576 ? parsed * 1024 : parsed;
      }
   }

   public static int bytesToKb(int bytes) {
      long safeBytes = Math.max(bytes, 1024);
      long rounded = (safeBytes + 1023L) / 1024L;
      return (int)Math.min(2147483647L, rounded);
   }

   public static void addModernJvmCompatArgs(List<String> command) {
      int feature = Runtime.version().feature();
      if (feature >= 22) {
         command.add("--enable-native-access=ALL-UNNAMED");
      }

      if (feature >= 24) {
         command.add("--sun-misc-unsafe-memory-access=allow");
      }
   }

   public static void addIsolatedProbeNativeExtractPath(List<String> command, Path extractRoot) {
      Path nativesDir = extractRoot.resolve("natives");
      command.add("-Dorg.lwjgl.system.SharedLibraryExtractPath=" + nativesDir.toAbsolutePath());
      if (isLinux()) {
         command.add("-Dorg.lwjgl.librarypath=" + nativesDir.toAbsolutePath());
      }
   }

   public static void extractIsolatedLinuxCoreNative(List<Path> extractedClasspath, Path extractRoot) throws IOException {
      if (isLinux()) {
         String architecture = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
         String resource = !architecture.contains("aarch64") && !architecture.contains("arm64")
            ? "linux/x64/org/lwjgl/liblwjgl.so"
            : "linux/arm64/org/lwjgl/liblwjgl.so";
         Path nativeJar = extractedClasspath.stream()
            .filter(
               path -> path.getFileName().toString().startsWith("lwjgl-")
                  && path.getFileName().toString().contains("natives-linux")
                  && resource.contains("arm64") == path.getFileName().toString().contains("arm64")
            )
            .findFirst()
            .orElseThrow(() -> new IOException("Embedded LWJGL Linux native jar is missing for " + resource));
         Path target = extractRoot.resolve("natives").resolve("liblwjgl.so");
         Files.createDirectories(target.getParent());

         try (ZipFile archive = new ZipFile(nativeJar.toFile())) {
            ZipEntry entry = archive.getEntry(resource);
            if (entry == null) {
               throw new IOException("Embedded LWJGL native is missing: " + resource + " in " + nativeJar.getFileName());
            }

            try (InputStream input = archive.getInputStream(entry)) {
               Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }
         }
      }
   }

   private static boolean isLinux() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux");
   }

   static {
      prefetchStackSizeProperties();
   }
}
