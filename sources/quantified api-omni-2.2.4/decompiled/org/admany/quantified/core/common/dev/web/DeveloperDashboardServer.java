package org.admany.quantified.core.common.dev.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsParameters;
import com.sun.net.httpserver.HttpsServer;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import org.admany.quantified.api.QuantifiedAPI;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.api.compute.GpuBackendType;
import org.admany.quantified.api.interfaces.ConnectedMod;
import org.admany.quantified.api.interfaces.ModStatistics;
import org.admany.quantified.core.common.cache.CacheManager;
import org.admany.quantified.core.common.cache.disk.DiskCacheManager;
import org.admany.quantified.core.common.cache.interfaces.ThreadSafeCache;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.dev.DeveloperFeatures;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;
import org.admany.quantified.core.common.dev.StressTestController;
import org.admany.quantified.core.common.gpu.backend.GpuBackendRouter;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.gpu.backend.VulkanProbeScheduler;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.opencl.gpu.AsyncProbeScheduler;
import org.admany.quantified.core.common.opencl.gpu.GPUDetector;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;
import org.admany.quantified.core.common.opencl.gpu.probe.GpuTelemetryService;
import org.admany.quantified.core.common.opencl.gpu.probe.HardwareProbeService;
import org.admany.quantified.core.common.opencl.task.OpenCLTaskManager;
import org.admany.quantified.core.common.parallel.config.ParallelConfig;
import org.admany.quantified.core.common.platform.PhysicalEnvironment;
import org.admany.quantified.core.common.telemetry.TaskKindTelemetry;
import org.admany.quantified.core.common.util.TaskScheduler;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HWDiskStore;
import oshi.hardware.Sensors;
import oshi.software.os.OperatingSystem;
import oshi.software.os.OperatingSystem.OSVersionInfo;

public final class DeveloperDashboardServer {
   private static final Logger LOGGER = Logger.getLogger(DeveloperDashboardServer.class.getName());
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Object LOCK = new Object();
   private static final int EXPORT_HISTORY_MAX = 500;
   private static final Deque<JsonObject> recentSnapshots = new ArrayDeque<>();
   private static final Object HISTORY_LOCK = new Object();
   private static final long SENSOR_REFRESH_INTERVAL_MS = 2500L;
   private static final AtomicLong LAST_CPU_SENSOR_QUERY = new AtomicLong(0L);
   private static final AtomicReference<Double> LAST_CPU_SENSOR_VALUE = new AtomicReference<>(Double.NaN);
   private static final AtomicReference<Boolean> CPU_TEMP_UNAVAILABLE = new AtomicReference<>(false);
   private static final AtomicLong LAST_CPU_LOAD_QUERY = new AtomicLong(0L);
   private static final AtomicReference<long[]> LAST_CPU_TICKS = new AtomicReference<>();
   private static final AtomicReference<Double> LAST_CPU_LOAD = new AtomicReference<>(Double.NaN);
   private static final AtomicReference<SystemInfo> SYSTEM_INFO = new AtomicReference<>();
   private static final String RESOURCE_ROOT = "dashboard/";
   private static final String LOGO_RESOURCE = "quantifiedapi.png";
   private static final String LOGO_ENDPOINT = "/dashboard-logo.png";
   private static volatile HttpServer server;
   private static volatile ExecutorService executor;
   private static volatile int boundPort = -1;
   private static volatile String boundHost = "";
   private static volatile boolean isHttps = false;
   private static volatile boolean authRequired = false;
   private static volatile String lastStartFailure = "";
   private static final Map<String, Long> sessions = new HashMap<>();
   private static final Object SESSIONS_LOCK = new Object();

   private DeveloperDashboardServer() {
   }

   private static void suppressOshiWmiNoise() {
      try {
         Logger wmiLogger = Logger.getLogger("oshi.util.platform.windows.WmiQueryHandler");
         if (wmiLogger != null) {
            wmiLogger.setLevel(Level.OFF);
         }

         Logger sensorsLogger = Logger.getLogger("oshi.hardware.platform.windows.WindowsSensors");
         if (sensorsLogger != null) {
            sensorsLogger.setLevel(Level.OFF);
         }
      } catch (Throwable var5) {
      }

      try {
         Class<?> configurator = Class.forName("org.apache.logging.log4j.core.config.Configurator");
         Class<?> levelClass = Class.forName("org.apache.logging.log4j.Level");
         Object levelOff = enumConstantOrThrow(levelClass, "OFF");
         Method setLevel = configurator.getMethod("setLevel", String.class, levelClass);
         setLevel.invoke(null, "oshi.util.platform.windows.WmiQueryHandler", levelOff);
         setLevel.invoke(null, "oshi.hardware.platform.windows.WindowsSensors", levelOff);
      } catch (Throwable var4) {
      }
   }

   private static Object enumConstantOrThrow(Class<?> enumType, String name) {
      Objects.requireNonNull(enumType, "enumType");
      Objects.requireNonNull(name, "name");
      if (!enumType.isEnum()) {
         throw new IllegalArgumentException("Not an enum type: " + enumType.getName());
      }

      Object[] constants = enumType.getEnumConstants();
      if (constants != null) {
         for (Object constant : constants) {
            Enum<?> enumConstant = (Enum<?>)constant;
            if (enumConstant.name().equals(name)) {
               return constant;
            }
         }
      }

      throw new IllegalArgumentException("No enum constant " + enumType.getName() + "." + name);
   }

   public static void applyConfiguration(boolean enabled, int port, String host, boolean https, boolean auth) {
      LOGGER.fine(
         "DeveloperDashboardServer.applyConfiguration called: enabled=" + enabled + ", port=" + port + ", host=" + host + ", https=" + https + ", auth=" + auth
      );
      synchronized (LOCK) {
         if (!enabled) {
            stopInternal();
         } else if (server == null || boundPort != port || !Objects.equals(boundHost, host) || isHttps != https || authRequired != auth) {
            stopInternal();
            startInternal(port, host, https, auth);
         }
      }
   }

   public static void stop() {
      synchronized (LOCK) {
         stopInternal();
      }
   }

   public static boolean isRunning() {
      return server != null && boundPort >= 0;
   }

   public static int boundPort() {
      return boundPort;
   }

   public static String boundHost() {
      return boundHost == null ? "" : boundHost;
   }

   public static String lastStartFailure() {
      return lastStartFailure == null ? "" : lastStartFailure;
   }

