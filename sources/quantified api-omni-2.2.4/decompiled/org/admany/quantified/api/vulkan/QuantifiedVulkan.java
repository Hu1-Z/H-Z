package org.admany.quantified.api.vulkan;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Supplier;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.api.opencl.QuantifiedOpenCL;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.util.TaskScheduler;
import org.admany.quantified.core.common.vulkan.core.VulkanPreparedDispatcher;

public final class QuantifiedVulkan {
   private QuantifiedVulkan() {
   }

   public static <T> QuantifiedVulkan.Builder<T> builder(String modId, String taskName, long taskKey) {
      return new QuantifiedVulkan.Builder<>(modId, taskName, taskKey);
   }

   public static QuantifiedVulkan.PreparedProgram prepare(String modId, String taskName, SpirvComputeProgram program) {
      return new QuantifiedVulkan.PreparedProgram(modId, taskName, program);
   }

   public static boolean isGpuReady() {
      return VulkanExecutionSupport.hasExecutableRuntime();
   }

   public static String deviceName() {
      return VulkanExecutionSupport.deviceName();
   }

   public static <T> CompletableFuture<T> submit(QuantifiedVulkan.Builder<T> builder) {
      builder.validate();
      Object task = new QuantifiedVulkan.ApiVulkanTask<>(builder);
      long dataSize = Math.max(builder.dataSizeBytes(), builder.workload().estimatedVramBytes());
      return TaskScheduler.submitComputeTask(
         builder.modId(),
         builder.taskName(),
         builder.taskKey(),
         builder.cpuFallback(),
         task,
         dataSize,
         builder.parallelUnits(),
         mapComplexity(builder.complexity()),
         mapKind(builder.kind()),
         builder.timeout(),
         builder.allowMainThreadRerouting(),
         GpuBackendPreference.VULKAN_REQUIRED
      );
   }

   public static CompletableFuture<float[]> parallelVectorAdd(String modId, String taskName, long taskKey, float[] a, float[] b) {
      Objects.requireNonNull(a, "a");
      Objects.requireNonNull(b, "b");
      if (a.length != b.length) {
         throw new IllegalArgumentException("Vector lengths must match: " + a.length + " vs " + b.length);
      } else {
         return !VulkanExecutionSupport.hasExecutableRuntime()
            ? QuantifiedOpenCL.parallelVectorAdd(modId, taskName, taskKey, a, b)
            : builder(modId, taskName, taskKey)
               .cpuFallback(() -> {
                  float[] result = new float[a.length];

                  for (int i = 0; i < a.length; i++) {
                     result[i] = a[i] + b[i];
                  }

                  return result;
               })
               .workload(new QuantifiedVulkan.Workload<float[]>() {
                  @Override
                  public long estimatedVramBytes() {
                     return a.length * 4L * 3L;
                  }

                  @Override
                  public int estimatedComputeUnits() {
                     return a.length;
                  }

                  public float[] execute(QuantifiedVulkan.Context context) {
                     return context.vectorAdd(a, b);
                  }
               })
               .dataSizeBytes(a.length * 4L * 3L)
               .parallelUnits(a.length)
               .complexity(QuantifiedVulkan.Complexity.SIMPLE)
               .kind(QuantifiedVulkan.WorkloadKind.VECTOR_MATH)
               .submit();
      }
   }

