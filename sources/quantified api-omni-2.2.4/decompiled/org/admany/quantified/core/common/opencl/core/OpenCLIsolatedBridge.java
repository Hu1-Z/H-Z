package org.admany.quantified.core.common.opencl.core;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import org.admany.quantified.core.common.opencl.gpu.GPUDetector;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.Configuration;

public final class OpenCLIsolatedBridge {
   private static final String ISOLATED_EXTRACT_PATH_PROPERTY = "quantified.opencl.isolated.extractPath";
   private static final Object LOCK = new Object();
   private static volatile OpenCLContext context;
   private static volatile GPUDetector.GPUCapabilities capabilities;
   private static final AtomicReference<String> FAILURE_REASON = new AtomicReference<>();

   private OpenCLIsolatedBridge() {
   }

   public static boolean isAvailable() {
      try {
         ensureContext();
         FAILURE_REASON.set(null);
         return true;
      } catch (Throwable throwable) {
         FAILURE_REASON.set(describeFailure(throwable));
         return false;
      }
   }

   public static String failureReason() {
      return FAILURE_REASON.get();
   }

   public static Object executeApiTask(Object parentApiTask) throws Exception {
      Objects.requireNonNull(parentApiTask, "parentApiTask");
      OpenCLContext ctx = ensureContext();
      Object workload = extractWorkload(parentApiTask);
      ClassLoader parentLoader = parentApiTask.getClass().getClassLoader();
      Class<?> contextInterface = Class.forName("org.admany.quantified.api.opencl.QuantifiedOpenCL$Context", false, parentLoader);
      Object proxy = Proxy.newProxyInstance(parentLoader, new Class[]{contextInterface}, new OpenCLIsolatedBridge.ParentContextInvocationHandler(ctx));
      Method execute = findExecuteMethod(workload.getClass(), contextInterface);
      return execute.invoke(workload, proxy);
   }

   public static Object[] executeApiTasks(List<?> parentApiTasks) {
      Objects.requireNonNull(parentApiTasks, "parentApiTasks");
      Object[] results = new Object[parentApiTasks.size()];

      for (int index = 0; index < parentApiTasks.size(); index++) {
         try {
            results[index] = executeApiTask(parentApiTasks.get(index));
         } catch (Throwable throwable) {
            results[index] = throwable;
         }
      }

      return results;
   }

   private static OpenCLContext ensureContext() {
      OpenCLLinuxLoaderCompatibility.configureBeforeLwjglOpenCl();
      OpenCLContext existing = context;
      if (existing != null && existing.isHealthy()) {
         return existing;
      }

      synchronized (LOCK) {
         existing = context;
         if (existing != null && existing.isHealthy()) {
            return existing;
         } else {
            GPUDetector.GPUCapabilities detected = GPUDetector.detectCapabilities();
            if (!detected.supported()) {
               String reason = detected.failureReason() != null ? detected.failureReason() : "Isolated OpenCL device detection failed";
               throw new IllegalStateException(reason);
            } else {
               OpenCLContext created = OpenCLContext.create(detected);
               capabilities = detected;
               context = created;
               return created;
            }
         }
      }
   }

