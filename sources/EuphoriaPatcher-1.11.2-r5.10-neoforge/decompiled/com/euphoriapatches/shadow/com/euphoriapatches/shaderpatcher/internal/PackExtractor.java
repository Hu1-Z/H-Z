package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.InvalidPackException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PackIoException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.ArchiveEntry;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.tar.TarArchiveInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip.ZipArchiveEntry;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip.ZipFile;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.function.Consumer;

public final class PackExtractor {
   private PackExtractor() {
   }

   public static void extractZip(Path zip, Path target, Consumer<String> log, long maxBytes) throws ShaderPatcherException {
      ZipFile opened;
      try {
         opened = new ZipFile(zip.toFile());
      } catch (IOException e) {
         throw new InvalidPackException("Not a readable zip file: " + zip + " (" + e.getMessage() + ")", zip, e);
      }

      Path root = target.toAbsolutePath().normalize();
      PackExtractor.Budget budget = new PackExtractor.Budget(maxBytes);

      try {
         ZipFile zipFile = opened;

         try {
            Files.createDirectories(root);
            int written = 0;
            Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();

            while (entries.hasMoreElements()) {
               ZipArchiveEntry entry = entries.nextElement();
               InputStream in = entry.isDirectory() ? null : zipFile.getInputStream(entry);

               try {
                  written += writeEntry(root, entry, in, zip, log, budget);
               } catch (Throwable var18) {
                  if (in != null) {
                     try {
                        in.close();
                     } catch (Throwable var16) {
                        var18.addSuppressed(var16);
                     }
                  }

                  throw var18;
               }

               if (in != null) {
                  in.close();
               }
            }

            log.accept("Extracted " + written + " files from " + zip.getFileName());
         } catch (Throwable var19) {
            if (zipFile != null) {
               try {
                  zipFile.close();
               } catch (Throwable var15) {
                  var19.addSuppressed(var15);
               }
            }

            throw var19;
         }

         if (zipFile != null) {
            zipFile.close();
         }
      } catch (IOException e) {
         throw new PackIoException("Failed to extract " + zip + " to " + root + ": " + e.getMessage(), zip, e);
      }
   }

   public static void extractTar(InputStream tarBytes, Path target, Path source, Consumer<String> log) throws ShaderPatcherException {
      Path root = target.toAbsolutePath().normalize();

      try {
         TarArchiveInputStream tar = new TarArchiveInputStream(new BufferedInputStream(tarBytes));

         try {
            Files.createDirectories(root);
            PackExtractor.Budget budget = new PackExtractor.Budget(Long.MAX_VALUE);
            int written = 0;

            ArchiveEntry entry;
            while ((entry = tar.getNextEntry()) != null) {
               written += writeEntry(root, entry, tar, source, log, budget);
            }

            log.accept("Extracted " + written + " files from the patched archive");
         } catch (Throwable var10) {
            try {
               tar.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }

            throw var10;
         }

         tar.close();
      } catch (IOException e) {
         throw new PackIoException("Failed to extract the patched archive to " + root + ": " + e.getMessage(), root, e);
      }
   }

   private static int writeEntry(Path root, ArchiveEntry entry, InputStream content, Path source, Consumer<String> log, PackExtractor.Budget budget) throws IOException, InvalidPackException {
      Path out = resolveEntry(root, entry.getName(), source, log);
      if (out == null) {
         return 0;
      }

      budget.charge(512L, source);
      if (entry.isDirectory()) {
         Files.createDirectories(out);
         return 0;
      }

      if (out.equals(root)) {
         throw new InvalidPackException("Archive entry would replace the target folder itself: " + entry.getName(), source, null);
      }

      Files.createDirectories(out.getParent());
      OutputStream file = Files.newOutputStream(out);

      try {
         byte[] buffer = new byte[65536];

         int read;
         while ((read = content.read(buffer)) != -1) {
            budget.charge(read, source);
            file.write(buffer, 0, read);
         }
      } catch (Throwable var11) {
         if (file != null) {
            try {
               file.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (file != null) {
         file.close();
      }

      return 1;
   }

   public static void copyDirectory(Path folder, final Path target) throws PackIoException {
      try {
         final Path source = folder.toRealPath();
         Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
               Files.createDirectories(target.resolve(source.relativize(dir).toString()));
               return FileVisitResult.CONTINUE;
            }

            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
               Files.copy(file, target.resolve(source.relativize(file).toString()), StandardCopyOption.REPLACE_EXISTING);
               return FileVisitResult.CONTINUE;
            }
         });
      } catch (IOException e) {
         throw new PackIoException("Failed to copy " + folder + " to " + target + ": " + e.getMessage(), folder, e);
      }
   }

   private static Path resolveEntry(Path root, String rawName, Path source, Consumer<String> log) throws InvalidPackException {
      String name = rawName.replace('\\', '/');

      while (name.startsWith("/")) {
         name = name.substring(1);
      }

      if (name.isEmpty()) {
         return root;
      }

      if (DeterministicTar.isVcsEntry(name)) {
         return null;
      }

      Path resolved;
      try {
         resolved = root.resolve(name).normalize();
      } catch (InvalidPathException e) {
         log.accept("Skipping entry with an invalid path: " + rawName + " (" + e.getReason() + ")");
         return null;
      }

      if (!resolved.startsWith(root)) {
         throw new InvalidPackException("Archive entry would be written outside the target folder: " + rawName, source, null);
      } else {
         return resolved;
      }
   }

   private static final class Budget {
      private long remaining;

      Budget(long limit) {
         this.remaining = limit;
      }

      void charge(long bytes, Path source) throws InvalidPackException {
         this.remaining -= bytes;
         if (this.remaining < 0L) {
            throw new InvalidPackException("The archive unpacks to more data than the base pack it should be: " + source, source, null);
         }
      }
   }
}
