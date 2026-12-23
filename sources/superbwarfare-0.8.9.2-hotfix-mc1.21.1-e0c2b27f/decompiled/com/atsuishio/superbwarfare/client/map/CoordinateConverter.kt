package com.atsuishio.superbwarfare.client.map

public object CoordinateConverter {
   public fun scaleFromZoom(zoom: Double): Double {
      return zoom / 5.0
   }

   public fun worldToScreenX(worldX: Double, mapCenterX: Float, viewBlockX: Double, scale: Double): Double {
      return mapCenterX + (worldX - viewBlockX) * scale
   }

   public fun worldToScreenY(worldZ: Double, mapCenterY: Float, viewBlockZ: Double, scale: Double): Double {
      return mapCenterY + (worldZ - viewBlockZ) * scale
   }

   public fun screenToWorldX(screenX: Double, mapCenterX: Float, viewBlockX: Double, scale: Double): Double {
      return viewBlockX + (screenX - mapCenterX) / scale
   }

   public fun screenToWorldY(screenY: Double, mapCenterY: Float, viewBlockZ: Double, scale: Double): Double {
      return viewBlockZ + (screenY - mapCenterY) / scale
   }

   public fun clampToMapArea(sx: Double, sy: Double, mapLeft: Int, mapTop: Int, mapAreaW: Int, mapAreaH: Int, inset: Int = 4): Pair<Float, Float> {
      return TuplesKt.to(
         (float)RangesKt.coerceIn(sx, (double)(mapLeft + inset), (double)(mapLeft + mapAreaW - inset)),
         (float)RangesKt.coerceIn(sy, (double)(mapTop + inset), (double)(mapTop + mapAreaH - inset))
      )
   }
}
