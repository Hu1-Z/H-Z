package com.github.franckyi.guapi.base.event;

import com.github.franckyi.guapi.api.event.MouseDragEvent;

public class MouseDragEventImpl extends MouseButtonEventImpl implements MouseDragEvent {
   protected final double deltaX;
   protected final double deltaY;

   public MouseDragEventImpl(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      super(mouseX, mouseY, button);
      this.deltaX = deltaX;
      this.deltaY = deltaY;
   }

   @Override
   public double getDeltaX() {
      return this.deltaX;
   }

   @Override
   public double getDeltaY() {
      return this.deltaY;
   }
}
