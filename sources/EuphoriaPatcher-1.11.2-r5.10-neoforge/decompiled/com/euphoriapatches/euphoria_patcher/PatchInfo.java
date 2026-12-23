package com.euphoriapatches.euphoria_patcher;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.PatchSpec;

public class PatchInfo {
   public static final String BRAND_NAME = "Complementary";
   public static final String PATCH_NAME = "EuphoriaPatches";
   public static final String VERSION = "_r5.10";
   public static final String PATCH_VERSION = "_1.11.2";
   public static final PatchSpec SPEC = PatchSpec.builder()
      .patchName("EuphoriaPatches")
      .patchVersion("_1.11.2")
      .baseName("Complementary")
      .baseVersion("_r5.10")
      .build();
   public static final String PATCH_RESOURCE = SPEC.getPatchFileName();
}
