package com.moulberry.axiom.buildertools;

import net.minecraft.class_2350;

public class PendingAction {
   public int moveX = 0;
   public int moveY = 0;
   public int moveZ = 0;
   public int rotateY = 0;
   public boolean flipX = false;
   public boolean flipY = false;
   public boolean flipZ = false;

   public void reset() {
      this.moveX = 0;
      this.moveY = 0;
      this.moveZ = 0;
      this.rotateY = 0;
      this.flipX = false;
      this.flipY = false;
      this.flipZ = false;
   }

   public void move(class_2350 direction, int amount) {
      this.moveX = this.moveX + direction.method_10148() * amount;
      this.moveY = this.moveY + direction.method_10164() * amount;
      this.moveZ = this.moveZ + direction.method_10165() * amount;
   }

   public void move(int x, int y, int z) {
      this.moveX += x;
      this.moveY += y;
      this.moveZ += z;
   }

   public void rotateY(int count) {
      if (this.flipX != this.flipZ) {
         this.rotateY -= count;
      } else {
         this.rotateY += count;
      }
   }

   public void flipX() {
      this.flipX = !this.flipX;
   }

   public void flipY() {
      this.flipY = !this.flipY;
   }

   public void flipZ() {
      this.flipZ = !this.flipZ;
   }
}
