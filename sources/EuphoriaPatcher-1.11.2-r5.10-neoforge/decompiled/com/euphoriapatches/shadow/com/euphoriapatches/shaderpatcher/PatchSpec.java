package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

public final class PatchSpec {
   private final String patchName;
   private final String patchVersion;
   private final String baseName;
   private final String baseVersion;

   private PatchSpec(PatchSpec.Builder b) {
      this.patchName = b.patchName;
      this.patchVersion = b.patchVersion;
      this.baseName = b.baseName;
      this.baseVersion = b.baseVersion;
   }

   public static PatchSpec.Builder builder() {
      return new PatchSpec.Builder();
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

   public String getPatchFileName() {
      return this.patchName + this.patchVersion + ".patch";
   }

   static void requireText(String field, String value, boolean nonEmpty) {
      if (value == null) {
         if (nonEmpty) {
            throw new IllegalArgumentException(field + " is required");
         }
      } else {
         if (nonEmpty && value.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty");
         }

         if (value.length() > 512) {
            throw new IllegalArgumentException(field + " is too long (max 512 characters)");
         }

         for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
               throw new IllegalArgumentException(field + " must not contain control characters or line breaks");
            }
         }
      }
   }

   public static final class Builder {
      private String patchName;
      private String patchVersion = "";
      private String baseName;
      private String baseVersion;

      private Builder() {
      }

      public PatchSpec.Builder patchName(String patchName) {
         this.patchName = patchName;
         return this;
      }

      public PatchSpec.Builder patchVersion(String patchVersion) {
         this.patchVersion = patchVersion;
         return this;
      }

      public PatchSpec.Builder baseName(String baseName) {
         this.baseName = baseName;
         return this;
      }

      public PatchSpec.Builder baseVersion(String baseVersion) {
         this.baseVersion = baseVersion;
         return this;
      }

      public PatchSpec build() {
         PatchSpec.requireText("patchName", this.patchName, true);
         PatchSpec.requireText("patchVersion", this.patchVersion, false);
         PatchSpec.requireText("baseName", this.baseName, false);
         PatchSpec.requireText("baseVersion", this.baseVersion, false);
         return new PatchSpec(this);
      }
   }
}
