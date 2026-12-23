package org.admany.quantified.core.common.gpu.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;
import org.admany.quantified.core.common.util.QuantifiedPaths;
import org.slf4j.Logger;

final class VulkanSubprocessProbe {
   private static final String PROBE_ROOT_RESOURCE = "quantified/embedded/vulkanProbe";
   private static final String PROBE_INDEX_RESOURCE = "quantified/embedded/vulkanProbe/classpath.index";
   private static final String PROBE_RESOURCE_SUFFIX = ".bin";
   private static final String PROBE_ENTRYPOINT = "org.admany.quantified.vulkan.probe.VulkanProbeEntrypoint";
   private static final long PROBE_TIMEOUT_SECONDS = 20L;
   private static final int PROBE_LWJGL_STACK_KB = 16384;
   private static final int PROBE_LWJGL_STACK_BYTES = 16777216;
   private static final String PROBE_HEAP_MAX = "256m";
   private static final String PROBE_DIRECT_MEMORY_MAX = "128m";
   private static final String DEFAULT_VK_LOADER_DEBUG = System.getProperty("quantified.vulkan.loaderDebug", "error");

   private VulkanSubprocessProbe() {
   }

   static synchronized VulkanSubprocessProbe.Result run(Logger logger, int probeId) {
      Objects.requireNonNull(logger, "logger");

      try {
         VulkanSubprocessProbe.ExtractedProbeBundle probeBundle = extractProbeBundle();
         String javaExecutable = currentJavaExecutable();
         LwjglRuntimeTuning.ensureConfigured();
         List<String> command = new ArrayList<>();
         command.add(javaExecutable);
         LwjglRuntimeTuning.addModernJvmCompatArgs(command);
         command.add("-Xms16m");
         command.add("-Xmx256m");
         command.add("-XX:MaxDirectMemorySize=128m");
         command.add("-Xss16m");
         command.add("-Dorg.lwjgl.system.stackSize=16384");
         command.add("-Dquantified.lwjgl.stackSizeKb=16384");
         command.add("-Dquantified.lwjgl.stackSizeBytes=16777216");
         LwjglRuntimeTuning.addIsolatedProbeNativeExtractPath(command, probeBundle.rootDir());
         command.add("-cp");
         command.add(probeBundle.classpath());
         command.add("org.admany.quantified.vulkan.probe.VulkanProbeEntrypoint");
         ProcessBuilder builder = new ProcessBuilder(command);
         builder.redirectErrorStream(true);
         builder.environment().put("VK_LOADER_LAYERS_DISABLE", "~implicit~");
         builder.environment().putIfAbsent("VK_LOADER_DEBUG", DEFAULT_VK_LOADER_DEBUG);
         builder.environment().remove("VK_INSTANCE_LAYERS");
         builder.environment().remove("VK_LOADER_LAYERS_ENABLE");
         builder.environment().remove("VK_LOADER_LAYERS_ALLOW");
         logger.info(
            prefix(probeId)
               + "Launching isolated Vulkan probe: "
               + String.join(" ", command)
               + " [VK_LOADER_LAYERS_DISABLE=~implicit~, VK_LOADER_DEBUG="
               + DEFAULT_VK_LOADER_DEBUG
               + "]"
         );
         Process process = builder.start();
         List<String> outputLines = new CopyOnWriteArrayList<>();
         Thread stdoutReader = startStdoutReader(logger, probeId, process, outputLines);
         boolean finished = process.waitFor(20L, TimeUnit.SECONDS);
         if (!finished) {
            process.destroyForcibly();
            waitForReader(stdoutReader);
            String lastLine = outputLines.isEmpty() ? "<none>" : outputLines.get(outputLines.size() - 1);
            logger.warn(prefix(probeId) + "Vulkan subprocess probe timed out; last output: " + lastLine);
            return VulkanSubprocessProbe.Result.failed("Vulkan subprocess probe timed out after 20 seconds (last output: " + lastLine + ")", 0, 0, List.of());
         } else {
            waitForReader(stdoutReader);
            int exitCode = process.exitValue();
            String output = joinOutput(outputLines);
            return parseResult(exitCode, output);
         }
      } catch (IOException exception) {
         return VulkanSubprocessProbe.Result.failed("Failed to launch Vulkan subprocess probe: " + exception.getMessage(), 0, 0, List.of());
      } catch (InterruptedException exception) {
         Thread.currentThread().interrupt();
         return VulkanSubprocessProbe.Result.failed("Interrupted while waiting for Vulkan subprocess probe", 0, 0, List.of());
      } catch (Throwable throwable) {
         return VulkanSubprocessProbe.Result.failed("Unexpected Vulkan subprocess probe failure: " + throwable.getMessage(), 0, 0, List.of());
      }
   }

