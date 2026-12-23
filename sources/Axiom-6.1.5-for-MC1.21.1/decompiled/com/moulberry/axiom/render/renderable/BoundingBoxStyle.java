package com.moulberry.axiom.render.renderable;

public record BoundingBoxStyle(float outlineWidth, int outlineArgb, boolean directionalOutline, int faceEffects, int faceArgb) {
   public static BoundingBoxStyle OUTLINE = new BoundingBoxStyle(1.0F, -1, false, 0, 0);
   public static BoundingBoxStyle SELECTED_OUTLINE = new BoundingBoxStyle(1.0F, -6881, false, 0, 0);
   public static BoundingBoxStyle DIRECTIONAL_OUTLINE = new BoundingBoxStyle(1.0F, -1, true, 0, 0);
   public static BoundingBoxStyle SOLID = new BoundingBoxStyle(1.0F, -1, false, 3, 0);
   public static BoundingBoxStyle SELECTED_SOLID = new BoundingBoxStyle(1.0F, -6881, false, 3, 0);

   public boolean needsOutline() {
      return (this.outlineArgb & 0xFF000000) != 0;
   }

   public boolean needsFace() {
      return this.faceEffects != 0 || (this.faceArgb & 0xFF000000) != 0;
   }
}
