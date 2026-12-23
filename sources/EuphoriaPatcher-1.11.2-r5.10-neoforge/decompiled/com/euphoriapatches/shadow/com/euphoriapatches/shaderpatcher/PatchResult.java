package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

import java.nio.file.Path;

public final class PatchResult {
   private final Path outputDir;
   private final BaseFingerprint baseFingerprint;
   private final PatchMetadata metadata;

   PatchResult(Path outputDir, BaseFingerprint baseFingerprint, PatchMetadata metadata) {
      this.outputDir = outputDir;
      this.baseFingerprint = baseFingerprint;
      this.metadata = metadata;
   }

   public Path getOutputDir() {
      return this.outputDir;
   }

   public BaseFingerprint getBaseFingerprint() {
      return this.baseFingerprint;
   }

   public PatchMetadata getMetadata() {
      return this.metadata;
   }
}
