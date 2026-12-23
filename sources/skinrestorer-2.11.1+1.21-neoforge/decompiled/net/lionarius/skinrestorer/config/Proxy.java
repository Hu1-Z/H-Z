package net.lionarius.skinrestorer.config;

import org.jetbrains.annotations.NotNull;

public record Proxy(@NotNull String host, int port) {
   public static Proxy parse(@NotNull String proxy) {
      int colonIndex = proxy.lastIndexOf(58);
      if (colonIndex == -1) {
         throw new IllegalArgumentException("no port in hostname");
      } else {
         int port = Integer.parseInt(proxy.substring(colonIndex + 1));
         if (port >= 0 && port <= 65535) {
            String host = proxy.substring(0, colonIndex);
            return new Proxy(host, port);
         } else {
            throw new IllegalArgumentException("port out of range: " + port);
         }
      }
   }
}
