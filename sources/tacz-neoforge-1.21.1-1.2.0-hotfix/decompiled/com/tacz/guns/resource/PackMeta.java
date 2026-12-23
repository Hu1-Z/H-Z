package com.tacz.guns.resource;

import com.google.common.collect.Maps;
import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.List;

public class PackMeta {
   @SerializedName("namespace")
   private String name;
   @SerializedName("dependencies")
   private HashMap<String, String> dependencies = Maps.newHashMap();
   @SerializedName("overlays")
   private PackMeta.Overlays overlays;

   public PackMeta(String name, HashMap<String, String> dependencies) {
      this.name = name;
      this.dependencies = dependencies;
   }

   public HashMap<String, String> getDependencies() {
      return this.dependencies;
   }

   public String getName() {
      return this.name;
   }

   public boolean supportsMinecraftVersion(String version) {
      if (this.dependencies == null) {
         return false;
      }

      try {
         return GunPackOverlayResolver.matches(this.dependencies.get("minecraft"), version);
      } catch (IllegalArgumentException e) {
         return false;
      }
   }

   public PackMeta.Overlays getOverlays() {
      return this.overlays;
   }

   public record OverlayEntry(String directory, String minecraft) {
   }

   public record Overlays(List<PackMeta.OverlayEntry> entries) {
   }
}
