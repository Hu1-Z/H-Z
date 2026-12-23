package org.admany.quantified.core.common.opencl.core;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.opencl.gpu.GPUDetector;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opencl.CL10;
import org.lwjgl.opencl.CL20;
import org.lwjgl.system.MemoryStack;

public final class OpenCLContext implements AutoCloseable {
   private static final Logger LOGGER = Logger.getLogger(OpenCLContext.class.getName());
   private final AtomicBoolean initialized = new AtomicBoolean(false);
   private volatile long contextHandle = 0L;
   private volatile long commandQueueHandle = 0L;
   private volatile long programHandle = 0L;
   private volatile long deviceId = 0L;
   private final OpenCLContext.BufferPool bufferPool = new OpenCLContext.BufferPool();
   private final ThreadLocal<Map<String, Long>> kernelCache = ThreadLocal.withInitial(HashMap::new);
   private final ConcurrentHashMap<Long, Boolean> cachedKernelHandles = new ConcurrentHashMap<>();
   private final ThreadLocal<Map<Integer, ByteBuffer>> hostBufferCache = ThreadLocal.withInitial(HashMap::new);

   private OpenCLContext() {
   }

   public static OpenCLContext create(GPUDetector.GPUCapabilities capabilities) {
      if (!capabilities.supported()) {
         throw new IllegalArgumentException("GPU not supported for OpenCL acceleration");
      }

      if (!OpenCLRuntime.ensureInitialised()) {
         throw new IllegalStateException("OpenCL runtime not initialised");
      }

      OpenCLContext context = new OpenCLContext();

      try {
         context.initialize(capabilities);
         LOGGER.info("OpenCL context initialized for device: " + capabilities.device().name());
         return context;
      } catch (Exception e) {
         context.close();
         throw new RuntimeException("Failed to initialize OpenCL context", e);
      }
   }

   private void initialize(GPUDetector.GPUCapabilities capabilities) {
      if (!this.initialized.compareAndSet(false, true)) {
         throw new IllegalStateException("Context already initialized");
      }

      try {
         this.contextHandle = this.createContext(capabilities.device());
         this.deviceId = capabilities.device().deviceId();
         this.commandQueueHandle = this.createCommandQueue(this.contextHandle, capabilities.device());
         this.programHandle = this.createProgram(this.contextHandle, capabilities.device());
         LOGGER.fine("OpenCL context initialized successfully");
      } catch (Exception e) {
         LOGGER.log(Level.SEVERE, "Failed to initialize OpenCL context", e);
         throw e;
      }
   }

   public boolean isHealthy() {
      return this.initialized.get() && this.contextHandle != 0L && this.commandQueueHandle != 0L;
   }

   public long getContextHandle() {
      return this.contextHandle;
   }

   public long getCommandQueueHandle() {
      return this.commandQueueHandle;
   }

   public long getProgramHandle() {
      return this.programHandle;
   }

