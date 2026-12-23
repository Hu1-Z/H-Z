package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

public abstract class PatchSource {
   PatchSource() {
   }

   protected abstract InputStream open() throws IOException;

   public abstract String getLocation();

   public Path getFile() {
      return null;
   }

   InputStream openStream() throws IOException {
      InputStream in = this.open();
      if (in == null) {
         throw new FileNotFoundException(this.getLocation());
      } else {
         return in;
      }
   }

   public static PatchSource classpath(final Class<?> anchor, String resourceName) {
      if (anchor != null && resourceName != null) {
         final String name = resourceName.startsWith("/") ? resourceName.substring(1) : resourceName;
         return new PatchSource() {
            @Override
            protected InputStream open() {
               ClassLoader loader = anchor.getClassLoader();
               return loader != null ? loader.getResourceAsStream(name) : ClassLoader.getSystemResourceAsStream(name);
            }

            @Override
            public String getLocation() {
               return "classpath resource " + name + " (via " + anchor.getName() + ")";
            }
         };
      } else {
         throw new IllegalArgumentException("anchor and resourceName are required");
      }
   }

   public static PatchSource path(final Path file) {
      if (file == null) {
         throw new IllegalArgumentException("file is required");
      } else {
         return new PatchSource() {
            @Override
            protected InputStream open() throws IOException {
               return Files.newInputStream(file);
            }

            @Override
            public String getLocation() {
               return "file " + file;
            }

            @Override
            public Path getFile() {
               return file;
            }
         };
      }
   }

   public static PatchSource stream(final String location, final Callable<? extends InputStream> opener) {
      if (location != null && opener != null) {
         return new PatchSource() {
            @Override
            protected InputStream open() throws IOException {
               try {
                  return opener.call();
               } catch (IOException e) {
                  throw e;
               } catch (Exception e) {
                  throw new IOException(e);
               }
            }

            @Override
            public String getLocation() {
               return location;
            }
         };
      } else {
         throw new IllegalArgumentException("location and opener are required");
      }
   }
}
