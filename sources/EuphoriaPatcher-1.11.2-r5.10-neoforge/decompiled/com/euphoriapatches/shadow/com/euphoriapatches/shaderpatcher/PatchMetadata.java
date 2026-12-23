package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

public final class PatchMetadata {
   private final int tarFormat;
   private final String patchName;
   private final String patchVersion;
   private final String baseName;
   private final String baseVersion;
   private final BaseFingerprint base;
   private final BaseFingerprint patched;
   private final String generator;

   public PatchMetadata(
      int tarFormat,
      String patchName,
      String patchVersion,
      String baseName,
      String baseVersion,
      BaseFingerprint base,
      BaseFingerprint patched,
      String generator
   ) {
      PatchSpec.requireText("patchName", patchName, true);
      PatchSpec.requireText("patchVersion", patchVersion == null ? "" : patchVersion, false);
      PatchSpec.requireText("baseName", baseName, false);
      PatchSpec.requireText("baseVersion", baseVersion, false);
      PatchSpec.requireText("generator", generator, false);
      if (base != null && patched != null) {
         this.tarFormat = tarFormat;
         this.patchName = patchName;
         this.patchVersion = patchVersion == null ? "" : patchVersion;
         this.baseName = baseName;
         this.baseVersion = baseVersion;
         this.base = base;
         this.patched = patched;
         this.generator = generator;
      } else {
         throw new IllegalArgumentException("base and patched fingerprints are required");
      }
   }

   public int getTarFormat() {
      return this.tarFormat;
   }

   public String getPatchName() {
      return this.patchName;
   }

   public String getPatchVersion() {
      return this.patchVersion;
   }

   public String getBaseName() {
      return this.baseName;
   }

   public String getBaseVersion() {
      return this.baseVersion;
   }

   public BaseFingerprint getBaseFingerprint() {
      return this.base;
   }

   public BaseFingerprint getPatchedFingerprint() {
      return this.patched;
   }

   public String getGenerator() {
      return this.generator;
   }

   public String getPatchedName() {
      return this.patchName + this.patchVersion;
   }

   public String getPatchFileName() {
      return this.getPatchedName() + ".patch";
   }

   @Override
   public String toString() {
      return "PatchMetadata{patch="
         + this.getPatchedName()
         + ", base="
         + (this.baseName == null ? "?" : this.baseName)
         + (this.baseVersion == null ? "" : this.baseVersion)
         + ", baseFingerprint=["
         + this.base
         + "], patchedFingerprint=["
         + this.patched
         + "], tarFormat="
         + this.tarFormat
         + ", generator="
         + this.generator
         + '}';
   }
}
