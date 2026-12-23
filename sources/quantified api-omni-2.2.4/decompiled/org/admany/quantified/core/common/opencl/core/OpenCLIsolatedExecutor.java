package org.admany.quantified.core.common.opencl.core;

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
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPInputStream;
import org.admany.quantified.api.opencl.QuantifiedOpenCL;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;
import org.admany.quantified.core.common.util.QuantifiedPaths;

public final class OpenCLIsolatedExecutor {
   private static final String PROBE_ROOT_RESOURCE = "quantified/embedded/openclProbe";
   private static final String PROBE_INDEX_RESOURCE = "quantified/embedded/openclProbe/classpath.index";
   private static final String PROBE_RESOURCE_SUFFIX = ".bin";
   private static final String BRIDGE_CLASS = "org.admany.quantified.core.common.opencl.core.OpenCLIsolatedBridge";
   private static final long EXECUTION_FAILURE_COOLDOWN_MS = 300000L;
   private static final String EXTRACT_PATH_PROPERTY = "quantified.opencl.isolated.extractPath";
   private static final String ISOLATED_RUNTIME_PROPERTY = "quantified.opencl.isolated.runtime";
   private static final AtomicReference<OpenCLIsolatedExecutor.BridgeHandle> HANDLE = new AtomicReference<>();
   private static final AtomicReference<CompletableFuture<Boolean>> WARMUP = new AtomicReference<>();
   private static final AtomicBoolean RUNTIME_READY = new AtomicBoolean(false);
   private static final AtomicLong DISABLED_UNTIL_MS = new AtomicLong();
   private static final AtomicReference<String> FAILURE_REASON = new AtomicReference<>();
   private static final ThreadLocal<Boolean> ON_RUNTIME_THREAD = ThreadLocal.withInitial(() -> false);
   private static final ExecutorService RUNTIME_EXECUTOR = Executors.newSingleThreadExecutor(
      runnable -> LwjglRuntimeTuning.newDaemonThread(runnable, "Quantified-OpenCL-Isolated", LwjglRuntimeTuning.gpuThreadStackSizeKb())
   );

   private OpenCLIsolatedExecutor() {
   }

   public static boolean canExecute() {
      return RUNTIME_READY.get() && !isCoolingDown();
   }

   public static boolean warmup() {
      try {
         return warmupAsync().get(30L, TimeUnit.SECONDS);
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         FAILURE_REASON.set("OpenCL isolated runtime warmup interrupted");
         return false;
      } catch (Throwable throwable) {
         FAILURE_REASON.set(describeFailure(throwable));
         return false;
      }
   }

   public static CompletableFuture<Boolean> warmupAsync() {
      if (canExecute()) {
         return CompletableFuture.completedFuture(true);
      }

      if (isCoolingDown()) {
         return CompletableFuture.completedFuture(false);
      }

      OpenCLRuntime.ProbeSnapshot snapshot = OpenCLRuntime.cachedProbeSnapshot();
      if (snapshot != null && snapshot.success() && !snapshot.devices().isEmpty()) {
         CompletableFuture<Boolean> current = WARMUP.get();
         if (current != null && !current.isDone()) {
            return current;
         }

         CompletableFuture<Boolean> created = new CompletableFuture<>();
         if (!WARMUP.compareAndSet(current, created)) {
            return WARMUP.get();
         }

         RUNTIME_EXECUTOR.execute(() -> {
            ON_RUNTIME_THREAD.set(true);

            try {
               OpenCLIsolatedExecutor.BridgeHandle bridge = handle();
               boolean available = Boolean.TRUE.equals(invokeBridge(bridge.isAvailable()));
               if (!available) {
                  Object reason = invokeBridge(bridge.failureReason());
                  throw new IllegalStateException(reason == null ? "Isolated OpenCL context creation failed" : String.valueOf(reason));
               }

               RUNTIME_READY.set(true);
               DISABLED_UNTIL_MS.set(0L);
               FAILURE_REASON.set(null);
               created.complete(true);
            } catch (Throwable throwable) {
               recordFailure(throwable);
               created.complete(false);
            } finally {
               ON_RUNTIME_THREAD.remove();
            }
         });
         return created;
      } else {
         FAILURE_REASON.set(snapshot != null ? snapshot.failureReason() : "OpenCL probe has not succeeded");
         return CompletableFuture.completedFuture(false);
      }
   }

