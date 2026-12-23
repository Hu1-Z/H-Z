package org.admany.quantified.core.common.vulkan.core;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPInputStream;
import org.admany.quantified.api.vulkan.QuantifiedVulkan;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;
import org.admany.quantified.core.common.util.QuantifiedPaths;

public final class VulkanIsolatedExecutor {
   private static final String PROBE_ROOT_RESOURCE = "quantified/embedded/vulkanProbe";
   private static final String PROBE_INDEX_RESOURCE = "quantified/embedded/vulkanProbe/classpath.index";
   private static final String PROBE_RESOURCE_SUFFIX = ".bin";
   private static final String BRIDGE_CLASS = "org.admany.quantified.core.common.vulkan.core.VulkanIsolatedBridge";
   private static final long EXECUTION_FAILURE_COOLDOWN_MS = 300000L;
   private static final AtomicReference<VulkanIsolatedExecutor.BridgeHandle> HANDLE = new AtomicReference<>();
   private static final AtomicReference<CompletableFuture<Boolean>> WARMUP = new AtomicReference<>();
   private static final AtomicLong DISABLED_UNTIL_MS = new AtomicLong();
   private static final AtomicBoolean RUNTIME_READY = new AtomicBoolean();
   private static final AtomicReference<String> DISABLED_REASON = new AtomicReference<>();
   private static final ThreadLocal<Boolean> ON_RUNTIME_THREAD = ThreadLocal.withInitial(() -> false);
   private static final ExecutorService RUNTIME_EXECUTOR = Executors.newSingleThreadExecutor(
      runnable -> LwjglRuntimeTuning.newDaemonThread(runnable, "Quantified-Vulkan-Isolated", LwjglRuntimeTuning.gpuThreadStackSizeKb())
   );

   private VulkanIsolatedExecutor() {
   }

   public static boolean canExecute() {
      if (isCoolingDown()) {
         return false;
      }

      VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.cachedSnapshot();
      return VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.ISOLATED && snapshot != null && !snapshot.devices().isEmpty();
   }

   public static <T> T executeApiTask(QuantifiedVulkan.ApiVulkanTask<T> apiTask) {
      try {
         VulkanRuntimeActivityTracker.TaskSample sample = VulkanRuntimeActivityTracker.beginTask(apiTask.estimatedVramBytes(), apiTask.estimatedComputeUnits());

         try {
            T result = runOnRuntimeThread(() -> {
               VulkanIsolatedExecutor.BridgeHandle handle = handle();
               return (T)handle.executeApiTask().invoke(null, apiTask);
            });
            markRuntimeReady();
            return result;
         } finally {
            VulkanRuntimeActivityTracker.endTask(sample);
         }
      } catch (RuntimeException runtimeException) {
         recordFailure(runtimeException);
         throw runtimeException;
      } catch (Throwable throwable) {
         recordFailure(throwable);
         throw new RuntimeException("Isolated Vulkan execution failed", throwable);
      }
   }

   public static Object[] executeApiTasks(List<? extends QuantifiedVulkan.ApiVulkanTask<?>> apiTasks) {
      try {
         long estimatedVramBytes = 0L;
         int estimatedComputeUnits = 0;

         for (QuantifiedVulkan.ApiVulkanTask<?> apiTask : apiTasks) {
            if (apiTask != null) {
               estimatedVramBytes += Math.max(0L, apiTask.estimatedVramBytes());
               estimatedComputeUnits += Math.max(0, apiTask.estimatedComputeUnits());
            }
         }

         VulkanRuntimeActivityTracker.TaskSample sample = VulkanRuntimeActivityTracker.beginTask(estimatedVramBytes, estimatedComputeUnits);

         try {
            Object[] results = runOnRuntimeThread(() -> {
               VulkanIsolatedExecutor.BridgeHandle handle = handle();
               return (Object[])handle.executeApiTasks().invoke(null, apiTasks);
            });
            boolean hasFailure = false;

            for (Object result : results) {
               if (result instanceof Throwable) {
                  recordFailure((Throwable)result);
                  hasFailure = true;
                  break;
               }
            }

            if (!hasFailure) {
               markRuntimeReady();
            }

            return results;
         } finally {
            VulkanRuntimeActivityTracker.endTask(sample);
         }
      } catch (RuntimeException runtimeException) {
         recordFailure(runtimeException);
         throw runtimeException;
      } catch (Throwable throwable) {
         recordFailure(throwable);
         throw new RuntimeException("Isolated Vulkan batch execution failed", throwable);
      }
   }

