package org.admany.quantified.core.common.opencl.task;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

public final class HistogramTask extends OpenCLTask<int[]> {
   private static final int MAX_GPU_WORKERS = 2048;
   private final int[] samples;
   private final int bucketCount;
   private final int minValue;
   private final int maxValue;

   private HistogramTask(HistogramTask.Builder builder) {
      super(builder);
      this.samples = Arrays.copyOf(builder.samples, builder.samples.length);
      this.bucketCount = builder.bucketCount;
      this.minValue = builder.minValue;
      this.maxValue = builder.maxValue;
   }

   @Override
   public long estimatedVramBytes() {
      long sampleBytes = this.samples.length * 4L;
      int workerEstimate = Math.max(1, Math.min(2048, computeGlobalSize(this.samples.length)));
      long histogramBytes = (long)this.bucketCount * workerEstimate * 4L;
      return sampleBytes + histogramBytes;
   }

   @Override
   public int estimatedComputeUnits() {
      return Math.max(1, this.samples.length / 1024);
   }

   public int[] executeOnGPU(OpenCLContext context) {
      if (this.samples.length != 0 && this.bucketCount > 0) {
         int globalSize = Math.min(2048, computeGlobalSize(this.samples.length));
         long histogramBytes = (long)this.bucketCount * globalSize * 4L;
         if (histogramBytes > 0L && histogramBytes <= 2147483647L) {
            long sampleBytes = this.samples.length * 4L;
            if (sampleBytes > 0L && sampleBytes <= 2147483647L) {
               long sampleBuffer = 0L;
               long histogramBuffer = 0L;
               long kernel = 0L;

               try {
                  sampleBuffer = context.createBuffer(4L, sampleBytes);
                  histogramBuffer = context.createBuffer(1L, histogramBytes);
                  kernel = context.createKernel("quant_histogram_int");
                  ByteBuffer sampleData = ByteBuffer.allocateDirect((int)sampleBytes).order(ByteOrder.nativeOrder());

                  for (int value : this.samples) {
                     sampleData.putInt(value);
                  }

                  sampleData.flip();
                  context.enqueueWriteBuffer(sampleBuffer, true, 0L, sampleBytes, sampleData);
                  ByteBuffer zeroInit = ByteBuffer.allocateDirect((int)histogramBytes).order(ByteOrder.nativeOrder());
                  zeroInit.limit((int)histogramBytes);
                  context.enqueueWriteBuffer(histogramBuffer, true, 0L, histogramBytes, zeroInit);
                  context.setKernelArgBuffer(kernel, 0, sampleBuffer);
                  context.setKernelArgBuffer(kernel, 1, histogramBuffer);
                  context.setKernelArgInt(kernel, 2, this.samples.length);
                  context.setKernelArgInt(kernel, 3, this.bucketCount);
                  context.setKernelArgInt(kernel, 4, this.minValue);
                  context.setKernelArgInt(kernel, 5, this.safeSpan());
                  MemoryStack stack = MemoryStack.stackPush();

                  try {
                     PointerBuffer globalWork = stack.pointers(globalSize);
                     context.enqueueNDRangeKernel(kernel, 1, globalWork);
                     context.finish();
                  } catch (Throwable var25) {
                     if (stack != null) {
                        try {
                           stack.close();
                        } catch (Throwable var24) {
                           var25.addSuppressed(var24);
                        }
                     }

                     throw var25;
                  }

                  if (stack != null) {
                     stack.close();
                  }

                  ByteBuffer resultBytes = ByteBuffer.allocateDirect((int)histogramBytes).order(ByteOrder.nativeOrder());
                  context.enqueueReadBuffer(histogramBuffer, true, 0L, histogramBytes, resultBytes);
                  resultBytes.rewind();
                  int[] histogram = new int[this.bucketCount];

                  for (int worker = 0; worker < globalSize; worker++) {
                     for (int bucket = 0; bucket < this.bucketCount; bucket++) {
                        histogram[bucket] += resultBytes.getInt();
                     }
                  }

                  return histogram;
               } catch (Exception ex) {
                  return this.cpuFallback().get();
               } finally {
                  if (kernel != 0L) {
                     context.releaseKernel(kernel);
                  }

                  if (sampleBuffer != 0L) {
                     context.releaseBuffer(sampleBuffer);
                  }

                  if (histogramBuffer != 0L) {
                     context.releaseBuffer(histogramBuffer);
                  }
               }
            } else {
               return this.cpuFallback().get();
            }
         } else {
            return this.cpuFallback().get();
         }
      } else {
         return new int[Math.max(this.bucketCount, 0)];
      }
   }

   private int safeSpan() {
      long span = (long)this.maxValue - this.minValue + 1L;
      if (span < 1L) {
         span = 1L;
      }

      if (span > 2147483647L) {
         span = 2147483647L;
      }

      return (int)span;
   }

   private static int computeGlobalSize(int sampleCount) {
      if (sampleCount <= 0) {
         return 64;
      }

      int rounded = (sampleCount + 63) / 64 * 64;
      return Math.min(Math.max(64, rounded), 65536);
   }

   private static int[] computeHistogram(int[] source, int bucketCount, int minValue, int maxValue) {
      if (bucketCount <= 0) {
         throw new IllegalArgumentException("bucketCount must be positive");
      }

      int[] histogram = new int[bucketCount];
      if (source.length == 0) {
         return histogram;
      }

      int span = Math.max(1, maxValue - minValue + 1);
      double bucketWidth = (double)span / bucketCount;

      for (int value : source) {
         int clamped = Math.min(Math.max(value, minValue), maxValue);
         int bucket = (int)((clamped - minValue) / bucketWidth);
         if (bucket >= bucketCount) {
            bucket = bucketCount - 1;
         }

         histogram[bucket]++;
      }

      return histogram;
   }

   public static final class Builder extends OpenCLTask.Builder<int[]> {
      private final int[] samples;
      private int bucketCount = 32;
      private int minValue = 0;
      private int maxValue = Integer.MAX_VALUE;

      public Builder(String modId, String name, long taskKey, int[] samples) {
         super(modId, name, taskKey, () -> HistogramTask.computeHistogram((int[])samples.clone(), 32, 0, Integer.MAX_VALUE));
         this.samples = (int[])samples.clone();
      }

      public HistogramTask.Builder bucketCount(int bucketCount) {
         if (bucketCount > 0) {
            this.bucketCount = bucketCount;
         }

         return this;
      }

      public HistogramTask.Builder range(int minValue, int maxValue) {
         if (maxValue < minValue) {
            maxValue = minValue;
         }

         this.minValue = minValue;
         this.maxValue = maxValue;
         return this;
      }

      public HistogramTask build() {
         this.cpuFallback = () -> HistogramTask.computeHistogram(this.samples, this.bucketCount, this.minValue, this.maxValue);
         return new HistogramTask(this);
      }
   }
}