   public static String failureReason() {
      return FAILURE_REASON.get();
   }

   public static <T> T executeApiTask(QuantifiedOpenCL.ApiOpenClTask<T> apiTask) {
      try {
         return runOnRuntimeThread(() -> {
            if (!canExecute()) {
               throw new IllegalStateException("Isolated OpenCL runtime is unavailable: " + failureReason());
            }

            OpenCLIsolatedExecutor.BridgeHandle handle = handle();
            T result = invokeBridge(handle.executeApiTask(), apiTask);
            RUNTIME_READY.set(true);
            return result;
         });
      } catch (RuntimeException runtimeException) {
         recordExecutionFailure(runtimeException);
         throw runtimeException;
      } catch (Throwable throwable) {
         recordExecutionFailure(throwable);
         throw new RuntimeException("Isolated OpenCL execution failed", throwable);
      }
   }

   public static Object[] executeApiTasks(List<? extends QuantifiedOpenCL.ApiOpenClTask<?>> apiTasks) {
      try {
         return runOnRuntimeThread(() -> {
            if (!canExecute()) {
               throw new IllegalStateException("Isolated OpenCL runtime is unavailable: " + failureReason());
            } else {
               return invokeBridge(handle().executeApiTasks(), apiTasks);
            }
         });
      } catch (RuntimeException runtimeException) {
         recordExecutionFailure(runtimeException);
         throw runtimeException;
      } catch (Throwable throwable) {
         recordExecutionFailure(throwable);
         throw new RuntimeException("Isolated OpenCL batch execution failed", throwable);
      }
   }

   public static <T> CompletableFuture<T> executeApiTaskAsync(QuantifiedOpenCL.ApiOpenClTask<T> apiTask) {
      CompletableFuture<T> result = new CompletableFuture<>();
      RUNTIME_EXECUTOR.execute(() -> {
         ON_RUNTIME_THREAD.set(true);

         try {
            if (!canExecute()) {
               throw new IllegalStateException("Isolated OpenCL runtime is unavailable: " + failureReason());
            }

            T value = invokeBridge(handle().executeApiTask(), apiTask);
            RUNTIME_READY.set(true);
            result.complete(value);
         } catch (Throwable throwable) {
            recordExecutionFailure(throwable);
            result.completeExceptionally(throwable);
         } finally {
            ON_RUNTIME_THREAD.remove();
         }
      });
      return result;
   }