   public static CompletableFuture<Boolean> warmupAsync() {
      CompletableFuture<Boolean> current = WARMUP.get();
      if (current != null && !current.isCompletedExceptionally()) {
         return current;
      }

      if (!canExecute()) {
         return CompletableFuture.completedFuture(false);
      }

      CompletableFuture<Boolean> created = new CompletableFuture<>();
      if (!WARMUP.compareAndSet(current, created)) {
         return WARMUP.get();
      }

      RUNTIME_EXECUTOR.execute(() -> {
         ON_RUNTIME_THREAD.set(true);

         try {
            VulkanIsolatedExecutor.BridgeHandle handle = handle();
            boolean available = Boolean.TRUE.equals(handle.isAvailable().invoke(null));
            if (!available) {
               throw new IllegalStateException("Isolated Vulkan manager failed runtime preflight");
            }

            markRuntimeReady();
            created.complete(true);
         } catch (Throwable throwable) {
            recordFailure(throwable);
            created.completeExceptionally(throwable);
         } finally {
            ON_RUNTIME_THREAD.remove();
         }
      });
      return created;
   }

   public static boolean isRuntimeReady() {
      return RUNTIME_READY.get() && !isCoolingDown();
   }

   public static boolean isWarmupRunning() {
      CompletableFuture<Boolean> warmup = WARMUP.get();
      return warmup != null && !warmup.isDone();
   }

   public static String failureReason() {
      return DISABLED_REASON.get();
   }

   public static <T> CompletableFuture<T> executeApiTaskAsync(QuantifiedVulkan.ApiVulkanTask<T> apiTask) {
      CompletableFuture<T> future = new CompletableFuture<>();
      RUNTIME_EXECUTOR.execute(
         () -> {
            ON_RUNTIME_THREAD.set(true);

            try {
               VulkanRuntimeActivityTracker.TaskSample sample = VulkanRuntimeActivityTracker.beginTask(
                  apiTask.estimatedVramBytes(), apiTask.estimatedComputeUnits()
               );

               try {
                  VulkanIsolatedExecutor.BridgeHandle handle = handle();
                  T result = (T)handle.executeApiTask().invoke(null, apiTask);
                  markRuntimeReady();
                  future.complete(result);
               } finally {
                  VulkanRuntimeActivityTracker.endTask(sample);
               }
            } catch (Throwable throwable) {
               recordFailure(throwable);
               future.completeExceptionally(throwable);
            } finally {
               ON_RUNTIME_THREAD.remove();
            }
         }
      );
      return future;
   }

   public static Map<?, ?> residencySnapshot() {
      if (canExecute() && RUNTIME_READY.get()) {
         try {
            return runOnRuntimeThread(() -> {
               VulkanIsolatedExecutor.BridgeHandle handle = handle();
               return handle.residencySnapshot().invoke(null) instanceof Map<?, ?> map ? map : Map.of();
            });
         } catch (Throwable throwable) {
            recordFailure(throwable);
            return Map.of();
         }
      } else {
         return Map.of();
      }
   }

   private static <T> T runOnRuntimeThread(Callable<T> callable) throws Exception {
      if (ON_RUNTIME_THREAD.get()) {
         return callable.call();
      }

      Future<T> future = RUNTIME_EXECUTOR.submit(() -> {
         ON_RUNTIME_THREAD.set(true);

         try {
            return callable.call();
         } finally {
            ON_RUNTIME_THREAD.remove();
         }
      });

      try {
         return future.get();
      } catch (InterruptedException exception) {
         Thread.currentThread().interrupt();
         throw exception;
      } catch (ExecutionException exception) {
         Throwable cause = exception.getCause();
         if (cause instanceof Exception checked) {
            throw checked;
         } else if (cause instanceof Error error) {
            throw error;
         } else {
            throw new RuntimeException(cause);
         }
      }
   }

