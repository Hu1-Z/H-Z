package com.atsuishio.superbwarfare.client.map

import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen.Companion.SelBox
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

public object SelectionBoxManager {
   public fun render(
      guiGraphics: GuiGraphics,
      selBoxes: List<SelBox>,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      zoom: Double,
      selectionDragging: Boolean,
      selDragStartX: Float,
      selDragStartY: Float,
      selDragEndX: Float,
      selDragEndY: Float,
      font: Font,
      mapLeft: Int,
      mapTop: Int,
      mapAreaW: Int,
      mapAreaH: Int
   ) {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(zoom)

      for (maxSX in selBoxes) {
         val minSY: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(maxSX.worldMinX, mapCenterX, viewBlockX, scale)
         val maxSY: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(maxSX.worldMaxX, mapCenterX, viewBlockX, scale)
         val minSYx: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(maxSX.worldMinZ, mapCenterY, viewBlockZ, scale)
         val maxSYx: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(maxSX.worldMaxZ, mapCenterY, viewBlockZ, scale)
         guiGraphics.fill((int)minSY, (int)minSYx, (int)maxSY, (int)maxSYx, 570425514)
         guiGraphics.fill((int)minSY, (int)minSYx, (int)maxSY, (int)minSYx + 1, -855638017)
         guiGraphics.fill((int)minSY, (int)maxSYx, (int)maxSY, (int)maxSYx + 1, -855638017)
         guiGraphics.fill((int)minSY, (int)minSYx, (int)minSY + 1, (int)maxSYx, -855638017)
         guiGraphics.fill((int)maxSY, (int)minSYx, (int)maxSY + 1, (int)maxSYx, -855638017)
         val labelW: java.lang.String = "宽: ${(int)Math.abs(maxSX.worldMaxX - maxSX.worldMinX)}m"
         val labelH: java.lang.String = "长: ${(int)Math.abs(maxSX.worldMaxZ - maxSX.worldMinZ)}m"
         guiGraphics.drawString(font, labelW, (int)((minSY + maxSY) / (float)2 - (float)(font.width(labelW) / 2)), (int)minSYx - 10, -1, true)
         guiGraphics.drawString(font, labelH, (int)maxSY + 3, (int)((minSYx + maxSYx) / (float)2 - (float)(font.lineHeight / 2)), -1, true)
      }

      if (selectionDragging) {
         this.renderDashedRect(
            guiGraphics,
            Math.min(selDragStartX, selDragEndX),
            Math.min(selDragStartY, selDragEndY),
            Math.max(selDragStartX, selDragEndX),
            Math.max(selDragStartY, selDragEndY),
            -855638017,
            mapLeft,
            mapTop,
            mapAreaW,
            mapAreaH
         )
      }
   }

   public fun renderDashedRect(
      guiGraphics: GuiGraphics,
      minSX: Float,
      minSY: Float,
      maxSX: Float,
      maxSY: Float,
      color: Int,
      mapLeft: Int,
      mapTop: Int,
      mapAreaW: Int,
      mapAreaH: Int
   ) {
      val cx2: Int = mapLeft + mapAreaW
      val cy2: Int = mapTop + mapAreaH
      val dash: Int = 4
      val dashLen: Int = 4 + 3
      if (mapTop <= (int)minSY && (int)minSY < cy2) {
         val var20: Int = Math.max((int)minSX, mapLeft)
         val end: Int = Math.min((int)maxSX, cx2)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var y: Int = var20
         while (true) {
            if (y < end) break
            guiGraphics.fill(y, (int)minSY, Math.min(y + dash, end), (int)minSY + 1, color)

            y += dashLen
         }
      }

      if (mapTop <= (int)maxSY && (int)maxSY < cy2) {
         val var22: Int = Math.max((int)minSX, mapLeft)
         val var27: Int = Math.min((int)maxSX, cx2)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var var30: Int = var22
         while (true) {
            if (var30 < var27) break
            guiGraphics.fill(var30, (int)maxSY, Math.min(var30 + dash, var27), (int)maxSY + 1, color)

            var30 += dashLen
         }
      }

      if (mapLeft <= (int)minSX && (int)minSX < cx2) {
         val var24: Int = Math.max((int)minSY, mapTop)
         val var28: Int = Math.min((int)maxSY, cy2)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var var31: Int = var24
         while (true) {
            if (var31 < var28) break
            guiGraphics.fill((int)minSX, var31, (int)minSX + 1, Math.min(var31 + dash, var28), color)

            var31 += dashLen
         }
      }

      if (mapLeft <= (int)maxSX && (int)maxSX < cx2) {
         val var26: Int = Math.max((int)minSY, mapTop)
         val var29: Int = Math.min((int)maxSY, cy2)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var var32: Int = var26
         while (true) {
            if (var32 < var29) break
            guiGraphics.fill((int)maxSX, var32, (int)maxSX + 1, Math.min(var32 + dash, var29), color)

            var32 += dashLen
         }
      }
   }

