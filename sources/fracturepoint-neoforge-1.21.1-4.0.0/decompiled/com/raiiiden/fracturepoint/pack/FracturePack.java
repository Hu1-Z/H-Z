package com.raiiiden.fracturepoint.pack;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FracturePack {
   private final String namespace;
   Path assetsRoot;
   final List<TabDefinition> tabs = new ArrayList<>();
   final List<GoggleDefinition> goggles = new ArrayList<>();
   final List<VisionDefinition> visions = new ArrayList<>();
   final List<PatchDefinition> patches = new ArrayList<>();
   final List<AccessoryDefinition> accessories = new ArrayList<>();
   final List<PlateTier> tiers = new ArrayList<>();
   final List<PlateMaterial> materials = new ArrayList<>();

   FracturePack(String namespace) {
      this.namespace = namespace;
   }

   public String namespace() {
      return this.namespace;
   }

   public List<TabDefinition> tabs() {
      return List.copyOf(this.tabs);
   }

   public List<GoggleDefinition> goggles() {
      return List.copyOf(this.goggles);
   }

   public List<VisionDefinition> visions() {
      return List.copyOf(this.visions);
   }

   public List<PatchDefinition> patches() {
      return List.copyOf(this.patches);
   }

   public List<AccessoryDefinition> accessories() {
      return List.copyOf(this.accessories);
   }

   public List<PlateTier> tiers() {
      return List.copyOf(this.tiers);
   }

   public List<PlateMaterial> materials() {
      return List.copyOf(this.materials);
   }

   String defaultTab() {
      return this.tabs.isEmpty() ? "" : this.tabs.get(0).id();
   }
}
