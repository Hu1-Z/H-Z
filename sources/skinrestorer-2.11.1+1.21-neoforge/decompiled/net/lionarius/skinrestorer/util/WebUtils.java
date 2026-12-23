package net.lionarius.skinrestorer.util;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.config.Proxy;

public final class WebUtils {
   public static final String DEFAULT_USER_AGENT = String.format("SkinRestorer/%d", System.currentTimeMillis() % 65535L);
   private static volatile String USER_AGENT = DEFAULT_USER_AGENT;
   private static volatile HttpClient HTTP_CLIENT = null;

   private WebUtils() {
   }

   public static String getUserAgent() {
      return USER_AGENT;
   }

   public static void recreateHttpClient() {
      String configUserAgent = SkinRestorer.getConfig().request().userAgent();
      USER_AGENT = configUserAgent.isEmpty() ? DEFAULT_USER_AGENT : configUserAgent;
      HttpClient oldClient = HTTP_CLIENT;
      HTTP_CLIENT = buildClient();
      closeClient(oldClient);
   }

   public static void closeClient(HttpClient client) {
      if (client instanceof AutoCloseable closeable) {
         Thread thread = new Thread(() -> {
            try {
               closeable.close();
            } catch (Exception e) {
               SkinRestorer.LOGGER.debug("Failed to close previous HTTP client", e);
            }
         }, "SkinRestorer-HttpClient-Close");
         thread.setDaemon(true);
         thread.start();
      }
   }

   private static Duration getTimeoutDuration() {
      try {
         Duration timeout = Duration.of(SkinRestorer.getConfig().request().timeout(), ChronoUnit.SECONDS);
         if (!timeout.isZero() && !timeout.isNegative()) {
            return timeout;
         } else {
            throw new IllegalArgumentException("timeout must be positive");
         }
      } catch (IllegalArgumentException e) {
         SkinRestorer.LOGGER.error("Failed to set request timeout", e);
         return Duration.of(10L, ChronoUnit.SECONDS);
      }
   }

   private static HttpClient buildClient() {
      Builder builder = HttpClient.newBuilder();
      Optional<Proxy> proxy = SkinRestorer.getConfig().request().proxy();
      proxy.ifPresent(value -> builder.proxy(ProxySelector.of(InetSocketAddress.createUnresolved(value.host(), value.port()))));
      builder.connectTimeout(getTimeoutDuration());
      return builder.build();
   }

   public static HttpResponse<String> executeRequest(HttpRequest request) throws IOException {
      return executeRequest(request, BodyHandlers.ofString());
   }

   public static <T> HttpResponse<T> executeRequest(HttpRequest request, BodyHandler<T> bodyHandler) throws IOException {
      try {
         HttpRequest modifiedRequest = HttpRequest.newBuilder(request, (name, value) -> true)
            .header("User-Agent", getUserAgent())
            .timeout(getTimeoutDuration())
            .build();
         HttpResponse<T> response = HTTP_CLIENT.send(modifiedRequest, bodyHandler);
         if (response.statusCode() >= 500) {
            throw new IOException("server error " + response.statusCode());
         } else {
            return response;
         }
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new IOException(e);
      }
   }

   public static URI parseUri(String uri) {
      if (uri != null && !uri.isEmpty()) {
         try {
            return URI.create(uri);
         } catch (IllegalArgumentException e) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static String ensureTrailingSlash(String url) {
      return url.endsWith("/") ? url : url + "/";
   }

   public static String urlEncode(String value) {
      return URLEncoder.encode(value, StandardCharsets.UTF_8);
   }

   public static void throwOnClientErrors(HttpResponse<?> response) {
      String message = switch (response.statusCode()) {
         case 400 -> "bad request";
         case 401 -> "unauthorized";
         case 403 -> "forbidden";
         case 404 -> "not found";
         case 405 -> "method not allowed";
         case 408 -> "request timeout";
         case 429 -> "too many requests";
         default -> null;
      };
      if (message != null) {
         throw new IllegalStateException(message);
      }
   }
}