   private static OpenCLIsolatedExecutor.BridgeHandle handle() throws Exception {
      OpenCLIsolatedExecutor.BridgeHandle cached = HANDLE.get();
      if (cached != null) {
         return cached;
      }

      OpenCLIsolatedExecutor.BridgeHandle created = createHandle();
      return HANDLE.compareAndSet(null, created) ? created : HANDLE.get();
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
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         throw interrupted;
      } catch (ExecutionException execution) {
         Throwable cause = execution.getCause();
         if (cause instanceof Exception exception) {
            throw exception;
         } else if (cause instanceof Error error) {
            throw error;
         } else {
            throw new RuntimeException(cause);
         }
      }
   }

   private static OpenCLIsolatedExecutor.BridgeHandle createHandle() throws Exception {
      Path bundleRoot = QuantifiedPaths.getCacheDir().resolve("tools").resolve("openclIsolated");
      Files.createDirectories(bundleRoot);
      Path nativeRoot = bundleRoot.resolve("native-runtime");
      Files.createDirectories(nativeRoot);
      List<String> relativeEntries = readClasspathIndex();
      if (relativeEntries.isEmpty()) {
         throw new IOException("Embedded OpenCL runtime bundle missing classpath index: quantified/embedded/openclProbe/classpath.index");
      }

      List<URL> urls = new ArrayList<>();
      urls.add(resolveCurrentCodeSource());

      for (String relativeEntry : relativeEntries) {
         Path destination = bundleRoot.resolve(relativeEntry.replace('/', File.separatorChar));
         Files.createDirectories(destination.getParent());
         String resourcePath = "quantified/embedded/openclProbe/" + relativeEntry + ".bin";

         try (InputStream stream = OpenCLIsolatedExecutor.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
               throw new IOException("Embedded OpenCL runtime resource missing: " + resourcePath);
            }

            extractEmbeddedBinary(stream, destination);
         }

         urls.add(destination.toUri().toURL());
      }

      Set<String> childFirstPackages = new LinkedHashSet<>();
      childFirstPackages.add("org.admany.quantified.core.common.opencl.");
      boolean bundledLwjglCore = mustUseBundledLwjglCore();
      if (bundledLwjglCore) {
         childFirstPackages.add("org.lwjgl.");
      } else if (!parentHasUsableLwjglOpenCl()) {
         childFirstPackages.add("org.lwjgl.opencl.");
      }

      String previousExtractPath = System.getProperty("quantified.opencl.isolated.extractPath");
      if (bundledLwjglCore) {
         System.setProperty("quantified.opencl.isolated.extractPath", nativeRoot.toAbsolutePath().toString());
      }

      OpenCLIsolatedExecutor.ChildFirstPackageClassLoader loader = new OpenCLIsolatedExecutor.ChildFirstPackageClassLoader(
         urls.toArray(URL[]::new), OpenCLIsolatedExecutor.class.getClassLoader(), childFirstPackages
      );

      try {
         Class<?> bridgeClass = Class.forName("org.admany.quantified.core.common.opencl.core.OpenCLIsolatedBridge", true, loader);
         Method isAvailable = bridgeClass.getMethod("isAvailable");
         Method failureReason = bridgeClass.getMethod("failureReason");
         Method executeApiTask = bridgeClass.getMethod("executeApiTask", Object.class);
         Method executeApiTasks = bridgeClass.getMethod("executeApiTasks", List.class);
         return new OpenCLIsolatedExecutor.BridgeHandle(loader, bridgeClass, isAvailable, failureReason, executeApiTask, executeApiTasks);
      } finally {
         if (bundledLwjglCore) {
            if (previousExtractPath == null) {
               System.clearProperty("quantified.opencl.isolated.extractPath");
            } else {
               System.setProperty("quantified.opencl.isolated.extractPath", previousExtractPath);
            }
         }
      }
   }

   private static <T> T invokeBridge(Method method, Object... args) throws Exception {
      String previous = System.getProperty("quantified.opencl.isolated.runtime");
      System.setProperty("quantified.opencl.isolated.runtime", "true");

      try {
         return (T)method.invoke(null, args);
      } finally {
         if (previous == null) {
            System.clearProperty("quantified.opencl.isolated.runtime");
         } else {
            System.setProperty("quantified.opencl.isolated.runtime", previous);
         }
      }
   }

   private static URL resolveCurrentCodeSource() throws IOException {
      CodeSource source = OpenCLIsolatedExecutor.class.getProtectionDomain().getCodeSource();
      if (source != null && source.getLocation() != null) {
         return source.getLocation();
      } else {
         throw new IOException("Unable to resolve current Quantified code source for isolated OpenCL runtime");
      }
   }

   private static List<String> readClasspathIndex() throws IOException {
      try (InputStream stream = OpenCLIsolatedExecutor.class.getClassLoader().getResourceAsStream("quantified/embedded/openclProbe/classpath.index")) {
         if (stream == null) {
            return List.of();
         }

         String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
         List<String> entries = new ArrayList<>();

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
      return osName.contains("linux") ? true : !parentHasUsableLwjglCore();
   }

   private static boolean parentHasUsableLwjglCore() {
      try {
         Class.forName("org.lwjgl.system.MemoryUtil", true, OpenCLIsolatedExecutor.class.getClassLoader());
         Class.forName("org.lwjgl.PointerBuffer", true, OpenCLIsolatedExecutor.class.getClassLoader());
         return true;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static boolean parentHasUsableLwjglOpenCl() {
      try {
         Class.forName("org.lwjgl.opencl.CL", false, OpenCLIsolatedExecutor.class.getClassLoader());
         return true;
      } catch (Throwable ignored) {
         return false;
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

   private static void recordFailure(Throwable throwable) {
      RUNTIME_READY.set(false);
      FAILURE_REASON.set(describeFailure(throwable));
      if (isPermanentNativeFailure(throwable)) {
         DISABLED_UNTIL_MS.set(Long.MAX_VALUE);
      } else {
         DISABLED_UNTIL_MS.set(System.currentTimeMillis() + 300000L);
      }
   }

   private static void recordExecutionFailure(Throwable throwable) {
      if (isRuntimeFailure(throwable)) {
         recordFailure(throwable);
      }
   }

   private static boolean isRuntimeFailure(Throwable throwable) {
      for (Throwable current = throwable; current != null; current = current.getCause()) {
         if (current instanceof LinkageError || current instanceof ExceptionInInitializerError) {
            return true;
         }

         String message = current.getMessage();
         if (message != null) {
            String lower = message.toLowerCase(Locale.ROOT);
            if (lower.contains("opencl context")
               || lower.contains("opencl runtime")
               || lower.contains("lwjgl")
               || lower.contains("native library")
               || lower.contains("no opencl")) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean isPermanentNativeFailure(Throwable throwable) {
      Throwable current = throwable;

      while (current != null) {
         if (!(current instanceof UnsatisfiedLinkError) && !(current instanceof ExceptionInInitializerError) && !(current instanceof NoClassDefFoundError)) {
            String message = current.getMessage();
            if (message == null || !message.contains("already loaded in another classloader") && !message.contains("already loaded in another ClassLoader")) {
               current = current.getCause();
               continue;
            }

            return true;
         }

         return true;
      }

      return false;
   }

   private static String describeFailure(Throwable throwable) {
      Throwable root = throwable;

      while (root != null && root.getCause() != null) {
         root = root.getCause();
      }

      if (root == null) {
         return "Unknown isolated OpenCL runtime failure";
      }

      String message = root.getMessage();
      return message != null && !message.isBlank() ? root.getClass().getSimpleName() + ": " + message : root.getClass().getSimpleName();
   }

   private record BridgeHandle(
      ClassLoader loader, Class<?> bridgeClass, Method isAvailable, Method failureReason, Method executeApiTask, Method executeApiTasks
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
               } catch (ClassNotFoundException var7) {
                  return super.loadClass(name, resolve);
               }

               return var10000;
            } else {
               return super.loadClass(name, resolve);
            }
         }
      }

      @Override
      public URL getResource(String name) {
         if (this.isChildFirstResource(name)) {
            URL found = this.findResource(name);
            if (found != null) {
               return found;
            }
         }

         return super.getResource(name);
      }

      @Override
      public Enumeration<URL> getResources(String name) throws IOException {
         if (!this.isChildFirstResource(name)) {
            return super.getResources(name);
         }

         List<URL> ordered = new ArrayList<>();
         Enumeration<URL> own = this.findResources(name);

         while (own.hasMoreElements()) {
            ordered.add(own.nextElement());
         }

         Enumeration<URL> parentResources = this.getParent().getResources(name);

         while (parentResources.hasMoreElements()) {
            ordered.add(parentResources.nextElement());
         }

         return Collections.enumeration(ordered);
      }

      private boolean isChildFirst(String className) {
         for (String prefix : this.childFirstPrefixes) {
            if (className.startsWith(prefix)) {
               return true;
            }
         }

         return false;
      }

      private boolean isChildFirstResource(String resourceName) {
         String normalized = resourceName.replace('/', '.');
         return this.isChildFirst(normalized);
      }
   }
}
