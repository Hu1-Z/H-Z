package com.tacz.guns.resource.convert;

import com.tacz.guns.resource.GunPackOverlayResolver;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class GunPackInput implements AutoCloseable {
   final Map<String, GunPackInput.Opener> files = new TreeMap<>();
   private ZipFile zip;

   GunPackInput(Path source) throws IOException {
      try {
         if (Files.isDirectory(source)) {
            Path root = source.toRealPath();

            try (Stream<Path> stream = Files.walk(source)) {
               for (Path file : stream.toList()) {
                  if (!file.toRealPath().startsWith(root)) {
                     throw new IOException("Pack path escapes source: " + file);
                  }

                  if (Files.isSymbolicLink(file) && Files.isDirectory(file)) {
                     throw new IOException("Linked pack directories are not supported: " + file);
                  }

                  if (Files.isRegularFile(file)) {
                     String name = source.relativize(file).toString().replace('\\', '/');
                     GunPackOverlayResolver.validateEntryPath(name);
                     this.files.put(name, () -> Files.newInputStream(file));
                  }
               }
            }
         } else {
            this.zip = new ZipFile(source.toFile());
            Enumeration<? extends ZipEntry> entries = this.zip.entries();

            while (entries.hasMoreElements()) {
               ZipEntry entry = entries.nextElement();
               GunPackOverlayResolver.validateEntryPath(entry.getName());
               if (!entry.isDirectory() && this.files.putIfAbsent(entry.getName(), () -> this.zip.getInputStream(entry)) != null) {
                  throw new IOException("Duplicate ZIP entry: " + entry.getName());
               }
            }
         }
      } catch (IOException | RuntimeException e) {
         this.close();
         throw e;
      }
   }

   @Override
   public void close() throws IOException {
      if (this.zip != null) {
         this.zip.close();
      }
   }

   interface Opener {
      InputStream open() throws IOException;
   }
}