   public fun screenRectFromBox(box: SelBox, viewBlockX: Double, viewBlockZ: Double, mapCenterX: Float, mapCenterY: Float, zoom: Double): com.atsuishio.superbwarfare.client.map.SelectionBoxManager.Rect4f {
      val scale: Double = CoordinateConverter.INSTANCE.scaleFromZoom(zoom)
      val sx: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(box.worldMinX, mapCenterX, viewBlockX, scale)
      val ex: Float = (float)CoordinateConverter.INSTANCE.worldToScreenX(box.worldMaxX, mapCenterX, viewBlockX, scale)
      val sy: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(box.worldMinZ, mapCenterY, viewBlockZ, scale)
      val ey: Float = (float)CoordinateConverter.INSTANCE.worldToScreenY(box.worldMaxZ, mapCenterY, viewBlockZ, scale)
      return SelectionBoxManager.Rect4f(Math.min(sx, ex), Math.min(sy, ey), Math.max(sx, ex), Math.max(sy, ey))
   }

   public fun hitTestBox(
      mouseX: Double,
      mouseY: Double,
      selBoxes: List<SelBox>,
      viewBlockX: Double,
      viewBlockZ: Double,
      mapCenterX: Float,
      mapCenterY: Float,
      zoom: Double
   ): SelBox? {
      for (box in selBoxes) {
         val r: SelectionBoxManager.Rect4f = this.screenRectFromBox(box, viewBlockX, viewBlockZ, mapCenterX, mapCenterY, zoom)
         if (mouseX <= r.maxX && r.minX <= mouseX && mouseY <= r.maxY && r.minY <= mouseY) {
            return box
         }
      }

      return null
   }

   public fun renderContextMenu(
      guiGraphics: GuiGraphics,
      font: Font,
      mouseX: Int,
      mouseY: Int,
      selMenuX: Int,
      selMenuY: Int,
      screenWidth: Int,
      screenHeight: Int,
      isAdmin: Boolean,
      confirmClear: Boolean
   ) {
      val removeLabel: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.sel_menu.remove").getString()
      val clearLabel: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.sel_menu.clear").getString()
      val confirmClearLabel: java.lang.String = "⚠ $clearLabel ?"
      val itemCount: Int = if (isAdmin) 2 else 1
      val menuW: Int = Math.max(font.width(removeLabel), if (isAdmin) (if (confirmClear) font.width(confirmClearLabel) else font.width(clearLabel)) else 0)
         + 16
         val menuH: Int = itemCount * 14 + 4
      var mx: Int = selMenuX + 8
      var my: Int = selMenuY
      if (mx + menuW > screenWidth) {
         mx = selMenuX - menuW - 8
      }

      if (selMenuY + menuH > screenHeight) {
         my = screenHeight - menuH
      }

      guiGraphics.fill(mx, my, mx + menuW, my + menuH, -299226582)
      guiGraphics.fill(mx, my, mx + menuW, my + 1, -11184811)
      guiGraphics.fill(mx, my + menuH - 1, mx + menuW, my + menuH, -11184811)
      guiGraphics.fill(mx, my, mx + 1, my + menuH, -11184811)
      guiGraphics.fill(mx + menuW - 1, my, mx + menuW, my + menuH, -11184811)
      val ty0: Int = my + 2
      val hovered0: Boolean = mx <= mouseX && mouseX <= mx + menuW && my + 2 <= mouseY && mouseY <= my + 2 + 14
      if (mx <= mouseX && mouseX <= mx + menuW && my + 2 <= mouseY && mouseY <= my + 2 + 14) {
         guiGraphics.fill(mx + 1, ty0, mx + menuW - 1, ty0 + 14, 1715750143)
      }

      guiGraphics.drawString(font, removeLabel, mx + 8, ty0 + 3, if (hovered0) -1 else -3355444, false)
      if (isAdmin) {
         val ty1: Int = my + 2 + 14
         val hovered1: Boolean = mx <= mouseX && mouseX <= mx + menuW && my + 2 + 14 <= mouseY && mouseY <= my + 2 + 14 + 14
         val confirmBg: Int = if (confirmClear) 1722425890 else 1715749956
         if (hovered1) {
            guiGraphics.fill(mx + 1, ty1, mx + menuW - 1, ty1 + 14, confirmBg)
         }

         guiGraphics.drawString(
            font,
            if (confirmClear) confirmClearLabel else clearLabel,
            mx + 8,
            ty1 + 3,
            if (confirmClear && hovered1) -56798 else (if (confirmClear) -48060 else (if (hovered1) -43691 else -3381658)),
            false
         )
      }
   }

