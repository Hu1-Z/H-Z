package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.tar.TarArchiveEntry;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.tar.TarArchiveOutputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class DeterministicTar {
   public static final int FORMAT = 1;

   private DeterministicTar() {
   }

   public static void write(Path folder, Path tarFile, final Predicate<String> exclude) throws IOException {
      final Path sourceDir = folder.toRealPath();
      final List<Path> entries = new ArrayList<>();
      Files.walkFileTree(sourceDir, new SimpleFileVisitor<Path>() {
         public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
            if (dir.equals(sourceDir)) {
               entries.add(dir);
               return FileVisitResult.CONTINUE;
            }

            if (DeterministicTar.isSkipped(DeterministicTar.entryName(sourceDir, dir), exclude)) {
               return FileVisitResult.SKIP_SUBTREE;
            }

            entries.add(dir);
            return FileVisitResult.CONTINUE;
         }

         public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
            if (!DeterministicTar.isSkipped(DeterministicTar.entryName(sourceDir, file), exclude)) {
               entries.add(file);
            }

            return FileVisitResult.CONTINUE;
         }
      });
      entries.sort(Comparator.comparing(Path::toUri));
      TarArchiveOutputStream tar = new TarArchiveOutputStream(new BufferedOutputStream(Files.newOutputStream(tarFile)));

      try {
         tar.setLongFileMode(0);
         tar.setBigNumberMode(0);

         for (Path path : entries) {
            addEntry(tar, sourceDir, path);
         }

         tar.finish();
      } catch (Throwable var9) {
         try {
            tar.close();
         } catch (Throwable var8) {
            var9.addSuppressed(var8);
         }

         throw var9;
      }

      tar.close();
   }

   private static boolean isSkipped(String name, Predicate<String> exclude) {
      return isVcsEntry(name) || exclude != null && exclude.test(name);
   }

   public static boolean isVcsEntry(String name) {
      for (String vcs : new String[]{".git", ".svn", ".hg"}) {
         if (name.equals(vcs) || name.startsWith(vcs + "/")) {
            return true;
         }
      }

      return false;
   }

   private static String entryName(Path sourceDir, Path path) {
      return sourceDir.relativize(path).toString().replace(File.separatorChar, '/');
   }

   private static void addEntry(TarArchiveOutputStream tar, Path sourceDir, Path path) throws IOException {
      String name = entryName(sourceDir, path);
      boolean regularFile = Files.isRegularFile(path);
      TarArchiveEntry entry = new TarArchiveEntry(path.toFile(), name);
      entry.setModTime(0L);
      entry.setSize(regularFile ? Files.size(path) : 0L);
      entry.setIds(0, 0);
      entry.setNames("", "");
      entry.setMode(33188);
      tar.putArchiveEntry(entry);
      if (regularFile) {
         InputStream in = Files.newInputStream(path);

         try {
            byte[] buffer = new byte[65536];

            int read;
            while ((read = in.read(buffer)) != -1) {
               tar.write(buffer, 0, read);
            }
         } catch (Throwable var10) {
            if (in != null) {
               try {
                  in.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (in != null) {
            in.close();
         }
      }

      tar.closeArchiveEntry();
   }
}