   private static void startInternal(int port, String host, boolean https, boolean auth) {
      try {
         String bindHost = normalizeBindHost(host);
         LOGGER.fine("Starting developer dashboard server on " + bindHost + ":" + port + " (https=" + https + ", auth=" + auth + ")");
         DeveloperDashboardServer.ServerBinding binding = createServer(bindHost, port, https);
         server = binding.server();
         bindHost = binding.host();
         isHttps = https && server instanceof HttpsServer;
         Objects.requireNonNull(server, "server");
         executor = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r, "quantified-dashboard");
            thread.setDaemon(true);
            return thread;
         });
         server.setExecutor(executor);
         registerRoutes(server, auth);
         server.start();
         boundPort = port;
         boundHost = bindHost;
         authRequired = auth;
         lastStartFailure = "";
         String protocol = isHttps ? "https" : "http";
         String finalBindHost = bindHost;
         LOGGER.fine(() -> "Developer dashboard listening on " + protocol + "://" + finalBindHost + ":" + port);
      } catch (Exception ex) {
         boundPort = -1;
         boundHost = "";
         isHttps = false;
         authRequired = false;
         lastStartFailure = ex.getMessage() != null && !ex.getMessage().isBlank()
            ? ex.getClass().getSimpleName() + ": " + ex.getMessage()
            : ex.getClass().getSimpleName();
         LOGGER.log(Level.WARNING, "Failed to start developer dashboard on " + host + ":" + port, ex);
      }
   }

   private static DeveloperDashboardServer.ServerBinding createServer(String host, int port, boolean https) throws Exception {
      try {
         return new DeveloperDashboardServer.ServerBinding(createServerOnce(host, port, https), host);
      } catch (BindException bindException) {
         if (!shouldFallbackToWildcard(host)) {
            throw bindException;
         }

         LOGGER.warning("Dashboard host '" + host + "' is not bindable on this machine, retrying on 0.0.0.0");
         return new DeveloperDashboardServer.ServerBinding(createServerOnce("0.0.0.0", port, https), "0.0.0.0");
      }
   }

   private static HttpServer createServerOnce(String host, int port, boolean https) throws Exception {
      if (https) {
         try {
            return createHttpsServer(host, port);
         } catch (Exception httpsEx) {
            LOGGER.warning("Failed to create HTTPS server, falling back to HTTP: " + httpsEx.getMessage());
            return HttpServer.create(new InetSocketAddress(host, port), 0);
         }
      } else {
         return HttpServer.create(new InetSocketAddress(host, port), 0);
      }
   }

   private static String normalizeBindHost(String host) {
      if (host == null) {
         return "127.0.0.1";
      }

      String normalized = host.trim();
      return normalized.isEmpty() ? "127.0.0.1" : normalized;
   }

   private static boolean shouldFallbackToWildcard(String host) {
      if (host == null) {
         return false;
      }

      String normalized = host.trim().toLowerCase(Locale.ROOT);
      if (!normalized.isEmpty()
         && !normalized.equals("0.0.0.0")
         && !normalized.equals("::")
         && !normalized.equals("127.0.0.1")
         && !normalized.equals("localhost")) {
         try {
            InetAddress address = InetAddress.getByName(host);
            return !address.isAnyLocalAddress() && !address.isLoopbackAddress();
         } catch (UnknownHostException ignored) {
            return true;
         }
      } else {
         return false;
      }
   }

   private static HttpServer createHttpsServer(String host, int port) throws Exception {
      String ksPath = MultithreadingConfig.CONFIG != null ? MultithreadingConfig.CONFIG.developerDashboardKeystorePath : null;
      String ksPass = MultithreadingConfig.CONFIG != null ? MultithreadingConfig.CONFIG.developerDashboardKeystorePassword : null;
      if (ksPath != null && !ksPath.isBlank()) {
         File ksFile = new File(ksPath);
         if (!ksFile.exists()) {
            throw new IOException("Keystore file not found: " + ksPath);
         }

         String lower = ksPath.toLowerCase();
         String type = !lower.endsWith(".p12") && !lower.endsWith(".pfx") ? "JKS" : "PKCS12";
         KeyStore keyStore = KeyStore.getInstance(type);

         try (FileInputStream fis = new FileInputStream(ksFile)) {
            keyStore.load(fis, ksPass != null && !ksPass.isEmpty() ? ksPass.toCharArray() : null);
         }

         LOGGER.info("Loaded keystore from " + ksPath + " (type=" + keyStore.getType() + ")");
         KeyManagerFactory var14 = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
         var14.init(keyStore, ksPass == null ? new char[0] : ksPass.toCharArray());
         SSLContext sslContext = SSLContext.getInstance("TLS");
         sslContext.init(var14.getKeyManagers(), null, new SecureRandom());
         HttpsServer httpsServer = HttpsServer.create(new InetSocketAddress(host, port), 0);
         httpsServer.setHttpsConfigurator(new HttpsConfigurator(sslContext) {
            @Override
            public void configure(HttpsParameters params) {
               try {
                  SSLContext context = this.getSSLContext();
                  params.setSSLParameters(context.getDefaultSSLParameters());
               } catch (Exception ex) {
                  DeveloperDashboardServer.LOGGER.log(Level.WARNING, "Failed to configure HTTPS parameters", ex);
               }
            }
         });
         return httpsServer;
      } else {
         LOGGER.info("No keystore configured for dashboard HTTPS; attempting to generate a development self-signed certificate");
         KeyStore keyStore = KeyStore.getInstance("JKS");
         keyStore.load(null, null);
         throw new IOException("No keystore configured for dashboard HTTPS; please set developerDashboardKeystorePath/Password to enable HTTPS");
      }
   }

   private static void stopInternal() {
      if (server != null) {
         try {
            server.stop(0);
         } catch (Exception ex) {
            LOGGER.log(Level.FINE, "Error while stopping developer dashboard", ex);
         } finally {
            server = null;
            boundPort = -1;
            boundHost = "";
            isHttps = false;
            authRequired = false;
            LOGGER.info("Developer dashboard stopped");
         }
      }

      if (executor != null) {
         executor.shutdownNow();
         executor = null;
      }
   }

   private static void registerRoutes(HttpServer httpServer, boolean auth) {
      httpServer.createContext("/", wrap(auth ? DeveloperDashboardServer::handleAuthCheck : DeveloperDashboardServer::handleIndex));
      httpServer.createContext(
         "/index.html",
         wrap(auth ? DeveloperDashboardServer::handleAuthCheck : exchange -> handleStatic(exchange, "dashboard/index.html", "text/html;charset=UTF-8"))
      );
      httpServer.createContext("/dashboard.js", wrap(exchange -> handleStatic(exchange, "dashboard/dashboard.js", "application/javascript;charset=UTF-8")));
      httpServer.createContext("/dashboard.css", wrap(exchange -> handleStatic(exchange, "dashboard/dashboard.css", "text/css;charset=UTF-8")));
      httpServer.createContext("/logo_white.png", wrap(exchange -> handleStaticBinary(exchange, "dashboard/logo_white.png", "image/png")));
      httpServer.createContext("/dashboard/logo_white.png", wrap(exchange -> handleStaticBinary(exchange, "dashboard/logo_white.png", "image/png")));
      httpServer.createContext("/dashboard-logo.png", wrap(exchange -> handleStaticBinary(exchange, "quantifiedapi.png", "image/png")));
      httpServer.createContext("/favicon.ico", wrap(DeveloperDashboardServer::handleFavicon));
      if (auth) {
         httpServer.createContext("/login", wrap(DeveloperDashboardServer::handleLoginPage));
         httpServer.createContext("/api/auth/login", wrap(DeveloperDashboardServer::handleLogin));
         httpServer.createContext("/api/auth/logout", wrap(DeveloperDashboardServer::handleLogout));
         httpServer.createContext("/setup", wrap(DeveloperDashboardServer::handleSetupPage));
         httpServer.createContext("/api/setup", wrap(DeveloperDashboardServer::handleSetup));
      }

      httpServer.createContext("/api/v1/health", wrap(DeveloperDashboardServer::handleHealth));
      httpServer.createContext(
         "/api/v1/dashboard/state", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleDashboardState)
      );
      httpServer.createContext(
         "/api/v1/dashboard/timeline", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleTimeline)
      );
      httpServer.createContext("/api/v1/dashboard/replay", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleReplay));
      httpServer.createContext(
         "/api/v1/dashboard/toggles", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleToggleUpdate)
      );
      httpServer.createContext(
         "/api/v1/dashboard/history", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleHistoryExport)
      );
      httpServer.createContext(
         "/api/v1/dashboard/export", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleDiagnosticsExport)
      );
      httpServer.createContext("/api/v1/mods", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleModRequest));
      httpServer.createContext(
         "/api/v1/stress/clear-cache", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleStressClear)
      );
      httpServer.createContext(
         "/api/v1/stress/profile", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleStressProfile)
      );
      httpServer.createContext("/api/v1/stress/run", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleStressRun));
      httpServer.createContext(
         "/api/v1/resources", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleResourceOverview)
      );
      httpServer.createContext(
         "/api/v1/resources/flush", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleResourceFlush)
      );
      httpServer.createContext(
         "/api/v1/resources/disk", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleDiskManager)
      );
      httpServer.createContext("/api/v1/mod-metrics", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleModMetrics));
      httpServer.createContext("/api/v1/config", wrap(auth ? DeveloperDashboardServer::handleAuthRequired : DeveloperDashboardServer::handleConfigEndpoint));
   }

   private static HttpHandler wrap(DeveloperDashboardServer.CheckedHandler handler) {
      return exchange -> {
         try {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
               handleOptions(exchange);
               return;
            }

            handler.handle(exchange);
         } catch (Exception ex) {
            LOGGER.log(Level.FINE, "Dashboard handler error", ex);
            sendError(exchange, 500, "Internal server error");
         }
      };
   }

   private static void handleHealth(HttpExchange exchange) {
      sendJson(exchange, jsonObject(Map.of("status", "ok")));
   }

   private static void handleIndex(HttpExchange exchange) {
      if (!isDashboardConfigured()) {
         try {
            sendRedirect(exchange, "/setup");
         } catch (IOException e) {
            LOGGER.log(Level.FINE, "Failed to redirect to setup", e);
            sendError(exchange, 500, "Internal server error");
         }
      } else {
         handleStatic(exchange, "dashboard/index.html", "text/html;charset=UTF-8");
      }
   }

   private static void handleDashboardState(HttpExchange exchange) {
      DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics = DeveloperOverlayManager.diagnosticsView();
      JsonObject payload = buildStatePayload(diagnostics);
      if (LOGGER.isLoggable(Level.FINE)) {
         int queueDepth = diagnostics.snapshot().queueDepth();
         LOGGER.fine("Dashboard state request: queueDepth=" + queueDepth + ", execRate=" + diagnostics.snapshot().schedulerExecRate());
      }

      sendJson(exchange, payload);
   }

   private static void handleTimeline(HttpExchange exchange) {
      DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics = DeveloperOverlayManager.diagnosticsView();
      JsonObject payload = new JsonObject();
      payload.add("timeline", timelineArray(diagnostics.timeline()));
      JsonArray apiArray = new JsonArray();
      DeveloperOverlayManager.apiLogLines().forEach(line -> apiArray.add(line));
      payload.add("apiLogs", apiArray);
      sendJson(exchange, payload);
   }

   private static void handleReplay(HttpExchange exchange) {
      DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics = DeveloperOverlayManager.diagnosticsView();
      JsonObject payload = new JsonObject();
      payload.add("frames", replayArray(diagnostics.replayFrames()));
      sendJson(exchange, payload);
   }

   private static void handleModRequest(HttpExchange exchange) throws IOException {
      String path = exchange.getRequestURI().getPath();
      if ("/api/v1/mods".equals(path)) {
         if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
         } else {
            JsonObject payload = new JsonObject();
            payload.add("mods", describeConnectedMods());
            sendJson(exchange, payload);
         }
      } else if (path == null || !path.startsWith("/api/v1/mods/") || !path.endsWith("/stats")) {
         sendError(exchange, 404, "Not found");
      } else if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         String encodedId = path.substring("/api/v1/mods/".length(), path.length() - "/stats".length());
         String modId = URLDecoder.decode(encodedId, StandardCharsets.UTF_8);
         handleModStats(exchange, modId);
      }
   }

   private static JsonArray describeConnectedMods() {
      JsonArray mods = new JsonArray();
      long now = System.currentTimeMillis();

      for (ConnectedMod mod : QuantifiedAPI.getConnectedMods()) {
         ModStatistics stats = mod.getStatistics();
         JsonObject obj = new JsonObject();
         obj.addProperty("modId", mod.getModId());
         obj.addProperty("origModId", mod.getModId());
         obj.addProperty("displayName", mod.getDisplayName());
         obj.addProperty("version", mod.getVersion());
         if (stats != null) {
            Instant last = stats.getLastActivity();
            long lastValue = last != null ? last.toEpochMilli() : 0L;
            obj.addProperty("lastActivity", lastValue);
            boolean active = last != null && Math.abs(now - lastValue) < 25000L;
            obj.addProperty("active", active);
            obj.addProperty("queueDepth", stats.getCurrentQueueDepth());
            obj.addProperty("tasksCompleted", stats.getTasksCompleted());
         } else {
            obj.addProperty("lastActivity", 0L);
            obj.addProperty("active", false);
            obj.addProperty("queueDepth", 0);
            obj.addProperty("tasksCompleted", 0);
         }

         mods.add(obj);
      }

      return mods;
   }

   private static void handleModStats(HttpExchange exchange, String modId) {
      ModStatistics stats = QuantifiedAPI.getModStatistics(modId);
      if (stats == null) {
         sendError(exchange, 404, "Mod not found");
      } else {
         JsonObject payload = new JsonObject();
         payload.addProperty("modId", stats.getModId());
         payload.addProperty("version", stats.getModVersion());
         payload.addProperty("tasksCompleted", stats.getTasksCompleted());
         payload.addProperty("tasksFailed", stats.getTasksFailed());
         payload.addProperty("totalTasksSubmitted", stats.getTotalTasksSubmitted());
         payload.addProperty("currentQueueDepth", stats.getCurrentQueueDepth());
         payload.addProperty("isThrottled", stats.isThrottled());
         payload.addProperty("throttleFactor", stats.getThrottleFactor());
         payload.addProperty("averageTaskTimeMs", stats.getAverageTaskTime().toMillis());
         payload.addProperty("maxTaskTimeMs", stats.getMaxTaskTime().toMillis());
         payload.addProperty("tasksPerSecond", stats.getTasksPerSecond());
         payload.addProperty("cacheHitRate", stats.getCacheHitRate());
         payload.addProperty("cacheSize", stats.getCacheSize());
         payload.addProperty("cacheMaxSize", stats.getCacheMaxSize());
         payload.addProperty("cacheEvictions", stats.getCacheEvictions());
         payload.addProperty("cacheMemoryUsage", stats.getCacheMemoryUsage());
         payload.addProperty("packetsSent", stats.getPacketsSent());
         payload.addProperty("packetsReceived", stats.getPacketsReceived());
         payload.addProperty("networkErrors", stats.getNetworkErrors());
         payload.addProperty("networkBytesTransferred", stats.getNetworkBytesTransferred());
         payload.addProperty("totalGPUTimeMs", stats.getTotalGPUTime().toMillis());
         payload.addProperty("peakVRAMUsage", stats.getPeakVRAMUsage());
         payload.addProperty("gpuUtilization", stats.getGPUUtilization());
         payload.addProperty("cpuFallbackRate", stats.getCPUFallbackRate());
         payload.addProperty("lastActivity", stats.getLastActivity() != null ? stats.getLastActivity().toEpochMilli() : 0L);
         sendJson(exchange, payload);
      }
   }

   private static void handleHistoryExport(HttpExchange exchange) {
      if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         JsonArray history = new JsonArray();
         synchronized (HISTORY_LOCK) {
            recentSnapshots.forEach(frame -> history.add(frame.deepCopy()));
         }

         JsonObject payload = new JsonObject();
         payload.addProperty("count", history.size());
         payload.add("history", history);
         sendJson(exchange, payload);
      }
   }

   private static void handleDiagnosticsExport(HttpExchange exchange) {
      if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics = DeveloperOverlayManager.diagnosticsView();
         JsonObject payload = new JsonObject();
         payload.addProperty("exportedAt", System.currentTimeMillis());
         payload.add("state", buildStatePayload(diagnostics));
         JsonArray history = new JsonArray();
         synchronized (HISTORY_LOCK) {
            recentSnapshots.forEach(frame -> history.add(frame.deepCopy()));
         }

         payload.add("history", history);
         payload.add("mods", describeConnectedMods());
         sendJson(exchange, payload);
      }
   }

   private static void handleStressClear(HttpExchange exchange) {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         StressTestController.clearStressCache();
         JsonObject payload = new JsonObject();
         payload.addProperty("success", true);
         payload.addProperty("message", "Stress cache cleared");
         sendJson(exchange, payload);
      }
   }

   private static void handleStressProfile(HttpExchange exchange) {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else if (!DeveloperFeatures.isDeveloperModeEnabled()) {
         sendError(exchange, 409, "Developer mode disabled");
      } else {
         try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JsonObject request = parseJsonObject(body);
            String profileKey = request.has("profile") ? request.get("profile").getAsString() : null;
            StressTestController.StressTestProfile profile = StressTestController.StressTestProfile.fromConfigKey(profileKey);
            DeveloperFeatures.setStressTestProfile(profile, true);
            JsonObject payload = new JsonObject();
            payload.addProperty("success", true);
            payload.addProperty("profile", profile.configKey());
            payload.addProperty("message", "Stress profile updated");
            sendJson(exchange, payload);
         } catch (IllegalArgumentException ex) {
            sendError(exchange, 400, "Unknown stress profile");
         } catch (Exception ex) {
            LOGGER.log(Level.FINE, "Failed to update stress profile", ex);
            sendError(exchange, 500, "Failed to update stress profile");
         }
      }
   }

   private static void handleStressRun(HttpExchange exchange) {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else if (!DeveloperFeatures.isDeveloperModeEnabled()) {
         sendError(exchange, 409, "Developer mode disabled");
      } else {
         try {
            if (exchange.getRequestBody() != null) {
               exchange.getRequestBody().readAllBytes();
            }

            StressTestController.runOnce();
            JsonObject payload = new JsonObject();
            payload.addProperty("success", true);
            payload.addProperty("message", "Stress sweep dispatched");
            sendJson(exchange, payload);
         } catch (Exception ex) {
            LOGGER.log(Level.FINE, "Failed to run stress test cycle", ex);
            sendError(exchange, 500, "Failed to run stress test");
         }
      }
   }

   private static void handleResourceOverview(HttpExchange exchange) {
      if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics = DeveloperOverlayManager.diagnosticsView();
         JsonObject payload = buildResourcePayload(diagnostics);
         sendJson(exchange, payload);
      }
   }

   private static void handleModMetrics(HttpExchange exchange) {
      if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         sendJson(exchange, buildModMetricsPayload());
      }
   }

   private static JsonObject buildModMetricsPayload() {
      long now = System.currentTimeMillis();
      long windowMs = 300000L;
      Map<String, DeveloperDashboardServer.ModActivityMetrics> aggregate = new LinkedHashMap<>();
      Map<String, String> displayNames = new HashMap<>();
      Set<String> onlineMods = QuantifiedAPI.getConnectedMods().stream().map(ConnectedMod::getModId).collect(Collectors.toSet());

      for (ConnectedMod mod : QuantifiedAPI.getConnectedMods()) {
         displayNames.put(mod.getModId(), mod.getDisplayName());
         aggregate.computeIfAbsent(mod.getModId(), DeveloperDashboardServer.ModActivityMetrics::new).displayName = mod.getDisplayName();
      }

      TaskKindTelemetry.Snapshot taskSnapshot = TaskKindTelemetry.snapshot(windowMs, 200);
      JsonArray taskArray = new JsonArray();

      for (TaskKindTelemetry.KindStats entry : taskSnapshot.entries()) {
         DeveloperDashboardServer.ModActivityMetrics metrics = aggregate.computeIfAbsent(entry.modId, DeveloperDashboardServer.ModActivityMetrics::new);
         metrics.displayName = displayNames.getOrDefault(entry.modId, metrics.displayName);
         metrics.taskEvents = metrics.taskEvents + entry.count;
         metrics.batchCount = metrics.batchCount + entry.batchCount;
         metrics.batchTotal = metrics.batchTotal + entry.batchTotal;
         metrics.batchMax = Math.max(metrics.batchMax, entry.batchMax);
         metrics.lastSeenMs = Math.max(metrics.lastSeenMs, entry.lastSeenMs);
         String route = entry.route == null ? "" : entry.route;
         if ("GPU Accel".equalsIgnoreCase(route)) {
            metrics.gpuEvents = metrics.gpuEvents + entry.count;
         } else if ("Parallel".equalsIgnoreCase(route)) {
            metrics.parallelEvents = metrics.parallelEvents + entry.count;
         } else if ("Multithreading".equalsIgnoreCase(route)) {
            metrics.multithreadingEvents = metrics.multithreadingEvents + entry.count;
         } else {
            metrics.otherEvents = metrics.otherEvents + entry.count;
         }

         JsonObject task = new JsonObject();
         task.addProperty("modId", entry.modId);
         task.addProperty("displayName", displayNames.getOrDefault(entry.modId, entry.modId));
         task.addProperty("taskName", entry.taskName);
         task.addProperty("route", route);
         task.addProperty("count", entry.count);
         task.addProperty("lastSeenMs", entry.lastSeenMs);
         task.addProperty("batchCount", entry.batchCount);
         task.addProperty("batchTotal", entry.batchTotal);
         task.addProperty("batchMax", entry.batchMax);
         task.addProperty("batchAvg", entry.batchCount > 0L ? (double)entry.batchTotal / entry.batchCount : 0.0);
         taskArray.add(task);
      }

      CacheManager.DetailedInventory inventory = CacheManager.detailedInventory();
      inventory.caches().forEach((name, detail) -> {
         String modId = extractMetricModId(name);
         DeveloperDashboardServer.ModActivityMetrics metricsx = aggregate.computeIfAbsent(modId, DeveloperDashboardServer.ModActivityMetrics::new);
         metricsx.displayName = displayNames.getOrDefault(modId, metricsx.displayName);
         metricsx.cacheEntries = metricsx.cacheEntries + Math.max(0L, detail.entries());
         ThreadSafeCache.CacheStats stats = detail.stats();
         if (stats != null) {
            metricsx.cacheHits = metricsx.cacheHits + Math.max(0L, stats.hitCount());
            metricsx.cacheMisses = metricsx.cacheMisses + Math.max(0L, stats.missCount());
            metricsx.cacheEvictions = metricsx.cacheEvictions + Math.max(0L, stats.evictionCount());
         }
      });
      Map<String, Long> diskUsage = DiskCacheManager.listCacheFiles()
         .stream()
         .collect(Collectors.groupingBy(DiskCacheManager.CacheFileDescriptor::modId, Collectors.summingLong(DiskCacheManager.CacheFileDescriptor::sizeBytes)));

      for (Entry<String, Long> entry : diskUsage.entrySet()) {
         DeveloperDashboardServer.ModActivityMetrics metrics = aggregate.computeIfAbsent(entry.getKey(), DeveloperDashboardServer.ModActivityMetrics::new);
         metrics.displayName = displayNames.getOrDefault(entry.getKey(), metrics.displayName);
         metrics.diskBytes = Math.max(0L, entry.getValue());
      }

      Map<String, ModStatistics> modStats = QuantifiedAPI.getAllModStatistics();

      for (Entry<String, ModStatistics> entry : modStats.entrySet()) {
         String modId = entry.getKey();
         DeveloperDashboardServer.ModActivityMetrics metrics = aggregate.computeIfAbsent(modId, DeveloperDashboardServer.ModActivityMetrics::new);
         metrics.displayName = displayNames.getOrDefault(modId, modId);
         ModStatistics stats = entry.getValue();
         metrics.queueDepth = Math.max(metrics.queueDepth, stats.getCurrentQueueDepth());
         metrics.tasksPerSecond = Math.max(metrics.tasksPerSecond, stats.getTasksPerSecond());
         metrics.ramBytes = Math.max(metrics.ramBytes, Math.max(stats.getCacheMemoryUsage(), stats.getCacheSize() * 512L));
         metrics.peakVramBytes = Math.max(metrics.peakVramBytes, stats.getPeakVRAMUsage());
         Instant last = stats.getLastActivity();
         if (last != null) {
            metrics.lastSeenMs = Math.max(metrics.lastSeenMs, last.toEpochMilli());
         }
      }

      List<DeveloperDashboardServer.ModActivityMetrics> mods = new ArrayList<>(aggregate.values());
      mods.sort(
         Comparator.comparingLong(DeveloperDashboardServer.ModActivityMetrics::activityScore)
            .reversed()
            .thenComparing(metricsx -> metricsx.modId, String.CASE_INSENSITIVE_ORDER)
      );
      JsonArray modArray = new JsonArray();
      long totalTaskEvents = 0L;
      long totalCacheRequests = 0L;
      long totalGpuEvents = 0L;

      for (DeveloperDashboardServer.ModActivityMetrics metrics : mods) {
         long cacheRequests = metrics.cacheHits + metrics.cacheMisses;
         totalTaskEvents += metrics.taskEvents;
         totalCacheRequests += cacheRequests;
         totalGpuEvents += metrics.gpuEvents;
         JsonObject mod = new JsonObject();
         mod.addProperty("modId", metrics.modId);
         mod.addProperty("displayName", metrics.displayName != null && !metrics.displayName.isBlank() ? metrics.displayName : metrics.modId);
         mod.addProperty("online", onlineMods.contains(metrics.modId));
         mod.addProperty("active", metrics.lastSeenMs > 0L && Math.abs(now - metrics.lastSeenMs) < 25000L);
         mod.addProperty("lastSeenMs", metrics.lastSeenMs);
         mod.addProperty("taskEvents", metrics.taskEvents);
         mod.addProperty("gpuEvents", metrics.gpuEvents);
         mod.addProperty("parallelEvents", metrics.parallelEvents);
         mod.addProperty("multithreadingEvents", metrics.multithreadingEvents);
         mod.addProperty("otherEvents", metrics.otherEvents);
         mod.addProperty("batchCount", metrics.batchCount);
         mod.addProperty("batchTotal", metrics.batchTotal);
         mod.addProperty("batchAvg", metrics.batchCount > 0L ? (double)metrics.batchTotal / metrics.batchCount : 0.0);
         mod.addProperty("batchMax", metrics.batchMax);
         mod.addProperty("cacheRequests", cacheRequests);
         mod.addProperty("cacheHits", metrics.cacheHits);
         mod.addProperty("cacheMisses", metrics.cacheMisses);
         mod.addProperty("cacheHitRate", cacheRequests > 0L ? (double)metrics.cacheHits / cacheRequests : 0.0);
         mod.addProperty("cacheEntries", metrics.cacheEntries);
         mod.addProperty("cacheEvictions", metrics.cacheEvictions);
         mod.addProperty("diskBytes", metrics.diskBytes);
         mod.addProperty("ramBytes", metrics.ramBytes);
         mod.addProperty("peakVramBytes", metrics.peakVramBytes);
         mod.addProperty("queueDepth", metrics.queueDepth);
         mod.addProperty("tasksPerSecond", metrics.tasksPerSecond);
         modArray.add(mod);
      }

      JsonObject summary = new JsonObject();
      summary.addProperty("modsTracked", mods.size());
      summary.addProperty("taskEvents", totalTaskEvents);
      summary.addProperty("gpuEvents", totalGpuEvents);
      summary.addProperty("cacheRequests", totalCacheRequests);
      summary.addProperty("gpuShare", totalTaskEvents > 0L ? (double)totalGpuEvents / totalTaskEvents : 0.0);
      JsonObject payload = new JsonObject();
      payload.addProperty("generatedAt", now);
      payload.addProperty("windowMs", taskSnapshot.windowMs());
      payload.add("summary", summary);
      payload.add("mods", modArray);
      payload.add("tasks", taskArray);
      return payload;
   }

   private static String extractMetricModId(String cacheName) {
      if (cacheName != null && !cacheName.isBlank()) {
         int dot = cacheName.indexOf(46);
         if (dot <= 0) {
            return "quantified";
         }

         String modId = cacheName.substring(0, dot).trim();
         return !modId.isEmpty() && !"unknown".equalsIgnoreCase(modId) ? modId : "quantified";
      } else {
         return "quantified";
      }
   }

   private static JsonObject buildResourcePayload(DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics) {
      JsonObject payload = new JsonObject();
      payload.addProperty("generatedAt", System.currentTimeMillis());
      payload.addProperty("queueWarningThreshold", ParallelConfig.queueLimit());
      CacheManager.CacheUsage usage = CacheManager.cacheUsageSnapshot();
      JsonObject summary = new JsonObject();
      summary.addProperty("queueDepth", diagnostics.snapshot().queueDepth());
      summary.addProperty("parallelActiveSlices", diagnostics.snapshot().parallelActiveSlices());
      summary.addProperty("totalWork", diagnostics.snapshot().totalWork());
      summary.addProperty("cacheEntryCount", usage.entryCount());
      summary.addProperty("cacheRamBytes", usage.heapBytes());
      summary.addProperty("cacheDiskBytes", usage.diskBytes());
      long vramTelemetryBytes = Math.max(0L, diagnostics.snapshot().gpuVramUsedBytes());
      long vramCacheBytes = Math.max(0L, OpenCLManager.cacheVramUsageBytes());
      long vramTaskBytes = Math.max(0L, OpenCLManager.activeTaskVramBytes()) + Math.max(0L, VulkanExecutionSupport.activeTaskVramBytes());
      long vramContextBytes = Math.max(0L, vramTelemetryBytes - vramCacheBytes - vramTaskBytes);
      long vramEffectiveBytes = Math.max(vramTelemetryBytes, vramCacheBytes + vramTaskBytes);
      summary.addProperty("vramUsedBytes", vramEffectiveBytes);
      summary.addProperty("vramContextBytes", Math.max(0L, vramContextBytes));
      summary.addProperty("vramBudgetBytes", Math.max(0L, diagnostics.snapshot().gpuVramBudgetBytes()));
      summary.add("vulkanResidency", buildVulkanResidencyPayload());
      payload.add("summary", summary);
      List<DiskCacheManager.CacheFileDescriptor> diskFiles = DiskCacheManager.listCacheFiles();
      Map<String, Long> diskUsage = diskFiles.stream()
         .collect(Collectors.groupingBy(DiskCacheManager.CacheFileDescriptor::modId, Collectors.summingLong(DiskCacheManager.CacheFileDescriptor::sizeBytes)));
      Set<String> onlineMods = QuantifiedAPI.getConnectedMods().stream().map(ConnectedMod::getModId).collect(Collectors.toSet());
      Map<String, String> displayNames = new HashMap<>();

      for (ConnectedMod mod : QuantifiedAPI.getConnectedMods()) {
         displayNames.put(mod.getModId(), mod.getDisplayName());
      }

      JsonArray diskArray = new JsonArray();

      for (DiskCacheManager.CacheFileDescriptor descriptor : diskFiles) {
         JsonObject file = new JsonObject();
         file.addProperty("modId", descriptor.modId());
         file.addProperty("file", descriptor.fileName());
         file.addProperty("sizeBytes", descriptor.sizeBytes());
         file.addProperty("lastModified", descriptor.lastModifiedMillis());
         file.addProperty("modOnline", onlineMods.contains(descriptor.modId()));
         diskArray.add(file);
      }

      payload.add("diskFiles", diskArray);
      CacheManager.DetailedInventory inventory = CacheManager.detailedInventory();
      JsonArray cacheArray = new JsonArray();
      inventory.caches().forEach((name, detail) -> {
         JsonObject cache = new JsonObject();
         cache.addProperty("name", name);
         cache.addProperty("entries", detail.entries());
         ThreadSafeCache.CacheStats statsx = detail.stats();
         if (statsx != null) {
            cache.addProperty("hitRate", statsx.hitRate());
            cache.addProperty("hitCount", statsx.hitCount());
            cache.addProperty("missCount", statsx.missCount());
            cache.addProperty("evictions", statsx.evictionCount());
         }

         cacheArray.add(cache);
      });
      payload.add("caches", cacheArray);
      TaskKindTelemetry.Snapshot taskSnapshot = TaskKindTelemetry.snapshot();
      JsonArray taskKinds = new JsonArray();

      for (TaskKindTelemetry.KindStats entry : taskSnapshot.entries()) {
         JsonObject task = new JsonObject();
         task.addProperty("modId", entry.modId);
         task.addProperty("taskName", entry.taskName);
         task.addProperty("route", entry.route);
         task.addProperty("count", entry.count);
         task.addProperty("lastSeenMs", entry.lastSeenMs);
         task.addProperty("batchCount", entry.batchCount);
         double batchAvg = entry.batchCount > 0L ? (double)entry.batchTotal / entry.batchCount : 0.0;
         task.addProperty("batchAvg", batchAvg);
         task.addProperty("batchMax", entry.batchMax);
         taskKinds.add(task);
      }

      JsonObject taskKindsPayload = new JsonObject();
      taskKindsPayload.addProperty("windowMs", taskSnapshot.windowMs());
      taskKindsPayload.add("entries", taskKinds);
      payload.add("taskKinds", taskKindsPayload);
      Map<String, ModStatistics> modStats = QuantifiedAPI.getAllModStatistics();
      JsonArray modsArray = new JsonArray();
      long now = System.currentTimeMillis();

      for (Entry<String, ModStatistics> entry : modStats.entrySet()) {
         String modId = entry.getKey();
         ModStatistics stats = entry.getValue();
         JsonObject modJson = new JsonObject();
         modJson.addProperty("modId", modId);
         modJson.addProperty("displayName", displayNames.getOrDefault(modId, modId));
         modJson.addProperty("queueDepth", stats.getCurrentQueueDepth());
         modJson.addProperty("tasksPerSecond", stats.getTasksPerSecond());
         modJson.addProperty("throttled", stats.isThrottled());
         long ramBytes = Math.max(stats.getCacheMemoryUsage(), stats.getCacheSize() * 512L);
         modJson.addProperty("ramBytes", ramBytes);
         modJson.addProperty("cacheEntries", stats.getCacheSize());
         modJson.addProperty("diskBytes", diskUsage.getOrDefault(modId, 0L));
         modJson.addProperty("peakVramBytes", stats.getPeakVRAMUsage());
         Instant last = stats.getLastActivity();
         long lastActivity = last != null ? last.toEpochMilli() : 0L;
         modJson.addProperty("lastActivity", lastActivity);
         modJson.addProperty("online", onlineMods.contains(modId));
         modJson.addProperty("active", last != null && Math.abs(now - lastActivity) < 25000L);
         modsArray.add(modJson);
      }

      payload.add("mods", modsArray);
      return payload;
   }

   private static void handleResourceFlush(HttpExchange exchange) throws IOException {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
         JsonObject request = parseJsonObject(body);
         String target = request.has("target") ? request.get("target").getAsString() : "";
         JsonObject response = new JsonObject();
         switch (target.toLowerCase()) {
            case "ram":
               CacheManager.clearAllCaches();
               StressTestController.clearStressCache();
               response.addProperty("message", "Cleared RAM caches");
               break;
            case "vram":
               try {
                  OpenCLTaskManager.handleVramSaturation("Manual dashboard flush");
                  VulkanExecutionSupport.trimInProcessResources("manual-dashboard-flush", true);
                  response.addProperty("message", "VRAM flush requested");
                  break;
               } catch (Throwable t) {
                  LOGGER.log(Level.FINE, "VRAM flush failed", t);
                  sendError(exchange, 500, "Failed to flush VRAM: " + t.getMessage());
                  return;
               }
            default:
               sendError(exchange, 400, "Unknown resource target");
               return;
         }

         response.addProperty("success", true);
         sendJson(exchange, response);
      }
   }

   private static void handleDiskManager(HttpExchange exchange) throws IOException {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
         JsonObject request = parseJsonObject(body);
         int deleted = 0;
         if (request.has("delete") && request.get("delete").isJsonArray()) {
            for (JsonElement element : request.getAsJsonArray("delete")) {
               if (element.isJsonObject()) {
                  JsonObject entry = element.getAsJsonObject();
                  String modId = entry.has("modId") ? entry.get("modId").getAsString() : null;
                  String file = entry.has("file") ? entry.get("file").getAsString() : null;
                  if (modId != null && file != null && DiskCacheManager.deleteCacheFile(modId, file)) {
                     deleted++;
                  }
               }
            }
         }

         if (request.has("purgeMod")) {
            String modId = request.get("purgeMod").getAsString();
            if (DiskCacheManager.deleteMod(modId)) {
               deleted++;
            }
         }

         if (request.has("clearAll") && request.get("clearAll").getAsBoolean()) {
            DiskCacheManager.clearAll();
         }

         JsonObject response = new JsonObject();
         response.addProperty("success", true);
         response.addProperty("deleted", deleted);
         sendJson(exchange, response);
      }
   }

   private static void handleConfigEndpoint(HttpExchange exchange) throws IOException {
      String method = exchange.getRequestMethod();
      if ("GET".equalsIgnoreCase(method)) {
         sendJson(exchange, buildConfigResponse());
      } else if ("POST".equalsIgnoreCase(method)) {
         String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
         JsonObject request = parseJsonObject(body);

         try {
            applyConfigUpdates(request);
         } catch (IllegalArgumentException ex) {
            sendError(exchange, 400, ex.getMessage());
            return;
         }

         JsonObject payload = new JsonObject();
         payload.addProperty("success", true);
         sendJson(exchange, payload);
      } else {
         sendError(exchange, 405, "Method not allowed");
      }
   }

   private static JsonObject buildConfigResponse() {
      MultithreadingConfig.ConfigLayout layout = MultithreadingConfig.configLayout();
      JsonArray groups = new JsonArray();
      MultithreadingConfig.Config config = MultithreadingConfig.CONFIG;
      if (config == null) {
         JsonObject placeholder = new JsonObject();
         placeholder.addProperty("error", "Config not loaded");
         return placeholder;
      }

      JsonArray openclDeviceOptions = buildOpenClDeviceOptions();
      JsonArray vulkanDeviceOptions = buildVulkanDeviceOptions();
      JsonArray gpuBackendOptions = buildGpuBackendOptions();
      Map<String, Object> values = new LinkedHashMap<>();

      for (Field field : MultithreadingConfig.Config.class.getFields()) {
         try {
            values.put(field.getName(), field.get(config));
         } catch (IllegalAccessException var12) {
         }
      }

      layout.groups().forEach((groupName, keys) -> {
         JsonObject group = new JsonObject();
         group.addProperty("name", groupName);
         JsonArray fields = new JsonArray();

         for (String key : keys) {
            if (values.containsKey(key)) {
               Object value = values.get(key);
               JsonObject fieldx = new JsonObject();
               fieldx.addProperty("key", key);
               fieldx.addProperty("label", layout.displayNames().getOrDefault(key, key));
               fieldx.addProperty("type", describeConfigType(value));
               fieldx.addProperty("comment", layout.comments().getOrDefault(key, ""));
               fieldx.add("value", GSON.toJsonTree(value));
               switch (key) {
                  case "preferredGpuBackend":
                     fieldx.addProperty("type", "select");
                     fieldx.add("options", gpuBackendOptions);
                     break;
                  case "vulkanDeviceId":
                     fieldx.addProperty("type", "select");
                     fieldx.add("options", vulkanDeviceOptions);
                     break;
                  case "openclDeviceId":
                     fieldx.addProperty("type", "select");
                     fieldx.add("options", openclDeviceOptions);
               }

               fields.add(fieldx);
            }
         }

         group.add("fields", fields);
         groups.add(group);
      });
      JsonObject response = new JsonObject();
      response.add("groups", groups);
      response.addProperty("updatedAt", System.currentTimeMillis());
      return response;
   }

   private static String describeConfigType(Object value) {
      if (value == null) {
         return "string";
      } else {
         Class<?> type = value.getClass();
         if (type == Boolean.class || type == boolean.class) {
            return "boolean";
         } else if (Number.class.isAssignableFrom(type) || type.isPrimitive()) {
            return "number";
         } else {
            return value instanceof List ? "list" : "string";
         }
      }
   }

   private static JsonArray buildOpenClDeviceOptions() {
      JsonArray options = new JsonArray();
      JsonObject auto = new JsonObject();
      auto.addProperty("value", "auto");
      auto.addProperty("label", "Auto (fastest)");
      options.add(auto);

      for (GPUDetector.OpenCLDeviceInfo device : GPUDetector.listDevices()) {
         JsonObject option = new JsonObject();
         option.addProperty("value", device.id());
         option.addProperty("label", formatOpenClDeviceLabel(device));
         options.add(option);
      }

      return options;
   }

   private static JsonArray buildVulkanDeviceOptions() {
      JsonArray options = new JsonArray();
      JsonObject auto = new JsonObject();
      auto.addProperty("value", "auto");
      auto.addProperty("label", VulkanRuntime.hasBindings() ? "Auto (best Vulkan device)" : "Unavailable (Vulkan runtime missing)");
      options.add(auto);
      if (!VulkanRuntime.hasBindings()) {
         return options;
      }

      for (Object device : VulkanExecutionSupport.listInProcessDevices()) {
         JsonObject option = new JsonObject();
         option.addProperty("value", invokeVulkanDeviceString(device, "id", "unknown"));
         option.addProperty("label", formatVulkanDeviceLabel(device));
         options.add(option);
      }

      return options;
   }

   private static JsonArray buildGpuBackendOptions() {
      JsonArray options = new JsonArray();
      options.add(selectOption(GpuBackendPreference.VULKAN_PREFERRED.name(), GpuBackendPreference.VULKAN_PREFERRED.displayLabel()));
      options.add(selectOption(GpuBackendPreference.OPENCL_PREFERRED.name(), GpuBackendPreference.OPENCL_PREFERRED.displayLabel()));
      options.add(selectOption(GpuBackendPreference.VULKAN_REQUIRED.name(), GpuBackendPreference.VULKAN_REQUIRED.displayLabel()));
      options.add(selectOption(GpuBackendPreference.OPENCL_REQUIRED.name(), GpuBackendPreference.OPENCL_REQUIRED.displayLabel()));
      options.add(selectOption(GpuBackendPreference.CPU_ONLY.name(), GpuBackendPreference.CPU_ONLY.displayLabel()));
      return options;
   }

   private static String formatOpenClDeviceLabel(GPUDetector.OpenCLDeviceInfo device) {
      String type = device.type() != null ? device.type().name().toLowerCase(Locale.ROOT) : "gpu";
      String vram = device.vramBytes() > 0L ? formatBytes(device.vramBytes()) : "unknown VRAM";
      return device.name() + " (" + device.vendor() + " / " + type + " / " + vram + " / CU " + device.computeUnits() + ")";
   }

   private static String formatVulkanDeviceLabel(Object device) {
      int deviceType = invokeVulkanDeviceInt(device, "deviceType", 0);

      String type = switch (deviceType) {
         case 1 -> "integrated gpu";
         case 2 -> "discrete gpu";
         case 3 -> "virtual gpu";
         case 4 -> "cpu";
         default -> "gpu";
      };
      long localMemoryBytes = invokeVulkanDeviceLong(device, "localMemoryBytes", 0L);
      String vram = localMemoryBytes > 0L ? formatBytes(localMemoryBytes) : "unknown VRAM";
      String suffix = invokeVulkanDeviceBoolean(device, "softwareAdapter", false) ? " / software" : "";
      return invokeVulkanDeviceString(device, "name", "unknown")
         + " ("
         + invokeVulkanDeviceString(device, "vendor", "unknown")
         + " / "
         + type
         + " / "
         + vram
         + suffix
         + ")";
   }

   private static String invokeVulkanDeviceString(Object device, String methodName, String fallback) {
      return invokeVulkanDeviceMethod(device, methodName) instanceof String string ? string : fallback;
   }

   private static JsonObject buildVulkanResidencyPayload() {
      Map<?, ?> residency = VulkanExecutionSupport.residencySnapshot();
      JsonObject payload = new JsonObject();
      payload.addProperty("available", !residency.isEmpty());
      if (residency.isEmpty()) {
         return payload;
      }

      payload.addProperty("reservedBytes", mapLong(residency, "reservedBytes"));
      payload.addProperty("localMemoryBytes", mapLong(residency, "localMemoryBytes"));
      payload.addProperty("softLimitBytes", mapLong(residency, "softLimitBytes"));
      payload.addProperty("hardLimitBytes", mapLong(residency, "hardLimitBytes"));
      payload.addProperty("slabCount", mapLong(residency, "slabCount"));
      payload.addProperty("workspacePoolCount", mapLong(residency, "workspacePoolCount"));
      payload.addProperty("workspacePoolBytes", mapLong(residency, "workspacePoolBytes"));
      payload.addProperty("cooldownActive", mapBoolean(residency, "cooldownActive"));
      payload.addProperty("cooldownRemainingMs", mapLong(residency, "cooldownRemainingMs"));
      payload.addProperty("trimEvents", mapLong(residency, "trimEvents"));
      payload.addProperty("trimmedBytes", mapLong(residency, "trimmedBytes"));
      payload.addProperty("trimmedWorkspacePools", mapLong(residency, "trimmedWorkspacePools"));
      payload.addProperty("trimmedWorkspaceBytes", mapLong(residency, "trimmedWorkspaceBytes"));
      payload.addProperty("trimmedSlabs", mapLong(residency, "trimmedSlabs"));
      payload.addProperty("trimmedSlabBytes", mapLong(residency, "trimmedSlabBytes"));
      payload.addProperty("pressureCooldowns", mapLong(residency, "pressureCooldowns"));
      payload.addProperty("pressureCooldownHits", mapLong(residency, "pressureCooldownHits"));
      payload.addProperty("pressureRejects", mapLong(residency, "pressureRejects"));
      return payload;
   }

   private static long mapLong(Map<?, ?> values, String key) {
      return values.get(key) instanceof Number number ? number.longValue() : 0L;
   }

   private static boolean mapBoolean(Map<?, ?> values, String key) {
      return values.get(key) instanceof Boolean bool && bool;
   }

   private static int invokeVulkanDeviceInt(Object device, String methodName, int fallback) {
      return invokeVulkanDeviceMethod(device, methodName) instanceof Number number ? number.intValue() : fallback;
   }

   private static long invokeVulkanDeviceLong(Object device, String methodName, long fallback) {
      return invokeVulkanDeviceMethod(device, methodName) instanceof Number number ? number.longValue() : fallback;
   }

   private static boolean invokeVulkanDeviceBoolean(Object device, String methodName, boolean fallback) {
      return invokeVulkanDeviceMethod(device, methodName) instanceof Boolean bool ? bool : fallback;
   }

   private static Object invokeVulkanDeviceMethod(Object device, String methodName) {
      if (device == null) {
         return null;
      }

      try {
         return device.getClass().getMethod(methodName).invoke(device);
      } catch (ReflectiveOperationException | LinkageError ignored) {
         return null;
      }
   }

   private static JsonObject selectOption(String value, String label) {
      JsonObject option = new JsonObject();
      option.addProperty("value", value);
      option.addProperty("label", label);
      return option;
   }

   private static void applyConfigUpdates(JsonObject request) {
      if (request != null && !request.entrySet().isEmpty()) {
         Map<String, JsonElement> updates = new LinkedHashMap<>();
         if (request.has("entries") && request.get("entries").isJsonArray()) {
            for (JsonElement element : request.getAsJsonArray("entries")) {
               if (element.isJsonObject()) {
                  JsonObject obj = element.getAsJsonObject();
                  if (obj.has("key") && obj.has("value")) {
                     updates.put(obj.get("key").getAsString(), obj.get("value"));
                  }
               }
            }
         } else {
            request.entrySet().forEach(entryx -> updates.put((String)entryx.getKey(), (JsonElement)entryx.getValue()));
         }

         if (updates.isEmpty()) {
            throw new IllegalArgumentException("No config entries provided");
         }

         try {
            synchronized (MultithreadingConfig.class) {
               String previousVulkanDeviceId = MultithreadingConfig.CONFIG != null ? MultithreadingConfig.CONFIG.vulkanDeviceId : null;
               String previousOpenclDeviceId = MultithreadingConfig.CONFIG != null ? MultithreadingConfig.CONFIG.openclDeviceId : null;
               String previousGpuPreference = MultithreadingConfig.CONFIG != null ? MultithreadingConfig.CONFIG.preferredGpuBackend : null;
               String updatedVulkanDeviceId = previousVulkanDeviceId;
               String updatedOpenclDeviceId = previousOpenclDeviceId;
               String updatedGpuPreference = previousGpuPreference;
               boolean vulkanDeviceChanged = false;
               boolean openclDeviceChanged = false;
               boolean gpuPreferenceChanged = false;
               boolean gpuAccelerationChanged = false;

               for (Entry<String, JsonElement> entry : updates.entrySet()) {
                  String key = entry.getKey();
                  Field field = MultithreadingConfig.Config.class.getField(key);
                  Object coerced = coerceConfigValue(field.getType(), entry.getValue());
                  field.set(MultithreadingConfig.CONFIG, coerced);
                  if ("vulkanDeviceId".equals(key)) {
                     updatedVulkanDeviceId = coerced != null ? coerced.toString() : null;
                     vulkanDeviceChanged = !Objects.equals(previousVulkanDeviceId, updatedVulkanDeviceId);
                  }

                  if ("openclDeviceId".equals(key)) {
                     updatedOpenclDeviceId = coerced != null ? coerced.toString() : null;
                     openclDeviceChanged = !Objects.equals(previousOpenclDeviceId, updatedOpenclDeviceId);
                  }

                  if ("preferredGpuBackend".equals(key)) {
                     updatedGpuPreference = coerced != null ? coerced.toString() : null;
                     gpuPreferenceChanged = !Objects.equals(previousGpuPreference, updatedGpuPreference);
                  }

                  if ("enableGpuAcceleration".equals(key)) {
                     gpuAccelerationChanged = true;
                  }
               }

               MultithreadingConfig.writePrettyJsonConfig(MultithreadingConfig.CONFIG);
               boolean gpuEnabledNow = MultithreadingConfig.isGpuAccelerationEnabled();
               if (!gpuEnabledNow) {
                  VulkanProbeScheduler.reset();
                  AsyncProbeScheduler.reset();
                  OpenCLManager.shutdown();
                  VulkanExecutionSupport.shutdownInProcess();
                  DeveloperOverlayManager.recordApiLog("[Quantified] GPU acceleration disabled from config");
               } else {
                  if (vulkanDeviceChanged && VulkanRuntime.hasBindings()) {
                     VulkanExecutionSupport.setPreferredInProcessDevice(normalizeAutoDeviceValue(updatedVulkanDeviceId));
                  }

                  if (openclDeviceChanged) {
                     OpenCLManager.switchDevice(updatedOpenclDeviceId);
                  }

                  if ((gpuAccelerationChanged || gpuPreferenceChanged || vulkanDeviceChanged) && VulkanRuntime.hasBindings()) {
                     VulkanProbeScheduler.triggerProbe("dashboard-config");
                  }

                  if ((gpuAccelerationChanged || gpuPreferenceChanged || vulkanDeviceChanged)
                     && VulkanRuntime.hasBindings()
                     && shouldWarmupVulkanAfterConfig(updatedGpuPreference)) {
                     VulkanExecutionSupport.warmupInProcessAsync("dashboard-config");
                  }

                  if (gpuAccelerationChanged || gpuPreferenceChanged || openclDeviceChanged) {
                     AsyncProbeScheduler.triggerProbe("dashboard-config");
                  }
               }
            }
         } catch (ReflectiveOperationException ex) {
            throw new IllegalArgumentException("Invalid config key provided", ex);
         }
      } else {
         throw new IllegalArgumentException("No config entries provided");
      }
   }

   private static String normalizeAutoDeviceValue(String deviceId) {
      if (deviceId != null && !deviceId.isBlank()) {
         return "auto".equalsIgnoreCase(deviceId.trim()) ? null : deviceId;
      } else {
         return null;
      }
   }

   private static boolean shouldWarmupVulkanAfterConfig(String gpuPreference) {
      if (gpuPreference != null && !gpuPreference.isBlank()) {
         try {
            GpuBackendPreference preference = GpuBackendPreference.valueOf(gpuPreference.trim());
            return preference == GpuBackendPreference.VULKAN_PREFERRED || preference == GpuBackendPreference.VULKAN_REQUIRED;
         } catch (IllegalArgumentException ignored) {
            return true;
         }
      } else {
         return true;
      }
   }

   private static Object coerceConfigValue(Class<?> type, JsonElement value) {
      if (value == null || value.isJsonNull()) {
         return null;
      }

      if (type == boolean.class || type == Boolean.class) {
         return value.getAsBoolean();
      }

      if (type == int.class || type == Integer.class) {
         return value.getAsInt();
      }

      if (type == long.class || type == Long.class) {
         return value.getAsLong();
      }

      if (type == double.class || type == Double.class) {
         return value.getAsDouble();
      }

      if (type == String.class) {
         return value.getAsString();
      }

      if (!List.class.isAssignableFrom(type)) {
         return GSON.fromJson(value, type);
      }

      List<String> list = new ArrayList<>();
      if (value.isJsonArray()) {
         for (JsonElement item : value.getAsJsonArray()) {
            if (!item.isJsonNull()) {
               list.add(item.getAsString());
            }
         }
      } else if (value.isJsonPrimitive()) {
         list.add(value.getAsString());
      }

      return list;
   }

   private static void handleToggleUpdate(HttpExchange exchange) throws IOException {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

         try {
            JsonObject request = parseJsonObject(body);
            if (request.has("developerMode")) {
               boolean developerMode = request.get("developerMode").getAsBoolean();
               DeveloperFeatures.setDeveloperMode(developerMode, true);
            }

            if (request.has("dashboardEnabled")) {
               boolean dashboard = request.get("dashboardEnabled").getAsBoolean();
               DeveloperFeatures.setDashboardEnabled(dashboard, true);
            }

            if (request.has("timelineEnabled")) {
               boolean timeline = request.get("timelineEnabled").getAsBoolean();
               DeveloperFeatures.setTimelineEnabled(timeline, true);
            }

            if (request.has("replayEnabled")) {
               boolean replay = request.get("replayEnabled").getAsBoolean();
               DeveloperFeatures.setReplayEnabled(replay, true);
            }

            if (request.has("stressTestEnabled")) {
               boolean stress = request.get("stressTestEnabled").getAsBoolean();
               DeveloperFeatures.setStressTestEnabled(stress, true);
            }

            if (request.has("modSpotlightEnabled")) {
               boolean spotlight = request.get("modSpotlightEnabled").getAsBoolean();
               DeveloperFeatures.setModSpotlightEnabled(spotlight, true);
            }

            JsonObject response = new JsonObject();
            response.addProperty("success", true);
            response.addProperty("message", "Toggles updated");
            sendJson(exchange, response);
         } catch (Exception e) {
            sendError(exchange, 400, "Invalid request");
         }
      }
   }

   private static void handleStatic(HttpExchange exchange, String resourcePath, String contentType) {
      try {
         String body = readResource(resourcePath);
         if (body == null) {
            sendBytes(exchange, 404, "text/plain;charset=UTF-8", "Not Found".getBytes(StandardCharsets.UTF_8));
            return;
         }

         Headers headers = exchange.getResponseHeaders();
         headers.set("Cache-Control", "no-cache, no-store, must-revalidate");
         sendBytes(exchange, 200, contentType, body.getBytes(StandardCharsets.UTF_8));
      } catch (IOException ioException) {
         LOGGER.log(Level.FINE, "Failed to serve static asset " + resourcePath, ioException);
         sendError(exchange, 500, "Internal server error");
      }
   }

   private static void handleStaticBinary(HttpExchange exchange, String resourcePath, String contentType) {
      try {
         byte[] data = readBinaryResource(resourcePath);
         if (data == null) {
            sendBytes(exchange, 404, "text/plain;charset=UTF-8", "Not Found".getBytes(StandardCharsets.UTF_8));
            return;
         }

         Headers headers = exchange.getResponseHeaders();
         headers.set("Cache-Control", "no-cache, no-store, must-revalidate");
         sendBytes(exchange, 200, contentType, data);
      } catch (IOException ioException) {
         LOGGER.log(Level.FINE, "Failed to serve static asset " + resourcePath, ioException);
         sendError(exchange, 500, "Internal server error");
      }
   }

   private static void handleFavicon(HttpExchange exchange) {
      handleStaticBinary(exchange, "quantifiedapi.png", "image/png");
   }

   private static void handleOptions(HttpExchange exchange) {
      sendBytes(exchange, 204, "text/plain", new byte[0]);
   }

   private static void applyCors(Headers headers) {
      headers.set("Access-Control-Allow-Origin", "*");
      headers.set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
      headers.set("Access-Control-Allow-Headers", "Content-Type");
   }

   private static void sendJson(HttpExchange exchange, JsonElement payload) {
      sendJson(exchange, payload, 200);
   }

   private static void sendJson(HttpExchange exchange, JsonElement payload, int statusCode) {
      byte[] bytes = GSON.toJson(payload).getBytes(StandardCharsets.UTF_8);
      sendBytes(exchange, statusCode, "application/json;charset=UTF-8", bytes);
   }

   private static void sendError(HttpExchange exchange, int statusCode, String message) {
      JsonObject error = new JsonObject();
      error.addProperty("error", message);
      sendJson(exchange, error, statusCode);
   }

   private static JsonObject jsonObject(Map<String, String> map) {
      JsonObject obj = new JsonObject();
      map.forEach(obj::addProperty);
      return obj;
   }

   private static void sendBytes(HttpExchange exchange, int statusCode, String contentType, byte[] data) {
      try {
         Headers headers = exchange.getResponseHeaders();
         applyCors(headers);
         if (contentType != null) {
            headers.set("Content-Type", contentType);
         }

         exchange.sendResponseHeaders(statusCode, data.length);

         try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
         }
      } catch (IOException ioe) {
         LOGGER.log(Level.FINE, "Failed to send response", ioe);
      } finally {
         exchange.close();
      }
   }

   private static JsonObject buildStatePayload(DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics) {
      JsonObject payload = new JsonObject();
      boolean gpuAccelerationEnabled = MultithreadingConfig.isGpuAccelerationEnabled();
      payload.addProperty("enableGpuAcceleration", gpuAccelerationEnabled);
      payload.addProperty("gpuConfigurationState", gpuAccelerationEnabled ? "ENABLED" : "DISABLED");
      payload.addProperty("developerMode", DeveloperFeatures.isDeveloperModeEnabled());
      payload.addProperty("dashboardEnabled", DeveloperFeatures.isDashboardEnabled());
      payload.addProperty("timelineEnabled", DeveloperFeatures.isTimelineEnabled());
      payload.addProperty("replayEnabled", DeveloperFeatures.isReplayEnabled());
      payload.addProperty("autoHintsEnabled", DeveloperFeatures.isAutoHintsEnabled());
      payload.addProperty("stressTestEnabled", DeveloperFeatures.isStressTestEnabled());
      payload.addProperty("modSpotlightEnabled", DeveloperFeatures.isModSpotlightEnabled());
      OpenCLManager.RuntimeStatus openclStatus = OpenCLManager.runtimeStatus();
      boolean vulkanBindingsPresent = VulkanRuntime.hasBindings();
      VulkanRuntime.RuntimeMode vulkanRuntimeMode = VulkanRuntime.runtimeMode();
      boolean vulkanProbeAvailable = VulkanRuntime.isAvailable() || vulkanRuntimeMode == VulkanRuntime.RuntimeMode.ISOLATED;
      boolean vulkanInitialized = VulkanExecutionSupport.isRuntimeReady();
      String vulkanFailureReason = vulkanBindingsPresent
         ? VulkanExecutionSupport.failureReason()
         : "Using isolated bundled Vulkan runtime for this Minecraft version";
      boolean openclAvailable = OpenCLManager.hasExecutableRuntime();
      payload.addProperty("openclAvailable", openclAvailable);
      if (openclStatus.failureReason() != null) {
         payload.addProperty("openclFailureReason", openclStatus.failureReason());
      }

      payload.addProperty("vulkanAvailable", vulkanProbeAvailable);
      payload.addProperty("vulkanInitialized", vulkanInitialized);
      payload.addProperty("vulkanRuntimeMode", vulkanRuntimeMode.name());
      payload.addProperty(
         "vulkanRuntimeState",
         !gpuAccelerationEnabled
            ? "DISABLED_BY_CONFIG"
            : (vulkanInitialized ? "READY" : (vulkanProbeAvailable ? "PROBE_READY_RUNTIME_PENDING" : "UNAVAILABLE"))
      );
      payload.addProperty("openclRuntimeState", !gpuAccelerationEnabled ? "DISABLED_BY_CONFIG" : (openclAvailable ? "READY" : "UNAVAILABLE"));
      if (!vulkanProbeAvailable) {
         payload.addProperty("vulkanFailureReason", vulkanFailureReason);
      } else if (vulkanFailureReason != null) {
         payload.addProperty("vulkanFailureReason", "Probe succeeded; runtime initialization deferred until first use");
      }

      GPUMonitor.GPUStatus gpuStatus = OpenCLManager.getGPUStatus();
      payload.addProperty("openclDeviceName", gpuStatus != null ? gpuStatus.deviceName() : OpenCLManager.executableDeviceName());
      payload.addProperty("vulkanDeviceName", vulkanProbeAvailable ? VulkanExecutionSupport.deviceName() : "");
      payload.add("vulkanResidency", buildVulkanResidencyPayload());
      GpuBackendPreference configuredPreference = GpuBackendRouter.getDefaultPreference();
      payload.addProperty("configuredGpuBackendPreference", configuredPreference.name());
      GpuBackendType activeBackend = resolveDashboardGpuBackend(configuredPreference);
      payload.addProperty("activeGpuBackend", activeBackend.name());
      payload.addProperty("activeGpuDeviceName", resolveDashboardGpuDeviceName(activeBackend, gpuStatus));
      StressTestController.StressTestProfile profile = DeveloperFeatures.getStressTestProfile();
      if (profile != null) {
         payload.addProperty("stressTestProfile", profile.configKey());
         payload.addProperty("stressTestProfileLabel", profile.description());
      }

      JsonArray profileOptions = new JsonArray();

      for (StressTestController.StressTestProfile option : StressTestController.StressTestProfile.values()) {
         JsonObject optionJson = new JsonObject();
         optionJson.addProperty("key", option.configKey());
         optionJson.addProperty("label", option.description());
         profileOptions.add(optionJson);
      }

      payload.add("stressProfiles", profileOptions);
      payload.addProperty("stressTestCycleCount", StressTestController.cycleCount());
      payload.addProperty("gpuTestComputationCount", StressTestController.gpuTestComputationCount());
      payload.addProperty("cpuTestComputationCount", StressTestController.cpuTestComputationCount());
      payload.addProperty("stressTestLastRun", StressTestController.lastInjectionTimestamp());
      payload.addProperty("cpuChunkMs", StressTestController.getCpuChunkMs());
      payload.addProperty("stressPoolSize", StressTestController.getStressPoolSize());
      payload.addProperty("stressCacheSize", StressTestController.getStressCacheSize());
      payload.addProperty("totalCacheSize", StressTestController.getTotalCacheSize());
      payload.addProperty("stressTestPacketsSent", StressTestController.networkTestPacketsSent());
      payload.addProperty("stressTestPacketsReceived", StressTestController.networkTestPacketsReceived());
      payload.addProperty("stressTestBytesTransferred", StressTestController.networkTestBytesTransferred());
      long modsTasksSubmitted = 0L;
      long modsTasksCompleted = 0L;
      long modsTasksFailed = 0L;
      long modsPacketsSent = 0L;
      long modsPacketsReceived = 0L;
      long modsNetworkErrors = 0L;
      long modsNetworkBytes = 0L;
      long modsCacheSize = 0L;
      long modsCacheMaxSize = 0L;

      try {
         Map<String, ModStatistics> allStats = QuantifiedAPI.getAllModStatistics();

         for (ModStatistics stats : allStats.values()) {
            if (stats != null) {
               modsTasksSubmitted += stats.getTotalTasksSubmitted();
               modsTasksCompleted += stats.getTasksCompleted();
               modsTasksFailed += stats.getTasksFailed();
               modsPacketsSent += stats.getPacketsSent();
               modsPacketsReceived += stats.getPacketsReceived();
               modsNetworkErrors += stats.getNetworkErrors();
               modsNetworkBytes += stats.getNetworkBytesTransferred();
               modsCacheSize += stats.getCacheSize();
               modsCacheMaxSize += stats.getCacheMaxSize();
            }
         }
      } catch (Throwable t) {
         LOGGER.log(Level.FINE, "Failed to aggregate Quantified statistics", t);
      }

      payload.addProperty("modsTasksSubmitted", modsTasksSubmitted);
      payload.addProperty("modsTasksCompleted", modsTasksCompleted);
      payload.addProperty("modsTasksFailed", modsTasksFailed);
      payload.addProperty("modsPacketsSent", modsPacketsSent);
      payload.addProperty("modsPacketsReceived", modsPacketsReceived);
      payload.addProperty("modsNetworkErrors", modsNetworkErrors);
      payload.addProperty("modsNetworkBytes", modsNetworkBytes);
      payload.addProperty("modsCacheSize", modsCacheSize);
      payload.addProperty("modsCacheMaxSize", modsCacheMaxSize);
      CacheManager.CacheUsage cacheUsage = CacheManager.cacheUsageSnapshot();
      payload.addProperty("cacheEntryCount", cacheUsage.entryCount());
      payload.addProperty("cacheRamBytes", cacheUsage.heapBytes());
      payload.addProperty("cacheDiskBytes", cacheUsage.diskBytes());
      payload.addProperty("diskCacheActive", cacheUsage.diskBytes() > 0L);
      payload.addProperty("port", boundPort >= 0 ? boundPort : MultithreadingConfig.CONFIG.developerDashboardPort);
      payload.addProperty("timelineSize", diagnostics.timeline().size());
      payload.addProperty("replayFrameCount", diagnostics.replayFrames().size());
      String displayName = resolveDashboardDisplayName();
      if (!displayName.isEmpty()) {
         payload.addProperty("playerName", displayName);
         payload.addProperty("username", displayName);
      }

      payload.addProperty("openclForced", MultithreadingConfig.CONFIG.openclForced);
      TaskScheduler.SchedulingStats schedulerStats = TaskScheduler.getStats();
      payload.addProperty("schedulerTotalTasks", schedulerStats.totalTasks());
      payload.addProperty("schedulerCpuTasks", schedulerStats.cpuTasks());
      payload.addProperty("schedulerGpuTasks", schedulerStats.gpuTasks());
      payload.addProperty("schedulerGpuRatio", schedulerStats.gpuUtilizationRatio());
      JsonObject snapshotJson = toJson(diagnostics.snapshot());
      payload.add("snapshot", snapshotJson);
      long vramTelemetryBytes = Math.max(0L, diagnostics.snapshot().gpuVramUsedBytes());
      long vramCacheBytes = Math.max(0L, OpenCLManager.cacheVramUsageBytes());
      long vramTaskBytes = Math.max(0L, OpenCLManager.activeTaskVramBytes()) + Math.max(0L, VulkanExecutionSupport.activeTaskVramBytes());
      long vramContextBytes = Math.max(0L, vramTelemetryBytes - vramCacheBytes - vramTaskBytes);
      long vramEffectiveBytes = Math.max(vramTelemetryBytes, vramCacheBytes + vramTaskBytes);
      payload.addProperty("gpuVramBudgetBytes", diagnostics.snapshot().gpuVramBudgetBytes());
      payload.addProperty("gpuVramUsedBytes", vramEffectiveBytes);
      payload.addProperty("gpuVramUsedTelemetryBytes", vramTelemetryBytes);
      payload.addProperty("gpuVramCacheBytes", vramCacheBytes);
      payload.addProperty("gpuVramTaskBytes", vramTaskBytes);
      payload.addProperty("gpuVramContextBytes", vramContextBytes);
      payload.addProperty("gpuSystemUsageRatio", diagnostics.snapshot().gpuSystemUsageRatio());

      try {
         synchronized (HISTORY_LOCK) {
            recentSnapshots.addLast(snapshotJson);

            while (recentSnapshots.size() > 500) {
               recentSnapshots.removeFirst();
            }
         }
      } catch (Throwable var50) {
      }

      payload.add("hints", hintArray(diagnostics.hints()));
      payload.add("spotlight", spotlightArray(diagnostics.spotlight()));
      payload.add("systemInfo", getSystemInfo());
      JsonArray apiArray = new JsonArray();
      DeveloperOverlayManager.apiLogLines().forEach(line -> apiArray.add(line));
      payload.add("apiLogs", apiArray);
      return payload;
   }

   private static GpuBackendType resolveDashboardGpuBackend(GpuBackendPreference configuredPreference) {
      return MultithreadingConfig.CONFIG != null && MultithreadingConfig.CONFIG.enableGpuAcceleration
         ? GpuBackendRouter.selectBackend(
               "dashboard", configuredPreference, true, OpenCLManager.hasExecutableRuntime(), true, VulkanExecutionSupport.hasExecutableRuntime()
            )
            .backendType()
         : GpuBackendType.CPU;
   }

   private static String resolveDashboardGpuDeviceName(GpuBackendType backendType, GPUMonitor.GPUStatus gpuStatus) {
      return switch (backendType) {
         case VULKAN -> VulkanExecutionSupport.hasExecutableRuntime() ? VulkanExecutionSupport.deviceName() : "";
         case OPENCL -> gpuStatus != null ? gpuStatus.deviceName() : "";
         case CPU -> "";
      };
   }

   private static String resolveDashboardDisplayName() {
      String playerName = resolveDashboardPlayerName();
      if (!playerName.isEmpty()) {
         return playerName;
      }

      if (MultithreadingConfig.CONFIG != null) {
         String configuredName = safeTrim(MultithreadingConfig.CONFIG.developerDashboardUsername);
         if (!configuredName.isEmpty()) {
            return configuredName;
         }
      }

      return "";
   }

   private static String resolveDashboardPlayerName() {
      String serverPlayerName = resolveServerPlayerName();
      if (!serverPlayerName.isEmpty()) {
         return serverPlayerName;
      }

      String clientPlayerName = resolveClientPlayerName();
      return !clientPlayerName.isEmpty() ? clientPlayerName : "";
   }

   private static String resolveServerPlayerName() {
      try {
         Class<?> hooksClass = Class.forName("net.minecraftforge.server.ServerLifecycleHooks");
         Object server = hooksClass.getMethod("getCurrentServer").invoke(null);
         if (server != null) {
            Object playerList = server.getClass().getMethod("getPlayerList").invoke(server);
            if (playerList != null) {
               Object playersObj = playerList.getClass().getMethod("getPlayers").invoke(playerList);
               if (playersObj instanceof List) {
                  for (Object player : (List)playersObj) {
                     String name = extractPlayerName(player);
                     if (!name.isEmpty()) {
                        return name;
                     }
                  }
               }
            }

            String ownerName = extractServerOwnerName(server);
            if (!ownerName.isEmpty()) {
               return ownerName;
            }
         }
      } catch (Throwable var8) {
      }

      return "";
   }

   private static String resolveClientPlayerName() {
      if (!PhysicalEnvironment.isClient()) {
         return "";
      }

      try {
         Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
         Object minecraft = minecraftClass.getMethod("getInstance").invoke(null);
         if (minecraft != null) {
            String sessionName = extractMinecraftSessionName(minecraft);
            if (!sessionName.isEmpty()) {
               return sessionName;
            }

            Object player = extractMinecraftPlayer(minecraftClass, minecraft);
            String name = extractPlayerName(player);
            if (!name.isEmpty()) {
               return name;
            }
         }
      } catch (Throwable var5) {
      }

      return "";
   }

   private static String extractServerOwnerName(Object server) {
      if (server == null) {
         return "";
      }

      try {
         Object profile = server.getClass().getMethod("getSingleplayerProfile").invoke(server);
         if (profile != null) {
            Object nameObj = profile.getClass().getMethod("getName").invoke(profile);
            String name = safeTrim(nameObj == null ? "" : String.valueOf(nameObj));
            if (!name.isEmpty()) {
               return name;
            }
         }
      } catch (Throwable var5) {
      }

      try {
         Object nameObj = server.getClass().getMethod("getSingleplayerName").invoke(server);
         String name = safeTrim(nameObj == null ? "" : String.valueOf(nameObj));
         if (!name.isEmpty()) {
            return name;
         }
      } catch (Throwable var4) {
      }

      return "";
   }

   private static String extractMinecraftSessionName(Object minecraft) {
      if (minecraft == null) {
         return "";
      }

      try {
         Object user = minecraft.getClass().getMethod("getUser").invoke(minecraft);
         if (user != null) {
            Object nameObj = user.getClass().getMethod("getName").invoke(user);
            String name = safeTrim(nameObj == null ? "" : String.valueOf(nameObj));
            if (!name.isEmpty()) {
               return name;
            }
         }
      } catch (Throwable var4) {
      }

      return "";
   }

   private static Object extractMinecraftPlayer(Class<?> minecraftClass, Object minecraft) {
      if (minecraft == null) {
         return null;
      }

      try {
         return minecraftClass.getField("player").get(minecraft);
      } catch (Throwable var10) {
         try {
            Field[] fields = minecraftClass.getFields();

            for (Field field : fields) {
               Class<?> type = field.getType();
               if (type != null) {
                  String typeName = type.getName();
                  if (typeName.equals("net.minecraft.client.player.LocalPlayer") || typeName.endsWith(".LocalPlayer")) {
                     return field.get(minecraft);
                  }
               }
            }
         } catch (Throwable var9) {
         }

         return null;
      }
   }

   private static String extractPlayerName(Object player) {
      if (player == null) {
         return "";
      }

      try {
         Object profile = player.getClass().getMethod("getGameProfile").invoke(player);
         if (profile != null) {
            Object nameObj = profile.getClass().getMethod("getName").invoke(profile);
            String name = safeTrim(nameObj == null ? "" : String.valueOf(nameObj));
            if (!name.isEmpty()) {
               return name;
            }
         }
      } catch (Throwable var4) {
      }

      try {
         Object component = player.getClass().getMethod("getName").invoke(player);
         if (component != null) {
            try {
               Object text = component.getClass().getMethod("getString").invoke(component);
               String fromComponent = safeTrim(text == null ? "" : String.valueOf(text));
               if (!fromComponent.isEmpty()) {
                  return fromComponent;
               }
            } catch (Throwable ignored) {
               String fallback = safeTrim(String.valueOf(component));
               if (!fallback.isEmpty()) {
                  return fallback;
               }
            }
         }
      } catch (Throwable var6) {
      }

      return "";
   }

   private static JsonObject parseJsonObject(String raw) {
      if (raw != null && !raw.isBlank()) {
         JsonElement element = JsonParser.parseString(raw);
         if (!element.isJsonObject()) {
            throw new IllegalArgumentException("Payload must be a JSON object");
         } else {
            return element.getAsJsonObject();
         }
      } else {
         return new JsonObject();
      }
   }

   private static String readResource(String resourcePath) throws IOException {
      try (InputStream stream = DeveloperDashboardServer.class.getClassLoader().getResourceAsStream(resourcePath)) {
         return stream == null ? null : new String(stream.readAllBytes(), StandardCharsets.UTF_8);
      }
   }

   private static byte[] readBinaryResource(String resourcePath) throws IOException {
      try (InputStream stream = DeveloperDashboardServer.class.getClassLoader().getResourceAsStream(resourcePath)) {
         return stream == null ? null : stream.readAllBytes();
      }
   }

   private static JsonObject toJson(DeveloperOverlayManager.OverlaySnapshot snapshot) {
      JsonObject json = new JsonObject();
      json.addProperty("timestamp", snapshot.timestamp());
      json.addProperty("gpuAvailable", snapshot.gpuAvailable());
      json.addProperty("gpuMemoryUtil", snapshot.gpuMemoryUtil());
      json.addProperty("gpuComputeUtil", snapshot.gpuComputeUtil());
      json.addProperty("gpuTemperature", snapshot.gpuTemperature());
      json.addProperty("gpuVramBudgetBytes", snapshot.gpuVramBudgetBytes());
      json.addProperty("gpuVramUsedBytes", snapshot.gpuVramUsedBytes());
      json.addProperty("gpuSystemUsageRatio", snapshot.gpuSystemUsageRatio());
      json.addProperty("deviceName", snapshot.deviceName());
      json.addProperty("queueDepth", snapshot.queueDepth());
      json.addProperty("parallelActiveSlices", snapshot.parallelActiveSlices());
      json.addProperty("totalWork", snapshot.totalWork());
      json.addProperty("foregroundQueue", snapshot.foregroundQueue());
      json.addProperty("backgroundQueue", snapshot.backgroundQueue());
      json.addProperty("desiredForegroundWorkers", snapshot.desiredForegroundWorkers());
      json.addProperty("desiredBackgroundWorkers", snapshot.desiredBackgroundWorkers());
      json.addProperty("schedulerExecRate", snapshot.schedulerExecRate());
      json.addProperty("cpuSystemLoad", snapshot.cpuSystemLoad());
      json.addProperty("fallbackTotal", snapshot.fallbackTotal());
      json.addProperty("fallbackRecent", snapshot.fallbackRecent());
      return json;
   }

   private static JsonArray hintArray(Iterable<DeveloperOverlayManager.AutoTuningHint> hints) {
      JsonArray array = new JsonArray();
      hints.forEach(hint -> {
         JsonObject obj = new JsonObject();
         obj.addProperty("severity", hint.severity().name());
         obj.addProperty("message", hint.message());
         array.add(obj);
      });
      return array;
   }

   private static JsonArray spotlightArray(Iterable<DeveloperOverlayManager.ModSpotlightEntry> entries) {
      JsonArray array = new JsonArray();
      entries.forEach(entry -> {
         JsonObject obj = new JsonObject();
         obj.addProperty("modId", entry.modId());
         obj.addProperty("version", entry.version());
         obj.addProperty("tasksInFlight", entry.tasksInFlight());
         obj.addProperty("estimatedHeadroom", entry.estimatedHeadroom());
         obj.addProperty("cacheHitRate", entry.cacheHitRate());
         array.add(obj);
      });
      return array;
   }

   private static JsonArray timelineArray(Iterable<DeveloperOverlayManager.TimelineEvent> events) {
      JsonArray array = new JsonArray();
      events.forEach(event -> {
         JsonObject obj = new JsonObject();
         obj.addProperty("timestamp", event.timestamp());
         obj.addProperty("type", event.type().name());
         obj.addProperty("message", event.message());
         obj.addProperty("queueDepth", event.queueDepth());
         obj.addProperty("gpuMemoryUtil", event.gpuMemoryUtil());
         obj.addProperty("gpuComputeUtil", event.gpuComputeUtil());
         obj.addProperty("gpuTemperature", event.gpuTemperature());
         obj.addProperty("modId", event.modId());
         array.add(obj);
      });
      return array;
   }

   private static JsonArray replayArray(Iterable<DeveloperOverlayManager.OverlaySnapshot> frames) {
      JsonArray array = new JsonArray();
      frames.forEach(frame -> array.add(toJson(frame)));
      return array;
   }

   private static JsonObject getSystemInfo() {
      JsonObject info = new JsonObject();
      SystemInfo system = getSystemInfoInstance();
      info.addProperty("os", describeOperatingSystem(system));
      if (system != null) {
         try {
            GlobalMemory memory = system.getHardware().getMemory();
            long phys = memory.getTotal();
            long available = memory.getAvailable();
            if (phys > 0L) {
               info.addProperty("ramTotalBytes", phys);
               info.addProperty("ramAvailableBytes", available);
               info.addProperty("ramUsedBytes", Math.max(0L, phys - available));
               info.addProperty("ram", String.format("%.1f GB", phys / 1.0737418E9F));
            }
         } catch (Throwable var22) {
         }
      }

      if (!info.has("ram")) {
         long maxMemory = Runtime.getRuntime().maxMemory();
         info.addProperty("ram", maxMemory == Long.MAX_VALUE ? "Unlimited" : String.format("%.1f GB", maxMemory / 1.0737418E9F));
      }

      int cores = Runtime.getRuntime().availableProcessors();
      String cpuModel = HardwareProbeService.getCPUNameFromSystem();
      info.addProperty("cpu", cpuModel + " (" + cores + " cores)");
      if (system != null) {
         try {
            CentralProcessor processor = system.getHardware().getProcessor();
            info.addProperty("cpuPhysicalCores", processor.getPhysicalProcessorCount());
            info.addProperty("cpuLogicalCores", processor.getLogicalProcessorCount());
            long freq = processor.getProcessorIdentifier().getVendorFreq();
            if (freq > 0L) {
               info.addProperty("cpuBaseClock", String.format("%.2f GHz", freq / 1.0E9));
            }

            info.addProperty("cpuIdentifier", processor.getProcessorIdentifier().getName());
         } catch (Throwable var21) {
         }
      }

      DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics = DeveloperOverlayManager.diagnosticsView();
      String gpu = diagnostics.snapshot().deviceName();
      if (gpu == null || gpu.isEmpty() || gpu.equals("Unknown GPU")) {
         gpu = "GPU (OpenGL renderer not yet available)";
      }

      info.addProperty("gpu", gpu);
      if (system != null) {
         try {
            JsonArray gpuList = new JsonArray();

            for (GraphicsCard card : system.getHardware().getGraphicsCards()) {
               JsonObject gpuEntry = new JsonObject();
               gpuEntry.addProperty("name", card.getName());
               gpuEntry.addProperty("vendor", card.getVendor());
               gpuEntry.addProperty("vramBytes", card.getVRam());
               gpuEntry.addProperty("versionInfo", card.getVersionInfo());
               gpuList.add(gpuEntry);
            }

            if (gpuList.size() > 0) {
               info.add("gpuList", gpuList);
            }
         } catch (Throwable var25) {
         }
      }

      double cpuTemperature = readCpuTemperature(system);
      if (!Double.isNaN(cpuTemperature) && cpuTemperature > 0.0) {
         info.addProperty("cpuTemperature", cpuTemperature);
      }

      double cpuUsage = readCpuLoad(system);
      if (!Double.isNaN(cpuUsage) && cpuUsage >= 0.0) {
         info.addProperty("cpuUsage", cpuUsage);
      }

      double gpuTemperature = resolveGpuTemperature(system, diagnostics);
      if (!Double.isNaN(gpuTemperature) && gpuTemperature > 0.0) {
         info.addProperty("gpuTemperature", gpuTemperature);
      }

      double gpuUsage = diagnostics.snapshot().gpuSystemUsageRatio();
      if (!Double.isNaN(gpuUsage) && gpuUsage >= 0.0) {
         info.addProperty("gpuUsage", gpuUsage);
      }

      JsonArray storage = new JsonArray();
      List<JsonObject> drives = new ArrayList<>();

      try {
         for (File root : File.listRoots()) {
            JsonObject drive = new JsonObject();
            drive.addProperty("path", root.getAbsolutePath());
            drive.addProperty("total", formatBytes(root.getTotalSpace()));
            drive.addProperty("free", formatBytes(root.getFreeSpace()));
            drive.addProperty("type", " Drive");
            drives.add(drive);
         }
      } catch (Throwable var24) {
      }

      drives.forEach(storage::add);
      info.add("storage", storage);
      if (system != null) {
         try {
            JsonArray physicalDisks = new JsonArray();

            for (HWDiskStore disk : system.getHardware().getDiskStores()) {
               JsonObject diskJson = new JsonObject();
               diskJson.addProperty("name", disk.getModel());
               diskJson.addProperty("serial", disk.getSerial());
               diskJson.addProperty("sizeBytes", disk.getSize());
               diskJson.addProperty("reads", disk.getReads());
               diskJson.addProperty("writes", disk.getWrites());
               physicalDisks.add(diskJson);
            }

            if (physicalDisks.size() > 0) {
               info.add("physicalDisks", physicalDisks);
            }
         } catch (Throwable var23) {
         }
      }

      return info;
   }

   private static double readCpuTemperature(SystemInfo system) {
      double cached = LAST_CPU_SENSOR_VALUE.get();
      long lastQuery = LAST_CPU_SENSOR_QUERY.get();
      long now = System.currentTimeMillis();
      if (now - lastQuery < 2500L) {
         return cached;
      }

      LAST_CPU_SENSOR_QUERY.set(now);
      if (system == null) {
         return cached;
      }

      boolean isWindows = normalizeOsFamily(system).contains("windows");
      if (isWindows) {
         CPU_TEMP_UNAVAILABLE.set(true);
         return cached;
      }

      try {
         Sensors sensors = system.getHardware().getSensors();
         if (sensors == null) {
            return cached;
         }

         double value = sensors.getCpuTemperature();
         if (!Double.isNaN(value) && value > 0.0) {
            LAST_CPU_SENSOR_VALUE.set(value);
            return value;
         }
      } catch (Throwable var11) {
      }

      return cached;
   }

   private static double readCpuLoad(SystemInfo system) {
      double cached = LAST_CPU_LOAD.get();
      long lastQuery = LAST_CPU_LOAD_QUERY.get();
      long now = System.currentTimeMillis();
      if (now - lastQuery < 2500L) {
         return cached;
      }

      if (system == null) {
         return cached;
      }

      try {
         CentralProcessor processor = system.getHardware().getProcessor();
         long[] previous = LAST_CPU_TICKS.getAndSet(processor.getSystemCpuLoadTicks());
         LAST_CPU_LOAD_QUERY.set(now);
         if (previous == null) {
            return Double.NaN;
         }

         double load = processor.getSystemCpuLoadBetweenTicks(previous);
         LAST_CPU_LOAD.set(load);
         return load;
      } catch (Throwable var11) {
         return cached;
      }
   }

   private static double resolveGpuTemperature(SystemInfo system, DeveloperOverlayManager.DeveloperDiagnosticsView diagnostics) {
      GpuTelemetryService.TelemetrySample telemetrySample = GpuTelemetryService.getInstance().latestSample();
      if (telemetrySample != null && telemetrySample.temperatureC() > 0.0) {
         return telemetrySample.temperatureC();
      }

      if (diagnostics != null) {
         double overlayTemp = diagnostics.snapshot().gpuTemperature();
         if (overlayTemp > 0.0) {
            return overlayTemp;
         }
      }

      if (isLinux(system)) {
         double hwmonTemp = DeveloperDashboardServer.LinuxHwmonSensors.readGpuTemperature();
         if (!Double.isNaN(hwmonTemp) && hwmonTemp > 0.0) {
            return hwmonTemp;
         }
      }

      return Double.NaN;
   }

   private static boolean isLinux(SystemInfo system) {
      return normalizeOsFamily(system).contains("linux");
   }

   private static String normalizeOsFamily(SystemInfo system) {
      if (system != null) {
         try {
            OperatingSystem os = system.getOperatingSystem();
            if (os != null && os.getFamily() != null) {
               return os.getFamily().toLowerCase(Locale.ROOT);
            }
         } catch (Throwable var2) {
         }
      }

      return safeTrim(System.getProperty("os.name", "")).toLowerCase(Locale.ROOT);
   }

   private static SystemInfo getSystemInfoInstance() {
      SystemInfo cached = SYSTEM_INFO.get();
      if (cached != null) {
         return cached;
      }

      try {
         SystemInfo created = new SystemInfo();
         return SYSTEM_INFO.compareAndSet(null, created) ? created : SYSTEM_INFO.get();
      } catch (Throwable t) {
         LOGGER.log(Level.FINEST, "Unable to initialize OSHI SystemInfo", t);
         return null;
      }
   }

   private static String describeOperatingSystem(SystemInfo system) {
      OperatingSystem os = null;
      if (system != null) {
         try {
            os = system.getOperatingSystem();
         } catch (Throwable t) {
            LOGGER.log(Level.FINEST, "Failed to query operating system via OSHI", t);
         }
      }

      if (os == null) {
         return fallbackOsDescription();
      }

      String family = safeTrim(os.getFamily());
      String details = describeVersionDetails(family, os.getVersionInfo());
      StringBuilder label = new StringBuilder();
      if (!family.isEmpty()) {
         label.append(family);
      }

      if (!details.isEmpty()) {
         if (label.length() > 0) {
            label.append(" ");
         }

         label.append(details);
      }

      int bitness = os.getBitness();
      if (bitness > 0) {
         if (label.length() > 0) {
            label.append(" ");
         }

         label.append("(").append(bitness).append("-bit").append(")");
      }

      return label.length() == 0 ? fallbackOsDescription() : label.toString();
   }

   private static String describeVersionDetails(String family, OSVersionInfo version) {
      if (version == null) {
         return "";
      }

      String lowerFamily = family == null ? "" : family.toLowerCase(Locale.ROOT);
      if (lowerFamily.contains("windows")) {
         String windows = describeWindowsVersion(version);
         if (!windows.isEmpty()) {
            return windows;
         }
      }

      StringBuilder sb = new StringBuilder();
      String ver = safeTrim(version.getVersion());
      String code = safeTrim(version.getCodeName());
      String build = safeTrim(version.getBuildNumber());
      if (!ver.isEmpty()) {
         sb.append(ver);
      }

      if (!code.isEmpty()) {
         if (sb.length() > 0) {
            sb.append(" ");
         }

         if (lowerFamily.contains("mac")) {
            sb.append("(").append(code).append(")");
         } else {
            sb.append(code);
         }
      }

      if (!build.isEmpty()) {
         if (sb.length() > 0) {
            sb.append(" ");
         }

         sb.append("Build ").append(build);
      }

      return sb.toString().trim();
   }

   private static String describeWindowsVersion(OSVersionInfo version) {
      String build = safeTrim(version.getBuildNumber());
      int buildNumber = parseIntSafe(build);
      if (buildNumber >= 22000) {
         return "11 (Build " + buildNumber + ")";
      } else if (buildNumber >= 10240) {
         return "10 (Build " + (buildNumber > 0 ? buildNumber : build) + ")";
      } else {
         String ver = safeTrim(version.getVersion());
         if (!ver.isEmpty()) {
            return ver + (build.isEmpty() ? "" : " (Build " + build + ")");
         } else {
            String code = safeTrim(version.getCodeName());
            if (!code.isEmpty()) {
               return code + (build.isEmpty() ? "" : " (Build " + build + ")");
            } else {
               return build.isEmpty() ? "" : "Build " + build;
            }
         }
      }
   }

   private static int parseIntSafe(String value) {
      if (value != null && !value.isBlank()) {
         try {
            return Integer.parseInt(value.trim());
         } catch (NumberFormatException ignored) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private static String safeTrim(String value) {
      return value == null ? "" : value.trim();
   }

   private static String fallbackOsDescription() {
      String name = safeTrim(System.getProperty("os.name", "Unknown OS"));
      String version = safeTrim(System.getProperty("os.version", ""));
      String arch = safeTrim(System.getProperty("os.arch", ""));
      StringBuilder sb = new StringBuilder(name.isEmpty() ? "Unknown OS" : name);
      if (!version.isEmpty()) {
         sb.append(" ").append(version);
      }

      if (!arch.isEmpty()) {
         sb.append(" (").append(arch).append(")");
      }

      return sb.toString();
   }

   private static String formatBytes(long bytes) {
      if (bytes < 1024L) {
         return bytes + " B";
      }

      int exp = (int)(Math.log(bytes) / Math.log(1024.0));
      String pre = "KMGTPE".charAt(exp - 1) + "";
      return String.format("%.1f %sB", bytes / Math.pow(1024.0, exp), pre);
   }

   private static void handleAuthCheck(HttpExchange exchange) throws IOException {
      if (!isDashboardConfigured()) {
         sendRedirect(exchange, "/setup");
      } else {
         if (isAuthenticated(exchange)) {
            handleIndex(exchange);
         } else {
            sendRedirect(exchange, "/login");
         }
      }
   }

   private static void handleAuthRequired(HttpExchange exchange) throws IOException {
      if (!isAuthenticated(exchange)) {
         sendError(exchange, 401, "Authentication required");
      } else {
         dispatchDashboardRequest(exchange);
      }
   }

   private static void dispatchDashboardRequest(HttpExchange exchange) throws IOException {
      String path = exchange.getRequestURI().getPath();
      switch (path) {
         case "/api/v1/dashboard/state":
            handleDashboardState(exchange);
            break;
         case "/api/v1/dashboard/timeline":
            handleTimeline(exchange);
            break;
         case "/api/v1/dashboard/replay":
            handleReplay(exchange);
            break;
         case "/api/v1/dashboard/toggles":
            handleToggleUpdate(exchange);
            break;
         case "/api/v1/dashboard/history":
            handleHistoryExport(exchange);
            break;
         case "/api/v1/dashboard/export":
            handleDiagnosticsExport(exchange);
            break;
         case "/api/v1/stress/clear-cache":
            handleStressClear(exchange);
            break;
         case "/api/v1/stress/profile":
            handleStressProfile(exchange);
            break;
         case "/api/v1/stress/run":
            handleStressRun(exchange);
            break;
         case "/api/v1/resources":
            handleResourceOverview(exchange);
            break;
         case "/api/v1/resources/flush":
            handleResourceFlush(exchange);
            break;
         case "/api/v1/resources/disk":
            handleDiskManager(exchange);
            break;
         case "/api/v1/mod-metrics":
            handleModMetrics(exchange);
            break;
         case "/api/v1/config":
            handleConfigEndpoint(exchange);
            break;
         case "/api/v1/mods":
            handleModRequest(exchange);
            break;
         default:
            if (path != null && path.startsWith("/api/v1/mods/")) {
               handleModRequest(exchange);
            } else {
               sendError(exchange, 404, "Not found");
            }
      }
   }

   private static void handleLoginPage(HttpExchange exchange) throws IOException {
      if (!isDashboardConfigured()) {
         sendRedirect(exchange, "/setup");
      } else if (isAuthenticated(exchange)) {
         sendRedirect(exchange, "/");
      } else {
         String html = "<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n    <meta charset=\"UTF-8\">\n    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n    <title>Quantified API - Dashboard Login</title>\n    <link rel=\"stylesheet\" href=\"/dashboard.css\">\n    <link rel=\"icon\" type=\"image/png\" href=\"/dashboard-logo.png\">\n    <script>\n        (function() {\n            try {\n                const saved = localStorage.getItem('quantifiedThemeMode') || localStorage.getItem('quantifiedThemeOverride') || localStorage.getItem('quantifiedTheme');\n                const theme = saved === 'dark' || saved === 'light'\n                    ? saved\n                    : (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');\n                document.documentElement.setAttribute('data-theme', theme);\n            } catch (ignored) {\n            }\n        })();\n    </script>\n    <style>\n        body { display:flex; align-items:center; justify-content:center; min-height:100vh; }\n        * {\n            box-sizing: border-box;\n        }\n\n        body {\n            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;\n            margin: 0;\n            padding: 0;\n            min-height: 100vh;\n            display: flex;\n            align-items: center;\n            justify-content: center;\n            background: linear-gradient(135deg, #3b1d6e 0%, #45237a 24%, #5f2f91 52%, #783aa7 76%, #9145be 100%);\n            background-size: 400% 400%;\n            animation: gradientShift 15s ease infinite;\n            color: #f7f6fb;\n            overflow-x: hidden;\n            position: relative;\n            /* Prevent FOUC - ensure dark background immediately */\n            background-color: #3b1d6e;\n        }\n\n        body::before {\n            content: '';\n            position: fixed;\n            top: 0;\n            left: 0;\n            right: 0;\n            bottom: 0;\n            background:\n                radial-gradient(circle at 20% 80%, rgba(139, 92, 246, 0.15) 0%, transparent 50%),\n                radial-gradient(circle at 80% 20%, rgba(168, 85, 247, 0.15) 0%, transparent 50%),\n                radial-gradient(circle at 40% 40%, rgba(192, 132, 252, 0.15) 0%, transparent 50%);\n            animation: float 20s ease-in-out infinite;\n            pointer-events: none;\n        }\n\n        @keyframes float {\n            0%, 100% { transform: translateY(0px) rotate(0deg); }\n            33% { transform: translateY(-20px) rotate(120deg); }\n            66% { transform: translateY(10px) rotate(240deg); }\n        }\n\n        .login-container {\n            width: min(720px, 92vw);\n            max-width: 720px;\n            margin: 40px auto;\n            padding: clamp(20px, 3vw, 44px);\n            background: rgba(18, 8, 36, 0.5);\n            border-radius: 16px;\n            box-shadow: 0 22px 60px rgba(7,5,20,0.6), 0 8px 24px rgba(7,5,20,0.3);\n            backdrop-filter: blur(14px) saturate(110%);\n            border: 1px solid rgba(255,255,255,0.06);\n            position: relative;\n            overflow: hidden;\n            animation: slideIn 0.8s cubic-bezier(0.16, 1, 0.3, 1);\n            transform: translateY(0);\n        }\n\n        .login-container::before {\n            content: '';\n            position: absolute;\n            top: -20%;\n            left: -30%;\n            width: 160%;\n            height: 140%;\n            transform: rotate(18deg);\n            background: linear-gradient(115deg, rgba(255,255,255,0.04) 0%, rgba(255,255,255,0.12) 36%, rgba(255,255,255,0.02) 100%);\n            filter: blur(28px);\n            opacity: 0.9;\n            animation: swoosh 6s ease-in-out infinite;\n        }\n\n        @keyframes slideIn {\n            from {\n                opacity: 0;\n                transform: translateY(30px) scale(0.95);\n            }\n            to {\n                opacity: 1;\n                transform: translateY(0) scale(1);\n            }\n        }\n\n        @keyframes swoosh {\n            0% { transform: translateX(-12%) rotate(14deg); opacity: 0.75 }\n            50% { transform: translateX(6%) rotate(16deg); opacity: 0.95 }\n            100% { transform: translateX(-12%) rotate(14deg); opacity: 0.75 }\n        }\n\n        .login-header {\n            text-align: center;\n            margin-bottom: 35px;\n            position: relative;\n        }\n\n        .login-header img {\n            width: 72px;\n            height: 72px;\n            border-radius: 20px;\n            overflow: hidden;\n            display: inline-block;\n            margin-bottom: 20px;\n            box-shadow: 0 20px 40px rgba(17, 8, 35, 0.35);\n            backdrop-filter: blur(14px);\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.2s ease-out forwards;\n        }\n\n        .login-header h1 {\n            color: #f7f6fb;\n            margin-bottom: 8px;\n            font-size: 28px;\n            font-weight: 700;\n            letter-spacing: -0.5px;\n            background: linear-gradient(135deg, #8B5CF6, #A855F7);\n            -webkit-background-clip: text;\n            -webkit-text-fill-color: transparent;\n            background-clip: text;\n            animation: textGlow 2s ease-in-out infinite alternate;\n        }\n\n        @keyframes textGlow {\n            from { filter: brightness(1); }\n            to { filter: brightness(1.1); }\n        }\n\n        .login-header p {\n            color: #6b7280;\n            font-size: 16px;\n            font-weight: 400;\n            margin: 0;\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.3s ease-out forwards;\n        }\n\n        @keyframes fadeInUp {\n            from {\n                opacity: 0;\n                transform: translateY(10px);\n            }\n            to {\n                opacity: 1;\n                transform: translateY(0);\n            }\n        }\n\n        .login-form {\n            display: flex;\n            flex-direction: column;\n            gap: 24px;\n        }\n\n        .form-group {\n            display: flex;\n            flex-direction: column;\n            position: relative;\n        }\n\n        .form-group label {\n            font-weight: 600;\n            margin-bottom: 8px;\n            color: #f7f6fb;\n            font-size: 14px;\n            text-transform: uppercase;\n            letter-spacing: 0.5px;\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.4s ease-out forwards;\n        }\n\n        .form-group input {\n            padding: 16px 20px;\n            border: 2px solid rgba(255, 255, 255, 0.08);\n            border-radius: 12px;\n            font-size: 16px;\n            font-weight: 400;\n            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);\n            background: rgba(17, 8, 35, 0.4);\n            backdrop-filter: blur(10px);\n            color: #f7f6fb;\n            position: relative;\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.5s ease-out forwards;\n        }\n\n        .form-group input:hover {\n            border-color: rgba(255, 255, 255, 0.15);\n            transform: translateY(-1px);\n            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);\n        }\n\n        .form-group input:focus {\n            outline: none;\n            border-color: #8B5CF6;\n            box-shadow:\n                0 0 0 3px rgba(139, 92, 246, 0.1),\n                0 8px 25px rgba(139, 92, 246, 0.15);\n            transform: translateY(-2px);\n            background: rgba(17, 8, 35, 0.6);\n        }\n\n        .form-group input::placeholder {\n            color: #9ca3af;\n            transition: color 0.2s;\n        }\n\n        .form-group input:focus::placeholder {\n            color: #d1d5db;\n        }\n\n        .login-btn {\n            background: linear-gradient(135deg, #8B5CF6 0%, #A855F7 100%);\n            color: white;\n            border: none;\n            padding: 16px 24px;\n            border-radius: 12px;\n            font-size: 16px;\n            font-weight: 600;\n            cursor: pointer;\n            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);\n            position: relative;\n            overflow: hidden;\n            margin-top: 8px;\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.6s ease-out forwards;\n            box-shadow: 0 4px 15px rgba(139, 92, 246, 0.3);\n        }\n\n        .login-btn::before {\n            content: '';\n            position: absolute;\n            top: 0;\n            left: -100%;\n            width: 100%;\n            height: 100%;\n            background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);\n            transition: left 0.5s;\n        }\n\n        .login-btn:hover {\n            transform: translateY(-2px);\n            box-shadow: 0 8px 25px rgba(139, 92, 246, 0.4);\n        }\n\n        .login-btn:hover::before {\n            left: 100%;\n        }\n\n        .login-btn:active {\n            transform: translateY(0);\n            box-shadow: 0 2px 10px rgba(139, 92, 246, 0.3);\n        }\n\n        .login-btn:disabled {\n            opacity: 0.7;\n            cursor: not-allowed;\n            transform: none;\n            box-shadow: 0 2px 8px rgba(139, 92, 246, 0.2);\n        }\n\n        .login-btn:disabled::before {\n            display: none;\n        }\n\n        .login-btn.loading {\n            pointer-events: none;\n        }\n\n        .login-btn.loading::after {\n            content: '';\n            position: absolute;\n            width: 20px;\n            height: 20px;\n            margin: auto;\n            border: 2px solid transparent;\n            border-top-color: #ffffff;\n            border-radius: 50%;\n            animation: spin 1s linear infinite;\n        }\n\n        @keyframes spin {\n            0% { transform: rotate(0deg); }\n            100% { transform: rotate(360deg); }\n        }\n\n        .error-message {\n            color: #dc2626;\n            background: linear-gradient(135deg, #fef2f2, #fee2e2);\n            border: 1px solid #fecaca;\n            padding: 16px 20px;\n            border-radius: 12px;\n            margin-bottom: 24px;\n            font-size: 14px;\n            font-weight: 500;\n            animation: shake 0.5s ease-in-out;\n            box-shadow: 0 4px 12px rgba(220, 38, 38, 0.1);\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.7s ease-out forwards, shake 0.5s 0.7s ease-in-out;\n        }\n\n        @keyframes shake {\n            0%, 100% { transform: translateX(0); }\n            25% { transform: translateX(-5px); }\n            75% { transform: translateX(5px); }\n        }\n\n        .setup-link {\n            text-align: center;\n            margin-top: 24px;\n            color: #9ca3af;\n            font-size: 14px;\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.8s ease-out forwards;\n        }\n\n        .setup-link a {\n            color: #8B5CF6;\n            text-decoration: none;\n            font-weight: 500;\n            transition: all 0.2s;\n            position: relative;\n        }\n\n        .setup-link a::after {\n            content: '';\n            position: absolute;\n            bottom: -2px;\n            left: 0;\n            width: 0;\n            height: 2px;\n            background: linear-gradient(135deg, #8B5CF6, #A855F7);\n            transition: width 0.3s;\n        }\n\n        .setup-link a:hover::after {\n            width: 100%;\n        }\n\n        .setup-link a:hover {\n            color: #A855F7;\n            transform: translateY(-1px);\n        }\n\n        body {\n            align-items: stretch;\n            justify-content: flex-start;\n            background:\n                radial-gradient(circle at top left, rgba(95, 111, 138, 0.14), transparent 34rem),\n                linear-gradient(135deg, var(--bg), var(--surface-strong));\n            background-color: var(--bg);\n            background-size: auto;\n            animation: none;\n            color: var(--text-primary);\n            padding: clamp(14px, 2.4vw, 26px);\n            position: relative;\n            isolation: isolate;\n        }\n\n        body::before {\n            display: none;\n        }\n\n        .dashboard-bg-stage {\n            position: fixed;\n            inset: 0;\n            z-index: 0;\n            overflow: hidden;\n            pointer-events: none;\n            background:\n                radial-gradient(circle at 17% 14%, rgba(198, 94, 69, 0.12), transparent 30rem),\n                radial-gradient(circle at 82% 10%, rgba(47, 118, 96, 0.12), transparent 34rem),\n                linear-gradient(140deg, var(--bg) 0%, var(--surface-strong) 55%, var(--bg) 100%);\n        }\n\n        .dashboard-bg-grid,\n        .dashboard-bg-grid::before,\n        .dashboard-bg-glow,\n        .dashboard-bg-sweep,\n        .dashboard-bg-aurora,\n        .dashboard-bg-noise {\n            position: absolute;\n            inset: 0;\n        }\n\n        .dashboard-bg-grid {\n            opacity: 0.45;\n            background-image:\n                linear-gradient(rgba(95, 111, 138, 0.16) 1px, transparent 1px),\n                linear-gradient(90deg, rgba(95, 111, 138, 0.14) 1px, transparent 1px);\n            background-size: 54px 54px;\n            mask-image: radial-gradient(circle at center, black 0%, transparent 72%);\n            animation: dashboard-grid-drift 26s linear infinite;\n        }\n\n        .dashboard-bg-grid::before {\n            content: \"\";\n            opacity: 0.42;\n            background:\n                linear-gradient(115deg, transparent 0%, rgba(198, 94, 69, 0.18) 38%, transparent 58%),\n                linear-gradient(245deg, transparent 4%, rgba(47, 118, 96, 0.14) 42%, transparent 64%);\n            filter: blur(14px);\n            transform: translateX(-18%);\n            animation: dashboard-grid-wind 12s ease-in-out infinite alternate;\n        }\n\n        .dashboard-bg-glow {\n            width: 32rem;\n            height: 32rem;\n            border-radius: 999px;\n            inset: auto;\n            filter: blur(28px);\n            opacity: 0.22;\n            mix-blend-mode: multiply;\n        }\n\n        .dashboard-bg-glow-a {\n            left: -8rem;\n            top: 10%;\n            background: rgba(198, 94, 69, 0.5);\n            animation: dashboard-orb-a 20s ease-in-out infinite alternate;\n        }\n\n        .dashboard-bg-glow-b {\n            right: -9rem;\n            bottom: 6%;\n            background: rgba(47, 118, 96, 0.45);\n            animation: dashboard-orb-b 24s ease-in-out infinite alternate;\n        }\n\n        .dashboard-bg-sweep {\n            opacity: 0.32;\n            background: linear-gradient(110deg, transparent 8%, rgba(255, 255, 255, 0.34) 46%, transparent 70%);\n            transform: translateX(-78%) skewX(-12deg);\n            animation: dashboard-bg-sweep 15s ease-in-out infinite;\n        }\n\n        .dashboard-bg-aurora {\n            opacity: 0.18;\n            background:\n                conic-gradient(from 180deg at 54% 44%, transparent, rgba(198, 94, 69, 0.22), transparent, rgba(47, 118, 96, 0.2), transparent);\n            filter: blur(48px);\n            animation: dashboard-aurora-shift 18s ease-in-out infinite alternate;\n        }\n\n        .dashboard-bg-noise {\n            opacity: 0.035;\n            background-image:\n                radial-gradient(circle at 20% 20%, #111 0 1px, transparent 1px),\n                radial-gradient(circle at 80% 30%, #111 0 1px, transparent 1px),\n                radial-gradient(circle at 40% 70%, #111 0 1px, transparent 1px);\n            background-size: 180px 180px;\n        }\n\n        :root[data-theme=\"dark\"] .dashboard-bg-stage {\n            background:\n                radial-gradient(circle at 17% 14%, rgba(217, 111, 82, 0.22), transparent 31rem),\n                radial-gradient(circle at 82% 10%, rgba(69, 153, 126, 0.18), transparent 34rem),\n                linear-gradient(140deg, var(--bg) 0%, var(--surface-strong) 55%, var(--bg) 100%);\n        }\n\n        :root[data-theme=\"dark\"] .dashboard-bg-grid {\n            opacity: 0.62;\n            background-image:\n                linear-gradient(rgba(224, 229, 238, 0.12) 1px, transparent 1px),\n                linear-gradient(90deg, rgba(224, 229, 238, 0.1) 1px, transparent 1px);\n        }\n\n        :root[data-theme=\"dark\"] .dashboard-bg-glow {\n            opacity: 0.32;\n            mix-blend-mode: screen;\n        }\n\n        :root[data-theme=\"dark\"] .dashboard-bg-sweep {\n            opacity: 0.22;\n        }\n\n        :root[data-theme=\"dark\"] .dashboard-bg-noise {\n            opacity: 0.055;\n            filter: invert(1);\n        }\n\n        .login-shell {\n            width: min(1120px, 100%);\n            min-height: calc(100vh - clamp(28px, 4.8vw, 52px));\n            margin: 0 auto;\n            display: grid;\n            grid-template-columns: minmax(0, 1fr);\n            align-items: stretch;\n            position: relative;\n            z-index: 1;\n        }\n\n        .login-rail,\n        .login-overview,\n        .login-card {\n            background: var(--surface);\n            border: 1px solid var(--border-soft);\n            border-radius: var(--radius-card);\n            box-shadow: var(--shadow-soft-1);\n        }\n\n        .login-rail-inner {\n            position: sticky;\n            top: 24px;\n            display: flex;\n            flex-direction: column;\n            align-items: center;\n            gap: var(--space-6);\n            padding: var(--space-5) var(--space-3);\n        }\n\n        .login-brand,\n        .login-header img {\n            background: var(--surface-contrast);\n            display: grid;\n            place-items: center;\n        }\n\n        .login-brand {\n            width: 36px;\n            height: 36px;\n            border-radius: 12px;\n            padding: 6px;\n        }\n\n        .login-brand img {\n            width: 100%;\n            height: 100%;\n            object-fit: contain;\n        }\n\n        .rail-dot {\n            width: 44px;\n            height: 44px;\n            border-radius: 14px;\n            display: grid;\n            place-items: center;\n            background: var(--surface-strong);\n            border: 1px solid var(--border-strong);\n            color: var(--text-primary);\n            font-size: 0.78rem;\n            font-weight: 700;\n        }\n\n        .login-main {\n            min-width: 0;\n            display: grid;\n            grid-template-columns: minmax(0, 1.15fr) minmax(360px, 430px);\n            gap: var(--space-6);\n            align-items: center;\n        }\n\n        .login-overview {\n            min-height: 540px;\n            padding: clamp(26px, 5vw, 56px);\n            display: flex;\n            flex-direction: column;\n            justify-content: center;\n            gap: var(--space-5);\n            position: relative;\n            overflow: hidden;\n        }\n\n        .login-overview::after {\n            content: \"\";\n            position: absolute;\n            inset: auto -18% -26% auto;\n            width: 340px;\n            height: 340px;\n            border-radius: 50%;\n            background: radial-gradient(circle, rgba(111, 126, 104, 0.16), transparent 68%);\n            pointer-events: none;\n        }\n\n        .login-eyebrow {\n            display: inline-flex;\n            width: fit-content;\n            align-items: center;\n            gap: 8px;\n            border-radius: var(--radius-pill);\n            border: 1px solid var(--border-soft);\n            background: var(--surface-strong);\n            color: var(--text-secondary);\n            padding: 8px 12px;\n            font-size: 0.78rem;\n            font-weight: 700;\n            text-transform: uppercase;\n            letter-spacing: 0.07em;\n        }\n\n        .status-light {\n            width: 8px;\n            height: 8px;\n            border-radius: 50%;\n            background: var(--success);\n            box-shadow: 0 0 0 4px rgba(44, 143, 93, 0.12);\n        }\n\n        .login-copy {\n            max-width: 620px;\n            display: flex;\n            flex-direction: column;\n            gap: var(--space-5);\n        }\n\n        .login-copy h1 {\n            margin: 0;\n            color: var(--text-primary);\n            font-size: clamp(2.1rem, 5vw, 4.6rem);\n            font-weight: 780;\n            line-height: 0.94;\n            text-wrap: balance;\n        }\n\n        .login-copy p {\n            max-width: 58ch;\n            margin: 0;\n            color: var(--text-primary);\n            font-size: clamp(1rem, 1.7vw, 1.2rem);\n            line-height: 1.65;\n        }\n\n        .login-card {\n            padding: clamp(22px, 3vw, 32px);\n            align-self: center;\n        }\n\n        .login-header {\n            display: flex;\n            align-items: center;\n            gap: var(--space-4);\n            margin-bottom: var(--space-7);\n            text-align: left;\n        }\n\n        .login-header img {\n            width: 48px;\n            height: 48px;\n            border-radius: 14px;\n            padding: 8px;\n            object-fit: contain;\n            margin: 0;\n            opacity: 1;\n            animation: none;\n            box-shadow: none;\n        }\n\n        .login-header h1 {\n            margin: 0;\n            color: var(--text-primary);\n            background: none;\n            -webkit-text-fill-color: currentColor;\n            font-size: 1.15rem;\n            font-weight: 760;\n            letter-spacing: 0;\n            animation: none;\n        }\n\n        .login-header p {\n            margin: 3px 0 0;\n            color: var(--text-muted);\n            font-size: 0.86rem;\n            opacity: 1;\n            animation: none;\n        }\n\n        .login-form {\n            gap: var(--space-5);\n        }\n\n        .form-group {\n            gap: 8px;\n        }\n\n        .form-group label {\n            color: var(--text-secondary);\n            font-size: 0.78rem;\n            font-weight: 720;\n            letter-spacing: 0.07em;\n            margin: 0;\n            opacity: 1;\n            animation: none;\n        }\n\n        .form-group input {\n            background: var(--surface);\n            color: var(--text-primary);\n            border: 1px solid var(--border-soft);\n            padding: 12px 14px;\n            font-size: 0.94rem;\n            opacity: 1;\n            animation: none;\n            transform: none;\n        }\n\n        .form-group input:hover {\n            border-color: var(--border-strong);\n            transform: none;\n            box-shadow: none;\n        }\n\n        .form-group input:focus {\n            outline: 2px solid rgba(95, 111, 138, 0.2);\n            border-color: var(--accent-1);\n            background: var(--surface);\n            box-shadow: none;\n            transform: none;\n        }\n\n        .login-btn {\n            width: 100%;\n            min-height: 46px;\n            border: 1px solid var(--surface-contrast);\n            background: var(--surface-contrast);\n            color: #ffffff;\n            padding: 12px 16px;\n            font-size: 0.94rem;\n            font-weight: 740;\n            box-shadow: var(--shadow-soft-2);\n            opacity: 1;\n            animation: none;\n        }\n\n        .login-btn:hover {\n            transform: translateY(-1px);\n            box-shadow: var(--shadow-soft-3);\n        }\n\n        .login-btn.loading::after {\n            inset: 0;\n            border-top-color: currentColor;\n        }\n\n        .error-message {\n            color: var(--danger);\n            background: color-mix(in srgb, var(--danger) 10%, var(--surface));\n            border: 1px solid color-mix(in srgb, var(--danger) 28%, var(--border-soft));\n            padding: 12px 14px;\n            margin-bottom: var(--space-5);\n            font-size: 0.88rem;\n            font-weight: 650;\n            box-shadow: none;\n            animation: none;\n            opacity: 1;\n        }\n\n        .setup-link {\n            margin-top: var(--space-5);\n            color: var(--text-muted);\n            font-size: 0.85rem;\n            opacity: 1;\n            animation: none;\n        }\n\n        .setup-link a {\n            color: var(--text-primary);\n            font-weight: 680;\n        }\n\n        .setup-link a:hover {\n            color: var(--text-primary);\n            text-decoration: underline;\n            transform: none;\n        }\n\n        @media (max-width: 860px) {\n            .login-shell {\n                grid-template-columns: 1fr;\n                min-height: auto;\n            }\n\n            .login-main {\n                grid-template-columns: 1fr;\n            }\n\n            .login-overview {\n                min-height: auto;\n            }\n        }\n\n        @media (max-width: 560px) {\n            body {\n                padding: 12px;\n            }\n\n            .login-main {\n                gap: var(--space-4);\n            }\n\n            .login-card {\n                padding: 20px;\n            }\n        }\n\n        @media (prefers-reduced-motion: reduce) {\n            *, *::before, *::after {\n                animation-duration: 0.01ms !important;\n                animation-iteration-count: 1 !important;\n                transition-duration: 0.01ms !important;\n            }\n        }\n\n        @keyframes dashboard-grid-drift {\n            from { background-position: 0 0, 0 0; }\n            to { background-position: 54px 54px, 54px 54px; }\n        }\n\n        @keyframes dashboard-grid-wind {\n            0% { transform: translateX(-18%) translateY(-3%) skewX(-8deg); }\n            100% { transform: translateX(16%) translateY(5%) skewX(8deg); }\n        }\n\n        @keyframes dashboard-orb-a {\n            0% { transform: translate3d(0, 0, 0) scale(1); }\n            100% { transform: translate3d(18vw, 7vh, 0) scale(1.18); }\n        }\n\n        @keyframes dashboard-orb-b {\n            0% { transform: translate3d(0, 0, 0) scale(1); }\n            100% { transform: translate3d(-14vw, -10vh, 0) scale(1.12); }\n        }\n\n        @keyframes dashboard-bg-sweep {\n            0%, 35% { transform: translateX(-82%) skewX(-12deg); }\n            70%, 100% { transform: translateX(82%) skewX(-12deg); }\n        }\n\n        @keyframes dashboard-aurora-shift {\n            0% { transform: translateY(-3%) rotate(0deg) scale(1); }\n            100% { transform: translateY(5%) rotate(10deg) scale(1.08); }\n        }\n    </style>\n</head>\n<body>\n    <div class=\"dashboard-bg-stage\" aria-hidden=\"true\">\n        <div class=\"dashboard-bg-grid\"></div>\n        <div class=\"dashboard-bg-glow dashboard-bg-glow-a\"></div>\n        <div class=\"dashboard-bg-glow dashboard-bg-glow-b\"></div>\n        <div class=\"dashboard-bg-sweep\"></div>\n        <div class=\"dashboard-bg-aurora\"></div>\n        <div class=\"dashboard-bg-noise\"></div>\n    </div>\n    <div class=\"theme-toggle\" aria-label=\"Theme\">\n        <button class=\"theme-toggle__btn\" type=\"button\" data-theme-choice=\"light\" aria-label=\"Use light theme\">\n            <svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><circle cx=\"12\" cy=\"12\" r=\"4\"></circle><path d=\"M12 2v2\"></path><path d=\"M12 20v2\"></path><path d=\"m4.93 4.93 1.41 1.41\"></path><path d=\"m17.66 17.66 1.41 1.41\"></path><path d=\"M2 12h2\"></path><path d=\"M20 12h2\"></path><path d=\"m6.34 17.66-1.41 1.41\"></path><path d=\"m19.07 4.93-1.41 1.41\"></path></svg>\n        </button>\n        <button class=\"theme-toggle__btn\" type=\"button\" data-theme-choice=\"dark\" aria-label=\"Use dark theme\">\n            <svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M20.5 14.5A8.5 8.5 0 0 1 9.5 3.5 8.5 8.5 0 1 0 20.5 14.5Z\"></path></svg>\n        </button>\n        <button class=\"theme-toggle__btn\" type=\"button\" data-theme-choice=\"system\" aria-label=\"Use system theme\">\n            <svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><rect x=\"3\" y=\"4\" width=\"18\" height=\"12\" rx=\"2\"></rect><path d=\"M8 20h8\"></path><path d=\"M12 16v4\"></path></svg>\n        </button>\n    </div>\n    <main class=\"login-shell\">\n        <section class=\"login-main\">\n            <div class=\"login-overview\">\n                <div class=\"login-copy\">\n                    <h1>Quantified API webpanel</h1>\n                    <p>Next-gen independent powerhouse built to run your code with maximum performance and scalability, giving you full source transparency, designed with love at the Anti-Corpo BlackRift Studios :]</p>\n                </div>\n            </div>\n            <div class=\"login-card\">\n                <div class=\"login-header\">\n                    <img src=\"/dashboard-logo.png\" alt=\"Quantified API logo\">\n                    <div>\n                        <h1>Sign in</h1>\n                    </div>\n                </div>\n                <div id=\"error-message\" class=\"error-message\" style=\"display: none;\"></div>\n                <form class=\"login-form\" id=\"login-form\">\n                    <div class=\"form-group\">\n                        <label for=\"username\">Username</label>\n                        <input type=\"text\" id=\"username\" name=\"username\" placeholder=\"Dashboard username\" autocomplete=\"username\" required>\n                    </div>\n                    <div class=\"form-group\">\n                        <label for=\"password\">Password</label>\n                        <input type=\"password\" id=\"password\" name=\"password\" placeholder=\"Dashboard password\" autocomplete=\"current-password\" required>\n                    </div>\n                    <button type=\"submit\" class=\"login-btn\" id=\"login-btn\">\n                        <span id=\"btn-text\">Log In</span>\n                    </button>\n                </form>\n                <div class=\"setup-link\">\n                    Project source: <a href=\"https://github.com/Admany/Quantified-API/\" target=\"_blank\" rel=\"noopener noreferrer\">GitHub</a>\n                </div>\n            </div>\n        </section>\n    </main>\n    <script>\n        const loginForm = document.getElementById('login-form');\n        const loginButton = document.getElementById('login-btn');\n        const buttonText = document.getElementById('btn-text');\n        const errorMessage = document.getElementById('error-message');\n        const media = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : null;\n        const themeButtons = Array.from(document.querySelectorAll('[data-theme-choice]'));\n\n        function effectiveTheme(mode) {\n            if (mode === 'light' || mode === 'dark') return mode;\n            return media && media.matches ? 'dark' : 'light';\n        }\n\n        function currentThemeMode() {\n            try {\n                const saved = localStorage.getItem('quantifiedThemeMode') || localStorage.getItem('quantifiedThemeOverride') || localStorage.getItem('quantifiedTheme');\n                return saved === 'light' || saved === 'dark' ? saved : 'system';\n            } catch (ignored) {\n                return 'system';\n            }\n        }\n\n        function applyThemeMode(mode) {\n            const nextMode = mode === 'light' || mode === 'dark' ? mode : 'system';\n            document.documentElement.setAttribute('data-theme', effectiveTheme(nextMode));\n            themeButtons.forEach(button => button.classList.toggle('active', button.dataset.themeChoice === nextMode));\n        }\n\n        themeButtons.forEach(button => {\n            button.addEventListener('click', () => {\n                const mode = button.dataset.themeChoice;\n                try {\n                    if (mode === 'system') {\n                        localStorage.removeItem('quantifiedThemeMode');\n                        localStorage.removeItem('quantifiedThemeOverride');\n                        localStorage.removeItem('quantifiedTheme');\n                    } else {\n                        localStorage.setItem('quantifiedThemeMode', mode);\n                        localStorage.setItem('quantifiedThemeOverride', mode);\n                        localStorage.setItem('quantifiedTheme', mode);\n                    }\n                } catch (ignored) {\n                }\n                applyThemeMode(mode);\n            });\n        });\n\n        if (media) {\n            const refreshSystemTheme = () => {\n                if (currentThemeMode() === 'system') applyThemeMode('system');\n            };\n            if (media.addEventListener) media.addEventListener('change', refreshSystemTheme);\n            else if (media.addListener) media.addListener(refreshSystemTheme);\n        }\n\n        applyThemeMode(currentThemeMode());\n\n        loginForm.addEventListener('submit', async (e) => {\n            e.preventDefault();\n            loginButton.classList.add('loading');\n            loginButton.disabled = true;\n            buttonText.textContent = 'Checking credentials';\n            errorMessage.style.display = 'none';\n            let loginSucceeded = false;\n\n            try {\n                const formData = new FormData(e.target);\n                const response = await fetch('/api/auth/login', {\n                    method: 'POST',\n                    headers: {\n                        'Content-Type': 'application/json',\n                    },\n                    body: JSON.stringify({\n                        username: formData.get('username'),\n                        password: formData.get('password')\n                    })\n                });\n\n                if (response.ok) {\n                    loginSucceeded = true;\n                    buttonText.textContent = 'Opening';\n                    window.location.replace('/');\n                    return;\n                }\n\n                const data = await response.json().catch(() => ({}));\n                errorMessage.textContent = (data && data.error) ? data.error : 'Invalid credentials';\n                errorMessage.style.display = 'block';\n            } catch (error) {\n                errorMessage.textContent = 'Connection failed. Please try again.';\n                errorMessage.style.display = 'block';\n            } finally {\n                if (loginSucceeded) {\n                    return;\n                }\n                loginButton.classList.remove('loading');\n                loginButton.disabled = false;\n                buttonText.textContent = 'Log In';\n            }\n        });\n    </script>\n</body>\n</html>\n";
         sendHtml(exchange, html);
      }
   }

   private static void handleLogin(HttpExchange exchange) throws IOException {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

         try {
            JsonObject request = parseJsonObject(body);
            String username = request.get("username").getAsString();
            String password = request.get("password").getAsString();
            if (MultithreadingConfig.CONFIG.developerDashboardUsername.equals(username)
               && MultithreadingConfig.CONFIG.developerDashboardPassword.equals(password)) {
               String sessionId = generateSessionId();
               synchronized (SESSIONS_LOCK) {
                  sessions.put(sessionId, System.currentTimeMillis());
               }

               JsonObject response = new JsonObject();
               response.addProperty("success", true);
               response.addProperty("sessionId", sessionId);
               Headers headers = exchange.getResponseHeaders();
               headers.set("Set-Cookie", "session=" + sessionId + "; Path=/; HttpOnly; Max-Age=86400");
               sendJson(exchange, response);
            } else {
               sendError(exchange, 401, "Invalid credentials");
            }
         } catch (Exception e) {
            sendError(exchange, 400, "Invalid request");
         }
      }
   }

   private static void handleLogout(HttpExchange exchange) throws IOException {
      String sessionId = getSessionIdFromCookie(exchange);
      if (sessionId != null) {
         synchronized (SESSIONS_LOCK) {
            sessions.remove(sessionId);
         }
      }

      Headers headers = exchange.getResponseHeaders();
      headers.set("Set-Cookie", "session=; Path=/; HttpOnly; Max-Age=0");
      sendRedirect(exchange, "/login");
   }

   private static void handleSetupPage(HttpExchange exchange) throws IOException {
      if (isDashboardConfigured()) {
         sendRedirect(exchange, "/login");
      } else {
         String html = "<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n    <meta charset=\"UTF-8\">\n    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n    <title>Quantified API - Setup</title>\n    <link rel=\"stylesheet\" href=\"/dashboard.css\">\n    <link rel=\"icon\" type=\"image/png\" href=\"/dashboard-logo.png\">\n    <style>\n        :root {\n            --bg-primary: radial-gradient(120% 120% at 15% 10%, rgba(99, 102, 241, 0.55) 0%, rgba(15, 23, 42, 0.75) 45%, rgba(8, 11, 20, 0.95) 100%);\n            --surface: rgba(17, 24, 39, 0.78);\n            --surface-soft: rgba(59, 130, 246, 0.12);\n            --border: rgba(148, 163, 184, 0.28);\n            --border-strong: rgba(99, 102, 241, 0.42);\n            --text-main: #e2e8f0;\n            --text-subtle: #94a3b8;\n            --accent: #6366f1;\n            --accent-strong: #8b5cf6;\n            --shadow: 0 40px 100px rgba(15, 23, 42, 0.65);\n        }\n        * {\n            box-sizing: border-box;\n        }\n        body {\n            margin: 0;\n            min-height: 100vh;\n            display: flex;\n            align-items: center;\n            justify-content: center;\n            padding: clamp(28px, 5vh, 60px) clamp(18px, 5vw, 70px);\n            font-family: \"Inter\", \"Segoe UI\", sans-serif;\n            background: var(--bg-primary);\n            color: var(--text-main);\n            position: relative;\n            overflow-y: auto;\n        }\n        body::before,\n        body::after {\n            content: \"\";\n            position: fixed;\n            inset: 0;\n            pointer-events: none;\n            background: radial-gradient(45% 50% at 80% 15%, rgba(14, 165, 233, 0.18), transparent),\n                        radial-gradient(40% 45% at 15% 75%, rgba(125, 211, 252, 0.12), transparent);\n            mix-blend-mode: screen;\n            filter: blur(40px);\n            animation: auroraDrift 26s ease-in-out infinite;\n        }\n        main.setup-shell {\n            width: min(1060px, 100%);\n            display: grid;\n            grid-template-columns: minmax(0, 1fr) minmax(0, 1.1fr);\n            gap: clamp(28px, 4vw, 48px);\n            padding: clamp(32px, 6vw, 64px);\n            border-radius: 28px;\n            background: linear-gradient(135deg, rgba(15, 23, 42, 0.85), rgba(30, 41, 59, 0.78));\n            backdrop-filter: blur(22px) saturate(140%);\n            border: 1px solid rgba(99, 102, 241, 0.26);\n            box-shadow: var(--shadow);\n            position: relative;\n            overflow: hidden;\n            z-index: 1;\n        }\n        main.setup-shell::before {\n            content: \"\";\n            position: absolute;\n            inset: -60% -40%;\n            background: linear-gradient(160deg, transparent 0%, rgba(255, 255, 255, 0.05) 40%, rgba(255, 255, 255, 0.12) 50%, rgba(255, 255, 255, 0.05) 60%, transparent 100%);\n            mix-blend-mode: screen;\n            opacity: 0.9;\n            transform: translateY(-140%);\n            animation: glassSheen 9s ease-in-out infinite;\n            pointer-events: none;\n        }\n        .setup-copy {\n            display: flex;\n            flex-direction: column;\n            gap: clamp(20px, 4vh, 32px);\n        }\n\n        .setup-logo {\n            width: 80px;\n            height: 80px;\n            border-radius: 24px;\n            overflow: hidden;\n            display: inline-block;\n            box-shadow: 0 24px 60px rgba(8, 11, 20, 0.45);\n            align-self: flex-start;\n            opacity: 0;\n            animation: fadeInUp 0.6s 0.1s ease-out forwards;\n        }\n        .pill {\n            align-self: flex-start;\n            padding: 8px 16px;\n            border-radius: 999px;\n            background: rgba(99, 102, 241, 0.18);\n            border: 1px solid rgba(148, 163, 184, 0.32);\n            text-transform: uppercase;\n            letter-spacing: 0.08em;\n            font-size: 11px;\n            font-weight: 600;\n            color: #c7d2fe;\n        }\n        .setup-copy h1 {\n            margin: 0;\n            font-size: clamp(28px, 4vw, 40px);\n            font-weight: 700;\n            line-height: 1.2;\n        }\n        .setup-copy p {\n            margin: 0;\n            font-size: 16px;\n            line-height: 1.6;\n            color: var(--text-subtle);\n            max-width: 38ch;\n        }\n        .callouts {\n            display: grid;\n            gap: 16px;\n        }\n        .callout {\n            padding: 16px 18px;\n            border-radius: 16px;\n            background: rgba(148, 163, 184, 0.08);\n            border: 1px solid rgba(148, 163, 184, 0.22);\n            display: flex;\n            gap: 14px;\n            align-items: flex-start;\n            color: var(--text-subtle);\n            font-size: 14px;\n            line-height: 1.5;\n        }\n        .callout .icon {\n            width: 36px;\n            height: 36px;\n            border-radius: 12px;\n            background: rgba(59, 130, 246, 0.18);\n            border: 1px solid rgba(99, 102, 241, 0.3);\n            display: flex;\n            align-items: center;\n            justify-content: center;\n            color: #c7d2fe;\n            font-size: 18px;\n            flex-shrink: 0;\n        }\n        .setup-card {\n            padding: clamp(22px, 3vw, 32px);\n            border-radius: 22px;\n            background: var(--surface);\n            border: 1px solid var(--border);\n            box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.04);\n            display: flex;\n            flex-direction: column;\n            gap: 24px;\n        }\n        .setup-card header {\n            display: flex;\n            flex-direction: column;\n            gap: 10px;\n        }\n        .setup-card header h2 {\n            margin: 0;\n            font-size: 24px;\n            color: #c7d2fe;\n        }\n        .setup-card header p {\n            margin: 0;\n            font-size: 14px;\n            line-height: 1.6;\n            color: var(--text-subtle);\n        }\n        #error-message {\n            display: none;\n            padding: 12px 14px;\n            border-radius: 12px;\n            background: rgba(248, 113, 113, 0.12);\n            border: 1px solid rgba(248, 113, 113, 0.35);\n            color: #fecaca;\n            font-size: 14px;\n        }\n        form.setup-form {\n            display: flex;\n            flex-direction: column;\n            gap: 20px;\n        }\n        .field-grid {\n            display: grid;\n            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));\n            gap: 18px;\n        }\n        .field-group {\n            display: flex;\n            flex-direction: column;\n            gap: 8px;\n        }\n        .auth-credentials {\n            transition: opacity 0.2s ease, filter 0.2s ease;\n        }\n        .auth-credentials.is-disabled {\n            opacity: 0.45;\n            filter: saturate(65%);\n            pointer-events: none;\n        }\n        .auth-credentials.is-disabled input {\n            cursor: not-allowed;\n        }\n        label {\n            font-size: 13px;\n            letter-spacing: 0.01em;\n            text-transform: uppercase;\n            color: #cbd5f5;\n            font-weight: 600;\n        }\n        input[type=\"text\"],\n        input[type=\"number\"],\n        input[type=\"password\"],\n        select {\n            padding: 12px 14px;\n            border-radius: 12px;\n            border: 1px solid rgba(148, 163, 184, 0.3);\n            background: rgba(15, 23, 42, 0.6);\n            color: var(--text-main);\n            font-size: 15px;\n            transition: border 0.18s ease, box-shadow 0.18s ease;\n        }\n        input:focus,\n        select:focus {\n            outline: none;\n            border-color: var(--accent-strong);\n            box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.18);\n        }\n        ::placeholder {\n            color: rgba(148, 163, 184, 0.5);\n        }\n        .checkbox-line {\n            display: flex;\n            gap: 14px;\n            align-items: center;\n            padding: 12px 14px;\n            border-radius: 14px;\n            background: rgba(79, 70, 229, 0.12);\n            border: 1px solid rgba(99, 102, 241, 0.26);\n            color: var(--text-subtle);\n            font-size: 14px;\n        }\n        .checkbox-line input[type=\"checkbox\"] {\n            appearance: none;\n            width: 18px;\n            height: 18px;\n            border-radius: 6px;\n            border: 1px solid rgba(165, 180, 252, 0.6);\n            background: rgba(99, 102, 241, 0.22);\n            box-shadow: inset 0 1px 2px rgba(15, 23, 42, 0.45);\n            display: grid;\n            place-items: center;\n            transition: border 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;\n        }\n        .checkbox-line input[type=\"checkbox\"]::after {\n            content: \"\";\n            width: 8px;\n            height: 8px;\n            border-radius: 3px;\n            background: transparent;\n            transition: transform 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;\n            transform: scale(0);\n        }\n        .checkbox-line input[type=\"checkbox\"]:checked {\n            background: linear-gradient(135deg, rgba(99, 102, 241, 0.6), rgba(139, 92, 246, 0.5));\n            border-color: rgba(165, 180, 252, 0.9);\n            box-shadow: 0 0 12px rgba(129, 140, 248, 0.35);\n        }\n        .checkbox-line input[type=\"checkbox\"]:checked::after {\n            background: #ede9fe;\n            box-shadow: 0 0 10px rgba(192, 132, 252, 0.5);\n            transform: scale(1);\n        }\n        .checkbox-line input[type=\"checkbox\"]:focus-visible {\n            outline: none;\n            border-color: rgba(129, 140, 248, 1);\n            box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.3);\n        }\n        .pw-strength {\n            display: flex;\n            flex-direction: column;\n            gap: 10px;\n        }\n        .pw-strength .meter {\n            width: 100%;\n            height: 10px;\n            border-radius: 999px;\n            background: rgba(148, 163, 184, 0.18);\n            overflow: hidden;\n            border: 1px solid rgba(99, 102, 241, 0.25);\n        }\n        .pw-strength .meter .bar {\n            height: 100%;\n            width: 0%;\n            background: linear-gradient(90deg, #ef4444, #f97316);\n            transition: width 0.2s ease, background 0.2s ease;\n        }\n        .pw-hints {\n            display: flex;\n            flex-wrap: wrap;\n            gap: 10px;\n            font-size: 12px;\n        }\n        .pw-hints .hint {\n            padding: 6px 10px;\n            border-radius: 999px;\n            background: rgba(99, 102, 241, 0.16);\n            border: 1px solid rgba(129, 140, 248, 0.4);\n            color: rgba(226, 232, 240, 0.8);\n            transition: background 0.2s ease, border 0.2s ease, color 0.2s ease;\n        }\n        .pw-hints .hint.ok {\n            background: rgba(34, 197, 94, 0.16);\n            border-color: rgba(16, 185, 129, 0.4);\n            color: rgba(209, 250, 229, 0.9);\n        }\n        .setup-btn {\n            margin-top: 8px;\n            padding: 14px 20px;\n            border-radius: 14px;\n            border: none;\n            background: linear-gradient(135deg, var(--accent), var(--accent-strong));\n            color: #f8fafc;\n            font-size: 16px;\n            font-weight: 600;\n            letter-spacing: 0.02em;\n            cursor: pointer;\n            transition: transform 0.2s ease, box-shadow 0.2s ease, filter 0.2s ease;\n            box-shadow: 0 18px 40px rgba(99, 102, 241, 0.35);\n        }\n        .setup-btn:hover {\n            transform: translateY(-2px);\n            filter: brightness(1.05);\n        }\n        .setup-btn:disabled {\n            opacity: 0.5;\n            cursor: not-allowed;\n            transform: none;\n            box-shadow: none;\n        }\n        @keyframes auroraDrift {\n            0% { transform: translate3d(-6%, -4%, 0) scale(1); opacity: 0.92; }\n            50% { transform: translate3d(8%, 6%, 0) scale(1.08); opacity: 1; }\n            100% { transform: translate3d(-4%, 12%, 0) scale(1.02); opacity: 0.95; }\n        }\n        @keyframes glassSheen {\n            0% { transform: translateY(-150%); }\n            50% { transform: translateY(120%); }\n            100% { transform: translateY(200%); }\n        }\n        @media (prefers-reduced-motion: reduce) {\n            body::before,\n            body::after,\n            main.setup-shell::before {\n                animation: none;\n            }\n        }\n        @media (max-width: 900px) {\n            main.setup-shell {\n                grid-template-columns: 1fr;\n            }\n            .setup-copy {\n                order: 2;\n            }\n            .setup-card {\n                order: 1;\n            }\n        }\n        @media (max-width: 640px) {\n            body {\n                padding: 24px;\n            }\n            main.setup-shell {\n                padding: 24px;\n                border-radius: 20px;\n            }\n            .setup-card {\n                padding: 20px;\n            }\n            .callout {\n                flex-direction: column;\n            }\n        }\n    </style>\n</head>\n<body>\n    <div class=\"aurora\" aria-hidden=\"true\"></div>\n    <main class=\"setup-shell\">\n        <section class=\"setup-copy\">\n            <img src=\"/dashboard-logo.png\" alt=\"Quantified API logo\" class=\"setup-logo\">\n            <span class=\"pill\">First Time Setup</span>\n            <h1>Prepare the Quantified webpanel for secure access.</h1>\n            <p>Lock the dashboard behind strong credentials, choose the bind address and port, and opt into HTTPS when deploying beyond your LAN.</p>\n            <div class=\"callouts\">\n                <div class=\"callout\">\n                    <div class=\"icon\">!</div>\n                    <div>Setup won't move forward until your password meets every security requirement. That way, all development data stays locked behind strong authentication right from the start.</div>\n                </div>\n                <div class=\"callout\">\n                    <div class=\"icon\">i</div>\n                    <div>Turn on HTTPS once you have your keystore ready. You can always change these settings later in the Quantified config file.</div>\n                </div>\n            </div>\n        </section>\n        <section class=\"setup-card\">\n            <header>\n                <h2>Configuration</h2>\n                <p>Everything here writes to the Quantified dashboard config. You can adjust the values at any time through the config file.</p>\n            </header>\n            <div id=\"error-message\"></div>\n            <form class=\"setup-form\" id=\"setup-form\" novalidate>\n                <div class=\"field-grid\">\n                    <div class=\"field-group\">\n                        <label for=\"host\">Host / IP</label>\n                        <input type=\"text\" id=\"host\" name=\"host\" value=\"0.0.0.0\" autocomplete=\"off\" required>\n                    </div>\n                    <div class=\"field-group\">\n                        <label for=\"port\">Port</label>\n                        <input type=\"number\" id=\"port\" name=\"port\" value=\"8765\" min=\"1024\" max=\"65535\" required>\n                    </div>\n                </div>\n                <div class=\"checkbox-line\">\n                    <input type=\"checkbox\" id=\"https\" name=\"https\">\n                    <label for=\"https\">Enable HTTPS (requires a configured keystore)</label>\n                </div>\n                <div class=\"checkbox-line\">\n                    <input type=\"checkbox\" id=\"auth\" name=\"auth\" checked>\n                    <label for=\"auth\">Require authentication to open the dashboard</label>\n                </div>\n                <div class=\"field-group auth-credentials\" data-auth-block>\n                    <label for=\"username\">Username</label>\n                    <input type=\"text\" id=\"username\" name=\"username\" autocomplete=\"username\" required>\n                </div>\n                <div class=\"field-group auth-credentials\" data-auth-block>\n                    <label for=\"password\">Password</label>\n                    <input type=\"password\" id=\"password\" name=\"password\" autocomplete=\"new-password\">\n                    <div id=\"pw-strength\" class=\"pw-strength\" aria-hidden=\"true\">\n                        <div class=\"meter\"><div id=\"meter-bar\" class=\"bar\"></div></div>\n                        <div id=\"pw-hints\" class=\"pw-hints\">\n                            <div class=\"hint\" id=\"hint-length\">Minimum 8 characters</div>\n                            <div class=\"hint\" id=\"hint-lower\">Lowercase</div>\n                            <div class=\"hint\" id=\"hint-upper\">Uppercase</div>\n                            <div class=\"hint\" id=\"hint-digit\">Digit</div>\n                            <div class=\"hint\" id=\"hint-symbol\">Symbol</div>\n                        </div>\n                    </div>\n                </div>\n                <div class=\"field-group auth-credentials\" data-auth-block>\n                    <label for=\"confirm-password\">Confirm Password</label>\n                    <input type=\"password\" id=\"confirm-password\" name=\"confirm-password\" autocomplete=\"new-password\">\n                </div>\n                <button type=\"submit\" class=\"setup-btn\" id=\"setup-btn\">Complete Setup</button>\n            </form>\n        </section>\n    </main>\n    <script>\n        document.getElementById('setup-form').addEventListener('submit', async (e) => {\n            e.preventDefault();\n            const btn = document.getElementById('setup-btn');\n            const errorDiv = document.getElementById('error-message');\n\n            const password = document.getElementById('password').value;\n            const confirmPassword = document.getElementById('confirm-password').value;\n\n            // Password equality check\n            if (password !== confirmPassword) {\n                errorDiv.textContent = 'Passwords do not match';\n                errorDiv.style.display = 'block';\n                return;\n            }\n\n            // Complexity check: min 8, must include lower, upper, digit and symbol\n            const complexity = /(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}/;\n            if (!complexity.test(password)) {\n                errorDiv.textContent = 'Password must be at least 8 characters and include upper, lower, digits and a symbol.';\n                errorDiv.style.display = 'block';\n                return;\n            }\n\n            btn.disabled = true;\n            btn.textContent = 'Setting up...';\n            errorDiv.style.display = 'none';\n\n            try {\n                const formData = new FormData(e.target);\n                const response = await fetch('/api/setup', {\n                    method: 'POST',\n                    headers: {\n                        'Content-Type': 'application/json',\n                    },\n                    body: JSON.stringify({\n                        host: formData.get('host'),\n                        port: parseInt(formData.get('port')),\n                        https: formData.has('https'),\n                        auth: formData.has('auth'),\n                        username: formData.get('username'),\n                        password: formData.get('password'),\n                        confirmPassword: formData.get('confirm-password')\n                    })\n                });\n\n                if (response.ok) {\n                    alert('Setup complete! The webpanel will restart with your new configuration.');\n                    window.location.href = '/login';\n                } else {\n                    const data = await response.json();\n                    errorDiv.textContent = data.error || 'Setup failed';\n                    errorDiv.style.display = 'block';\n                }\n            } catch (error) {\n                errorDiv.textContent = 'Network error. Please try again.';\n                errorDiv.style.display = 'block';\n            } finally {\n                btn.disabled = false;\n                btn.textContent = 'Complete Setup';\n            }\n        });\n\n        // Password strength + dynamic form state for setup\n        (function() {\n            const pwd = document.getElementById('password');\n            const meterBar = document.getElementById('meter-bar');\n            const confirm = document.getElementById('confirm-password');\n            const authBox = document.getElementById('auth');\n            const setupBtn = document.getElementById('setup-btn');\n            const usernameInput = document.getElementById('username');\n            const hints = {\n                length: document.getElementById('hint-length'),\n                lower: document.getElementById('hint-lower'),\n                upper: document.getElementById('hint-upper'),\n                digit: document.getElementById('hint-digit'),\n                symbol: document.getElementById('hint-symbol')\n            };\n\n            function scorePassword(value) {\n                let score = 0;\n                if (value.length >= 8) score += 1;\n                if (/[a-z]/.test(value)) score += 1;\n                if (/[A-Z]/.test(value)) score += 1;\n                if (/\\d/.test(value)) score += 1;\n                if (/[^A-Za-z0-9]/.test(value)) score += 1;\n                return score; // 0..5\n            }\n\n            function updateFormState() {\n                const authRequired = authBox && authBox.checked;\n                const val = pwd ? pwd.value || '' : '';\n                const score = scorePassword(val);\n                const complexEnough = score === 5; // require all checks for server validation\n                const confirmVal = confirm ? confirm.value : '';\n                const usernameOk = usernameInput ? usernameInput.value && usernameInput.value.trim().length > 0 : true;\n\n                if (authRequired) {\n                    if (pwd) pwd.required = true;\n                    if (confirm) confirm.required = true;\n                    if (setupBtn) setupBtn.disabled = !(usernameOk && complexEnough && val === confirmVal);\n                } else {\n                    if (pwd) pwd.required = false;\n                    if (confirm) confirm.required = false;\n                    if (setupBtn) setupBtn.disabled = false; // no auth requested -> allow\n                }\n            }\n\n            function updateMeter() {\n                const val = pwd ? pwd.value || '' : '';\n                const score = scorePassword(val);\n                const pct = Math.round((score / 5) * 100);\n                if (meterBar) {\n                    meterBar.style.width = pct + '%';\n                    let bg = 'linear-gradient(90deg, #ef4444, #f97316)';\n                    if (score >= 4) bg = 'linear-gradient(90deg,#10b981,#059669)';\n                    else if (score >= 3) bg = 'linear-gradient(90deg,#f59e0b,#f97316)';\n                    meterBar.style.background = bg;\n                }\n                if (hints.length) hints.length.classList.toggle('ok', val.length >= 8);\n                if (hints.lower) hints.lower.classList.toggle('ok', /[a-z]/.test(val));\n                if (hints.upper) hints.upper.classList.toggle('ok', /[A-Z]/.test(val));\n                if (hints.digit) hints.digit.classList.toggle('ok', /\\d/.test(val));\n                if (hints.symbol) hints.symbol.classList.toggle('ok', /[^A-Za-z0-9]/.test(val));\n                updateFormState();\n            }\n\n            if (pwd) pwd.addEventListener('input', updateMeter);\n            if (confirm) confirm.addEventListener('input', updateFormState);\n            if (authBox) authBox.addEventListener('change', updateFormState);\n            if (usernameInput) usernameInput.addEventListener('input', updateFormState);\n            updateMeter();\n            updateFormState();\n        }());\n    </script>\n</body>\n</html>\n";
         sendHtml(exchange, html);
      }
   }

   private static void handleSetup(HttpExchange exchange) throws IOException {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
         sendError(exchange, 405, "Method not allowed");
      } else {
         String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

         try {
            JsonObject request = parseJsonObject(body);
            String host = request.get("host").getAsString();
            int port = request.get("port").getAsInt();
            boolean https = request.has("https") && request.get("https").getAsBoolean();
            boolean auth = request.has("auth") && request.get("auth").getAsBoolean();
            String username = request.get("username").getAsString();
            String password = request.get("password").getAsString();
            String confirm = request.has("confirmPassword") ? request.get("confirmPassword").getAsString() : null;
            if (port < 1024 || port > 65535) {
               sendError(exchange, 400, "Port must be between 1024 and 65535");
               return;
            }

            if (auth) {
               if (username == null || username.trim().isEmpty()) {
                  sendError(exchange, 400, "Username cannot be empty");
                  return;
               }

               if (password == null || confirm == null || !password.equals(confirm)) {
                  sendError(exchange, 400, "Passwords do not match");
                  return;
               }

               if (!isPasswordComplex(password)) {
                  sendError(exchange, 400, "Password does not meet complexity requirements: min 8 chars, include upper+lower+digit+symbol");
                  return;
               }
            }

            MultithreadingConfig.CONFIG.developerDashboardHost = host;
            MultithreadingConfig.CONFIG.developerDashboardPort = port;
            MultithreadingConfig.CONFIG.developerDashboardHttps = https;
            MultithreadingConfig.CONFIG.developerDashboardAuth = auth;
            if (auth) {
               MultithreadingConfig.CONFIG.developerDashboardUsername = username.trim();
               MultithreadingConfig.CONFIG.developerDashboardPassword = password;
            }

            MultithreadingConfig.writePrettyJsonConfig(MultithreadingConfig.CONFIG);
            DeveloperFeatures.setDashboardEnabled(true, true);
            JsonObject response = new JsonObject();
            response.addProperty("success", true);
            response.addProperty("message", "Setup complete. Server restarting...");
            sendJson(exchange, response);
         } catch (Exception e) {
            sendError(exchange, 400, "Invalid request");
         }
      }
   }

   private static boolean isDashboardConfigured() {
      try {
         MultithreadingConfig.Config config = MultithreadingConfig.CONFIG;
         if (config == null) {
            return false;
         }

         if (!config.developerDashboardAuth) {
            return true;
         }

         String u = config.developerDashboardUsername;
         String p = config.developerDashboardPassword;
         return u != null && !u.isBlank() && p != null && !p.isBlank();
      } catch (Throwable t) {
         return false;
      }
   }

   private static boolean isPasswordComplex(String pw) {
      if (pw == null) {
         return false;
      }

      if (pw.length() < 8) {
         return false;
      }

      boolean hasLower = pw.chars().anyMatch(Character::isLowerCase);
      boolean hasUpper = pw.chars().anyMatch(Character::isUpperCase);
      boolean hasDigit = pw.chars().anyMatch(Character::isDigit);
      boolean hasSymbol = pw.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
      return hasLower && hasUpper && hasDigit && hasSymbol;
   }

   private static boolean isAuthenticated(HttpExchange exchange) {
      String sessionId = getSessionIdFromCookie(exchange);
      if (sessionId == null) {
         return false;
      }

      synchronized (SESSIONS_LOCK) {
         Long timestamp = sessions.get(sessionId);
         if (timestamp == null) {
            return false;
         } else if (System.currentTimeMillis() - timestamp > 86400000L) {
            sessions.remove(sessionId);
            return false;
         } else {
            sessions.put(sessionId, System.currentTimeMillis());
            return true;
         }
      }
   }

   private static String getSessionIdFromCookie(HttpExchange exchange) {
      Headers headers = exchange.getRequestHeaders();
      List<String> cookies = headers.get("Cookie");
      if (cookies != null) {
         for (String cookie : cookies) {
            String[] parts = cookie.split(";");

            for (String part : parts) {
               part = part.trim();
               if (part.startsWith("session=")) {
                  return part.substring("session=".length());
               }
            }
         }
      }

      return null;
   }

   private static String generateSessionId() {
      return UUID.randomUUID().toString();
   }

   private static void sendRedirect(HttpExchange exchange, String location) throws IOException {
      Headers headers = exchange.getResponseHeaders();
      headers.set("Location", location);
      exchange.sendResponseHeaders(302, -1L);
      exchange.close();
   }

   private static void sendHtml(HttpExchange exchange, String html) throws IOException {
      byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
      Headers headers = exchange.getResponseHeaders();
      applyCors(headers);
      headers.set("Content-Type", "text/html;charset=UTF-8");
      exchange.sendResponseHeaders(200, bytes.length);

      try (OutputStream os = exchange.getResponseBody()) {
         os.write(bytes);
      }

      exchange.close();
   }

   static {
      suppressOshiWmiNoise();
   }

   @FunctionalInterface
   private interface CheckedHandler {
      void handle(HttpExchange var1) throws Exception;
   }

   private static final class LinuxHwmonSensors {
      private static final Path HWMON_ROOT = Paths.get("/sys/class/hwmon");
      private static final String[] GPU_HINTS = new String[]{"amdgpu", "nvidia", "radeon", "gpu"};

      static double readGpuTemperature() {
         try {
            if (!Files.isDirectory(HWMON_ROOT)) {
               return Double.NaN;
            }

            try (DirectoryStream<Path> dirs = Files.newDirectoryStream(HWMON_ROOT, "hwmon*")) {
               for (Path dir : dirs) {
                  String name = readFirstLine(dir.resolve("name"));
                  if (isGpuDevice(name)) {
                     double value = readFirstTemperature(dir);
                     if (!Double.isNaN(value) && value > 0.0) {
                        return value;
                     }
                  }
               }
            }
         } catch (IOException | SecurityException var10) {
         }

         return Double.NaN;
      }

      private static boolean isGpuDevice(String name) {
         if (name == null) {
            return false;
         }

         String lower = name.toLowerCase(Locale.ROOT);

         for (String hint : GPU_HINTS) {
            if (lower.contains(hint)) {
               return true;
            }
         }

         return false;
      }

      private static double readFirstTemperature(Path dir) throws IOException {
         try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "temp*_input")) {
            for (Path file : files) {
               double parsed = parseTemperature(readFirstLine(file));
               if (!Double.isNaN(parsed)) {
                  return parsed;
               }
            }
         }

         return Double.NaN;
      }

      private static double parseTemperature(String raw) {
         if (raw != null && !raw.isBlank()) {
            try {
               double value = Double.parseDouble(raw.trim());
               return value > 1000.0 ? value / 1000.0 : value;
            } catch (NumberFormatException ignored) {
               return Double.NaN;
            }
         } else {
            return Double.NaN;
         }
      }

      private static String readFirstLine(Path file) {
         if (file != null && Files.isRegularFile(file)) {
            try (BufferedReader reader = Files.newBufferedReader(file)) {
               return reader.readLine();
            } catch (IOException ignored) {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private static final class ModActivityMetrics {
      final String modId;
      String displayName;
      long taskEvents;
      long gpuEvents;
      long parallelEvents;
      long multithreadingEvents;
      long otherEvents;
      long batchCount;
      long batchTotal;
      int batchMax;
      long cacheHits;
      long cacheMisses;
      long cacheEntries;
      long cacheEvictions;
      long diskBytes;
      long ramBytes;
      long peakVramBytes;
      int queueDepth;
      double tasksPerSecond;
      long lastSeenMs;

      ModActivityMetrics(String modId) {
         this.modId = modId != null && !modId.isBlank() ? modId : "unknown-mod";
         this.displayName = this.modId;
      }

      long activityScore() {
         return this.taskEvents + this.cacheHits + this.cacheMisses + this.batchTotal + this.queueDepth;
      }
   }

   private record ServerBinding(HttpServer server, String host) {
   }
}