   private static boolean isCoolingDown() {
      long blockedUntil = DISABLED_UNTIL_MS.get();
      if (blockedUntil <= 0L) {
         return false;
      } else if (System.currentTimeMillis() >= blockedUntil) {
         DISABLED_UNTIL_MS.compareAndSet(blockedUntil, 0L);
         return false;
      } else {
         return true;
      }
   }

   private static void markRuntimeReady() {
      RUNTIME_READY.set(true);
      DISABLED_UNTIL_MS.set(0L);
      DISABLED_REASON.set(null);
   }

   private static void recordFailure(Throwable throwable) {
      RUNTIME_READY.set(false);
      String reason = describeFailure(throwable);
      DISABLED_REASON.set(reason);
      if (isPermanentNativeLoaderFailure(throwable)) {
         DISABLED_UNTIL_MS.set(Long.MAX_VALUE);
      } else {
         DISABLED_UNTIL_MS.set(System.currentTimeMillis() + 300000L);
      }
   }

   private static VulkanIsolatedExecutor.BridgeHandle handle() throws Exception {
      VulkanIsolatedExecutor.BridgeHandle cached = HANDLE.get();
      if (cached != null) {
         return cached;
      }

      VulkanIsolatedExecutor.BridgeHandle created = createHandle();
      return HANDLE.compareAndSet(null, created) ? created : HANDLE.get();
   }

   private static VulkanIsolatedExecutor.BridgeHandle createHandle() throws Exception {
      Path bundleRoot = QuantifiedPaths.getCacheDir().resolve("tools").resolve("vulkanIsolated");
      Files.createDirectories(bundleRoot);
      List<String> relativeEntries = readClasspathIndex();
      if (relativeEntries.isEmpty()) {
         throw new IOException("Embedded Vulkan runtime bundle missing classpath index: quantified/embedded/vulkanProbe/classpath.index");
      }

      ArrayList<URL> urls = new ArrayList<>();
      urls.add(resolveCurrentCodeSource());

      for (String relativeEntry : relativeEntries) {
         Path destination = bundleRoot.resolve(relativeEntry.replace('/', File.separatorChar));
         Files.createDirectories(destination.getParent());
         String resourcePath = "quantified/embedded/vulkanProbe/" + relativeEntry + ".bin";

         try (InputStream stream = VulkanIsolatedExecutor.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
               throw new IOException("Embedded Vulkan runtime resource missing: " + resourcePath);
            }

            extractEmbeddedBinary(stream, destination);
         }

         urls.add(destination.toUri().toURL());
      }

      Set<String> childFirstPackages = new LinkedHashSet<>();
      childFirstPackages.add("org.lwjgl.vulkan.");
      childFirstPackages.add("org.admany.quantified.core.common.vulkan.");
      childFirstPackages.add("org.admany.quantified.core.common.util.");
      if (mustUseBundledLwjglCore()) {
         childFirstPackages.add("org.lwjgl.");
      }