   public static CompletableFuture<float[][]> parallelMatrixMultiply(String modId, String taskName, long taskKey, float[][] a, float[][] b) {
      Objects.requireNonNull(a, "a");
      Objects.requireNonNull(b, "b");
      if (a.length == 0 || b.length == 0 || a[0].length != b.length) {
         throw new IllegalArgumentException("Invalid matrix dimensions for multiplication");
      }

      if (!VulkanExecutionSupport.hasExecutableRuntime()) {
         return QuantifiedOpenCL.parallelMatrixMultiply(modId, taskName, taskKey, a, b);
      }

      final int m = a.length;
      final int p = a[0].length;
      final int n = b[0].length;
      return builder(modId, taskName, taskKey)
         .cpuFallback(() -> {
            float[][] result = new float[m][n];

            for (int row = 0; row < m; row++) {
               for (int col = 0; col < n; col++) {
                  float sum = 0.0F;

                  for (int k = 0; k < p; k++) {
                     sum += a[row][k] * b[k][col];
                  }

                  result[row][col] = sum;
               }
            }

            return result;
         })
         .workload(new QuantifiedVulkan.Workload<float[][]>() {
            @Override
            public long estimatedVramBytes() {
               return (m * p + p * n + m * n) * 4L;
            }

            @Override
            public int estimatedComputeUnits() {
               return m * n;
            }

            public float[][] execute(QuantifiedVulkan.Context context) {
               return context.matrixMultiply(a, b);
            }
         })
         .dataSizeBytes((m * p + p * n + m * n) * 4L)
         .parallelUnits(m * n)
         .complexity(QuantifiedVulkan.Complexity.COMPLEX)
         .kind(QuantifiedVulkan.WorkloadKind.MATRIX_MATH)
         .submit();
   }

   public static CompletableFuture<Double> parallelMonteCarloPi(String modId, String taskName, long taskKey, int samples) {
      if (samples <= 0) {
         throw new IllegalArgumentException("Samples must be positive: " + samples);
      } else {
         return !VulkanExecutionSupport.hasExecutableRuntime()
            ? QuantifiedOpenCL.parallelMonteCarloPi(modId, taskName, taskKey, samples)
            : builder(modId, taskName, taskKey)
               .cpuFallback(() -> {
                  int hits = 0;

                  for (int i = 0; i < samples; i++) {
                     double x = Math.random() * 2.0 - 1.0;
                     double y = Math.random() * 2.0 - 1.0;
                     if (x * x + y * y <= 1.0) {
                        hits++;
                     }
                  }

                  return 4.0 * hits / samples;
               })
               .workload(new QuantifiedVulkan.Workload<Double>() {
                  @Override
                  public long estimatedVramBytes() {
                     return samples * 4L;
                  }

                  @Override
                  public int estimatedComputeUnits() {
                     return samples;
                  }

                  public Double execute(QuantifiedVulkan.Context context) {
                     return context.monteCarloPi(samples);
                  }
               })
               .dataSizeBytes(samples * 4L)
               .parallelUnits(samples)
               .complexity(QuantifiedVulkan.Complexity.MODERATE)
               .kind(QuantifiedVulkan.WorkloadKind.STATISTICAL)
               .submit();
      }
   }

   private static TaskScheduler.TaskComplexity mapComplexity(QuantifiedVulkan.Complexity complexity) {
      return switch (complexity) {
         case SIMPLE -> TaskScheduler.TaskComplexity.SIMPLE;
         case MODERATE -> TaskScheduler.TaskComplexity.MODERATE;
         case COMPLEX -> TaskScheduler.TaskComplexity.COMPLEX;
         case MASSIVE -> TaskScheduler.TaskComplexity.MASSIVE;
      };
   }

   private static TaskScheduler.TaskType mapKind(QuantifiedVulkan.WorkloadKind kind) {
      return switch (kind) {
         case GENERAL -> TaskScheduler.TaskType.GENERAL;
         case VECTOR_MATH -> TaskScheduler.TaskType.VECTOR_MATH;
         case MATRIX_MATH -> TaskScheduler.TaskType.MATRIX_MATH;
         case STATISTICAL -> TaskScheduler.TaskType.STATISTICAL;
         case SIMULATION -> TaskScheduler.TaskType.SIMULATION;
         case SIGNAL_PROCESSING -> TaskScheduler.TaskType.SIGNAL_PROCESSING;
         case SPATIAL_ANALYSIS -> TaskScheduler.TaskType.SPATIAL_ANALYSIS;
      };
   }

