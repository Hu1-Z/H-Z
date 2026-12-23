package org.admany.quantified.core.common.opencl.gpu;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.opencl.core.OpenCLRuntime;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opencl.CL;
import org.lwjgl.opencl.CL10;
import org.lwjgl.opencl.CLCapabilities;
import org.lwjgl.system.MemoryStack;

public final class GPUDetector {
   private static final Logger LOGGER = Logger.getLogger(GPUDetector.class.getName());
   private static final int CL_PLATFORM_NOT_FOUND_KHR = -1001;
   private static final long MIN_VRAM_BYTES = 2147483648L;
   private static final int MIN_COMPUTE_UNITS = 2;
   private static final int CL_DEVICE_UUID_KHR = 4202;
   private static final int CL_DRIVER_UUID_KHR = 4203;

   private GPUDetector() {
   }

   public static GPUDetector.GPUCapabilities detectCapabilities() {
      return detectCapabilities(null);
   }

   public static GPUDetector.GPUCapabilities detectCapabilities(String preferredDeviceId) {
      try {
         if (!isOpenCLAvailable()) {
            OpenCLRuntime.ProbeSnapshot probeSnapshot = OpenCLRuntime.probeSnapshot();
            if (!probeSnapshot.devices().isEmpty()) {
               OpenCLRuntime.ProbeDeviceInfo device = probeSnapshot.devices().get(0);
               String reason = "OpenCL hardware detected via isolated probe (" + device.name() + "), but in-process runtime execution is unavailable";
               LOGGER.info(reason);
               return new GPUDetector.GPUCapabilities(false, null, null, null, null, false, reason);
            } else {
               LOGGER.info("OpenCL not available on this system");
               return GPUDetector.GPUCapabilities.UNSUPPORTED;
            }
         } else {
            GPUDetector.DeviceCriteria criteria = GPUDetector.DeviceCriteria.auto();
            List<GPUDetector.DeviceCandidate> candidates = enumerateAllDevices(criteria);
            if (candidates.isEmpty()) {
               LOGGER.info("No suitable OpenCL device found");
               return new GPUDetector.GPUCapabilities(false, null, null, null, null, false, "No compatible OpenCL GPU devices were detected");
            }

            GPUDetector.DeviceCandidate bestDevice = selectPreferredDevice(preferredDeviceId, candidates);
            if (bestDevice == null && (preferredDeviceId == null || preferredDeviceId.isBlank() || "auto".equalsIgnoreCase(preferredDeviceId.trim()))) {
               List<GPUDetector.DeviceCandidate> discrete = candidates.stream()
                  .filter(candidate -> candidate.type() == GPUDetector.DeviceType.DISCRETE)
                  .toList();
               if (discrete.isEmpty()) {
                  LOGGER.info("No discrete OpenCL GPU detected (auto selection). Specify openclDeviceId to use an integrated device.");
                  return new GPUDetector.GPUCapabilities(
                     false, null, null, null, null, false, "No discrete OpenCL GPU detected; set openclDeviceId to select an integrated GPU"
                  );
               }

               candidates = discrete;
            }

            if (bestDevice == null) {
               bestDevice = candidates.stream().max((a, b) -> Double.compare(a.score(), b.score())).orElse(null);
            }

            if (bestDevice == null) {
               LOGGER.info("No suitable OpenCL device found");
               return new GPUDetector.GPUCapabilities(false, null, null, null, null, false, "No compatible OpenCL GPU devices were detected");
            } else {
               String info = "OpenCL device selected: "
                  + bestDevice.device().name()
                  + " ("
                  + bestDevice.device().vendor()
                  + ", CU="
                  + bestDevice.device().computeUnits()
                  + ", VRAM="
                  + humanReadableVram(bestDevice.device().vramBytes())
                  + ", type="
                  + bestDevice.type()
                  + ")";
               LOGGER.fine(info);
               return new GPUDetector.GPUCapabilities(
                  true, bestDevice.device(), bestDevice.type(), bestDevice.deviceUUID(), bestDevice.driverUUID(), bestDevice.supportsOpenCL32(), null
               );
            }
         }
      } catch (Exception e) {
         LOGGER.log(Level.WARNING, "Error during GPU detection", e);
         String reason = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
         return new GPUDetector.GPUCapabilities(false, null, null, null, null, false, reason);
      }
   }

