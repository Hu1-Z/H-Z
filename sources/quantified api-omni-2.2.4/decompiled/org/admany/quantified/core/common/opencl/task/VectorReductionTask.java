package org.admany.quantified.core.common.opencl.task;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Supplier;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

public final class VectorReductionTask extends OpenCLTask<Double> {
   private final double[] values;
   private final DoubleBinaryOperator reducer;
   private final double identity;

   private VectorReductionTask(VectorReductionTask.Builder builder) {
      super(builder);
      this.values = (double[])builder.values.clone();
      this.reducer = builder.reducer;
      this.identity = builder.identity;
   }

   @Override
   public long estimatedVramBytes() {
      return this.values.length * 8L + 16L + 1024L;
   }

   @Override
   public int estimatedComputeUnits() {
      return Math.max(1, Math.min(16, this.values.length / 10000));
   }

   public Double executeOnGPU(OpenCLContext context) {
      try {
         MemoryStack stack = MemoryStack.stackPush();

         Double var23;
         try {
            float[] floatValues = new float[this.values.length];

            for (int i = 0; i < this.values.length; i++) {
               floatValues[i] = (float)this.values[i];
            }

            long inputBuffer = context.createBuffer(4L, floatValues.length * 4L);
            long outputBuffer = context.createBuffer(2L, floatValues.length * 4L);
            long kernel = context.createKernel("vector_sum");
            context.setKernelArgBuffer(kernel, 0, inputBuffer);
            context.setKernelArgBuffer(kernel, 1, outputBuffer);
            context.setKernelArg(kernel, 2, floatValues.length);
            ByteBuffer inputBuf = stack.malloc(floatValues.length * 4);

            for (float v : floatValues) {
               inputBuf.putFloat(v);
            }

            inputBuf.flip();
            context.enqueueWriteBuffer(inputBuffer, true, 0L, floatValues.length * 4L, inputBuf);
            PointerBuffer globalWorkSize = stack.pointers(floatValues.length);
            context.enqueueNDRangeKernel(kernel, 1, globalWorkSize);
            context.finish();
            ByteBuffer outputBuf = stack.malloc(floatValues.length * 4);
            context.enqueueReadBuffer(outputBuffer, true, 0L, floatValues.length * 4L, outputBuf);
            outputBuf.flip();
            double result = this.identity;

            for (int i = 0; i < floatValues.length; i++) {
               result = this.reducer.applyAsDouble(result, outputBuf.getFloat());
            }

            context.releaseBuffer(inputBuffer);
            context.releaseBuffer(outputBuffer);
            context.releaseKernel(kernel);
            var23 = result;
         } catch (Throwable var17) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var16) {
                  var17.addSuppressed(var16);
               }
            }

            throw var17;
         }

         if (stack != null) {
            stack.close();
         }

         return var23;
      } catch (Exception e) {
         return this.cpuFallback().get();
      }
   }

   public static VectorReductionTask.Builder sum(String modId, String name, long taskKey, double[] values) {
      Supplier<Double> cpuFallback = () -> Arrays.stream(values).sum();
      return new VectorReductionTask.Builder(modId, name, taskKey, values, Double::sum, 0.0, cpuFallback);
   }

   public static VectorReductionTask.Builder average(String modId, String name, long taskKey, double[] values) {
      Supplier<Double> cpuFallback = () -> Arrays.stream(values).average().orElse(0.0);
      return new VectorReductionTask.Builder(modId, name, taskKey, values, (a, b) -> a + b, 0.0, cpuFallback)
         .reducer((accumulator, value) -> accumulator + value / values.length);
   }

   public static VectorReductionTask.Builder max(String modId, String name, long taskKey, double[] values) {
      Supplier<Double> cpuFallback = () -> Arrays.stream(values).max().orElse(Double.NEGATIVE_INFINITY);
      return new VectorReductionTask.Builder(modId, name, taskKey, values, Double::max, Double.NEGATIVE_INFINITY, cpuFallback);
   }

   public static VectorReductionTask.Builder min(String modId, String name, long taskKey, double[] values) {
      Supplier<Double> cpuFallback = () -> Arrays.stream(values).min().orElse(Double.POSITIVE_INFINITY);
      return new VectorReductionTask.Builder(modId, name, taskKey, values, Double::min, Double.POSITIVE_INFINITY, cpuFallback);
   }

   public static final class Builder extends OpenCLTask.Builder<Double> {
      private double[] values;
      private DoubleBinaryOperator reducer;
      private double identity;

      public Builder(String modId, String name, long taskKey, double[] values, DoubleBinaryOperator reducer, double identity, Supplier<Double> cpuFallback) {
         super(modId, name, taskKey, cpuFallback);
         this.values = values;
         this.reducer = reducer;
         this.identity = identity;
      }

      public VectorReductionTask.Builder values(double[] values) {
         this.values = (double[])values.clone();
         return this;
      }

      public VectorReductionTask.Builder reducer(DoubleBinaryOperator reducer) {
         this.reducer = reducer;
         return this;
      }

      public VectorReductionTask.Builder identity(double identity) {
         this.identity = identity;
         return this;
      }

      public VectorReductionTask build() {
         if (this.values == null || this.values.length == 0) {
            throw new IllegalArgumentException("values cannot be null or empty");
         } else if (this.reducer == null) {
            throw new IllegalArgumentException("reducer cannot be null");
         } else {
            return new VectorReductionTask(this);
         }
      }
   }
}
