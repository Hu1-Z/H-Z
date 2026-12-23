package org.admany.quantified.core.common.opencl.gpu.probe;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

abstract class AbstractTelemetryProbe implements GpuTelemetryService.VendorProbe {
   private final GpuTelemetryService.Vendor vendor;
   private final String name;
   private final AtomicBoolean initAttempted = new AtomicBoolean(false);
   private volatile boolean initialized;
   private final Supplier<String> preferredNameSupplier;

   protected AbstractTelemetryProbe(GpuTelemetryService.Vendor vendor, String name, Supplier<String> preferredNameSupplier) {
      this.vendor = vendor;
      this.name = name;
      this.preferredNameSupplier = preferredNameSupplier;
   }

   protected abstract boolean initializeNative();

   protected abstract GpuTelemetryService.TelemetrySample readSampleInternal() throws Exception;

   @Override
   public final GpuTelemetryService.Vendor vendor() {
      return this.vendor;
   }

   @Override
   public final String name() {
      return this.name;
   }

   @Override
   public final boolean isSupported() {
      if (!this.initAttempted.get()) {
         this.initialized = this.initializeNative();
         this.initAttempted.set(true);
      }

      return this.initialized;
   }

   @Override
   public final GpuTelemetryService.TelemetrySample poll() throws Exception {
      return !this.isSupported() ? null : this.readSampleInternal();
   }

   protected String preferredDeviceName() {
      return this.preferredNameSupplier != null ? this.preferredNameSupplier.get() : null;
   }
}