   private static void configureIsolatedLwjgl() {
      String extractPath = System.getProperty("quantified.opencl.isolated.extractPath");
      if (extractPath != null && !extractPath.isBlank()) {
         try {
            Path path = Path.of(extractPath).toAbsolutePath();
            Files.createDirectories(path);
            Configuration.SHARED_LIBRARY_EXTRACT_PATH.set(path.toString());
         } catch (Throwable throwable) {
            FAILURE_REASON.set("Unable to configure isolated LWJGL path: " + describeFailure(throwable));
         }
      }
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

   private static Object extractWorkload(Object parentApiTask) throws Exception {
      Field specField = parentApiTask.getClass().getDeclaredField("spec");
      specField.setAccessible(true);
      Object spec = specField.get(parentApiTask);
      Method workloadMethod = spec.getClass().getMethod("workload");
      Object workload = workloadMethod.invoke(spec);
      if (workload == null) {
         throw new IllegalStateException("Quantified OpenCL task has no workload attached");
      } else {
         return workload;
      }
   }

   private static Method findExecuteMethod(Class<?> workloadClass, Class<?> contextType) {
      for (Method method : workloadClass.getMethods()) {
         if ("execute".equals(method.getName()) && method.getParameterCount() == 1) {
            Class<?> parameter = method.getParameterTypes()[0];
            if (parameter.isAssignableFrom(contextType) || contextType.isAssignableFrom(parameter)) {
               if (!method.trySetAccessible()) {
                  throw new IllegalStateException("OpenCL workload execute(Context) is not accessible on " + workloadClass.getName());
               } else {
                  return method;
               }
            }
         }
      }

      throw new IllegalStateException("Unable to resolve workload execute(Context) on " + workloadClass.getName());
   }

   static {
      configureIsolatedLwjgl();
   }

   private static final class ParentContextInvocationHandler implements InvocationHandler {
      private final OpenCLContext delegate;

      private ParentContextInvocationHandler(OpenCLContext delegate) {
         this.delegate = delegate;
      }

      @Override
      public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
         String name = method.getName();
         if (method.getDeclaringClass() == Object.class) {
            return switch (name) {
               case "toString" -> "OpenCLIsolatedContextProxy[" + this.deviceName() + "]";
               case "hashCode" -> System.identityHashCode(proxy);
               case "equals" -> proxy == (args != null && args.length == 1 ? args[0] : null);
               default -> method.invoke(this, args);
            };
         } else {
            return switch (name) {
               case "createKernel" -> this.delegate.createKernel((String)args[0]);
               case "releaseKernel" -> {
                  this.delegate.releaseKernel((Long)args[0]);
                  yield null;
               }
               case "createBuffer" -> this.delegate.createBuffer((Long)args[0], (Long)args[1]);
               case "releaseBuffer" -> {
                  this.delegate.releaseBuffer((Long)args[0]);
                  yield null;
               }
               case "enqueueWriteBuffer" -> {
                  this.delegate.enqueueWriteBuffer((Long)args[0], (Boolean)args[1], (Long)args[2], (Long)args[3], (ByteBuffer)args[4]);
                  yield null;
               }
               case "enqueueReadBuffer" -> {
                  this.delegate.enqueueReadBuffer((Long)args[0], (Boolean)args[1], (Long)args[2], (Long)args[3], (ByteBuffer)args[4]);
                  yield null;
               }
               case "setKernelArgBuffer" -> {
                  this.delegate.setKernelArgBuffer((Long)args[0], (Integer)args[1], (Long)args[2]);
                  yield null;
               }
               case "setKernelArg" -> {
                  this.delegate.setKernelArg((Long)args[0], (Integer)args[1], (Long)args[2]);
                  yield null;
               }
               case "enqueueNDRangeKernel" -> {
                  this.delegate.enqueueNDRangeKernel((Long)args[0], (Integer)args[1], this.convertPointerBuffer(args[2], (Integer)args[1]));
                  yield null;
               }
               case "finish" -> {
                  this.delegate.finish();
                  yield null;
               }
               case "vectorAdd" -> this.delegate.vectorAdd((float[])args[0], (float[])args[1]);
               case "matrixMultiply" -> this.delegate.matrixMultiply((float[][])args[0], (float[][])args[1]);
               case "monteCarloPi" -> this.delegate.monteCarloPi((Integer)args[0]);
               default -> throw new UnsupportedOperationException("Unsupported isolated OpenCL context method: " + name);
            };
         }
      }

      private String deviceName() {
         GPUDetector.GPUCapabilities current = OpenCLIsolatedBridge.capabilities;
         return current != null && current.device() != null ? current.device().name() : "unknown";
      }

      private PointerBuffer convertPointerBuffer(Object parentPointerBuffer, int expectedLength) throws Exception {
         if (parentPointerBuffer == null) {
            return null;
         }

         Method getMethod = parentPointerBuffer.getClass().getMethod("get", int.class);
         PointerBuffer child = PointerBuffer.allocateDirect(Math.max(1, expectedLength));

         for (int i = 0; i < expectedLength; i++) {
            child.put(i, ((Number)getMethod.invoke(parentPointerBuffer, i)).longValue());
         }

         child.position(0);
         return child;
      }
   }
}
