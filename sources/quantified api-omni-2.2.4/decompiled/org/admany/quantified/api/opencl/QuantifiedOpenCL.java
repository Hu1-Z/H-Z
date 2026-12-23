package org.admany.quantified.api.opencl;

import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.util.TaskScheduler;
import org.lwjgl.PointerBuffer;

public final class QuantifiedOpenCL {
   private QuantifiedOpenCL() {
   }

   public static <T> QuantifiedOpenCL.Builder<T> builder(String modId, String taskName, long taskKey) {
      return new QuantifiedOpenCL.Builder<>(modId, taskName, taskKey);
   }

   public static void registerGpuAvailabilityListener(GpuAvailabilityListener listener) {
      Objects.requireNonNull(listener, "listener");
      if (isCoreAvailable()) {
         OpenCLManager.registerAvailabilityListener(listener::onGpuReady);
      }
   }

   public static boolean isGpuReady() {
      return isCoreAvailable() && OpenCLManager.hasExecutableRuntime();
   }

   private static boolean isCoreAvailable() {
      try {
         Class.forName("org.admany.quantified.core.common.opencl.core.OpenCLManager");
         return true;
      } catch (ClassNotFoundException e) {
         return false;
      }
   }

   public static <T> CompletableFuture<T> submit(QuantifiedOpenCL.Builder<T> builder) {
      builder.validate();

      try {
         Class.forName("org.admany.quantified.core.common.util.TaskScheduler");
         Class.forName("org.admany.quantified.core.common.opencl.core.OpenCLTask");
      } catch (ClassNotFoundException e) {
         return CompletableFuture.completedFuture(builder.cpuFallback().get());
      }

      Object task = new QuantifiedOpenCL.ApiOpenClTask<>(builder);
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
         GpuBackendPreference.OPENCL_REQUIRED
      );
   }

   private static TaskScheduler.TaskComplexity mapComplexity(QuantifiedOpenCL.Complexity complexity) {
      return switch (complexity) {
         case SIMPLE -> TaskScheduler.TaskComplexity.SIMPLE;
         case MODERATE -> TaskScheduler.TaskComplexity.MODERATE;
         case COMPLEX -> TaskScheduler.TaskComplexity.COMPLEX;
         case MASSIVE -> TaskScheduler.TaskComplexity.MASSIVE;
      };
   }

   private static TaskScheduler.TaskType mapKind(QuantifiedOpenCL.WorkloadKind kind) {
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

   public static CompletableFuture<float[]> parallelVectorAdd(String modId, String taskName, long taskKey, float[] a, float[] b) {
      Objects.requireNonNull(a, "a");
      Objects.requireNonNull(b, "b");
      if (a.length != b.length) {
         throw new IllegalArgumentException("Vector lengths must match: " + a.length + " vs " + b.length);
      } else {
         return builder(modId, taskName, taskKey)
            .cpuFallback(() -> {
               float[] result = new float[a.length];

               for (int i = 0; i < a.length; i++) {
                  result[i] = a[i] + b[i];
               }

               return result;
            })
            .workload(new QuantifiedOpenCL.VectorAddWorkload(a, b))
            .dataSizeBytes(a.length * 4L * 3L)
            .parallelUnits(a.length)
            .complexity(QuantifiedOpenCL.Complexity.SIMPLE)
            .kind(QuantifiedOpenCL.WorkloadKind.VECTOR_MATH)
            .submit();
      }
   }

   public static CompletableFuture<float[][]> parallelMatrixMultiply(String modId, String taskName, long taskKey, float[][] a, float[][] b) {
      Objects.requireNonNull(a, "a");
      Objects.requireNonNull(b, "b");
      if (a.length != 0 && b.length != 0 && a[0].length == b.length) {
         int m = a.length;
         int p = a[0].length;
         int n = b[0].length;
         return builder(modId, taskName, taskKey)
            .cpuFallback(() -> {
               float[][] result = new float[m][n];

               for (int i = 0; i < m; i++) {
                  for (int j = 0; j < n; j++) {
                     float sum = 0.0F;

                     for (int k = 0; k < p; k++) {
                        sum += a[i][k] * b[k][j];
                     }

                     result[i][j] = sum;
                  }
               }

               return result;
            })
            .workload(new QuantifiedOpenCL.MatrixMultiplyWorkload(a, b, m, p, n))
            .dataSizeBytes((m * p + p * n + m * n) * 4L)
            .parallelUnits(m * n)
            .complexity(QuantifiedOpenCL.Complexity.COMPLEX)
            .kind(QuantifiedOpenCL.WorkloadKind.MATRIX_MATH)
            .submit();
      } else {
         throw new IllegalArgumentException("Invalid matrix dimensions for multiplication");
      }
   }

   public static CompletableFuture<Double> parallelMonteCarloPi(String modId, String taskName, long taskKey, int samples) {
      if (samples <= 0) {
         throw new IllegalArgumentException("Samples must be positive: " + samples);
      } else {
         return builder(modId, taskName, taskKey)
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
            .workload(new QuantifiedOpenCL.MonteCarloPiWorkload(samples))
            .dataSizeBytes(samples * 4L)
            .parallelUnits(samples)
            .complexity(QuantifiedOpenCL.Complexity.MODERATE)
            .kind(QuantifiedOpenCL.WorkloadKind.STATISTICAL)
            .submit();
      }
   }

   private static final class ApiContext implements QuantifiedOpenCL.Context {
      private final OpenCLContext delegate;

      private ApiContext(OpenCLContext delegate) {
         this.delegate = delegate;
      }

      @Override
      public long createKernel(String kernelName) {
         return this.delegate.createKernel(kernelName);
      }

      @Override
      public void releaseKernel(long kernel) {
         this.delegate.releaseKernel(kernel);
      }

      @Override
      public long createBuffer(long flags, long size) {
         return this.delegate.createBuffer(flags, size);
      }

      @Override
      public void releaseBuffer(long buffer) {
         this.delegate.releaseBuffer(buffer);
      }

      @Override
      public void enqueueWriteBuffer(long buffer, boolean blocking, long offset, long size, ByteBuffer data) {
         this.delegate.enqueueWriteBuffer(buffer, blocking, offset, size, data);
      }

      @Override
      public void enqueueReadBuffer(long buffer, boolean blocking, long offset, long size, ByteBuffer into) {
         this.delegate.enqueueReadBuffer(buffer, blocking, offset, size, into);
      }

      @Override
      public void setKernelArgBuffer(long kernel, int argIndex, long buffer) {
         this.delegate.setKernelArgBuffer(kernel, argIndex, buffer);
      }

      @Override
      public void setKernelArg(long kernel, int argIndex, long argValue) {
         this.delegate.setKernelArg(kernel, argIndex, argValue);
      }

      @Override
      public void enqueueNDRangeKernel(long kernel, int workDim, PointerBuffer globalWorkSize) {
         this.delegate.enqueueNDRangeKernel(kernel, workDim, globalWorkSize);
      }

      @Override
      public void finish() {
         this.delegate.finish();
      }

      @Override
      public float[] vectorAdd(float[] a, float[] b) {
         return this.delegate.vectorAdd(a, b);
      }

      @Override
      public float[][] matrixMultiply(float[][] a, float[][] b) {
         return this.delegate.matrixMultiply(a, b);
      }

      @Override
      public double monteCarloPi(int samples) {
         return this.delegate.monteCarloPi(samples);
      }
   }

   public static final class ApiOpenClTask<T> {
      private final QuantifiedOpenCL.Builder<T> spec;

      public ApiOpenClTask(QuantifiedOpenCL.Builder<T> spec) {
         this.spec = spec;
      }

      public long estimatedVramBytes() {
         return this.spec.workload().estimatedVramBytes();
      }

      public int estimatedComputeUnits() {
         return this.spec.workload().estimatedComputeUnits();
      }

      public T executeOnGPU(Object context) throws Exception {
         OpenCLContext ctx = (OpenCLContext)context;

         try {
            return this.spec.workload().execute(new QuantifiedOpenCL.ApiContext(ctx));
         } catch (RuntimeException runtimeException) {
            throw runtimeException;
         } catch (Exception exception) {
            throw new RuntimeException("OpenCL workload failed", exception);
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

      public String cacheKey() {
         return this.spec.cacheKey();
      }

      public QuantifiedOpenCL.CacheCodec<T> cacheCodec() {
         return this.spec.cacheCodec();
      }
   }

   public static final class Builder<T> {
      private final String modId;
      private final String taskName;
      private final long taskKey;
      private Supplier<T> cpuFallback;
      private QuantifiedOpenCL.Workload<T> workload;
      private long dataSizeBytes = 4096L;
      private int parallelUnits = 256;
      private QuantifiedOpenCL.Complexity complexity = QuantifiedOpenCL.Complexity.MODERATE;
      private QuantifiedOpenCL.WorkloadKind kind = QuantifiedOpenCL.WorkloadKind.GENERAL;
      private Duration timeout;
      private boolean allowMainThreadRerouting = true;
      private String cacheKey;
      private QuantifiedOpenCL.CacheCodec<T> cacheCodec;

      private Builder(String modId, String taskName, long taskKey) {
         this.modId = Objects.requireNonNull(modId, "modId");
         this.taskName = Objects.requireNonNull(taskName, "taskName");
         this.taskKey = taskKey;
      }

      public QuantifiedOpenCL.Builder<T> cpuFallback(Supplier<T> cpuFallback) {
         this.cpuFallback = Objects.requireNonNull(cpuFallback, "cpuFallback");
         return this;
      }

      public QuantifiedOpenCL.Builder<T> workload(QuantifiedOpenCL.Workload<T> workload) {
         this.workload = Objects.requireNonNull(workload, "workload");
         return this;
      }

      public QuantifiedOpenCL.Builder<T> dataSizeBytes(long dataSizeBytes) {
         if (dataSizeBytes > 0L) {
            this.dataSizeBytes = dataSizeBytes;
         }

         return this;
      }

      public QuantifiedOpenCL.Builder<T> parallelUnits(int parallelUnits) {
         if (parallelUnits > 0) {
            this.parallelUnits = parallelUnits;
         }

         return this;
      }

      public QuantifiedOpenCL.Builder<T> complexity(QuantifiedOpenCL.Complexity complexity) {
         this.complexity = Objects.requireNonNull(complexity, "complexity");
         return this;
      }

      public QuantifiedOpenCL.Builder<T> kind(QuantifiedOpenCL.WorkloadKind kind) {
         this.kind = Objects.requireNonNull(kind, "kind");
         return this;
      }

      public QuantifiedOpenCL.Builder<T> timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      public QuantifiedOpenCL.Builder<T> allowMainThreadRerouting(boolean allowMainThreadRerouting) {
         this.allowMainThreadRerouting = allowMainThreadRerouting;
         return this;
      }

      public QuantifiedOpenCL.Builder<T> cacheKey(String cacheKey) {
         this.cacheKey = cacheKey;
         return this;
      }

      public QuantifiedOpenCL.Builder<T> cacheCodec(QuantifiedOpenCL.CacheCodec<T> cacheCodec) {
         this.cacheCodec = cacheCodec;
         return this;
      }

      public CompletableFuture<T> submit() {
         return QuantifiedOpenCL.submit(this);
      }

      public Object buildTask() {
         this.validate();

         try {
            Class.forName("org.admany.quantified.core.common.opencl.core.OpenCLTask");
         } catch (ClassNotFoundException e) {
            return null;
         }

         return new QuantifiedOpenCL.ApiOpenClTask<>(this);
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

      public QuantifiedOpenCL.Workload<T> workload() {
         return this.workload;
      }

      public long dataSizeBytes() {
         return this.dataSizeBytes;
      }

      public int parallelUnits() {
         return this.parallelUnits;
      }

      public QuantifiedOpenCL.Complexity complexity() {
         return this.complexity;
      }

      public QuantifiedOpenCL.WorkloadKind kind() {
         return this.kind;
      }

      public Duration timeout() {
         return this.timeout;
      }

      public boolean allowMainThreadRerouting() {
         return this.allowMainThreadRerouting;
      }

      public String cacheKey() {
         return this.cacheKey;
      }

      public QuantifiedOpenCL.CacheCodec<T> cacheCodec() {
         return this.cacheCodec;
      }

      private void validate() {
         Objects.requireNonNull(this.cpuFallback, "cpuFallback");
         Objects.requireNonNull(this.workload, "workload");
      }
   }

   public interface CacheCodec<T> {
      ByteBuffer encode(T var1);

      T decode(ByteBuffer var1);
   }

   public enum Complexity {
      SIMPLE,
      MODERATE,
      COMPLEX,
      MASSIVE;
   }

   public interface Context {
      long createKernel(String var1);

      void releaseKernel(long var1);

      long createBuffer(long var1, long var3);

      void releaseBuffer(long var1);

      void enqueueWriteBuffer(long var1, boolean var3, long var4, long var6, ByteBuffer var8);

      void enqueueReadBuffer(long var1, boolean var3, long var4, long var6, ByteBuffer var8);

      void setKernelArgBuffer(long var1, int var3, long var4);

      void setKernelArg(long var1, int var3, long var4);

      void enqueueNDRangeKernel(long var1, int var3, PointerBuffer var4);

      void finish();

      default float[] vectorAdd(float[] a, float[] b) {
         throw new UnsupportedOperationException("vectorAdd");
      }

      default float[][] matrixMultiply(float[][] a, float[][] b) {
         throw new UnsupportedOperationException("matrixMultiply");
      }

      default double monteCarloPi(int samples) {
         throw new UnsupportedOperationException("monteCarloPi");
      }
   }

   private static final class MatrixMultiplyWorkload implements QuantifiedOpenCL.Workload<float[][]> {
      private final float[][] a;
      private final float[][] b;
      private final int m;
      private final int p;
      private final int n;

      MatrixMultiplyWorkload(float[][] a, float[][] b, int m, int p, int n) {
         this.a = a;
         this.b = b;
         this.m = m;
         this.p = p;
         this.n = n;
      }

      @Override
      public long estimatedVramBytes() {
         return (this.m * this.p + this.p * this.n + this.m * this.n) * 4L;
      }

      @Override
      public int estimatedComputeUnits() {
         return this.m * this.n;
      }

      public float[][] execute(QuantifiedOpenCL.Context context) throws Exception {
         return context.matrixMultiply(this.a, this.b);
      }
   }

   private static final class MonteCarloPiWorkload implements QuantifiedOpenCL.Workload<Double> {
      private final int samples;

      MonteCarloPiWorkload(int samples) {
         this.samples = samples;
      }

      @Override
      public long estimatedVramBytes() {
         return this.samples * 4L;
      }

      @Override
      public int estimatedComputeUnits() {
         return this.samples;
      }

      public Double execute(QuantifiedOpenCL.Context context) throws Exception {
         return context.monteCarloPi(this.samples);
      }
   }

   private static final class VectorAddWorkload implements QuantifiedOpenCL.Workload<float[]> {
      private final float[] a;
      private final float[] b;

      VectorAddWorkload(float[] a, float[] b) {
         this.a = a;
         this.b = b;
      }

      @Override
      public long estimatedVramBytes() {
         return this.a.length * 4L * 3L;
      }

      @Override
      public int estimatedComputeUnits() {
         return this.a.length;
      }

      public float[] execute(QuantifiedOpenCL.Context context) throws Exception {
         return context.vectorAdd(this.a, this.b);
      }
   }

   public interface Workload<T> {
      long estimatedVramBytes();

      int estimatedComputeUnits();

      T execute(QuantifiedOpenCL.Context var1) throws Exception;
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