   private static final class ApiContext implements QuantifiedVulkan.Context {
      private final Object delegate;
      private final Method vectorAdd;
      private final Method matrixMultiply;
      private final Method monteCarloPi;
      private final Method terrainGeneration;
      private final Method dispatchSpirv;
      private final Method deviceName;

      private ApiContext(Object delegate) {
         this.delegate = Objects.requireNonNull(delegate, "delegate");
         Class<?> type = delegate.getClass();
         this.vectorAdd = method(type, "vectorAdd", float[].class, float[].class);
         this.matrixMultiply = method(type, "matrixMultiply", float[][].class, float[][].class);
         this.monteCarloPi = method(type, "monteCarloPi", int.class);
         this.terrainGeneration = method(type, "terrainGeneration", float[].class);
         this.dispatchSpirv = method(
            type, "dispatchSpirv", String.class, byte[].class, int.class, int.class, float[][].class, int.class, int[].class, int.class, int.class, int.class
         );
         this.deviceName = method(type, "deviceName");
      }

      @Override
      public float[] vectorAdd(float[] a, float[] b) {
         return this.invoke(this.vectorAdd, float[].class, a, b);
      }

      @Override
      public float[][] matrixMultiply(float[][] a, float[][] b) {
         return this.invoke(this.matrixMultiply, float[][].class, a, b);
      }

      @Override
      public double monteCarloPi(int samples) {
         return this.invoke(this.monteCarloPi, Double.class, samples);
      }

      @Override
      public float[] terrainGeneration(float[] inputCoords) {
         return this.invoke(this.terrainGeneration, float[].class, inputCoords);
      }

      @Override
      public float[] dispatchSpirv(
         String programKey,
         byte[] spirv,
         int storageBufferCount,
         int pushConstantBytes,
         float[][] inputBuffers,
         int outputFloatCount,
         int[] pushConstants,
         int groupCountX,
         int groupCountY,
         int groupCountZ
      ) {
         return this.invoke(
            this.dispatchSpirv,
            float[].class,
            programKey,
            spirv,
            storageBufferCount,
            pushConstantBytes,
            inputBuffers,
            outputFloatCount,
            pushConstants,
            groupCountX,
            groupCountY,
            groupCountZ
         );
      }

      @Override
      public String deviceName() {
         return this.invoke(this.deviceName, String.class);
      }

      private static Method method(Class<?> type, String name, Class<?>... parameterTypes) {
         try {
            return type.getMethod(name, parameterTypes);
         } catch (NoSuchMethodException exception) {
            throw new IllegalStateException("Vulkan context missing method " + name, exception);
         }
      }

      private <R> R invoke(Method method, Class<R> resultType, Object... args) {
         try {
            Object result = method.invoke(this.delegate, args);
            return resultType.cast(result);
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Vulkan context call failed: " + method.getName(), exception);
         }
      }
   }

   public static final class ApiVulkanTask<T> {
      private final QuantifiedVulkan.Builder<T> spec;

      public ApiVulkanTask(QuantifiedVulkan.Builder<T> spec) {
         this.spec = spec;
      }

      public long estimatedVramBytes() {
         return this.spec.workload().estimatedVramBytes();
      }

      public int estimatedComputeUnits() {
         return this.spec.workload().estimatedComputeUnits();
      }

      public T executeOnGPU(Object context) throws Exception {
         try {
            return this.spec.workload().execute(new QuantifiedVulkan.ApiContext(context));
         } catch (RuntimeException runtimeException) {
            throw runtimeException;
         } catch (Exception exception) {
            throw new RuntimeException("Vulkan workload failed", exception);
         }
      }

      public String modId() {
         return this.spec.modId();
      }

      public String name() {
         return this.spec.taskName();
      }

      public long taskKey() {
         return this.spec.taskKey();
      }

      public Supplier<T> cpuFallback() {
         return this.spec.cpuFallback();
      }