   private static boolean isOpenCLAvailable() {
      try {
         if (!OpenCLRuntime.hasBindings()) {
            LOGGER.info("OpenCL binding unavailable in-process: " + OpenCLRuntime.getBindingName());
            return false;
         }

         OpenCLRuntime.AvailabilitySnapshot status = OpenCLRuntime.snapshot();
         if (!status.available()) {
            String reason = status.failureReason() != null ? status.failureReason() : "unknown";
            LOGGER.info("OpenCL runtime unavailable: " + reason);
         }

         return status.available();
      } catch (Throwable t) {
         LOGGER.log(Level.SEVERE, "Failed to initialize OpenCL", t);
         return false;
      }
   }

   public static List<GPUDetector.OpenCLDeviceInfo> listDevices() {
      if (!isOpenCLAvailable()) {
         OpenCLRuntime.ProbeSnapshot probeSnapshot = OpenCLRuntime.probeSnapshot();
         if (probeSnapshot.devices().isEmpty()) {
            return List.of();
         }

         List<GPUDetector.OpenCLDeviceInfo> probedDevices = new ArrayList<>(probeSnapshot.devices().size());

         for (OpenCLRuntime.ProbeDeviceInfo device : probeSnapshot.devices()) {
            probedDevices.add(
               new GPUDetector.OpenCLDeviceInfo(
                  device.id(),
                  device.name(),
                  device.vendor(),
                  mapProbeType(device.type()),
                  device.vramBytes(),
                  device.computeUnits(),
                  device.supportsOpenCL32()
               )
            );
         }

         return probedDevices;
      } else {
         List<GPUDetector.DeviceCandidate> candidates = enumerateAllDevices(GPUDetector.DeviceCriteria.listing());
         LinkedHashMap<String, GPUDetector.DeviceCandidate> unique = new LinkedHashMap<>();

         for (GPUDetector.DeviceCandidate candidate : candidates) {
            String key = normalizeDeviceKey(candidate.device().name());
            GPUDetector.DeviceCandidate existing = unique.get(key);
            if (existing == null || preferCandidate(candidate, existing)) {
               unique.put(key, candidate);
            }
         }

         List<GPUDetector.OpenCLDeviceInfo> devices = new ArrayList<>();

         for (GPUDetector.DeviceCandidate candidate : unique.values()) {
            devices.add(
               new GPUDetector.OpenCLDeviceInfo(
                  candidate.deviceUUID() != null ? candidate.deviceUUID().toString() : candidate.device().name(),
                  candidate.device().name(),
                  candidate.device().vendor(),
                  candidate.type(),
                  candidate.device().vramBytes(),
                  candidate.device().computeUnits(),
                  candidate.supportsOpenCL32()
               )
            );
         }

         return devices;
      }
   }

