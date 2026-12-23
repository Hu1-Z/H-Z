package com.raiiiden.packengine.engine.geo;

public final class GeoCube {
   public final GeoQuad[] quads;
   public final float pivotX;
   public final float pivotY;
   public final float pivotZ;
   public final float rotX;
   public final float rotY;
   public final float rotZ;
   public final double sizeX;
   public final double sizeY;
   public final double sizeZ;
   public final boolean mirror;
   public final double inflate;

   GeoCube(
      GeoQuad[] quads,
      double pivotX,
      double pivotY,
      double pivotZ,
      double rotX,
      double rotY,
      double rotZ,
      double sizeX,
      double sizeY,
      double sizeZ,
      boolean mirror,
      double inflate
   ) {
      this.quads = quads;
      this.pivotX = (float)pivotX;
      this.pivotY = (float)pivotY;
      this.pivotZ = (float)pivotZ;
      this.rotX = (float)rotX;
      this.rotY = (float)rotY;
      this.rotZ = (float)rotZ;
      this.sizeX = sizeX;
      this.sizeY = sizeY;
      this.sizeZ = sizeZ;
      this.mirror = mirror;
      this.inflate = inflate;
   }

   public boolean hasRotation() {
      return this.rotX != 0.0F || this.rotY != 0.0F || this.rotZ != 0.0F;
   }
}
