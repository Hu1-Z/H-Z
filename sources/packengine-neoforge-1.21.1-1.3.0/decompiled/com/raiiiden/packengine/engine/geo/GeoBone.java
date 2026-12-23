package com.raiiiden.packengine.engine.geo;

public final class GeoBone {
   public final String name;
   public final int index;
   public final int parent;
   public final float pivotX;
   public final float pivotY;
   public final float pivotZ;
   public final float rotX;
   public final float rotY;
   public final float rotZ;
   public final GeoCube[] cubes;
   final int[] children;
   public final Double inflate;
   public final boolean neverRender;

   GeoBone(
      String name,
      int index,
      int parent,
      float pivotX,
      float pivotY,
      float pivotZ,
      float rotX,
      float rotY,
      float rotZ,
      GeoCube[] cubes,
      int[] children,
      Double inflate,
      boolean neverRender
   ) {
      this.name = name;
      this.index = index;
      this.parent = parent;
      this.pivotX = pivotX;
      this.pivotY = pivotY;
      this.pivotZ = pivotZ;
      this.rotX = rotX;
      this.rotY = rotY;
      this.rotZ = rotZ;
      this.cubes = cubes;
      this.children = children;
      this.inflate = inflate;
      this.neverRender = neverRender;
   }

   public int[] children() {
      return this.children;
   }

   public int childCount() {
      return this.children.length;
   }

   public int child(int i) {
      return this.children[i];
   }
}
