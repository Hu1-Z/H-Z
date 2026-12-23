package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.BaseHashMismatchException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.BaseSizeMismatchException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.InvalidPackException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.OutputExistsException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PackIoException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PatchCorruptException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PatchMetadataMismatchException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PatchNotFoundException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.BsdiffAdapter;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.HashUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.PackArchiver;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.PackExtractor;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.PackNames;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.PatchFileFormat;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.TempDirs;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.function.Consumer;

public final class ShaderPatcher {
   private final PatchSource source;
   private final PatchMetadata metadata;
   private final OutputNaming naming;
   private final ExistingOutput existingOutput;
   private final Consumer<String> log;

   private ShaderPatcher(ShaderPatcher.Builder b, PatchMetadata metadata) {
      this.source = b.source;
      this.metadata = metadata;
      this.naming = b.naming;
      this.existingOutput = b.existingOutput;
      this.log = b.log;
   }

   public static ShaderPatcher.Builder builder(PatchSource source) {
      if (source == null) {
         throw new IllegalArgumentException("source is required");
      } else {
         return new ShaderPatcher.Builder(source);
      }
   }

   public PatchMetadata getMetadata() {
      return this.metadata;
   }

   public String getOutputName(Path base) {
      requireNonNull(base, "base");
      String name = this.naming.name(new OutputNaming.NamingContext(fileNameOf(base), this.metadata));
      PackNames.requireFolderName(name);
      return name;
   }

   public PatchResult apply(Path base, Path targetDir) throws ShaderPatcherException {
      requireNonNull(base, "base");
      requireNonNull(targetDir, "targetDir");
      Path output = targetDir.resolve(this.getOutputName(base));
      if (this.existingOutput == ExistingOutput.FAIL && Files.exists(output)) {
         throw new OutputExistsException(output);
      }

      Path work = newWorkDir();

      try {
         PatchFileFormat.Parsed patch = this.readPatch();
         this.log.accept("Applying " + this.metadata.getPatchedName() + " to " + base);
         Path baseArchive = this.verifiedArchive(base, work);
         byte[] patchedArchive = this.applyPatch(baseArchive, patch);
         this.writeOutput(patchedArchive, base, targetDir, output);
         return new PatchResult(output, this.metadata.getBaseFingerprint(), this.metadata);
      } catch (IOException e) {
         throw new PackIoException("Failed to write the patched pack to " + output + ": " + e.getMessage(), output, e);
      } finally {
         TempDirs.deleteQuietly(work);
      }
   }

   private long expectedSize() {
      return this.metadata.getBaseFingerprint().getSize();
   }

   private Path verifiedArchive(Path base, Path work) throws ShaderPatcherException {
      Path archive = PackArchiver.toTar(base, work, "base", null, this.log, this.expectedSize());
      this.checkTar(archive, base, true);
      return archive;
   }

   private byte[] applyPatch(Path baseArchive, PatchFileFormat.Parsed patch) throws ShaderPatcherException, IOException {
      byte[] patched;
      try {
         patched = BsdiffAdapter.patch(Files.readAllBytes(baseArchive), patch.getPayload());
      } catch (IOException e) {
         throw new PatchCorruptException(e.getMessage() + " (patch " + this.source.getLocation() + ")", this.source.getFile(), e);
      }

      BaseFingerprint fingerprint = HashUtils.fingerprint(patched);
      if (!fingerprint.equals(this.metadata.getPatchedFingerprint())) {
         throw new PatchCorruptException(
            "Patched archive does not match the patch's recorded result: expected "
               + this.metadata.getPatchedFingerprint()
               + ", got "
               + fingerprint
               + " (patch "
               + this.source.getLocation()
               + ")",
            this.source.getFile(),
            null
         );
      } else {
         return patched;
      }
   }

   private void writeOutput(byte[] patchedArchive, Path base, Path targetDir, Path output) throws ShaderPatcherException, IOException {
      Files.createDirectories(targetDir);
      Path staging = Files.createTempDirectory(targetDir, ".shaderpatcher-");

      try {
         PackExtractor.extractTar(new ByteArrayInputStream(patchedArchive), staging, base, this.log);
         if (this.existingOutput == ExistingOutput.REPLACE) {
            TempDirs.deleteRecursively(output);
         } else if (Files.exists(output)) {
            throw new OutputExistsException(output);
         }

         TempDirs.moveWithRetry(staging, output);
      } finally {
         TempDirs.deleteQuietly(staging);
      }
   }

   public BaseFingerprint verifyBase(Path base) throws ShaderPatcherException {
      return this.verify(base, true);
   }

   public boolean matchesBase(Path base) {
      return this.matchesBase(base, true);
   }

   public boolean matchesBase(Path base, boolean verifyHash) {
      try {
         this.verify(base, verifyHash);
         return true;
      } catch (ShaderPatcherException e) {
         return false;
      }
   }

   public static BaseFingerprint fingerprint(Path pack) throws ShaderPatcherException {
      requireNonNull(pack, "pack");
      Path work = newWorkDir();

      try {
         Path tar = PackArchiver.toTar(pack, work, "pack", null, PackArchiver.NO_LOG, Long.MAX_VALUE);
         return HashUtils.fingerprint(tar);
      } catch (IOException e) {
         throw new PackIoException("Failed to read the archive of " + pack + ": " + e.getMessage(), pack, e);
      } finally {
         TempDirs.deleteQuietly(work);
      }
   }

