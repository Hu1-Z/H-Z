package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.InvalidPackException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PackIoException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class PackArchiver {
   public static final Consumer<String> NO_LOG = s -> {};

   private PackArchiver() {
   }

   public static Path toTar(Path pack, Path work, String label, Predicate<String> exclude, Consumer<String> log, long maxUnpackedBytes) throws ShaderPatcherException {
      if (!Files.exists(pack)) {
         throw new InvalidPackException("Pack does not exist: " + pack, pack, null);
      }

      Path folder;
      if (Files.isDirectory(pack)) {
         folder = pack;
      } else {
         folder = work.resolve(label + "-extracted");
         PackExtractor.extractZip(pack, folder, log, maxUnpackedBytes);
      }

      Path tar = work.resolve(label + ".tar");

      try {
         DeterministicTar.write(folder, tar, exclude);
         return tar;
      } catch (IOException e) {
         throw new PackIoException("Failed to archive " + pack + ": " + e.getMessage(), pack, e);
      }
   }
}