   private static VulkanSubprocessProbe.ExtractedProbeBundle extractProbeBundle() throws IOException {
      Path bundleRoot = QuantifiedPaths.getCacheDir().resolve("tools").resolve("vulkanProbe");
      Files.createDirectories(bundleRoot);
      List<String> relativeEntries = readClasspathIndex();
      if (relativeEntries.isEmpty()) {
         throw new IOException("Embedded Vulkan probe classpath index missing or empty: quantified/embedded/vulkanProbe/classpath.index");
      }

      List<Path> extractedEntries = new ArrayList<>(relativeEntries.size());

      for (String relativeEntry : relativeEntries) {
         Path destination = bundleRoot.resolve(relativeEntry.replace('/', File.separatorChar));
         Files.createDirectories(destination.getParent());
         String resourcePath = "quantified/embedded/vulkanProbe/" + relativeEntry + ".bin";

         try (InputStream stream = VulkanSubprocessProbe.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
               throw new IOException("Embedded Vulkan probe resource missing: " + resourcePath);
            }

            extractEmbeddedBinary(stream, destination);
         }

         extractedEntries.add(destination);
      }

      LwjglRuntimeTuning.extractIsolatedLinuxCoreNative(extractedEntries, bundleRoot);
      String classpath = extractedEntries.stream()
         .map(path -> path.toAbsolutePath().toString())
         .reduce((left, right) -> left + File.pathSeparator + right)
         .orElseThrow(() -> new IOException("Failed to build Vulkan probe classpath"));
      return new VulkanSubprocessProbe.ExtractedProbeBundle(bundleRoot, classpath);
   }

   private static List<String> readClasspathIndex() throws IOException {
      try (InputStream stream = VulkanSubprocessProbe.class.getClassLoader().getResourceAsStream("quantified/embedded/vulkanProbe/classpath.index")) {
         if (stream == null) {
            return List.of();
         }

         String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
         List<String> entries = new ArrayList<>();

         for (String line : content.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
               entries.add(trimmed);
            }
         }

         return entries;
      }
   }

   private static String currentJavaExecutable() {
      return ProcessHandle.current()
         .info()
         .command()
         .orElseGet(() -> System.getProperty("java.home") + System.getProperty("file.separator") + "bin" + System.getProperty("file.separator") + "java");
   }

   private static Thread startStdoutReader(Logger logger, int probeId, Process process, List<String> outputLines) {
      Thread readerThread = new Thread(() -> {
         String line;
         try (
            InputStream stream = process.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
         ) {
            while ((line = reader.readLine()) != null) {
               outputLines.add(line);
               if (!line.isBlank() && !shouldSuppressSubprocessLine(line)) {
                  logger.info(prefix(probeId) + "[Subprocess] " + line);
               }
            }
         } catch (IOException var12) {
         }
      }, "Quantified-Vulkan-Probe-Stdout");
      readerThread.setDaemon(true);
      readerThread.start();
      return readerThread;
   }

   private static void waitForReader(Thread stdoutReader) {
      if (stdoutReader != null) {
         try {
            stdoutReader.join(1000L);
         } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
         }
      }
   }

   private static void extractEmbeddedBinary(InputStream stream, Path destination) throws IOException {
      byte[] payload = stream.readAllBytes();
      if (payload.length >= 2 && (payload[0] & 255) == 31 && (payload[1] & 255) == 139) {
         try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(payload))) {
            Files.copy(gzip, destination, StandardCopyOption.REPLACE_EXISTING);
         }
      } else {
         Files.write(destination, payload);
      }
   }

   private static String joinOutput(List<String> outputLines) {
      return outputLines != null && !outputLines.isEmpty() ? String.join(System.lineSeparator(), outputLines) : "";
   }

   private static boolean shouldSuppressSubprocessLine(String line) {
      if (line == null || line.isBlank()) {
         return true;
      } else {
         return !line.contains("[Vulkan Loader] WARNING")
            ? false
            : line.contains("does not conform to naming standard")
               || line.contains("forced disabled because name matches filter of env var 'VK_LOADER_LAYERS_DISABLE'")
               || line.contains("forced disabled because name matches filter of env var");
      }
   }

   private static VulkanSubprocessProbe.Result parseResult(int exitCode, String output) {
      String jsonPayload = extractJsonPayload(output);
      if (jsonPayload == null) {
         return VulkanSubprocessProbe.Result.failed("Vulkan subprocess probe returned no JSON payload (exit=" + exitCode + ")", 0, 0, List.of());
      }

      JsonObject root = JsonParser.parseString(jsonPayload).getAsJsonObject();
      boolean ok = getBoolean(root, "ok", exitCode == 0);
      int maxApiVersion = getInt(root, "maxApiVersion", 0);
      int selectedApiVersion = getInt(root, "selectedApiVersion", 0);
      String failureReason = getString(root, "failure").orElse(null);
      List<VulkanSubprocessProbe.ResultDevice> devices = parseDevices(root.getAsJsonArray("devices"));
      if (ok) {
         return VulkanSubprocessProbe.Result.success(maxApiVersion, selectedApiVersion, devices);
      }

      String reason = failureReason != null && !failureReason.isBlank() ? failureReason : "Vulkan subprocess probe failed with exit code " + exitCode;
      return VulkanSubprocessProbe.Result.failed(reason, maxApiVersion, selectedApiVersion, devices);
   }

   private static String extractJsonPayload(String output) {
      if (output == null) {
         return null;
      }

      String trimmed = output.trim();
      if (trimmed.isEmpty()) {
         return null;
      }

      if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
         return trimmed;
      }

      String[] lines = trimmed.split("\\R");

      for (int i = lines.length - 1; i >= 0; i--) {
         String line = lines[i].trim();
         if (line.startsWith("{") && line.endsWith("}")) {
            return line;
         }
      }

      return null;
   }

   private static List<VulkanSubprocessProbe.ResultDevice> parseDevices(JsonArray devicesArray) {
      if (devicesArray != null && !devicesArray.isEmpty()) {
         List<VulkanSubprocessProbe.ResultDevice> devices = new ArrayList<>(devicesArray.size());

         for (JsonElement element : devicesArray) {
            if (element != null && element.isJsonObject()) {
               JsonObject device = element.getAsJsonObject();
               devices.add(
                  new VulkanSubprocessProbe.ResultDevice(
                     getString(device, "id").orElse("unknown-vulkan-device"),
                     getString(device, "name").orElse("Unknown Vulkan Device"),
                     getString(device, "vendor").orElse("Unknown"),
                     getInt(device, "deviceType", 0),
                     getLong(device, "localMemoryBytes", 0L),
                     getBoolean(device, "softwareAdapter", false)
                  )
               );
            }
         }

         return devices;
      } else {
         return List.of();
      }
   }

   private static Optional<String> getString(JsonObject root, String key) {
      if (root != null && root.has(key) && !root.get(key).isJsonNull()) {
         String value = root.get(key).getAsString();
         return value != null && !value.isBlank() ? Optional.of(value) : Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   private static int getInt(JsonObject root, String key, int fallback) {
      if (root != null && root.has(key) && !root.get(key).isJsonNull()) {
         try {
            return root.get(key).getAsInt();
         } catch (Throwable ignored) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   private static long getLong(JsonObject root, String key, long fallback) {
      if (root != null && root.has(key) && !root.get(key).isJsonNull()) {
         try {
            return root.get(key).getAsLong();
         } catch (Throwable ignored) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   private static boolean getBoolean(JsonObject root, String key, boolean fallback) {
      if (root != null && root.has(key) && !root.get(key).isJsonNull()) {
         try {
            return root.get(key).getAsBoolean();
         } catch (Throwable ignored) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   private static String prefix(int probeId) {
      return "[Vulkan][Probe " + probeId + "] ";
   }

   private record ExtractedProbeBundle(Path rootDir, String classpath) {
   }

   record Result(boolean ok, String failureReason, int maxApiVersion, int selectedApiVersion, List<VulkanSubprocessProbe.ResultDevice> devices) {
      static VulkanSubprocessProbe.Result success(int maxApiVersion, int selectedApiVersion, List<VulkanSubprocessProbe.ResultDevice> devices) {
         return new VulkanSubprocessProbe.Result(true, null, maxApiVersion, selectedApiVersion, devices != null ? List.copyOf(devices) : List.of());
      }

      static VulkanSubprocessProbe.Result failed(
         String failureReason, int maxApiVersion, int selectedApiVersion, List<VulkanSubprocessProbe.ResultDevice> devices
      ) {
         return new VulkanSubprocessProbe.Result(false, failureReason, maxApiVersion, selectedApiVersion, devices != null ? List.copyOf(devices) : List.of());
      }
   }

   record ResultDevice(String id, String name, String vendor, int deviceType, long localMemoryBytes, boolean softwareAdapter) {
      String normalizedId() {
         String value = (this.vendor + "-" + this.name).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
         return value.isBlank() ? this.id : value;
      }
   }
}
