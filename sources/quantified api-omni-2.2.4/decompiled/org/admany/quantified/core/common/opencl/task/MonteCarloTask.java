package org.admany.quantified.core.common.opencl.task;

import java.nio.ByteBuffer;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

public final class MonteCarloTask extends OpenCLTask<Double> {
   private final int samples;

   public MonteCarloTask(String modId, String name, long taskKey, int samples) {
      super(new MonteCarloTask.Builder(modId, name, taskKey, samples));
      this.samples = samples;
   }

   @Override
   public long estimatedVramBytes() {
      return this.samples * 8L * 2L;
   }

   @Override
   public int estimatedComputeUnits() {
      return Math.max(1, this.samples / 100000);
   }

   public Double executeOnGPU(OpenCLContext context) {
      try {
         MemoryStack stack = MemoryStack.stackPush();

         Double var14;
         try {
            long resultsBuffer = context.createBuffer(2L, this.samples * 4L);
            long kernel = context.createKernel("monte_carlo_pi");
            context.setKernelArgBuffer(kernel, 0, resultsBuffer);
            context.setKernelArgInt(kernel, 1, this.samples);
            PointerBuffer globalWorkSize = stack.pointers(this.samples);
            context.enqueueNDRangeKernel(kernel, 1, globalWorkSize);
            context.finish();
            ByteBuffer resultsBuf = stack.malloc(this.samples * 4);
            context.enqueueReadBuffer(resultsBuffer, true, 0L, this.samples * 4L, resultsBuf);
            resultsBuf.flip();
            int hits = 0;

            for (int i = 0; i < this.samples; i++) {
               if (resultsBuf.getFloat() > 0.5F) {
                  hits++;
               }
            }

            context.releaseBuffer(resultsBuffer);
            context.releaseKernel(kernel);
            var14 = 4.0 * hits / this.samples;
         } catch (Throwable var12) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }
            }

            throw var12;
         }

         if (stack != null) {
            stack.close();
         }

         return var14;
      } catch (Exception e) {
         return this.cpuFallback().get();
      }
   }

   private static double runMonteCarloCPU(int samples) {
      int insideCircle = 0;

      for (int i = 0; i < samples; i++) {
         double x = Math.random();
         double y = Math.random();
         if (x * x + y * y <= 1.0) {
            insideCircle++;
         }
      }

      return 4.0 * insideCircle / samples;
   }

   private static final class Builder extends OpenCLTask.Builder<Double> {
      private final int samples;

      public Builder(String modId, String name, long taskKey, int samples) {
         super(modId, name, taskKey, () -> MonteCarloTask.runMonteCarloCPU(samples));
         this.samples = samples;
      }

      public MonteCarloTask build() {
         return new MonteCarloTask(this.modId, this.name, this.taskKey, this.samples);
      }
   }
}
