package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

public final class TempDirs {
   private static final int ATTEMPTS = 6;

   private TempDirs() {
   }

   public static Path create(String prefix) throws IOException {
      return Files.createTempDirectory(prefix);
   }

   public static void deleteRecursively(Path path) throws IOException {
      if (path != null && Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
         Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
               TempDirs.deleteWithRetry(file);
               return FileVisitResult.CONTINUE;
            }

            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
               if (exc != null) {
                  throw exc;
               }

               TempDirs.deleteWithRetry(dir);
               return FileVisitResult.CONTINUE;
            }
         });
      }
   }

   public static void deleteQuietly(Path path) {
      try {
         deleteRecursively(path);
      } catch (IOException var2) {
      }
   }

   public static void moveWithRetry(Path from, Path to) throws IOException {
      IOException last = null;

      for (int attempt = 1; attempt <= 6; attempt++) {
         try {
            try {
               Files.move(from, to, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
               Files.move(from, to);
            }

            return;
         } catch (FileAlreadyExistsException e) {
            throw e;
         } catch (IOException e) {
            last = e;
            backOff(attempt);
         }
      }

      throw last;
   }

   private static void deleteWithRetry(Path path) throws IOException {
      IOException last = null;

      for (int attempt = 1; attempt <= 6; attempt++) {
         try {
            Files.deleteIfExists(path);
            return;
         } catch (NoSuchFileException e) {
            return;
         } catch (IOException e) {
            last = e;
            clearReadOnly(path);
            backOff(attempt);
         }
      }

      throw last;
   }

   private static void clearReadOnly(Path path) {
      try {
         Files.setAttribute(path, "dos:readonly", false);
      } catch (IOException | UnsupportedOperationException | IllegalArgumentException var2) {
      }
   }

   private static void backOff(int attempt) throws IOException {
      if (attempt < 6) {
         try {
            Thread.sleep(40L * attempt);
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while retrying a file operation");
         }
      }
   }
}