      public Optional<Duration> timeout() {
         return Optional.ofNullable(this.spec.timeout());
      }
   }

   public static final class Builder<T> {
      private final String modId;
      private final String taskName;
      private final long taskKey;
      private Supplier<T> cpuFallback;
      private QuantifiedVulkan.Workload<T> workload;
      private long dataSizeBytes = 4096L;
      private int parallelUnits = 256;
      private QuantifiedVulkan.Complexity complexity = QuantifiedVulkan.Complexity.MODERATE;
      private QuantifiedVulkan.WorkloadKind kind = QuantifiedVulkan.WorkloadKind.GENERAL;
      private Duration timeout;
      private boolean allowMainThreadRerouting = true;

      private Builder(String modId, String taskName, long taskKey) {
         this.modId = Objects.requireNonNull(modId, "modId");
         this.taskName = Objects.requireNonNull(taskName, "taskName");
         this.taskKey = taskKey;
      }

      public QuantifiedVulkan.Builder<T> cpuFallback(Supplier<T> cpuFallback) {
         this.cpuFallback = Objects.requireNonNull(cpuFallback, "cpuFallback");
         return this;
      }

      public QuantifiedVulkan.Builder<T> workload(QuantifiedVulkan.Workload<T> workload) {
         this.workload = Objects.requireNonNull(workload, "workload");
         return this;
      }

      public QuantifiedVulkan.Builder<T> dataSizeBytes(long dataSizeBytes) {
         if (dataSizeBytes > 0L) {
            this.dataSizeBytes = dataSizeBytes;
         }

         return this;
      }

      public QuantifiedVulkan.Builder<T> parallelUnits(int parallelUnits) {
         if (parallelUnits > 0) {
            this.parallelUnits = parallelUnits;
         }

         return this;
      }

      public QuantifiedVulkan.Builder<T> complexity(QuantifiedVulkan.Complexity complexity) {
         this.complexity = Objects.requireNonNull(complexity, "complexity");
         return this;
      }

      public QuantifiedVulkan.Builder<T> kind(QuantifiedVulkan.WorkloadKind kind) {
         this.kind = Objects.requireNonNull(kind, "kind");
         return this;
      }

      public QuantifiedVulkan.Builder<T> timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      public QuantifiedVulkan.Builder<T> allowMainThreadRerouting(boolean allowMainThreadRerouting) {
         this.allowMainThreadRerouting = allowMainThreadRerouting;
         return this;
      }

      public CompletableFuture<T> submit() {
         return QuantifiedVulkan.submit(this);
      }

      public Object buildTask() {
         this.validate();
         return new QuantifiedVulkan.ApiVulkanTask<>(this);
      }

      public String modId() {
         return this.modId;
      }

      public String taskName() {
         return this.taskName;
      }

      public long taskKey() {
         return this.taskKey;
      }

      public Supplier<T> cpuFallback() {
         return this.cpuFallback;
      }

      public QuantifiedVulkan.Workload<T> workload() {
         return this.workload;
      }

      public long dataSizeBytes() {
         return this.dataSizeBytes;
      }

      public int parallelUnits() {
         return this.parallelUnits;
      }

      public QuantifiedVulkan.Complexity complexity() {
         return this.complexity;
      }

      public QuantifiedVulkan.WorkloadKind kind() {
         return this.kind;
      }

      public Duration timeout() {
         return this.timeout;
      }

      public boolean allowMainThreadRerouting() {
         return this.allowMainThreadRerouting;
      }

      private void validate() {
         Objects.requireNonNull(this.cpuFallback, "cpuFallback");
         Objects.requireNonNull(this.workload, "workload");
      }
   }

   public enum Complexity {
      SIMPLE,
      MODERATE,
      COMPLEX,
      MASSIVE;
   }

   public interface Context {
      float[] vectorAdd(float[] var1, float[] var2);

