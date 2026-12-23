package com.github.franckyi.guapi.api.util;

import com.github.franckyi.guapi.api.node.Node;

public enum Align {
   TOP_LEFT(Align.Vertical.TOP, Align.Horizontal.LEFT),
   TOP_CENTER(Align.Vertical.TOP, Align.Horizontal.CENTER),
   TOP_RIGHT(Align.Vertical.TOP, Align.Horizontal.RIGHT),
   CENTER_LEFT(Align.Vertical.CENTER, Align.Horizontal.LEFT),
   CENTER(Align.Vertical.CENTER, Align.Horizontal.CENTER),
   CENTER_RIGHT(Align.Vertical.CENTER, Align.Horizontal.RIGHT),
   BOTTOM_LEFT(Align.Vertical.BOTTOM, Align.Horizontal.LEFT),
   BOTTOM_CENTER(Align.Vertical.BOTTOM, Align.Horizontal.CENTER),
   BOTTOM_RIGHT(Align.Vertical.BOTTOM, Align.Horizontal.RIGHT);

   private final Align.Vertical verticalAlign;
   private final Align.Horizontal horizontalAlign;

   Align(Align.Vertical verticalAlign, Align.Horizontal horizontalAlign) {
      this.verticalAlign = verticalAlign;
      this.horizontalAlign = horizontalAlign;
   }

   public Align.Vertical getVerticalAlign() {
      return this.verticalAlign;
   }

   public Align.Horizontal getHorizontalAlign() {
      return this.horizontalAlign;
   }

   public static int getAlignedX(Align.Horizontal align, Node parent, int childWidth) {
      return switch (align) {
         case LEFT -> parent.getX() + parent.getPadding().getLeft();
         case CENTER -> parent.getX() + parent.getPadding().getLeft() + (parent.getWidth() - parent.getPadding().getHorizontal() - childWidth) / 2;
         case RIGHT -> parent.getX() + parent.getPadding().getLeft() + (parent.getWidth() - parent.getPadding().getHorizontal()) - childWidth;
      };
   }

   public static int getAlignedY(Align.Vertical align, Node parent, int childHeight) {
      return switch (align) {
         case TOP -> parent.getY() + parent.getPadding().getTop();
         case CENTER -> parent.getY() + parent.getPadding().getTop() + (parent.getHeight() - parent.getPadding().getVertical() - childHeight) / 2;
         case BOTTOM -> parent.getY() + parent.getPadding().getTop() + (parent.getHeight() - parent.getPadding().getVertical()) - childHeight;
      };
   }

   public enum Horizontal {
      LEFT,
      CENTER,
      RIGHT;
   }

   public enum Vertical {
      TOP,
      CENTER,
      BOTTOM;
   }
}
