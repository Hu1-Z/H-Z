package com.raiiiden.packengine.engine.geo;

public final class GeoQuad {
   public final float[] positions;
   public final float[] uvs;
   public final float normalX;
   public final float normalY;
   public final float normalZ;

   GeoQuad(float[] positions, float[] uvs, float normalX, float normalY, float normalZ) {
      this.positions = positions;
      this.uvs = uvs;
      this.normalX = normalX;
      this.normalY = normalY;
      this.normalZ = normalZ;
   }
}
