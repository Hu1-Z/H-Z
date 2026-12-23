package io.github.satxm.mcwifipnp.network;

import io.netty.channel.socket.InternetProtocolFamily;
import io.netty.util.NetUtil;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import javax.annotation.Nullable;

public enum GlobalIPs {
   IP_SB_4("https://api-ipv4.ip.sb/ip", InternetProtocolFamily.IPv4),
   IP_SB_6("https://api-ipv6.ip.sb/ip", InternetProtocolFamily.IPv6),
   IPW_CN_4("https://4.ipw.cn", InternetProtocolFamily.IPv4),
   IPW_CN_6("https://6.ipw.cn", InternetProtocolFamily.IPv6);

   public final String apiEndPoint;
   public final InternetProtocolFamily family;

   GlobalIPs(String apiEndPoint, InternetProtocolFamily family) {
      this.apiEndPoint = apiEndPoint;
      this.family = family;
   }

   @Nullable
   public String fetch() {
      return fetchGlobalIP(this.apiEndPoint, this.family);
   }

   @Nullable
   public static String fetchGlobalIP(String apiProvider, InternetProtocolFamily family) {
      String ip = null;

      try {
         URL url = URI.create(apiProvider).toURL();
         URLConnection URLconnection = url.openConnection();
         InputStreamReader isr = new InputStreamReader(URLconnection.getInputStream());
         BufferedReader bufferReader = new BufferedReader(isr);

         String line;
         while ((line = bufferReader.readLine()) != null) {
            ip = line;
         }

         bufferReader.close();
      } catch (Exception var8) {
      }

      if (ip == null) {
         return null;
      }

      return switch (family) {
         case IPv4 -> {
            if (!NetUtil.isValidIpV4Address(ip)) {
               yield null;
            }
         }
         case IPv6 -> {
            if (!NetUtil.isValidIpV6Address(ip)) {
               yield null;
            }
         }
         default -> null;
      };
   }

   @Nullable
   public static String fetchGlobalIP(InternetProtocolFamily family) {
      for (GlobalIPs api : values()) {
         if (api.family == family) {
            String ip = api.fetch();
            if (ip != null) {
               return ip;
            }
         }
      }

      return null;
   }
}
