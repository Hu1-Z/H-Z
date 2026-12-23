package org.admany.quantified.core.common.opencl.task;

import java.nio.ByteBuffer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

public final class OpenCLTestTask extends OpenCLTask<String> {
   private static final Logger LOGGER = Logger.getLogger(OpenCLTestTask.class.getName());
   private static final float[] TEST_VECTOR_A = new float[]{1.0F, 2.0F, 3.0F, 4.0F, 5.0F};
   private static final float[] TEST_VECTOR_B = new float[]{5.0F, 4.0F, 3.0F, 2.0F, 1.0F};
   private static final float[] EXPECTED_RESULT = new float[]{6.0F, 6.0F, 6.0F, 6.0F, 6.0F};
   private final boolean quiet;

   private OpenCLTestTask(OpenCLTestTask.Builder builder) {
      super(builder);
      this.quiet = builder.quiet;
   }

   @Override
   public long estimatedVramBytes() {
      return TEST_VECTOR_A.length * 4L * 3L + 1024L;
   }

   @Override
   public int estimatedComputeUnits() {
      return 1;
   }

   public String executeOnGPU(OpenCLContext context) {
      if (!this.quiet) {
         LOGGER.info("Executing OpenCL vector addition test on GPU");
      }

      try {
         MemoryStack stack = MemoryStack.stackPush();

         String var31;
         try {
            long bufferA = context.createBuffer(4L, TEST_VECTOR_A.length * 4L);
            long bufferB = context.createBuffer(4L, TEST_VECTOR_B.length * 4L);
            long bufferC = context.createBuffer(2L, TEST_VECTOR_A.length * 4L);
            long kernel = context.createKernel("vector_add");
            context.setKernelArgBuffer(kernel, 0, bufferA);
            context.setKernelArgBuffer(kernel, 1, bufferB);
            context.setKernelArgBuffer(kernel, 2, bufferC);
            ByteBuffer inputBufA = stack.malloc(TEST_VECTOR_A.length * 4);

            for (float v : TEST_VECTOR_A) {
               inputBufA.putFloat(v);
            }

            inputBufA.flip();
            context.enqueueWriteBuffer(bufferA, true, 0L, TEST_VECTOR_A.length * 4L, inputBufA);
            ByteBuffer inputBufB = stack.malloc(TEST_VECTOR_B.length * 4);

            for (float v : TEST_VECTOR_B) {
               inputBufB.putFloat(v);
            }

            inputBufB.flip();
            context.enqueueWriteBuffer(bufferB, true, 0L, TEST_VECTOR_B.length * 4L, inputBufB);
            PointerBuffer globalWorkSize = stack.pointers(TEST_VECTOR_A.length);
            context.enqueueNDRangeKernel(kernel, 1, globalWorkSize);
            context.finish();
            ByteBuffer outputBuf = stack.malloc(TEST_VECTOR_A.length * 4);
            context.enqueueReadBuffer(bufferC, true, 0L, TEST_VECTOR_A.length * 4L, outputBuf);
            outputBuf.rewind();
            boolean success = true;

            for (int i = 0; i < TEST_VECTOR_A.length; i++) {
               float actual = outputBuf.getFloat();
               float expected = EXPECTED_RESULT[i];
               if (Math.abs(actual - expected) > 0.001F) {
                  success = false;
                  break;
               }
            }

            context.releaseBuffer(bufferA);
            context.releaseBuffer(bufferB);
            context.releaseBuffer(bufferC);
            context.releaseKernel(kernel);
            String result = success ? "PASSED" : "FAILED";
            if (!this.quiet) {
               LOGGER.info("OpenCL GPU test result: " + result);
            }

            var31 = result;
         } catch (Throwable var20) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var19) {
                  var20.addSuppressed(var19);
               }
            }

            throw var20;
         }

         if (stack != null) {
            stack.close();
         }

         return var31;
      } catch (Exception e) {
         if (!this.quiet) {
            LOGGER.log(Level.WARNING, "OpenCL GPU test execution failed, falling back to CPU", e);
         }

         return this.cpuFallback().get();
      }
   }

   public static OpenCLTestTask.Builder create(String modId, String name, long taskKey) {
      return create(modId, name, taskKey, false);
   }

   public static OpenCLTestTask.Builder create(String modId, String name, long taskKey, boolean quiet) {
      Supplier<String> cpuFallback = () -> {
         if (!quiet) {
            LOGGER.info("Executing OpenCL test verification on CPU (fallback)");
         }

         boolean success = true;

         for (int i = 0; i < TEST_VECTOR_A.length; i++) {
            float actual = TEST_VECTOR_A[i] + TEST_VECTOR_B[i];
            float expected = EXPECTED_RESULT[i];
            if (Math.abs(actual - expected) > 0.001F) {
               success = false;
               break;
            }
         }

         String result = success ? "PASSED (CPU fallback)" : "FAILED (CPU fallback)";
         if (!quiet) {
            LOGGER.info("OpenCL CPU fallback test result: " + result);
         }

         return result;
      };
      return new OpenCLTestTask.Builder(modId, name, taskKey, cpuFallback).quiet(quiet);
   }

   public static final class Builder extends OpenCLTask.Builder<String> {
      private boolean quiet;

      public Builder(String modId, String name, long taskKey, Supplier<String> cpuFallback) {
         super(modId, name, taskKey, cpuFallback);
      }

      public OpenCLTestTask.Builder quiet(boolean quiet) {
         this.quiet = quiet;
         return this;
      }

      public OpenCLTestTask build() {
         return new OpenCLTestTask(this);
      }
   }
}