   public static void extract(Path pack, Path targetDir) throws ShaderPatcherException {
      requireNonNull(pack, "pack");
      requireNonNull(targetDir, "targetDir");
      if (!Files.exists(pack)) {
         throw new InvalidPackException("Pack does not exist: " + pack, pack, null);
      }

      if (Files.isDirectory(pack)) {
         PackExtractor.copyDirectory(pack, targetDir);
      } else {
         PackExtractor.extractZip(pack, targetDir, PackArchiver.NO_LOG, Long.MAX_VALUE);
      }
   }

   private BaseFingerprint verify(Path base, boolean verifyHash) throws ShaderPatcherException {
      requireNonNull(base, "base");
      Path work = newWorkDir();

      try {
         Path tar = PackArchiver.toTar(base, work, "base", null, this.log, this.expectedSize());
         return this.checkTar(tar, base, verifyHash);
      } finally {
         TempDirs.deleteQuietly(work);
      }
   }

   private BaseFingerprint checkTar(Path tar, Path base, boolean verifyHash) throws ShaderPatcherException {
      BaseFingerprint expected = this.metadata.getBaseFingerprint();

      try {
         BaseFingerprint actual = HashUtils.fingerprint(tar);
         if (actual.getSize() != expected.getSize()) {
            throw new BaseSizeMismatchException(base, expected, actual);
         } else if (verifyHash && !actual.equals(expected)) {
            throw new BaseHashMismatchException(base, expected, actual);
         } else {
            return actual;
         }
      } catch (IOException e) {
         throw new PackIoException("Failed to fingerprint " + base + ": " + e.getMessage(), base, e);
      }
   }

   private PatchFileFormat.Parsed readPatch() throws ShaderPatcherException {
      try {
         InputStream in = this.source.openStream();

         PatchFileFormat.Parsed var2;
         try {
            var2 = PatchFileFormat.read(in, this.source.getLocation(), this.source.getFile());
         } catch (Throwable var5) {
            if (in != null) {
               try {
                  in.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (in != null) {
            in.close();
         }

         return var2;
      } catch (FileNotFoundException | NoSuchFileException e) {
         throw new PatchNotFoundException(this.source.getLocation(), this.source.getFile(), e);
      } catch (IOException e) {
         throw new PatchNotFoundException(this.source.getLocation() + " (" + e.getMessage() + ")", this.source.getFile(), e);
      }
   }

   private static Path newWorkDir() throws PackIoException {
      try {
         return TempDirs.create("shaderpatcher-");
      } catch (IOException e) {
         throw new PackIoException("Cannot create a temporary folder: " + e.getMessage(), null, e);
      }
   }

   private static String fileNameOf(Path path) {
      Path name = path.getFileName();
      return name != null ? name.toString() : path.toString();
   }

   private static void requireNonNull(Object value, String name) {
      if (value == null) {
         throw new IllegalArgumentException(name + " is required");
      }
   }

   public static final class Builder {
      private final PatchSource source;
      private OutputNaming naming = OutputNaming.BASE_PLUS_PATCH;
      private ExistingOutput existingOutput = ExistingOutput.FAIL;
      private Consumer<String> log = PackArchiver.NO_LOG;
      private String expectedPatchName;
      private String expectedPatchVersion;

      private Builder(PatchSource source) {
         this.source = source;
      }

      public ShaderPatcher.Builder outputNaming(OutputNaming naming) {
         ShaderPatcher.requireNonNull(naming, "naming");
         this.naming = naming;
         return this;
      }

      public ShaderPatcher.Builder existingOutput(ExistingOutput existingOutput) {
         ShaderPatcher.requireNonNull(existingOutput, "existingOutput");
         this.existingOutput = existingOutput;
         return this;
      }

      public ShaderPatcher.Builder debugLog(Consumer<String> debugLog) {
         ShaderPatcher.requireNonNull(debugLog, "debugLog");
         this.log = debugLog;
         return this;
      }

      public ShaderPatcher.Builder expectPatchName(String patchName) {
         this.expectedPatchName = patchName;
         return this;
      }

      public ShaderPatcher.Builder expectPatchVersion(String patchVersion) {
         this.expectedPatchVersion = patchVersion;
         return this;
      }

      public ShaderPatcher build() throws ShaderPatcherException {
         PatchMetadata metadata;
         try {
            InputStream in = this.source.openStream();

            try {
               metadata = PatchFileFormat.readMetadata(in, this.source.getLocation(), this.source.getFile());
            } catch (Throwable var6) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (in != null) {
               in.close();
            }
         } catch (FileNotFoundException | NoSuchFileException e) {
            throw new PatchNotFoundException(this.source.getLocation(), this.source.getFile(), e);
         } catch (IOException e) {
            throw new PatchNotFoundException(this.source.getLocation() + " (" + e.getMessage() + ")", this.source.getFile(), e);
         }

         if (this.expectedPatchName != null && !this.expectedPatchName.equals(metadata.getPatchName())) {
            throw new PatchMetadataMismatchException("patchName", this.expectedPatchName, metadata.getPatchName());
         } else if (this.expectedPatchVersion != null && !this.expectedPatchVersion.equals(metadata.getPatchVersion())) {
            throw new PatchMetadataMismatchException("patchVersion", this.expectedPatchVersion, metadata.getPatchVersion());
         } else {
            return new ShaderPatcher(this, metadata);
         }
      }
   }
}
