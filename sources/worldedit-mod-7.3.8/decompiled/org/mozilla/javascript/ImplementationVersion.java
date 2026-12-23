package org.mozilla.javascript;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Enumeration;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

public class ImplementationVersion {
   private String versionString;
   private static final ImplementationVersion version = new ImplementationVersion();

   public static String get() {
      return version.versionString;
   }

   private ImplementationVersion() {
      Enumeration<URL> urls;
      try {
         urls = ImplementationVersion.class.getClassLoader().getResources("META-INF/MANIFEST.MF");
      } catch (IOException ioe) {
         return;
      }

      while (urls.hasMoreElements()) {
         URL metaUrl = urls.nextElement();

         try {
            try (InputStream is = metaUrl.openStream()) {
               Manifest mf = new Manifest(is);
               Attributes attrs = mf.getMainAttributes();
               if (!"Mozilla Rhino".equals(attrs.getValue("Implementation-Title"))) {
                  continue;
               }

               this.versionString = "Rhino " + attrs.getValue("Implementation-Version") + " " + attrs.getValue("Built-Date").replaceAll("-", " ");
            }

            return;
         } catch (IOException var21) {
         }
      }
   }
}
