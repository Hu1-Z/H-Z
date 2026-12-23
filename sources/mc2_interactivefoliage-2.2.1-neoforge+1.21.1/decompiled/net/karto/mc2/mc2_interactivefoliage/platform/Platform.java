package net.karto.mc2.mc2_interactivefoliage.platform;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public interface Platform {
   boolean isModLoaded(String var1);

   Path configDir();

   Platform.ModLoader loader();

   default List<byte[]> readAll(String path) {
      List<byte[]> found = new ArrayList<>();

      try {
         Enumeration<URL> urls = Platform.class.getClassLoader().getResources(path);

         while (urls.hasMoreElements()) {
            try (InputStream in = urls.nextElement().openStream()) {
               found.add(in.readAllBytes());
            }
         }
      } catch (IOException var9) {
      }

      return found;
   }

   enum ModLoader {
      FABRIC,
      NEOFORGE,
      FORGE;
   }
}