   public long createBuffer(long flags, long size) {
      if (this.bufferPool.isEnabled() && this.bufferPool.isPoolable(flags)) {
         long pooled = this.bufferPool.acquire(flags, size);
         if (pooled != 0L) {
            return pooled;
         }
      }

      MemoryStack stack = MemoryStack.stackPush();

      long var11;
      try {
         IntBuffer errcode = stack.mallocInt(1);
         ByteBuffer hostPtr = null;
         boolean requiresHostPtr = (flags & 40L) != 0L;
         if (requiresHostPtr) {
            if (size > 2147483647L) {
               throw new IllegalArgumentException("Buffer size exceeds maximum supported for stack allocation: " + size);
            }

            hostPtr = stack.malloc((int)size);
         }

         long buffer;
         if (hostPtr != null) {
            buffer = CL10.clCreateBuffer(this.contextHandle, flags, hostPtr, errcode);
         } else {
            buffer = CL10.clCreateBuffer(this.contextHandle, flags, size, errcode);
         }

         this.checkCleError(errcode.get(0), "clCreateBuffer");
         this.bufferPool.register(buffer, flags, size);
         var11 = buffer;
      } catch (Throwable var14) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var13) {
               var14.addSuppressed(var13);
            }
         }

         throw var14;
      }

      if (stack != null) {
         stack.close();
      }

      return var11;
   }

   public long createKernel(String kernelName) {
      Map<String, Long> cache = this.kernelCache.get();
      Long cached = cache.get(kernelName);
      if (cached != null && cached != 0L) {
         return cached;
      }

      MemoryStack stack = MemoryStack.stackPush();

      long var8;
      try {
         IntBuffer errcode = stack.mallocInt(1);
         long kernel = CL10.clCreateKernel(this.programHandle, kernelName, errcode);
         this.checkCleError(errcode.get(0), "clCreateKernel(" + kernelName + ")");
         cache.put(kernelName, kernel);
         this.cachedKernelHandles.put(kernel, Boolean.TRUE);
         var8 = kernel;
      } catch (Throwable var11) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (stack != null) {
         stack.close();
      }

      return var8;
   }

   public void enqueueWriteBuffer(long buffer, boolean blocking, long offset, long size, ByteBuffer ptr) {
      int err = CL10.clEnqueueWriteBuffer(this.commandQueueHandle, buffer, blocking, offset, ptr, null, null);
      this.checkCleError(err, "clEnqueueWriteBuffer");
   }

   public void enqueueReadBuffer(long buffer, boolean blocking, long offset, long size, ByteBuffer ptr) {
      int err = CL10.clEnqueueReadBuffer(this.commandQueueHandle, buffer, blocking, offset, ptr, null, null);
      this.checkCleError(err, "clEnqueueReadBuffer");
   }

   public void setKernelArg(long kernel, int argIndex, long argValue) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         PointerBuffer argBuffer = stack.pointers(argValue);
         int err = CL10.clSetKernelArg(kernel, argIndex, argBuffer);
         this.checkCleError(err, "clSetKernelArg(" + argIndex + ")");
      } catch (Throwable var10) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (stack != null) {
         stack.close();
      }
   }

   public void setKernelArgInt(long kernel, int argIndex, int value) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = stack.malloc(4);
         buffer.putInt(value);
         buffer.flip();
         int err = CL10.clSetKernelArg(kernel, argIndex, buffer);
         this.checkCleError(err, "clSetKernelArg(" + argIndex + ", int)");
      } catch (Throwable var9) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }
         }

         throw var9;
      }

      if (stack != null) {
         stack.close();
      }
   }

   public void setKernelArgFloat(long kernel, int argIndex, float value) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = stack.malloc(4);
         buffer.putFloat(value);
         buffer.flip();
         int err = CL10.clSetKernelArg(kernel, argIndex, buffer);
         this.checkCleError(err, "clSetKernelArg(" + argIndex + ", float)");
      } catch (Throwable var9) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }
         }

         throw var9;
      }

      if (stack != null) {
         stack.close();
      }
   }

   public void setKernelArgBuffer(long kernel, int argIndex, long buffer) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         PointerBuffer argBuffer = stack.pointers(buffer);
         int err = CL10.clSetKernelArg(kernel, argIndex, argBuffer);
         this.checkCleError(err, "clSetKernelArg(" + argIndex + ", buffer)");
      } catch (Throwable var10) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (stack != null) {
         stack.close();
      }
   }

   public void enqueueNDRangeKernel(long kernel, int workDim, PointerBuffer globalWorkSize) {
      int err = CL10.clEnqueueNDRangeKernel(this.commandQueueHandle, kernel, workDim, null, globalWorkSize, null, null, null);
      this.checkCleError(err, "clEnqueueNDRangeKernel");
   }

   public void finish() {
      int err = CL10.clFinish(this.commandQueueHandle);
      this.checkCleError(err, "clFinish");
   }

   public void releaseBuffer(long buffer) {
      if (!this.bufferPool.release(buffer)) {
         CL10.clReleaseMemObject(buffer);
      }
   }

   public void releaseKernel(long kernel) {
      if (kernel != 0L && !this.cachedKernelHandles.containsKey(kernel)) {
         CL10.clReleaseKernel(kernel);
      }
   }

   public float[] vectorAdd(float[] a, float[] b) {
      if (a.length != b.length) {
         throw new IllegalArgumentException("Vector lengths must match");
      }

      long bufferA = 0L;
      long bufferB = 0L;
      long bufferC = 0L;
      long kernel = this.createKernel("vector_add");

      float[] var16;
      try {
         MemoryStack stack = MemoryStack.stackPush();

         try {
            int byteCount = a.length * 4;
            bufferA = this.createBuffer(4L, byteCount);
            bufferB = this.createBuffer(4L, byteCount);
            bufferC = this.createBuffer(2L, byteCount);
            this.enqueueWriteBuffer(bufferA, true, 0L, byteCount, this.asFloatBytes(a));
            this.enqueueWriteBuffer(bufferB, true, 0L, byteCount, this.asFloatBytes(b));
            this.setKernelArgBuffer(kernel, 0, bufferA);
            this.setKernelArgBuffer(kernel, 1, bufferB);
            this.setKernelArgBuffer(kernel, 2, bufferC);
            PointerBuffer workSize = stack.mallocPointer(1);
            workSize.put(0, a.length);
            this.enqueueNDRangeKernel(kernel, 1, workSize);
            this.finish();
            ByteBuffer resultBuffer = this.hostBuffer(byteCount);
            this.enqueueReadBuffer(bufferC, true, 0L, byteCount, resultBuffer);
            float[] result = new float[a.length];
            resultBuffer.asFloatBuffer().get(result);
            var16 = result;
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
      } finally {
         if (bufferA != 0L) {
            this.releaseBuffer(bufferA);
         }

         if (bufferB != 0L) {
            this.releaseBuffer(bufferB);
         }

         if (bufferC != 0L) {
            this.releaseBuffer(bufferC);
         }
      }

      return var16;
   }

   public float[][] matrixMultiply(float[][] a, float[][] b) {
      if (a.length != 0 && b.length != 0 && a[0].length == b.length) {
         int rows = a.length;
         int inner = a[0].length;
         int cols = b[0].length;
         float[] flatA = flattenMatrix(a);
         float[] flatB = flattenMatrix(b);
         int outputCount = rows * cols;
         long bufferA = 0L;
         long bufferB = 0L;
         long bufferC = 0L;
         long kernel = this.createKernel("matrix_multiply");

         float[][] var24;
         try {
            MemoryStack stack = MemoryStack.stackPush();

            try {
               int bytesA = flatA.length * 4;
               int bytesB = flatB.length * 4;
               int bytesC = outputCount * 4;
               bufferA = this.createBuffer(4L, bytesA);
               bufferB = this.createBuffer(4L, bytesB);
               bufferC = this.createBuffer(2L, bytesC);
               this.enqueueWriteBuffer(bufferA, true, 0L, bytesA, this.asFloatBytes(flatA));
               this.enqueueWriteBuffer(bufferB, true, 0L, bytesB, this.asFloatBytes(flatB));
               this.setKernelArgBuffer(kernel, 0, bufferA);
               this.setKernelArgBuffer(kernel, 1, bufferB);
               this.setKernelArgBuffer(kernel, 2, bufferC);
               this.setKernelArgInt(kernel, 3, rows);
               this.setKernelArgInt(kernel, 4, cols);
               this.setKernelArgInt(kernel, 5, inner);
               PointerBuffer workSize = stack.mallocPointer(2);
               workSize.put(0, rows);
               workSize.put(1, cols);
               this.enqueueNDRangeKernel(kernel, 2, workSize);
               this.finish();
               ByteBuffer resultBuffer = this.hostBuffer(bytesC);
               this.enqueueReadBuffer(bufferC, true, 0L, bytesC, resultBuffer);
               float[] flatResult = new float[outputCount];
               resultBuffer.asFloatBuffer().get(flatResult);
               var24 = expandMatrix(flatResult, rows, cols);
            } catch (Throwable var30) {
               if (stack != null) {
                  try {
                     stack.close();
                  } catch (Throwable var29) {
                     var30.addSuppressed(var29);
                  }
               }

               throw var30;
            }

            if (stack != null) {
               stack.close();
            }
         } finally {
            if (bufferA != 0L) {
               this.releaseBuffer(bufferA);
            }

            if (bufferB != 0L) {
               this.releaseBuffer(bufferB);
            }

            if (bufferC != 0L) {
               this.releaseBuffer(bufferC);
            }
         }

         return var24;
      } else {
         throw new IllegalArgumentException("Invalid matrix dimensions for multiplication");
      }
   }

   public double monteCarloPi(int samples) {
      if (samples <= 0) {
         throw new IllegalArgumentException("Samples must be positive");
      }

      long resultsBuffer = 0L;
      long kernel = this.createKernel("monte_carlo_pi");

      double var21;
      try {
         MemoryStack stack = MemoryStack.stackPush();

         try {
            int bytes = samples * 4;
            resultsBuffer = this.createBuffer(2L, bytes);
            this.setKernelArgBuffer(kernel, 0, resultsBuffer);
            this.setKernelArgInt(kernel, 1, samples);
            PointerBuffer workSize = stack.mallocPointer(1);
            workSize.put(0, samples);
            this.enqueueNDRangeKernel(kernel, 1, workSize);
            this.finish();
            ByteBuffer resultBuffer = this.hostBuffer(bytes);
            this.enqueueReadBuffer(resultsBuffer, true, 0L, bytes, resultBuffer);
            FloatBuffer floatBuffer = resultBuffer.asFloatBuffer();
            int hits = 0;

            for (int i = 0; i < samples; i++) {
               if (floatBuffer.get(i) > 0.5F) {
                  hits++;
               }
            }

            var21 = 4.0 * hits / samples;
         } catch (Throwable var19) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var18) {
                  var19.addSuppressed(var18);
               }
            }

            throw var19;
         }

         if (stack != null) {
            stack.close();
         }
      } finally {
         if (resultsBuffer != 0L) {
            this.releaseBuffer(resultsBuffer);
         }
      }

      return var21;
   }

   @Override
   public void close() {
      if (this.initialized.get()) {
         if (!OpenCLRuntime.isInitialised()) {
            this.resetHandles();
            LOGGER.fine("OpenCL context closed after runtime shutdown");
         } else {
            try {
               this.releaseCachedKernels();
               if (this.programHandle != 0L) {
                  this.releaseProgram(this.programHandle);
                  this.programHandle = 0L;
               }

               if (this.commandQueueHandle != 0L) {
                  this.releaseCommandQueue(this.commandQueueHandle);
                  this.commandQueueHandle = 0L;
               }

               if (this.contextHandle != 0L) {
                  this.releaseContext(this.contextHandle);
                  this.contextHandle = 0L;
               }

               this.bufferPool.clear();
               this.resetHandles();
               LOGGER.info("OpenCL context cleaned up");
            } catch (IllegalStateException e) {
               if (this.isLibraryNotLoaded(e)) {
                  this.resetHandles();
                  LOGGER.fine("OpenCL context cleanup skipped (library already unloaded)");
                  return;
               }

               LOGGER.log(Level.WARNING, "Error during OpenCL context cleanup", e);
            } catch (Exception e) {
               LOGGER.log(Level.WARNING, "Error during OpenCL context cleanup", e);
            }
         }
      }
   }

   private void resetHandles() {
      this.programHandle = 0L;
      this.commandQueueHandle = 0L;
      this.contextHandle = 0L;
      this.deviceId = 0L;
      this.initialized.set(false);
   }

   private boolean isLibraryNotLoaded(IllegalStateException e) {
      String msg = e.getMessage();
      return msg != null && msg.toLowerCase(Locale.ROOT).contains("opencl library has not been loaded");
   }

   public void trimBufferPool(boolean aggressive) {
      this.bufferPool.trim(aggressive);
   }

   private void releaseCachedKernels() {
      for (Long kernel : this.cachedKernelHandles.keySet()) {
         try {
            CL10.clReleaseKernel(kernel);
         } catch (Throwable var4) {
         }
      }

      this.cachedKernelHandles.clear();
   }

   private ByteBuffer asFloatBytes(float[] values) {
      ByteBuffer buffer = this.hostBuffer(values.length * 4);
      buffer.asFloatBuffer().put(values);
      return buffer;
   }

   private ByteBuffer hostBuffer(int byteCount) {
      Map<Integer, ByteBuffer> cache = this.hostBufferCache.get();
      ByteBuffer buffer = cache.get(byteCount);
      if (buffer == null) {
         buffer = ByteBuffer.allocateDirect(byteCount).order(ByteOrder.nativeOrder());
         cache.put(byteCount, buffer);
      }

      buffer.clear();
      buffer.limit(byteCount);
      return buffer;
   }

   private static float[] flattenMatrix(float[][] matrix) {
      int rows = matrix.length;
      int cols = matrix[0].length;
      float[] flat = new float[rows * cols];

      for (int row = 0; row < rows; row++) {
         System.arraycopy(matrix[row], 0, flat, row * cols, cols);
      }

      return flat;
   }

   private static float[][] expandMatrix(float[] flat, int rows, int cols) {
      float[][] matrix = new float[rows][cols];

      for (int row = 0; row < rows; row++) {
         System.arraycopy(flat, row * cols, matrix[row], 0, cols);
      }

      return matrix;
   }

   private long createContext(GPUDetector.OpenCLDevice device) {
      MemoryStack stack = MemoryStack.stackPush();

      long var8;
      try {
         PointerBuffer properties = stack.mallocPointer(3);
         properties.put(4228L);
         properties.put(device.platformId());
         properties.put(0L);
         properties.flip();
         PointerBuffer devices = stack.mallocPointer(1);
         devices.put(device.deviceId());
         devices.flip();
         IntBuffer errcode = stack.mallocInt(1);
         long context = CL10.clCreateContext(properties, devices, null, 0L, errcode);
         this.checkCleError(errcode.get(0), "clCreateContext");
         if (context == 0L) {
            throw new IllegalStateException("clCreateContext returned 0");
         }

         var8 = context;
      } catch (Throwable var11) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (stack != null) {
         stack.close();
      }

      return var8;
   }

   private long createCommandQueue(long contextHandle, GPUDetector.OpenCLDevice device) {
      MemoryStack stack = MemoryStack.stackPush();

      long var9;
      try {
         IntBuffer errcode = stack.mallocInt(1);
         long queue = CL10.clCreateCommandQueue(contextHandle, device.deviceId(), 0L, errcode);
         int error = errcode.get(0);
         if (error != 0 || queue == 0L) {
            errcode.put(0, 0);
            queue = CL20.clCreateCommandQueueWithProperties(contextHandle, device.deviceId(), (LongBuffer)null, errcode);
            error = errcode.get(0);
         }

         this.checkCleError(error, "clCreateCommandQueue");
         if (queue == 0L) {
            throw new IllegalStateException("Failed to create OpenCL command queue");
         }

         var9 = queue;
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

      return var9;
   }

   private long createProgram(long contextHandle, GPUDetector.OpenCLDevice device) {
      try {
         MemoryStack stack = MemoryStack.stackPush();

         long var16;
         label48: {
            try {
               String source = "__kernel void quantified_warmup(__global const float* in, __global float* out) {\n    size_t id = get_global_id(0);\n    if (id == 0) { out[id] = in[id]; }\n}\n\n__kernel void vector_add(__global const float* a, __global const float* b, __global float* c) {\n    int id = get_global_id(0);\n    c[id] = a[id] + b[id];\n}\n\n__kernel void vector_sum(__global const float* input, __global float* output, const int n) {\n    int id = get_global_id(0);\n    if (id < n) {\n        output[id] = input[id];\n    }\n}\n\n__kernel void monte_carlo_pi(__global float* results, const int samples) {\n    int id = get_global_id(0);\n    if (id < samples) {\n        // Simple pseudo-random number generation\n        uint seed = id * 1103515245u + 12345u;\n        seed = (seed * 1103515245u + 12345u);\n        float x = (float)(seed % 1000000u) / 500000.0f - 1.0f;\n        \n        seed = (seed * 1103515245u + 12345u);\n        float y = (float)(seed % 1000000u) / 500000.0f - 1.0f;\n        \n        results[id] = (x*x + y*y <= 1.0f) ? 1.0f : 0.0f;\n    }\n}\n\n__kernel void matrix_multiply(__global const float* a, __global const float* b, __global float* c, const int m, const int n, const int p) {\n    int row = get_global_id(0);\n    int col = get_global_id(1);\n    if (row < m && col < n) {\n        float sum = 0.0f;\n        for (int k = 0; k < p; k++) {\n            sum += a[row * p + k] * b[k * n + col];\n        }\n        c[row * n + col] = sum;\n    }\n}\n\n__kernel void terrain_generation(__global const float* input_coords, __global float* output_features) {\n    int id = get_global_id(0);\n    uint seed = as_uint(input_coords[id]) ^ ((uint)id * 0x9e3779b9u);\n    seed ^= seed >> 16;\n    seed *= 0x7feb352du;\n    seed ^= seed >> 15;\n    seed *= 0x846ca68bu;\n    seed ^= seed >> 16;\n    int base = id * 4;\n    output_features[base] = (float)(seed & 0x00ffffffu) / 16777215.0f;\n    output_features[base + 1] = ((float)(((seed >> 24) & 0x0fu)) - 7.0f) * 0.5f;\n    output_features[base + 2] = (float)((seed >> 20) & 0x07u);\n    output_features[base + 3] = (float)((seed >> 16) & 0x0fu);\n}\n\n__kernel void quant_histogram_int(__global const int* samples,\n                                   __global int* partial_histograms,\n                                   const int sampleCount,\n                                   const int bucketCount,\n                                   const int minValue,\n                                   const int span) {\n    int gid = get_global_id(0);\n    size_t globalSize = get_global_size(0);\n    int stride = (globalSize > 0) ? (int)globalSize : 1;\n    if (gid >= stride) {\n        return;\n    }\n    __global int* slice = partial_histograms + gid * bucketCount;\n    for (int i = 0; i < bucketCount; i++) {\n        slice[i] = 0;\n    }\n    float bucketWidth = fmax((float)span / (float)bucketCount, 1.0f);\n    int maxValue = minValue + span - 1;\n    if (maxValue < minValue) {\n        maxValue = minValue;\n    }\n    for (int index = gid; index < sampleCount; index += stride) {\n        int value = samples[index];\n        if (value < minValue) value = minValue;\n        if (value > maxValue) value = maxValue;\n        int bucket = (int)((float)(value - minValue) / bucketWidth);\n        if (bucket >= bucketCount) bucket = bucketCount - 1;\n        if (bucket < 0) bucket = 0;\n        slice[bucket] += 1;\n    }\n}\n\n__kernel void quant_fluid_diffuse(__global const float* input,\n                                    __global float* output,\n                                    const int width,\n                                    const int height,\n                                    const float alpha) {\n    int x = get_global_id(0);\n    int y = get_global_id(1);\n    if (x >= width || y >= height) {\n        return;\n    }\n    int rowStride = width;\n    int idx = y * rowStride + x;\n    int northY = y > 0 ? y - 1 : y;\n    int southY = y < height - 1 ? y + 1 : y;\n    int westX = x > 0 ? x - 1 : x;\n    int eastX = x < width - 1 ? x + 1 : x;\n    int northIdx = northY * rowStride + x;\n    int southIdx = southY * rowStride + x;\n    int westIdx = y * rowStride + westX;\n    int eastIdx = y * rowStride + eastX;\n    float center = input[idx];\n    float north = input[northIdx];\n    float south = input[southIdx];\n    float west = input[westIdx];\n    float east = input[eastIdx];\n    float laplacian = (north + south + west + east) - (4.0f * center);\n    output[idx] = center + alpha * laplacian;\n}";
               IntBuffer errcode = stack.mallocInt(1);
               long program = CL10.clCreateProgramWithSource(contextHandle, source, errcode);
               this.checkCleError(errcode.get(0), "clCreateProgramWithSource");
               PointerBuffer deviceBuffer = stack.pointers(device.deviceId());
               int buildError = CL10.clBuildProgram(program, deviceBuffer, "", null, 0L);
               if (buildError != 0) {
                  LOGGER.log(Level.WARNING, () -> "OpenCL program failed to build: " + this.describeBuildFailure(program, device.deviceId(), buildError));
                  CL10.clReleaseProgram(program);
                  var16 = 0L;
                  break label48;
               }

               var16 = program;
            } catch (Throwable var14) {
               if (stack != null) {
                  try {
                     stack.close();
                  } catch (Throwable var13) {
                     var14.addSuppressed(var13);
                  }
               }

               throw var14;
            }

            if (stack != null) {
               stack.close();
            }

            return var16;
         }

         if (stack != null) {
            stack.close();
         }

         return var16;
      } catch (Exception e) {
         LOGGER.log(Level.FINE, "Skipping OpenCL program creation", e);
         return 0L;
      }
   }

   private void releaseProgram(long programHandle) {
      CL10.clReleaseProgram(programHandle);
   }

   private void releaseCommandQueue(long commandQueueHandle) {
      CL10.clReleaseCommandQueue(commandQueueHandle);
   }

   private void releaseContext(long contextHandle) {
      CL10.clReleaseContext(contextHandle);
   }

   private void checkCleError(int errcode, String operation) {
      if (errcode != 0) {
         throw new IllegalStateException(operation + " failed with error code " + errcode);
      }
   }

   private String describeBuildFailure(long program, long deviceId, int buildError) {
      try {
         MemoryStack stack = MemoryStack.stackPush();

         String var15;
         label48: {
            String var11;
            try {
               PointerBuffer lengthBuffer = stack.mallocPointer(1);
               CL10.clGetProgramBuildInfo(program, deviceId, 4483, (ByteBuffer)null, lengthBuffer);
               int length = (int)lengthBuffer.get(0);
               if (length <= 1) {
                  var15 = "error=" + buildError + " (no log)";
                  break label48;
               }

               ByteBuffer logBuffer = stack.malloc(length);
               CL10.clGetProgramBuildInfo(program, deviceId, 4483, logBuffer, null);
               byte[] bytes = new byte[length - 1];
               logBuffer.get(bytes);
               var11 = "error=" + buildError + ", log=" + new String(bytes, StandardCharsets.UTF_8);
            } catch (Throwable var13) {
               if (stack != null) {
                  try {
                     stack.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }
               }

               throw var13;
            }

            if (stack != null) {
               stack.close();
            }

            return var11;
         }

         if (stack != null) {
            stack.close();
         }

         return var15;
      } catch (Exception e) {
         return "error=" + buildError + " (log unavailable: " + e.getMessage() + ")";
      }
   }

   private final class BufferPool {
      private final Map<OpenCLContext.BufferPool.BufferKey, ArrayDeque<OpenCLContext.BufferPool.PooledBuffer>> buckets = new HashMap<>();
      private final Map<Long, OpenCLContext.BufferPool.PooledBuffer> byHandle = new HashMap<>();
      private long totalBytes = 0L;
      private final long maxBytes = Math.max(67108864L, Long.getLong("quantified.opencl.buffer_pool.max_bytes", 268435456L));
      private final long maxIdleNanos = TimeUnit.SECONDS.toNanos(Math.max(5L, Long.getLong("quantified.opencl.buffer_pool.max_idle_seconds", 45L)));
      private final Object mutex = new Object();

      boolean isEnabled() {
         return this.maxBytes > 0L;
      }

      boolean isPoolable(long flags) {
         return (flags & 40L) == 0L;
      }

      long acquire(long flags, long size) {
         if (size <= 0L) {
            return 0L;
         }

         synchronized (this.mutex) {
            OpenCLContext.BufferPool.BufferKey key = new OpenCLContext.BufferPool.BufferKey(flags, size);
            ArrayDeque<OpenCLContext.BufferPool.PooledBuffer> queue = this.buckets.get(key);
            if (queue != null) {
               while (!queue.isEmpty()) {
                  OpenCLContext.BufferPool.PooledBuffer buffer = queue.pollFirst();
                  if (buffer != null && !buffer.released && !buffer.inUse) {
                     buffer.inUse = true;
                     buffer.lastUsed = System.nanoTime();
                     return buffer.handle;
                  }
               }
            }

            return 0L;
         }
      }

      void register(long handle, long flags, long size) {
         if (this.isEnabled() && this.isPoolable(flags) && handle != 0L && size > 0L) {
            synchronized (this.mutex) {
               if (!this.byHandle.containsKey(handle)) {
                  if (this.totalBytes + size <= this.maxBytes) {
                     OpenCLContext.BufferPool.PooledBuffer buffer = new OpenCLContext.BufferPool.PooledBuffer(handle, flags, size);
                     buffer.inUse = true;
                     this.byHandle.put(handle, buffer);
                     this.totalBytes += size;
                  }
               }
            }
         }
      }

      boolean release(long handle) {
         if (this.isEnabled() && handle != 0L) {
            synchronized (this.mutex) {
               OpenCLContext.BufferPool.PooledBuffer buffer = this.byHandle.get(handle);
               if (buffer != null && !buffer.released) {
                  buffer.inUse = false;
                  buffer.lastUsed = System.nanoTime();
                  this.buckets.computeIfAbsent(buffer.key, k -> new ArrayDeque<>()).addLast(buffer);
                  this.trim(false);
                  return true;
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      }

      void trim(boolean aggressive) {
         synchronized (this.mutex) {
            long now = System.nanoTime();
            Iterator<Entry<Long, OpenCLContext.BufferPool.PooledBuffer>> it = this.byHandle.entrySet().iterator();

            while (it.hasNext()) {
               OpenCLContext.BufferPool.PooledBuffer buffer = it.next().getValue();
               if (buffer == null || buffer.released) {
                  it.remove();
               } else if (!buffer.inUse) {
                  boolean idle = now - buffer.lastUsed >= this.maxIdleNanos;
                  boolean overBudget = this.totalBytes > this.maxBytes;
                  if (aggressive || idle || overBudget) {
                     this.releaseBufferHandle(buffer);
                     it.remove();
                  }
               }
            }
         }
      }

      void clear() {
         synchronized (this.mutex) {
            for (OpenCLContext.BufferPool.PooledBuffer buffer : this.byHandle.values()) {
               if (buffer != null && !buffer.released) {
                  this.releaseBufferHandle(buffer);
               }
            }

            this.byHandle.clear();
            this.buckets.clear();
            this.totalBytes = 0L;
         }
      }

      private void releaseBufferHandle(OpenCLContext.BufferPool.PooledBuffer buffer) {
         try {
            CL10.clReleaseMemObject(buffer.handle);
         } catch (Throwable var3) {
         }

         buffer.released = true;
         this.totalBytes = Math.max(0L, this.totalBytes - buffer.size);
         ArrayDeque<OpenCLContext.BufferPool.PooledBuffer> queue = this.buckets.get(buffer.key);
         if (queue != null) {
            queue.remove(buffer);
         }
      }

      private record BufferKey(long flags, long size) {
      }

      private final class PooledBuffer {
         final long handle;
         final OpenCLContext.BufferPool.BufferKey key;
         final long size;
         boolean inUse;
         boolean released;
         long lastUsed;

         PooledBuffer(long handle, long flags, long size) {
            this.handle = handle;
            this.key = new OpenCLContext.BufferPool.BufferKey(flags, size);
            this.size = size;
            this.lastUsed = System.nanoTime();
         }
      }
   }
}
