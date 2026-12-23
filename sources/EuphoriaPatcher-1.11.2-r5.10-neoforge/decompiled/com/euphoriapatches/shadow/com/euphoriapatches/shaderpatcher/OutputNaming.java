package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.PackNames;

public interface OutputNaming {
   OutputNaming BASE_PLUS_PATCH = context -> {
      String base = PackNames.cleanBaseName(PackNames.stripZipExtension(context.getBaseFileName()));
      return base + " + " + context.getMetadata().getPatchedName();
   };
   OutputNaming PATCH_ONLY = context -> context.getMetadata().getPatchedName();

   String name(OutputNaming.NamingContext var1);

   final class NamingContext {
      private final String baseFileName;
      private final PatchMetadata metadata;

      NamingContext(String baseFileName, PatchMetadata metadata) {
         this.baseFileName = baseFileName;
         this.metadata = metadata;
      }

      public String getBaseFileName() {
         return this.baseFileName;
      }

      public PatchMetadata getMetadata() {
         return this.metadata;
      }
   }
}
