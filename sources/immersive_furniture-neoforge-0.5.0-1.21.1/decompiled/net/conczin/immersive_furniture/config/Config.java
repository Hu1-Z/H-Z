package net.conczin.immersive_furniture.config;

import java.util.LinkedList;
import java.util.List;

public final class Config extends JsonConfig {
   private static final Config INSTANCE = loadOrCreate(new Config("immersive_furniture"), Config.class);
   public List<String> favorites = new LinkedList<>();
   public String immersiveLibraryUrl = "https://mca.conczin.net";
   public int maximumInteractDistance = 128;
   public int lowMemoryModeThreshold = 16;
   public boolean saveAsHash = true;
   public float costMultiplier = 1.0F;
   public int requiredCraftingPermissionLevel = 0;
   public int autosaveInterval = 60;
   public int maxMipLevel = 2;
   public int bakedAtlasSize = 1024;
   public int entityAtlasSize = 512;
   public int scratchAtlasSize = 512;
   public int maxAtlasSize = 8192;
   public boolean disableAtlasRefreshes = false;

   public Config(String name) {
      super(name);
   }

   public static Config getInstance() {
      return INSTANCE;
   }

   public int getBakedAtlasSize() {
      return Math.min(validAtlasSize(this.bakedAtlasSize, 1024), this.getMaxAtlasSize());
   }

   public int getEntityAtlasSize() {
      return Math.min(validAtlasSize(this.entityAtlasSize, 512), this.getMaxAtlasSize());
   }

   public int getScratchAtlasSize() {
      return Math.min(validAtlasSize(this.scratchAtlasSize, 512), this.getMaxAtlasSize());
   }

   public int getMaxAtlasSize() {
      return validAtlasSize(this.maxAtlasSize, 8192);
   }

   private static int validAtlasSize(int size, int fallback) {
      return size >= 256 && (size & size - 1) == 0 ? size : fallback;
   }

   @Override
   int getVersion() {
      return 2;
   }
}
