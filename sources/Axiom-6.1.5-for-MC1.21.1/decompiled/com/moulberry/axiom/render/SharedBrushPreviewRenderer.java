package com.moulberry.axiom.render;

import com.moulberry.axiom.brush_shapes.BrushShape;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.utils.Box;
import net.minecraft.class_243;

public class SharedBrushPreviewRenderer {
   private static BrushShape lastBrushShape = null;
   private static final ChunkedBooleanRegion booleanRegion = new ChunkedBooleanRegion();

   public static void render(AxiomWorldRenderContext rc, BrushShape brushShape, class_243 translation, int effects) {
      if (!brushShape.equals(lastBrushShape)) {
         lastBrushShape = brushShape;
         booleanRegion.clear();
         Box bounding = brushShape.boundingBox();
         int minX = bounding.pos1().method_10263();
         int minY = bounding.pos1().method_10264();
         int minZ = bounding.pos1().method_10260();
         int maxX = bounding.pos2().method_10263();
         int maxY = bounding.pos2().method_10264();
         int maxZ = bounding.pos2().method_10260();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  if (brushShape.isInsideShape(x, y, z)) {
                     booleanRegion.add(x, y, z);
                  }
               }
            }
         }
      }

      booleanRegion.render(rc, translation, effects);
   }
}
