package fi.dy.masa.malilib.data;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record CachedTagKey(String modId, String tag) {
   public static CachedTagKey fromString(String str) {
      ResourceLocation id = ResourceLocation.tryParse(str);
      return id != null ? new CachedTagKey(id.getNamespace(), id.getPath()) : new CachedTagKey("malilib", str);
   }

   @NotNull
   @Override
   public String toString() {
      return this.modId() + ":" + this.tag();
   }
}