      VulkanIsolatedExecutor.ChildFirstPackageClassLoader loader = new VulkanIsolatedExecutor.ChildFirstPackageClassLoader(
         urls.toArray(URL[]::new), VulkanIsolatedExecutor.class.getClassLoader(), childFirstPackages
      );
      Class<?> bridgeClass = Class.forName("org.admany.quantified.core.common.vulkan.core.VulkanIsolatedBridge", true, loader);
      Method isAvailable = bridgeClass.getMethod("isAvailable");
      Method executeApiTask = bridgeClass.getMethod("executeApiTask", Object.class);
      Method executeApiTasks = bridgeClass.getMethod("executeApiTasks", List.class);
      Method residencySnapshot = bridgeClass.getMethod("residencySnapshot");
      return new VulkanIsolatedExecutor.BridgeHandle(loader, bridgeClass, isAvailable, executeApiTask, executeApiTasks, residencySnapshot);
   }

   private static URL resolveCurrentCodeSource() throws IOException {
      CodeSource source = VulkanIsolatedExecutor.class.getProtectionDomain().getCodeSource();
      if (source != null && source.getLocation() != null) {
         return source.getLocation();
      } else {
         throw new IOException("Unable to resolve current Quantified code source for isolated Vulkan runtime");
      }
   }

   private static List<String> readClasspathIndex() throws IOException {
      try (InputStream stream = VulkanIsolatedExecutor.class.getClassLoader().getResourceAsStream("quantified/embedded/vulkanProbe/classpath.index")) {
         if (stream == null) {
            return List.of();
         }

         String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
         ArrayList<String> entries = new ArrayList<>();

         for (String line : content.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
               entries.add(trimmed);
            }
         }

         return entries;
      }
   }

   private static void extractEmbeddedBinary(InputStream stream, Path destination) throws IOException {
      byte[] payload = stream.readAllBytes();
      if (payload.length >= 2 && (payload[0] & 255) == 31 && (payload[1] & 255) == 139) {
         try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(payload))) {
            Files.copy(gzip, destination, StandardCopyOption.REPLACE_EXISTING);
         }
      } else {
         Files.write(destination, payload);
      }
   }

   private static boolean mustUseBundledLwjglCore() {
      String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      return osName.contains("linux") ? true : !parentExposesLwjglCore();
   }

   private static boolean parentExposesLwjglCore() {
      try {
         Class.forName("org.lwjgl.system.MemoryUtil", true, VulkanIsolatedExecutor.class.getClassLoader());
         Class.forName("org.lwjgl.PointerBuffer", true, VulkanIsolatedExecutor.class.getClassLoader());
         return true;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static boolean isPermanentNativeLoaderFailure(Throwable throwable) {
      for (Throwable current = throwable; current != null; current = current.getCause()) {
         String message = current.getMessage();
         if (current instanceof UnsatisfiedLinkError && message != null && message.contains("already loaded in another classloader")) {
            return true;
         }

         if (current instanceof NoClassDefFoundError && message != null && message.contains("org/lwjgl/system/MemoryUtil")) {
            return true;
         }
      }

      return false;
   }

   private static String describeFailure(Throwable throwable) {
      Throwable root = throwable;

      while (root != null && root.getCause() != null) {
         root = root.getCause();
      }

      String type = root == null ? "unknown" : root.getClass().getSimpleName();
      String message = root == null ? "" : root.getMessage();
      return message != null && !message.isBlank() ? type + ": " + message : type;
   }

   private record BridgeHandle(
      ClassLoader loader, Class<?> bridgeClass, Method isAvailable, Method executeApiTask, Method executeApiTasks, Method residencySnapshot
   ) {
   }

   private static final class ChildFirstPackageClassLoader extends URLClassLoader {
      private final Set<String> childFirstPrefixes;

      private ChildFirstPackageClassLoader(URL[] urls, ClassLoader parent, Set<String> childFirstPrefixes) {
         super(urls, parent);
         this.childFirstPrefixes = new LinkedHashSet<>(childFirstPrefixes);
      }

      @Override
      protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
         synchronized (this.getClassLoadingLock(name)) {
            Class<?> loaded = this.findLoadedClass(name);
            if (loaded != null) {
               return loaded;
            }

            if (this.isChildFirst(name)) {
               Class var10000;
               try {
                  Class<?> found = this.findClass(name);
                  if (resolve) {
                     this.resolveClass(found);
                  }

                  var10000 = found;
               } catch (ClassNotFoundException var8) {
                  return super.loadClass(name, resolve);
               }

               return var10000;
            } else {
               return super.loadClass(name, resolve);
            }
         }
      }

      private boolean isChildFirst(String className) {
         for (String prefix : this.childFirstPrefixes) {
            if (className.startsWith(prefix)) {
               return true;
            }
         }

         return false;
      }
   }
}
