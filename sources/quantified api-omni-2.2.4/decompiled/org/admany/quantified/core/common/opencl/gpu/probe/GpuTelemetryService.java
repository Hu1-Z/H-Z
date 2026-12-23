package org.admany.quantified.core.common.opencl.gpu.probe;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class GpuTelemetryService {
   private static final Logger LOGGER = Logger.getLogger(GpuTelemetryService.class.getName());
   private static final long SAMPLE_STALE_MS = 5000L;
   private static final long POLL_INTERVAL_MS = 2000L;
   private static final GpuTelemetryService INSTANCE = new GpuTelemetryService();
   private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(3, runnable -> {
      Thread thread = new Thread(runnable, "quantified-gpu-telemetry");
      thread.setDaemon(true);
      return thread;
   });
   private final AtomicReference<String> preferredDeviceName = new AtomicReference<>();
   private final GpuTelemetryService.ProbeRunner nvidiaRunner = new GpuTelemetryService.ProbeRunner(
      new GpuTelemetryService.NvmlProbe(this::currentPreferredDeviceName)
   );
   private final GpuTelemetryService.ProbeRunner amdRunner = new GpuTelemetryService.ProbeRunner(
      new GpuTelemetryService.RocmSmiProbe(this::currentPreferredDeviceName)
   );
   private final GpuTelemetryService.ProbeRunner intelRunner = new GpuTelemetryService.ProbeRunner(new GpuTelemetryService.IntelProbe(null));

   private GpuTelemetryService() {
      this.scheduleRunner(this.nvidiaRunner, 0L);
      this.scheduleRunner(this.amdRunner, 500L);
      this.scheduleRunner(this.intelRunner, 1000L);
   }

   public static GpuTelemetryService getInstance() {
      return INSTANCE;
   }

   public void setPreferredDeviceName(String name) {
      if (name == null) {
         this.preferredDeviceName.set(null);
      } else {
         String trimmed = name.trim();
         this.preferredDeviceName.set(trimmed.isEmpty() ? null : trimmed);
      }
   }

   private String currentPreferredDeviceName() {
      return this.preferredDeviceName.get();
   }

   public GpuTelemetryService.TelemetrySample latestSample() {
      GpuTelemetryService.TelemetrySample sample = this.nvidiaRunner.latestSample();
      if (sample != null) {
         return sample;
      }

      sample = this.amdRunner.latestSample();
      return sample != null ? sample : this.intelRunner.latestSample();
   }

   public GpuTelemetryService.TelemetrySample latestSample(GpuTelemetryService.Vendor vendor) {
      return switch (vendor) {
         case NVIDIA -> this.nvidiaRunner.latestSample();
         case AMD -> this.amdRunner.latestSample();
         case INTEL -> this.intelRunner.latestSample();
      };
   }

   private void scheduleRunner(GpuTelemetryService.ProbeRunner runner, long initialDelayMs) {
      this.executor.scheduleWithFixedDelay(runner::tick, initialDelayMs, 2000L, TimeUnit.MILLISECONDS);
   }

   private static boolean isLinux() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux");
   }

   private static final class IntelProbe extends AbstractTelemetryProbe {
      private final List<Path> tempSensors = new ArrayList<>();
      private String deviceName = "Intel GPU";

      IntelProbe(Supplier<String> preferredNameSupplier) {
         super(GpuTelemetryService.Vendor.INTEL, "IntelSensors", preferredNameSupplier);
      }

      @Override
      protected boolean initializeNative() {
         String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (!os.contains("linux")) {
            return false;
         }

         Path drmDir = Paths.get("/sys/class/drm");
         if (!Files.isDirectory(drmDir)) {
            return false;
         }

         try (DirectoryStream<Path> cards = Files.newDirectoryStream(drmDir, "card*")) {
            for (Path card : cards) {
               Path hwmonRoot = card.resolve("device").resolve("hwmon");
               if (Files.isDirectory(hwmonRoot)) {
                  try (DirectoryStream<Path> hwmons = Files.newDirectoryStream(hwmonRoot, hwmonx -> true)) {
                     for (Path hwmon : hwmons) {
                        try (DirectoryStream<Path> temps = Files.newDirectoryStream(hwmon, "temp*_input")) {
                           for (Path sensor : temps) {
                              this.tempSensors.add(sensor);
                           }
                        }
                     }
                  }
               }
            }
         } catch (IOException var19) {
         }

         return !this.tempSensors.isEmpty();
      }

      @Override
      protected GpuTelemetryService.TelemetrySample readSampleInternal() throws IOException {
         if (this.tempSensors.isEmpty()) {
            return null;
         }

         double temperature = Double.NaN;

         for (Path sensor : this.tempSensors) {
            double reading = readSensor(sensor);
            if (!Double.isNaN(reading)) {
               temperature = reading;
               break;
            }
         }

         return Double.isNaN(temperature)
            ? null
            : new GpuTelemetryService.TelemetrySample(System.currentTimeMillis(), this.vendor(), this.deviceName, temperature, 0L, 0L, Double.NaN);
      }

      private static double readSensor(Path file) {
         try {
            String raw = Files.readString(file).trim();
            if (raw.isEmpty()) {
               return Double.NaN;
            }

            long milliC = Long.parseLong(raw);
            return milliC <= 0L ? Double.NaN : milliC / 1000.0;
         } catch (IOException | NumberFormatException ignored) {
            return Double.NaN;
         }
      }
   }

   private interface NvmlLibrary extends Library {
      int nvmlInit_v2();

      int nvmlDeviceGetCount(IntByReference var1);

      int nvmlDeviceGetHandleByIndex(int var1, PointerByReference var2);

      int nvmlDeviceGetName(Pointer var1, byte[] var2, int var3);

      int nvmlDeviceGetTemperature(Pointer var1, int var2, IntByReference var3);

      int nvmlDeviceGetMemoryInfo(Pointer var1, GpuTelemetryService.NvmlMemory var2);

      int nvmlDeviceGetUtilizationRates(Pointer var1, GpuTelemetryService.NvmlUtilization var2);
   }

   public static class NvmlMemory extends Structure {
      public long total;
      public long free;
      public long used;

      protected List<String> getFieldOrder() {
         return Arrays.asList("total", "free", "used");
      }
   }

   private static final class NvmlProbe extends AbstractTelemetryProbe {
      private static final int NVML_SUCCESS = 0;
      private static final int NVML_TEMPERATURE_GPU = 0;
      private GpuTelemetryService.NvmlLibrary library;
      private final List<GpuTelemetryService.NvmlProbe.DeviceInfo> devices = new ArrayList<>();

      NvmlProbe(Supplier<String> preferredNameSupplier) {
         super(GpuTelemetryService.Vendor.NVIDIA, "NVML", preferredNameSupplier);
      }

      @Override
      protected boolean initializeNative() {
         try {
            this.library = (GpuTelemetryService.NvmlLibrary)Native.load("nvml", GpuTelemetryService.NvmlLibrary.class);
         } catch (Throwable error) {
            GpuTelemetryService.LOGGER.log(Level.FINEST, "NVML library unavailable: " + error.getMessage());
            return false;
         }

         int result = this.library.nvmlInit_v2();
         if (result != 0) {
            GpuTelemetryService.LOGGER.fine("nvmlInit_v2 failed: " + result);
            return false;
         }

         IntByReference countRef = new IntByReference();
         result = this.library.nvmlDeviceGetCount(countRef);
         if (result == 0 && countRef.getValue() > 0) {
            this.devices.clear();

            for (int idx = 0; idx < countRef.getValue(); idx++) {
               PointerByReference deviceRef = new PointerByReference();
               result = this.library.nvmlDeviceGetHandleByIndex(idx, deviceRef);
               if (result == 0) {
                  Pointer handle = deviceRef.getValue();
                  if (handle != null) {
                     byte[] nameBuffer = new byte[128];
                     String name = "NVIDIA GPU";
                     if (this.library.nvmlDeviceGetName(handle, nameBuffer, nameBuffer.length) == 0) {
                        name = Native.toString(nameBuffer);
                     }

                     this.devices.add(new GpuTelemetryService.NvmlProbe.DeviceInfo(handle, name));
                  }
               }
            }

            return !this.devices.isEmpty();
         } else {
            GpuTelemetryService.LOGGER.fine("nvmlDeviceGetCount failed: " + result);
            return false;
         }
      }

      @Override
      protected GpuTelemetryService.TelemetrySample readSampleInternal() {
         GpuTelemetryService.NvmlProbe.DeviceInfo device = this.selectDevice();
         if (device == null) {
            return null;
         }

         double temperature = Double.NaN;
         IntByReference tempRef = new IntByReference();
         int rc = this.library.nvmlDeviceGetTemperature(device.handle(), 0, tempRef);
         if (rc == 0) {
            temperature = tempRef.getValue();
         }

         GpuTelemetryService.NvmlMemory memory = new GpuTelemetryService.NvmlMemory();
         rc = this.library.nvmlDeviceGetMemoryInfo(device.handle(), memory);
         if (rc == 0) {
            memory.read();
         } else {
            memory.total = 0L;
            memory.used = 0L;
         }

         GpuTelemetryService.NvmlUtilization utilization = new GpuTelemetryService.NvmlUtilization();
         rc = this.library.nvmlDeviceGetUtilizationRates(device.handle(), utilization);
         if (rc == 0) {
            utilization.read();
         } else {
            utilization.gpu = 0;
         }

         double compute = Math.min(1.0, Math.max(0.0, utilization.gpu / 100.0));
         return new GpuTelemetryService.TelemetrySample(
            System.currentTimeMillis(), this.vendor(), device.name(), temperature, memory.used, memory.total, compute
         );
      }

      private GpuTelemetryService.NvmlProbe.DeviceInfo selectDevice() {
         if (this.devices.isEmpty()) {
            return null;
         }

         String preferred = this.preferredDeviceName();
         if (preferred != null && !preferred.isBlank()) {
            String lowered = preferred.toLowerCase(Locale.ROOT);
            GpuTelemetryService.NvmlProbe.DeviceInfo best = null;

            for (GpuTelemetryService.NvmlProbe.DeviceInfo device : this.devices) {
               if (device.lowerName().equals(lowered)) {
                  return device;
               }

               if (best == null && device.lowerName().contains(lowered)) {
                  best = device;
               } else if (device.lowerName().contains(lowered) && device.name().length() < best.name().length()) {
                  best = device;
               }
            }

            return best != null ? best : this.devices.get(0);
         } else {
            return this.devices.get(0);
         }
      }

      private record DeviceInfo(Pointer handle, String name, String lowerName) {
         DeviceInfo(Pointer handle, String name) {
            this(handle, name, name == null ? "" : name.toLowerCase(Locale.ROOT));
         }
      }
   }

   public static class NvmlUtilization extends Structure {
      public int gpu;
      public int memory;

      protected List<String> getFieldOrder() {
         return Arrays.asList("gpu", "memory");
      }
   }

   private static final class ProbeRunner {
      private final GpuTelemetryService.VendorProbe probe;
      private final AtomicReference<GpuTelemetryService.TelemetrySample> latest = new AtomicReference<>();
      private final AtomicInteger consecutiveFailures = new AtomicInteger();
      private volatile long backoffUntil = 0L;

      ProbeRunner(GpuTelemetryService.VendorProbe probe) {
         this.probe = probe;
      }

      void tick() {
         if (this.probe != null) {
            if (this.probe.isSupported()) {
               long now = System.currentTimeMillis();
               if (now >= this.backoffUntil) {
                  try {
                     GpuTelemetryService.TelemetrySample sample = this.probe.poll();
                     if (sample != null) {
                        this.latest.set(sample);
                     }

                     this.consecutiveFailures.set(0);
                  } catch (Throwable throwable) {
                     int failures = this.consecutiveFailures.incrementAndGet();
                     long backoff = Math.min(30000L, (long)Math.pow(2.0, Math.min(failures, 10)) * 250L);
                     this.backoffUntil = System.currentTimeMillis() + backoff;
                     if (failures == 1 || failures == 5 || GpuTelemetryService.LOGGER.isLoggable(Level.FINEST)) {
                        GpuTelemetryService.LOGGER
                           .log(Level.FINEST, this.probe.name() + " telemetry failed (" + failures + "): " + throwable.getMessage(), throwable);
                     }
                  }
               }
            }
         }
      }

      GpuTelemetryService.TelemetrySample latestSample() {
         GpuTelemetryService.TelemetrySample sample = this.latest.get();
         if (sample == null) {
            return null;
         } else {
            return sample.isStale(5000L) ? null : sample;
         }
      }
   }

   private interface RocmSmiLibrary extends Library {
      int rsmi_init(int var1);

      int rsmi_num_monitor_devices(IntByReference var1);

      int rsmi_dev_temp_metric_get(int var1, int var2, int var3, LongByReference var4);

      int rsmi_dev_memory_total_get(int var1, int var2, LongByReference var3);

      int rsmi_dev_memory_usage_get(int var1, int var2, LongByReference var3);

      int rsmi_dev_busy_percent_get(int var1, IntByReference var2);

      int rsmi_dev_name_get(int var1, byte[] var2, int var3);
   }

   private static final class RocmSmiProbe extends AbstractTelemetryProbe {
      private static final int RSMI_TEMP_TYPE_EDGE = 0;
      private static final int RSMI_TEMP_CURRENT = 0;
      private static final int RSMI_MEM_TYPE_VRAM = 0;
      private GpuTelemetryService.RocmSmiLibrary library;
      private final List<GpuTelemetryService.RocmSmiProbe.DeviceInfo> devices = new ArrayList<>();

      RocmSmiProbe(Supplier<String> preferredNameSupplier) {
         super(GpuTelemetryService.Vendor.AMD, "ROCm-SMI", preferredNameSupplier);
      }

      @Override
      protected boolean initializeNative() {
         if (!GpuTelemetryService.isLinux()) {
            return false;
         }

         try {
            this.library = (GpuTelemetryService.RocmSmiLibrary)Native.load("rocm_smi64", GpuTelemetryService.RocmSmiLibrary.class);
         } catch (Throwable error) {
            GpuTelemetryService.LOGGER.log(Level.FINEST, "ROCm SMI library unavailable: " + error.getMessage());
            return false;
         }

         int rc = this.library.rsmi_init(0);
         if (rc != 0) {
            GpuTelemetryService.LOGGER.fine("rsmi_init failed: " + rc);
            return false;
         }

         IntByReference countRef = new IntByReference();
         rc = this.library.rsmi_num_monitor_devices(countRef);
         if (rc == 0 && countRef.getValue() > 0) {
            this.devices.clear();

            for (int idx = 0; idx < countRef.getValue(); idx++) {
               byte[] nameBuf = new byte[128];
               String name = "AMD GPU";
               if (this.library.rsmi_dev_name_get(idx, nameBuf, nameBuf.length) == 0) {
                  name = new String(nameBuf, StandardCharsets.UTF_8).trim();
               }

               this.devices.add(new GpuTelemetryService.RocmSmiProbe.DeviceInfo(idx, name));
            }

            return !this.devices.isEmpty();
         } else {
            GpuTelemetryService.LOGGER.fine("rsmi_num_monitor_devices failed: " + rc);
            return false;
         }
      }

      @Override
      protected GpuTelemetryService.TelemetrySample readSampleInternal() {
         if (this.library == null) {
            return null;
         }

         GpuTelemetryService.RocmSmiProbe.DeviceInfo device = this.selectDevice();
         if (device == null) {
            return null;
         }

         double temperature = Double.NaN;
         LongByReference tempRef = new LongByReference();
         int rc = this.library.rsmi_dev_temp_metric_get(device.index(), 0, 0, tempRef);
         if (rc == 0) {
            long milliC = tempRef.getValue();
            if (milliC > 0L) {
               temperature = milliC / 1000.0;
            }
         }

         LongByReference totalRef = new LongByReference();
         LongByReference usedRef = new LongByReference();
         rc = this.library.rsmi_dev_memory_total_get(device.index(), 0, totalRef);
         long total = rc == 0 ? totalRef.getValue() : 0L;
         rc = this.library.rsmi_dev_memory_usage_get(device.index(), 0, usedRef);
         long used = rc == 0 ? usedRef.getValue() : 0L;
         IntByReference busy = new IntByReference();
         rc = this.library.rsmi_dev_busy_percent_get(device.index(), busy);
         double compute = rc == 0 ? Math.min(1.0, Math.max(0.0, busy.getValue() / 100.0)) : Double.NaN;
         return new GpuTelemetryService.TelemetrySample(System.currentTimeMillis(), this.vendor(), device.name(), temperature, used, total, compute);
      }

      private GpuTelemetryService.RocmSmiProbe.DeviceInfo selectDevice() {
         if (this.devices.isEmpty()) {
            return null;
         }

         String preferred = this.preferredDeviceName();
         if (preferred != null && !preferred.isBlank()) {
            String lowered = preferred.toLowerCase(Locale.ROOT);
            GpuTelemetryService.RocmSmiProbe.DeviceInfo best = null;

            for (GpuTelemetryService.RocmSmiProbe.DeviceInfo device : this.devices) {
               if (device.lowerName().equals(lowered)) {
                  return device;
               }

               if (device.lowerName().contains(lowered) && (best == null || device.name().length() < best.name().length())) {
                  best = device;
               }
            }

            return best != null ? best : this.devices.get(0);
         } else {
            return this.devices.get(0);
         }
      }

      private record DeviceInfo(int index, String name, String lowerName) {
         DeviceInfo(int index, String name) {
            this(index, name, name == null ? "" : name.toLowerCase(Locale.ROOT));
         }
      }
   }

   public record TelemetrySample(
      long timestampMs,
      GpuTelemetryService.Vendor vendor,
      String deviceName,
      double temperatureC,
      long usedMemoryBytes,
      long totalMemoryBytes,
      double computeUtilization
   ) {
      public boolean isStale(long maxAgeMs) {
         return System.currentTimeMillis() - this.timestampMs > maxAgeMs;
      }
   }

   public enum Vendor {
      NVIDIA,
      AMD,
      INTEL;
   }

   public interface VendorProbe {
      GpuTelemetryService.Vendor vendor();

      String name();

      boolean isSupported();

      GpuTelemetryService.TelemetrySample poll() throws Exception;
   }
}
