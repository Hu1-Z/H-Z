package com.github.franckyi.guapi.base.event;

import com.github.franckyi.guapi.api.event.MouseEvent;
import com.github.franckyi.guapi.api.node.Node;

public class MouseEventImpl extends ScreenEventImpl implements MouseEvent {
   protected final double mouseX;
   protected final double mouseY;
   private Node target;

   public MouseEventImpl(double mouseX, double mouseY) {
      this.mouseX = mouseX;
      this.mouseY = mouseY;
   }

   @Override
   public double getMouseX() {
      return this.mouseX;
   }

   @Override
   public double getMouseY() {
      return this.mouseY;
   }

   @Override
   public Node getTarget() {
      return this.target;
   }

   @Override
   public void setTarget(Node target) {
      this.target = target;
   }
}