   public fun handleMenuClick(
      mouseX: Double,
      mouseY: Double,
      selMenuX: Int,
      selMenuY: Int,
      screenWidth: Int,
      screenHeight: Int,
      isAdmin: Boolean,
      confirmClear: Boolean,
      font: Font
   ): Int {
      run label91@{
         val removeLabel: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.sel_menu.remove").getString()
         val clearLabel: java.lang.String = Component.translatable("context.superbwarfare.tactical_map.sel_menu.clear").getString()
         val confirmClearLabel: java.lang.String = "⚠ $clearLabel ?"
         val itemCount: Int = if (isAdmin) 2 else 1
         val menuW: Int = Math.max(font.width(removeLabel), if (isAdmin) (if (confirmClear) font.width(confirmClearLabel) else font.width(clearLabel)) else 0)
            + 16
            val menuH: Int = itemCount * 14 + 4
         var mx: Int = selMenuX + 8
         var my: Int = selMenuY
         if (mx + menuW > screenWidth) {
            mx = selMenuX - menuW - 8
         }

         if (selMenuY + menuH > screenHeight) {
            my = screenHeight - menuH
         }

         if (mouseX <= mx + menuW && mx <= mouseX && mouseY <= my + 2 + 14 && my + 2 <= mouseY) {
            return 1
         } else {
            return if (isAdmin && mouseX <= mx + menuW && mx <= mouseX && mouseY <= my + 2 + 14 + 14 && my + 2 + 14 <= mouseY) 2 else 0
         }
      }
   }

   public data class Rect4f(minX: Float, minY: Float, maxX: Float, maxY: Float) {
      public final val minX: Float
      public final val minY: Float
      public final val maxX: Float
      public final val maxY: Float

      init {
         this.minX = minX
         this.minY = minY
         this.maxX = maxX
         this.maxY = maxY
      }

      public operator fun component1(): Float {
         return this.minX
      }

      public operator fun component2(): Float {
         return this.minY
      }

      public operator fun component3(): Float {
         return this.maxX
      }

      public operator fun component4(): Float {
         return this.maxY
      }

      public fun copy(minX: Float = this.minX, minY: Float = this.minY, maxX: Float = this.maxX, maxY: Float = this.maxY): com.atsuishio.superbwarfare.client.map.SelectionBoxManager.Rect4f {
         return SelectionBoxManager.Rect4f(minX, minY, maxX, maxY)
      }

      public override fun toString(): String {
         return "Rect4f(minX=${this.minX}, minY=${this.minY}, maxX=${this.maxX}, maxY=${this.maxY})"
      }

      public override fun hashCode(): Int {
         return ((java.lang.Float.hashCode(this.minX) * 31 + java.lang.Float.hashCode(this.minY)) * 31 + java.lang.Float.hashCode(this.maxX)) * 31
            + java.lang.Float.hashCode(this.maxY)
         }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is SelectionBoxManager.Rect4f
               && java.lang.Float.compare(this.minX, (other as SelectionBoxManager.Rect4f).minX) == 0
               && java.lang.Float.compare(this.minY, (other as SelectionBoxManager.Rect4f).minY) == 0
               && java.lang.Float.compare(this.maxX, (other as SelectionBoxManager.Rect4f).maxX) == 0
               && java.lang.Float.compare(this.maxY, (other as SelectionBoxManager.Rect4f).maxY) == 0
            }
      }
   }
}
