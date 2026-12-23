package com.raiiiden.packengine.engine.geo;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class GeoModel {
   private final GeoBone[] bones;
   private final int[] roots;
   private final Map<String, Integer> byName;
   public final float textureWidth;
   public final float textureHeight;

   GeoModel(GeoBone[] bones, int[] roots, float textureWidth, float textureHeight) {
      this.bones = bones;
      this.roots = roots;
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
      Map<String, Integer> names = new HashMap<>();

      for (GeoBone bone : bones) {
         names.putIfAbsent(bone.name, bone.index);
      }

      this.byName = Collections.unmodifiableMap(names);
   }

   public int boneCount() {
      return this.bones.length;
   }

   public GeoBone bone(int index) {
      return this.bones[index];
   }

   public int boneIndex(String name) {
      Integer index = this.byName.get(name);
      return index == null ? -1 : index;
   }

   public GeoBone bone(String name) {
      int index = this.boneIndex(name);
      return index < 0 ? null : this.bones[index];
   }

   public int[] roots() {
      return this.roots;
   }
}