      float[][] matrixMultiply(float[][] var1, float[][] var2);

      double monteCarloPi(int var1);

      float[] terrainGeneration(float[] var1);

      float[] dispatchSpirv(String var1, byte[] var2, int var3, int var4, float[][] var5, int var6, int[] var7, int var8, int var9, int var10);

      default float[] dispatch(SpirvComputeProgram program, float[][] inputBuffers, int outputFloatCount, int[] pushConstants, int groupCountX) {
         Objects.requireNonNull(program, "program");
         return this.dispatchSpirv(
            program.key(),
            program.spirvUnsafe(),
            program.storageBufferCount(),
            program.pushConstantBytes(),
            inputBuffers,
            outputFloatCount,
            pushConstants,
            groupCountX,
            1,
            1
         );
      }

      default float[] dispatch(
         SpirvComputeProgram program, float[][] inputBuffers, int outputFloatCount, int[] pushConstants, int groupCountX, int groupCountY, int groupCountZ
      ) {
         Objects.requireNonNull(program, "program");
         return this.dispatchSpirv(
            program.key(),
            program.spirvUnsafe(),
            program.storageBufferCount(),
            program.pushConstantBytes(),
            inputBuffers,
            outputFloatCount,
            pushConstants,
            groupCountX,
            groupCountY,
            groupCountZ
         );
      }

      String deviceName();
   }

   public record Dispatch(float[][] inputBuffers, int outputFloatCount, int[] pushConstants, int groupCountX, int groupCountY, int groupCountZ) {
      public Dispatch {
         Objects.requireNonNull(inputBuffers, "inputBuffers");
         Objects.requireNonNull(pushConstants, "pushConstants");
         if (inputBuffers.length != 0 && outputFloatCount >= 0 && groupCountX >= 1 && groupCountY >= 1 && groupCountZ >= 1) {
            for (float[] input : inputBuffers) {
               Objects.requireNonNull(input, "input buffer");
            }
         } else {
            throw new IllegalArgumentException("Invalid prepared Vulkan dispatch dimensions");
         }
      }

      long inputBytes() {
         long floats = 0L;

         for (float[] input : this.inputBuffers) {
            floats += input.length;
         }

         return floats * 4L;
      }

      int computeUnits(SpirvComputeProgram program) {
         long groups = (long)this.groupCountX * this.groupCountY * this.groupCountZ;
         long localSize = (long)program.localSizeX() * program.localSizeY() * program.localSizeZ();
         return (int)Math.min(2147483647L, Math.max(1L, groups * localSize));
      }
   }

   public static final class PreparedDispatchWorkload implements QuantifiedVulkan.Workload<float[]> {
      private final SpirvComputeProgram program;
      private final QuantifiedVulkan.Dispatch dispatch;
      private final long vramBytes;

      public PreparedDispatchWorkload(SpirvComputeProgram program, QuantifiedVulkan.Dispatch dispatch, long vramBytes) {
         this.program = Objects.requireNonNull(program, "program");
         this.dispatch = Objects.requireNonNull(dispatch, "dispatch");
         this.vramBytes = vramBytes;
      }

      @Override
      public long estimatedVramBytes() {
         return this.vramBytes;
      }

      @Override
      public int estimatedComputeUnits() {
         return this.dispatch.computeUnits(this.program);
      }

      public float[] execute(QuantifiedVulkan.Context context) {
         return context.dispatch(
            this.program,
            this.dispatch.inputBuffers(),
            this.dispatch.outputFloatCount(),
            this.dispatch.pushConstants(),
            this.dispatch.groupCountX(),
            this.dispatch.groupCountY(),
            this.dispatch.groupCountZ()
         );
      }
   }

