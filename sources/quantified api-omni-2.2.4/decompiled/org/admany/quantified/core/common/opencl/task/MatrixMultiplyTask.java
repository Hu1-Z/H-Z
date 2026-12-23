package org.admany.quantified.core.common.opencl.task;

import java.nio.ByteBuffer;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;
import org.admany.quantified.core.common.opencl.util.CLDataUtil;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

public final class MatrixMultiplyTask extends OpenCLTask<double[][]> {
   private final double[][] a;
   private final double[][] b;

   public MatrixMultiplyTask(String modId, String name, long taskKey, double[][] a, double[][] b) {
      super(new MatrixMultiplyTask.Builder(modId, name, taskKey, a, b));
      this.a = deepCopy(a);
      this.b = deepCopy(b);
   }

   @Override
   public long estimatedVramBytes() {
      return (this.a.length * this.a[0].length + this.b.length * this.b[0].length + this.a.length * this.b[0].length) * 8L;
   }

   @Override
   public int estimatedComputeUnits() {
      return Math.max(4, this.a.length * this.b[0].length / 10000);
   }

   public double[][] executeOnGPU(OpenCLContext context) {
      CLDataUtil.MemoryLayout layout = new CLDataUtil.MemoryLayout();
      int m = this.a.length;
      int n = this.b[0].length;
      int p = this.b.length;
      float[] flatA = new float[m * p];
      float[] flatB = new float[p * n];
      float[] flatC = new float[m * n];

      for (int i = 0; i < m; i++) {
         for (int j = 0; j < p; j++) {
            flatA[i * p + j] = (float)this.a[i][j];
         }
      }

      for (int i = 0; i < p; i++) {
         for (int j = 0; j < n; j++) {
            flatB[i * n + j] = (float)this.b[i][j];
         }
      }

      layout.allocateInitialized("matrixA", CLDataUtil.DataType.KERNEL_PARAMS, floatArrayToBytes(flatA));
      layout.allocateInitialized("matrixB", CLDataUtil.DataType.KERNEL_PARAMS, floatArrayToBytes(flatB));
      layout.allocate("matrixC", CLDataUtil.DataType.RESULT_BUFFER, flatC.length * 4);
      ByteBuffer resultBuffer = CLDataUtil.createComputeBuffer(context, flatC.length * 4L, 2L);
      long kernel = context.createKernel("matrix_multiply");
      CLDataUtil.Allocation allocA = layout.getAllocation("matrixA");
      CLDataUtil.Allocation allocB = layout.getAllocation("matrixB");
      CLDataUtil.Allocation allocC = layout.getAllocation("matrixC");
      context.setKernelArgBuffer(kernel, 0, allocA.offset());
      context.setKernelArgBuffer(kernel, 1, allocB.offset());
      context.setKernelArgBuffer(kernel, 2, allocC.offset());
      context.setKernelArgInt(kernel, 3, m);
      context.setKernelArgInt(kernel, 4, n);
      context.setKernelArgInt(kernel, 5, p);
      MemoryStack stack = MemoryStack.stackPush();

      double[][] var27;
      try {
         PointerBuffer globalWorkSize = stack.pointers(m, n);
         context.enqueueNDRangeKernel(kernel, 2, globalWorkSize);
         context.finish();
         byte[] resultBytes = new byte[flatC.length * 4];
         CLDataUtil.transferFromBuffer(resultBuffer, allocC.offset(), resultBytes);
         bytesToFloatArray(resultBytes, flatC);
         double[][] result = new double[m][n];

         for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
               result[i][j] = flatC[i * n + j];
            }
         }

         context.releaseKernel(kernel);
         var27 = result;
      } catch (Throwable var22) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var21) {
               var22.addSuppressed(var21);
            }
         }

         throw var22;
      }

      if (stack != null) {
         stack.close();
      }

      return var27;
   }

   private static double[][] multiplyMatricesCPU(double[][] a, double[][] b) {
      int m = a.length;
      int n = b[0].length;
      int p = b.length;
      double[][] result = new double[m][n];

      for (int i = 0; i < m; i++) {
         for (int j = 0; j < n; j++) {
            for (int k = 0; k < p; k++) {
               result[i][j] = result[i][j] + a[i][k] * b[k][j];
            }
         }
      }

      return result;
   }

   private static double[][] deepCopy(double[][] matrix) {
      double[][] copy = new double[matrix.length][];

      for (int i = 0; i < matrix.length; i++) {
         copy[i] = (double[])matrix[i].clone();
      }

      return copy;
   }

   private static byte[] floatArrayToBytes(float[] floats) {
      ByteBuffer buffer = ByteBuffer.allocate(floats.length * 4);

      for (float f : floats) {
         buffer.putFloat(f);
      }

      return buffer.array();
   }

   private static void bytesToFloatArray(byte[] bytes, float[] floats) {
      ByteBuffer buffer = ByteBuffer.wrap(bytes);

      for (int i = 0; i < floats.length; i++) {
         floats[i] = buffer.getFloat();
      }
   }

   private static final class Builder extends OpenCLTask.Builder<double[][]> {
      private final double[][] a;
      private final double[][] b;

      public Builder(String modId, String name, long taskKey, double[][] a, double[][] b) {
         super(modId, name, taskKey, () -> MatrixMultiplyTask.multiplyMatricesCPU(a, b));
         this.a = a;
         this.b = b;
      }

      public MatrixMultiplyTask build() {
         return new MatrixMultiplyTask(this.modId, this.name, this.taskKey, this.a, this.b);
      }
   }
}