   private static GPUDetector.DeviceCandidate selectPreferredDevice(String preferredDeviceId, List<GPUDetector.DeviceCandidate> candidates) {
      if (preferredDeviceId == null) {
         return null;
      }

      String trimmed = preferredDeviceId.trim();
      if (!trimmed.isEmpty() && !"auto".equalsIgnoreCase(trimmed)) {
         String normalized = normalizeDeviceKey(trimmed);

         for (GPUDetector.DeviceCandidate candidate : candidates) {
            if (candidate.deviceUUID() != null) {
               if (candidate.deviceUUID().toString().equalsIgnoreCase(trimmed)) {
                  return candidate;
               }

               if (normalizeDeviceKey(candidate.deviceUUID().toString()).equals(normalized)) {
                  return candidate;
               }
            }

            String name = candidate.device().name();
            if (name != null && normalizeDeviceKey(name).equals(normalized)) {
               return candidate;
            }

            String vendorName = (candidate.device().vendor() + " " + candidate.device().name()).trim();
            if (!vendorName.isBlank() && normalizeDeviceKey(vendorName).equals(normalized)) {
               return candidate;
            }
         }

         for (GPUDetector.DeviceCandidate candidate : candidates) {
            String name = candidate.device().name();
            if (name != null && normalizeDeviceKey(name).contains(normalized)) {
               return candidate;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static String normalizeDeviceKey(String value) {
      return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
   }

   private static GPUDetector.DeviceType mapProbeType(String type) {
      if (type == null) {
         return GPUDetector.DeviceType.LEGACY;
      }

      return switch (type.toUpperCase(Locale.ROOT)) {
         case "DISCRETE" -> GPUDetector.DeviceType.DISCRETE;
         case "INTEGRATED" -> GPUDetector.DeviceType.INTEGRATED;
         case "CPU" -> GPUDetector.DeviceType.CPU;
         default -> GPUDetector.DeviceType.LEGACY;
      };
   }

   private static boolean preferCandidate(GPUDetector.DeviceCandidate candidate, GPUDetector.DeviceCandidate existing) {
      boolean candidateLegacy = candidate.type() == GPUDetector.DeviceType.LEGACY;
      boolean existingLegacy = existing.type() == GPUDetector.DeviceType.LEGACY;
      if (existingLegacy && !candidateLegacy) {
         return true;
      } else if (!existingLegacy && candidateLegacy) {
         return false;
      } else {
         String candidateVendor = candidate.device().vendor() != null ? candidate.device().vendor().toLowerCase(Locale.ROOT) : "";
         String existingVendor = existing.device().vendor() != null ? existing.device().vendor().toLowerCase(Locale.ROOT) : "";
         boolean candidateMicrosoft = candidateVendor.contains("microsoft");
         boolean existingMicrosoft = existingVendor.contains("microsoft");
         if (existingMicrosoft && !candidateMicrosoft) {
            return true;
         } else if (!existingMicrosoft && candidateMicrosoft) {
            return false;
         } else if (candidate.device().vramBytes() != existing.device().vramBytes()) {
            return candidate.device().vramBytes() > existing.device().vramBytes();
         } else {
            return candidate.device().computeUnits() != existing.device().computeUnits()
               ? candidate.device().computeUnits() > existing.device().computeUnits()
               : candidate.score() > existing.score();
         }
      }
   }

   private static List<GPUDetector.DeviceCandidate> enumerateAllDevices(GPUDetector.DeviceCriteria criteria) {
      List<GPUDetector.DeviceCandidate> devices = new ArrayList<>();

      try {
         MemoryStack stack = MemoryStack.stackPush();

         List var19;
         label83: {
            List var18;
            label90: {
               try {
                  IntBuffer platformCount = stack.mallocInt(1);
                  int err = CL10.clGetPlatformIDs(null, platformCount);
                  if (err == -1001) {
                     LOGGER.info("No OpenCL platforms found - OpenCL drivers may not be installed");
                     var18 = devices;
                     break label90;
                  }

                  checkCleError(err, "clGetPlatformIDs(count)");
                  int count = platformCount.get(0);
                  if (count <= 0) {
                     LOGGER.info("OpenCL platforms query returned 0 platforms");
                     var19 = devices;
                     break label83;
                  }

                  PointerBuffer platforms = stack.mallocPointer(count);
                  checkCleError(CL10.clGetPlatformIDs(platforms, (IntBuffer)null), "clGetPlatformIDs(list)");

                  for (int i = 0; i < count; i++) {
                     long platformId = platforms.get(i);
                     String platformName = getPlatformInfoString(platformId, 2306);
                     String platformVersion = getPlatformInfoString(platformId, 2305);

                     CLCapabilities platformCaps;
                     try {
                        platformCaps = CL.createPlatformCapabilities(platformId);
                     } catch (Throwable t) {
                        LOGGER.log(Level.WARNING, String.format("Failed to create platform capabilities for %s: %s", platformName, t.getMessage()));
                        continue;
                     }

                     LOGGER.fine(String.format("Found OpenCL platform: %s version %s", platformName, platformVersion));
                     List<GPUDetector.DeviceCandidate> platformDevices = enumeratePlatformDevices(platformId, platformVersion, platformCaps, criteria);
                     devices.addAll(platformDevices);
                  }
               } catch (Throwable var16) {
                  if (stack != null) {
                     try {
                        stack.close();
                     } catch (Throwable var14) {
                        var16.addSuppressed(var14);
                     }
                  }

                  throw var16;
               }

               if (stack != null) {
                  stack.close();
               }

               return devices;
            }

            if (stack != null) {
               stack.close();
            }

            return var18;
         }

         if (stack != null) {
            stack.close();
         }

         return var19;
      } catch (Exception e) {
         LOGGER.log(Level.WARNING, "Error enumerating OpenCL devices", e);
         return devices;
      }
   }

   private static List<GPUDetector.DeviceCandidate> enumeratePlatformDevices(
      long platformId, String platformVersion, CLCapabilities platformCaps, GPUDetector.DeviceCriteria criteria
   ) {
      List<GPUDetector.DeviceCandidate> devices = new ArrayList<>();
      MemoryStack stack = MemoryStack.stackPush();

      try {
         long[] deviceTypes = new long[]{4L, 8L, 2L};

         for (long deviceType : deviceTypes) {
            if (deviceType != 2L || criteria.allowCpu()) {
               try {
                  IntBuffer deviceCount = stack.mallocInt(1);
                  int err = CL10.clGetDeviceIDs(platformId, deviceType, null, deviceCount);
                  if (err != -1) {
                     checkCleError(err, "clGetDeviceIDs(count)");
                     int count = deviceCount.get(0);
                     if (count > 0) {
                        PointerBuffer deviceIds = stack.mallocPointer(count);
                        checkCleError(CL10.clGetDeviceIDs(platformId, deviceType, deviceIds, (IntBuffer)null), "clGetDeviceIDs(list)");

                        for (int i = 0; i < count; i++) {
                           long deviceId = deviceIds.get(i);
                           GPUDetector.DeviceCandidate candidate = evaluateDevice(platformId, platformVersion, deviceId, platformCaps, criteria);
                           if (candidate != null) {
                              devices.add(candidate);
                           }
                        }
                     }
                  }
               } catch (Exception e) {
                  LOGGER.log(Level.WARNING, String.format("Failed to enumerate %s devices: %s", getDeviceTypeName(deviceType), e.getMessage()));
               }
            }
         }
      } catch (Throwable var23) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var21) {
               var23.addSuppressed(var21);
            }
         }

         throw var23;
      }

      if (stack != null) {
         stack.close();
      }

      return devices;
   }

   private static GPUDetector.DeviceCandidate evaluateDevice(
      long platformId, String platformVersion, long deviceId, CLCapabilities platformCaps, GPUDetector.DeviceCriteria criteria
   ) {
      try {
         String deviceName = getDeviceInfoString(deviceId, 4139);
         String deviceVendor = getDeviceInfoString(deviceId, 4140);
         String deviceVersion = getDeviceInfoString(deviceId, 4143);
         String deviceExtensions = getDeviceInfoString(deviceId, 4144);
         double platformVersionValue = parseOpenCLVersion(platformVersion);
         double deviceVersionValue = parseOpenCLVersion(deviceVersion);
         boolean supportsOpenCL32 = platformVersionValue >= 3.2 || deviceVersionValue >= 3.2;
         int computeUnits = getDeviceInfoInt(deviceId, 4098);
         long vramBytes = getDeviceInfoLong(deviceId, 4127);
         boolean unifiedMemory = getDeviceInfoBoolean(deviceId, 4149);
         long deviceTypeFlags = getDeviceInfoLong(deviceId, 4096);

         CLCapabilities deviceCaps;
         try {
            deviceCaps = CL.createDeviceCapabilities(deviceId, platformCaps);
         } catch (Throwable t) {
            LOGGER.log(Level.WARNING, String.format("Failed to create device capabilities for %s: %s", deviceName, t.getMessage()));
            return null;
         }

         if (!deviceCaps.OpenCL12) {
            LOGGER.fine(String.format("Device %s rejected: requires OpenCL 1.2+", deviceName));
            return null;
         }

         boolean supportsFp64 = deviceCaps.cl_khr_fp64 || deviceCaps.cl_amd_fp64;
         if (criteria.requireFp64() && !supportsFp64) {
            LOGGER.fine(String.format("Device %s rejected: requires double precision support", deviceName));
            return null;
         }

         GPUDetector.DeviceType deviceType = classifyDevice(deviceTypeFlags, deviceName, deviceVendor, unifiedMemory, computeUnits);
         if (criteria.requireDiscrete() && deviceType != GPUDetector.DeviceType.DISCRETE) {
            LOGGER.fine(String.format("Device %s rejected: requires discrete GPU", deviceName));
            return null;
         }

         if (criteria.requireMinResources() && !hasAdequateResources(vramBytes, computeUnits)) {
            LOGGER.fine(String.format("Device %s rejected: insufficient resources (CU=%d, VRAM=%s)", deviceName, computeUnits, humanReadableVram(vramBytes)));
            return null;
         }

         UUID deviceUUID;
         UUID driverUUID;
         if (!deviceCaps.cl_khr_device_uuid) {
            LOGGER.fine(String.format("Device %s doesn't support hardware UUID, using software fallback", deviceName));
            String deviceSignature = deviceVendor + deviceName + deviceVersion + deviceExtensions;
            String platformSignature = getPlatformInfoString(platformId, 2307)
               + getPlatformInfoString(platformId, 2306)
               + getPlatformInfoString(platformId, 2305)
               + getPlatformInfoString(platformId, 2308);
            deviceUUID = UUID.nameUUIDFromBytes(deviceSignature.getBytes(StandardCharsets.UTF_8));
            driverUUID = UUID.nameUUIDFromBytes(platformSignature.getBytes(StandardCharsets.UTF_8));
         } else {
            deviceUUID = getDeviceUUID(deviceId);
            driverUUID = getDriverUUID(deviceId);
         }

         double score = calculateDeviceScore(deviceType, computeUnits, vramBytes, deviceVendor, deviceName);
         GPUDetector.OpenCLDevice device = new GPUDetector.OpenCLDevice(
            platformId, deviceId, platformVersion, deviceName, deviceVendor, deviceVersion, vramBytes, computeUnits, unifiedMemory, deviceExtensions
         );
         LOGGER.fine(String.format("Device accepted: %s (score: %.1fB, UUID: %s)", deviceName, score / 1.0E9, deviceUUID));
         return new GPUDetector.DeviceCandidate(device, deviceType, score, deviceUUID, driverUUID, supportsOpenCL32);
      } catch (Exception e) {
         LOGGER.log(Level.WARNING, "Failed to evaluate device " + deviceId, e);
         return null;
      }
   }

   private static GPUDetector.DeviceType classifyDevice(long deviceTypeFlags, String name, String vendor, boolean unifiedMemory, int computeUnits) {
      if ((deviceTypeFlags & 2L) != 0L) {
         return GPUDetector.DeviceType.CPU;
      } else if (computeUnits < 2) {
         return GPUDetector.DeviceType.LEGACY;
      } else if (unifiedMemory) {
         return GPUDetector.DeviceType.INTEGRATED;
      } else {
         String loweredName = name != null ? name.toLowerCase() : "";
         String loweredVendor = vendor != null ? vendor.toLowerCase() : "";
         if (!loweredVendor.contains("intel") && !loweredName.contains("iris") && !loweredName.contains("uhd") && !loweredName.contains("intel")) {
            return (deviceTypeFlags & 4L) == 0L && (deviceTypeFlags & 8L) == 0L ? GPUDetector.DeviceType.LEGACY : GPUDetector.DeviceType.DISCRETE;
         } else {
            return GPUDetector.DeviceType.INTEGRATED;
         }
      }
   }

   private static double calculateDeviceScore(GPUDetector.DeviceType type, int computeUnits, long vramBytes, String vendor, String name) {
      double score = computeUnits * 1000000.0 + vramBytes / 1000000.0;
      String loweredVendor = vendor != null ? vendor.toLowerCase() : "";
      String loweredName = name != null ? name.toLowerCase() : "";
      boolean preferredVendor = loweredVendor.contains("nvidia") || loweredVendor.contains("advanced micro devices") || loweredVendor.contains("amd");
      boolean preferredName = loweredName.contains("rtx") || loweredName.contains("gtx") || loweredName.contains("radeon") || loweredName.contains("rx");
      if (preferredVendor || preferredName) {
         score += 2.5E9;
      }

      if (type == GPUDetector.DeviceType.DISCRETE) {
         score += 1.0E10;
      } else if (type == GPUDetector.DeviceType.CPU) {
         score += 1.0E9;
      }

      return score;
   }

   private static boolean hasAdequateResources(long vramBytes, int computeUnits) {
      return vramBytes >= 2147483648L && computeUnits >= 2;
   }

   private static String getDeviceTypeName(long deviceType) {
      if (deviceType == 2L) {
         return "CPU";
      } else if (deviceType == 4L) {
         return "GPU";
      } else {
         return deviceType == 8L ? "Accelerator" : "Unknown";
      }
   }

   private static UUID getDeviceUUID(long deviceId) {
      MemoryStack stack = MemoryStack.stackPush();

      UUID var5;
      try {
         ByteBuffer buffer = stack.malloc(16);
         int err = CL10.clGetDeviceInfo(deviceId, 4202, buffer, null);
         checkCleError(err, "clGetDeviceInfo(deviceUUID)");
         var5 = uuidFromBytes(buffer);
      } catch (Throwable var7) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (stack != null) {
         stack.close();
      }

      return var5;
   }

   private static UUID getDriverUUID(long deviceId) {
      MemoryStack stack = MemoryStack.stackPush();

      UUID var5;
      try {
         ByteBuffer buffer = stack.malloc(16);
         int err = CL10.clGetDeviceInfo(deviceId, 4203, buffer, null);
         checkCleError(err, "clGetDeviceInfo(driverUUID)");
         var5 = uuidFromBytes(buffer);
      } catch (Throwable var7) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (stack != null) {
         stack.close();
      }

      return var5;
   }

   private static UUID uuidFromBytes(ByteBuffer buffer) {
      long msb = buffer.getLong(0);
      long lsb = buffer.getLong(8);
      return new UUID(msb, lsb);
   }

   private static String getDeviceInfoString(long deviceId, int param) {
      MemoryStack stack = MemoryStack.stackPush();

      String var13;
      label43: {
         String var9;
         try {
            PointerBuffer sizeBuffer = stack.mallocPointer(1);
            int err = CL10.clGetDeviceInfo(deviceId, param, (ByteBuffer)null, sizeBuffer);
            checkCleError(err, "clGetDeviceInfo(size) param=" + param);
            int length = (int)sizeBuffer.get(0);
            if (length <= 1) {
               var13 = "";
               break label43;
            }

            ByteBuffer buffer = stack.malloc(length);
            err = CL10.clGetDeviceInfo(deviceId, param, buffer, null);
            checkCleError(err, "clGetDeviceInfo(data) param=" + param);
            byte[] bytes = new byte[length - 1];
            buffer.get(bytes);
            var9 = new String(bytes, StandardCharsets.UTF_8);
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

         return var9;
      }

      if (stack != null) {
         stack.close();
      }

      return var13;
   }

   private static String getPlatformInfoString(long platformId, int param) {
      MemoryStack stack = MemoryStack.stackPush();

      String var13;
      label43: {
         String var9;
         try {
            PointerBuffer sizeBuffer = stack.mallocPointer(1);
            int err = CL10.clGetPlatformInfo(platformId, param, (ByteBuffer)null, sizeBuffer);
            checkCleError(err, "clGetPlatformInfo(size) param=" + param);
            int length = (int)sizeBuffer.get(0);
            if (length <= 1) {
               var13 = "";
               break label43;
            }

            ByteBuffer buffer = stack.malloc(length);
            err = CL10.clGetPlatformInfo(platformId, param, buffer, null);
            checkCleError(err, "clGetPlatformInfo(data) param=" + param);
            byte[] bytes = new byte[length - 1];
            buffer.get(bytes);
            var9 = new String(bytes, StandardCharsets.UTF_8);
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

         return var9;
      }

      if (stack != null) {
         stack.close();
      }

      return var13;
   }

   private static int getDeviceInfoInt(long deviceId, int param) {
      MemoryStack stack = MemoryStack.stackPush();

      int var6;
      try {
         ByteBuffer buffer = stack.malloc(4);
         int err = CL10.clGetDeviceInfo(deviceId, param, buffer, null);
         checkCleError(err, "clGetDeviceInfo(int) param=" + param);
         var6 = buffer.getInt(0);
      } catch (Throwable var8) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (stack != null) {
         stack.close();
      }

      return var6;
   }

   private static long getDeviceInfoLong(long deviceId, int param) {
      MemoryStack stack = MemoryStack.stackPush();

      long var6;
      try {
         ByteBuffer buffer = stack.malloc(8);
         int err = CL10.clGetDeviceInfo(deviceId, param, buffer, null);
         checkCleError(err, "clGetDeviceInfo(long) param=" + param);
         var6 = buffer.getLong(0);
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

      return var6;
   }

   private static boolean getDeviceInfoBoolean(long deviceId, int param) {
      return getDeviceInfoInt(deviceId, param) != 0;
   }

   private static void checkCleError(int errorCode, String operation) {
      if (errorCode != 0) {
         throw new IllegalStateException(operation + " failed with error code " + errorCode);
      }
   }

   private static String humanReadableVram(long bytes) {
      double gb = bytes / 1.0737418E9F;
      if (gb >= 1.0) {
         return String.format("%.1f GB", gb);
      }

      double mb = bytes / 1048576.0;
      return String.format("%.0f MB", mb);
   }

   private static double parseOpenCLVersion(String versionString) {
      if (versionString == null) {
         return 0.0;
      }

      String trimmed = versionString.trim();
      int idx = trimmed.toLowerCase(Locale.ROOT).indexOf("opencl");
      if (idx >= 0) {
         trimmed = trimmed.substring(idx + "opencl".length()).trim();
      }

      StringBuilder digits = new StringBuilder();

      for (int i = 0; i < trimmed.length(); i++) {
         char c = trimmed.charAt(i);
         if ((c < '0' || c > '9') && c != '.') {
            if (digits.length() > 0) {
               break;
            }
         } else {
            digits.append(c);
         }
      }

      if (digits.length() == 0) {
         return 0.0;
      }

      try {
         return Double.parseDouble(digits.toString());
      } catch (NumberFormatException e) {
         return 0.0;
      }
   }

   public static void main(String[] args) {
      GPUDetector.GPUCapabilities caps = detectCapabilities();
      System.out.println("OpenCL Supported: " + caps.supported());
      if (caps.supported()) {
         System.out.println("Device: " + caps.device().name());
         System.out.println("Vendor: " + caps.device().vendor());
         System.out.println("Type: " + caps.deviceType());
         System.out.println("VRAM: " + humanReadableVram(caps.device().vramBytes()));
         System.out.println("Compute Units: " + caps.device().computeUnits());
         System.out.println("Device UUID: " + caps.deviceUUID());
         System.out.println("Driver UUID: " + caps.driverUUID());
      }
   }

   private record DeviceCandidate(
      GPUDetector.OpenCLDevice device, GPUDetector.DeviceType type, double score, UUID deviceUUID, UUID driverUUID, boolean supportsOpenCL32
   ) {
   }

   private record DeviceCriteria(boolean requireFp64, boolean requireDiscrete, boolean requireMinResources, boolean allowCpu) {
      static GPUDetector.DeviceCriteria auto() {
         return new GPUDetector.DeviceCriteria(false, false, false, false);
      }

      static GPUDetector.DeviceCriteria listing() {
         return new GPUDetector.DeviceCriteria(false, false, false, false);
      }
   }

   public enum DeviceType {
      DISCRETE,
      INTEGRATED,
      CPU,
      LEGACY;
   }

   public record GPUCapabilities(
      boolean supported,
      GPUDetector.OpenCLDevice device,
      GPUDetector.DeviceType deviceType,
      UUID deviceUUID,
      UUID driverUUID,
      boolean supportsOpenCL32,
      String failureReason
   ) {
      public static final GPUDetector.GPUCapabilities UNSUPPORTED = new GPUDetector.GPUCapabilities(
         false, null, null, null, null, false, "OpenCL runtime unavailable"
      );
   }

   public record OpenCLDevice(
      long platformId,
      long deviceId,
      String platformVersion,
      String name,
      String vendor,
      String version,
      long vramBytes,
      int computeUnits,
      boolean unifiedMemory,
      String extensions
   ) {
   }

   public record OpenCLDeviceInfo(
      String id, String name, String vendor, GPUDetector.DeviceType type, long vramBytes, int computeUnits, boolean supportsOpenCL32
   ) {
   }
}
