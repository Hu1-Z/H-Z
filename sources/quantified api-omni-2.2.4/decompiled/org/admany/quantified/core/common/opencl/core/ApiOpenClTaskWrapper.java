package org.admany.quantified.core.common.opencl.core;

import java.nio.ByteBuffer;
import org.admany.quantified.api.opencl.QuantifiedOpenCL;

public final class ApiOpenClTaskWrapper<T> extends OpenCLTask<T> implements CacheableOpenCLTask<T> {
   private final QuantifiedOpenCL.ApiOpenClTask<T> apiTask;

   public ApiOpenClTaskWrapper(QuantifiedOpenCL.ApiOpenClTask<T> apiTask) {
      super(apiTask.modId(), apiTask.name(), apiTask.taskKey(), apiTask.cpuFallback(), apiTask.timeout().orElse(null));
      this.apiTask = apiTask;
   }

   public QuantifiedOpenCL.ApiOpenClTask<T> apiTask() {
      return this.apiTask;
   }

   @Override
   public long estimatedVramBytes() {
      return this.apiTask.estimatedVramBytes();
   }

   @Override
   public int estimatedComputeUnits() {
      return this.apiTask.estimatedComputeUnits();
   }

   @Override
   public T executeOnGPU(OpenCLContext context) {
      try {
         return this.apiTask.executeOnGPU(context);
      } catch (Exception e) {
         if (e instanceof RuntimeException) {
            throw (RuntimeException)e;
         } else {
            throw new RuntimeException("OpenCL workload failed", e);
         }
      }
   }

   @Override
   public String cacheKey() {
      String key = this.apiTask.cacheKey();
      return key != null && !key.isBlank() ? key : null;
   }

   @Override
   public ByteBuffer encodeResult(T result) {
      QuantifiedOpenCL.CacheCodec<T> codec = this.apiTask.cacheCodec();
      return codec != null && result != null ? codec.encode(result) : null;
   }

   @Override
   public T decodeResult(ByteBuffer data) {
      QuantifiedOpenCL.CacheCodec<T> codec = this.apiTask.cacheCodec();
      return codec != null && data != null ? codec.decode(data) : null;
   }
}