   public static final class PreparedProgram implements AutoCloseable {
      private final String modId;
      private final String taskName;
      private final SpirvComputeProgram program;
      private final LongAdder submitted = new LongAdder();
      private final LongAdder completed = new LongAdder();
      private final LongAdder fallbacks = new LongAdder();
      private final LongAdder failures = new LongAdder();
      private final LongAdder uploadedBytes = new LongAdder();
      private final LongAdder readbackBytes = new LongAdder();
      private volatile boolean closed;

      private PreparedProgram(String modId, String taskName, SpirvComputeProgram program) {
         this.modId = Objects.requireNonNull(modId, "modId");
         this.taskName = Objects.requireNonNull(taskName, "taskName");
         this.program = Objects.requireNonNull(program, "program");
      }

      public CompletableFuture<float[]> submit(long taskKey, QuantifiedVulkan.Dispatch dispatch, Duration timeout, Supplier<float[]> cpuFallback) {
         return this.submitInternal(taskKey, dispatch, timeout).handle((result, failure) -> {
            if (failure == null) {
               return (float[])result;
            }

            this.fallbacks.increment();
            return cpuFallback.get();
         });
      }

      public CompletableFuture<float[]> submitRequired(long taskKey, QuantifiedVulkan.Dispatch dispatch, Duration timeout) {
         return this.submitInternal(taskKey, dispatch, timeout);
      }

      private CompletableFuture<float[]> submitInternal(long taskKey, QuantifiedVulkan.Dispatch dispatch, Duration timeout) {
         Objects.requireNonNull(dispatch, "dispatch");
         if (this.closed) {
            return CompletableFuture.failedFuture(new IllegalStateException("Prepared Vulkan program is closed"));
         }

         long inputBytes = dispatch.inputBytes();
         long outputBytes = dispatch.outputFloatCount() * 4L;
         QuantifiedVulkan.Workload<float[]> workload = new QuantifiedVulkan.PreparedDispatchWorkload(this.program, dispatch, inputBytes + outputBytes);
         QuantifiedVulkan.Builder<float[]> builder = QuantifiedVulkan.<float[]>builder(this.modId, this.taskName, taskKey)
            .cpuFallback(() -> {
               throw new IllegalStateException("Prepared Vulkan required dispatch has no implicit CPU fallback");
            })
            .workload(workload)
            .dataSizeBytes(inputBytes + outputBytes)
            .parallelUnits(dispatch.computeUnits(this.program))
            .timeout(timeout)
            .allowMainThreadRerouting(false);
         QuantifiedVulkan.ApiVulkanTask<float[]> task = new QuantifiedVulkan.ApiVulkanTask<>(builder);
         this.submitted.increment();
         this.uploadedBytes.add(inputBytes);
         this.readbackBytes.add(outputBytes);
         return VulkanPreparedDispatcher.submit(task, timeout).handle((result, failure) -> {
            if (failure == null) {
               this.completed.increment();
               return (float[])result;
            } else {
               this.failures.increment();
               if (failure instanceof CompletionException completionException) {
                  throw completionException;
               } else {
                  throw new CompletionException(failure);
               }
            }
         });
      }

      public QuantifiedVulkan.PreparedProgram.Snapshot snapshot() {
         return new QuantifiedVulkan.PreparedProgram.Snapshot(
            this.submitted.sum(), this.completed.sum(), this.fallbacks.sum(), this.failures.sum(), this.uploadedBytes.sum(), this.readbackBytes.sum()
         );
      }

      @Override
      public void close() {
         this.closed = true;
      }

      public record Snapshot(long submitted, long completed, long fallbacks, long failures, long uploadedBytes, long readbackBytes) {
      }
   }

   public interface Workload<T> {
      long estimatedVramBytes();

      int estimatedComputeUnits();

      T execute(QuantifiedVulkan.Context var1) throws Exception;
   }

   public enum WorkloadKind {
      GENERAL,
      VECTOR_MATH,
      MATRIX_MATH,
      STATISTICAL,
      SIMULATION,
      SIGNAL_PROCESSING,
      SPATIAL_ANALYSIS;
   }
}
