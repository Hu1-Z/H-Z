package net.lionarius.skinrestorer.config;

import com.google.gson.annotations.SerializedName;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.util.gson.GsonPostProcessable;

public final class StorageConfig implements GsonPostProcessable {
   private StorageConfig.Location location = StorageConfig.Location.WORLD;

   public StorageConfig.Location location() {
      return this.location;
   }

   @Override
   public void gsonPostProcess() {
      if (this.location == null) {
         SkinRestorer.LOGGER.warn("Storage location config is null, defaulting to 'world'");
         this.location = StorageConfig.Location.WORLD;
      }
   }

   public enum Location {
      @SerializedName(value = "world", alternate = "WORLD")
      WORLD,
      @SerializedName(value = "global", alternate = "GLOBAL")
      GLOBAL;
   }
}
