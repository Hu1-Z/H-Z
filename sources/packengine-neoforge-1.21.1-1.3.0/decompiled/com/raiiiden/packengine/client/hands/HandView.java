package com.raiiiden.packengine.client.hands;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public record HandView(Vec3 eye, Vector3f forward, Vector3f up, Vector3f right) {
   public static HandView camera() {
      Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      return new HandView(
         camera.getPosition(), new Vector3f(camera.getLookVector()), new Vector3f(camera.getUpVector()), new Vector3f(camera.getLeftVector()).negate()
      );
   }

   public Vector3f ahead() {
      Vector3f a = new Vector3f(this.forward).mul(this.up.y).add(new Vector3f(this.up).mul(-this.forward.y));
      a.y = 0.0F;
      return a.lengthSquared() < 1.0E-6F ? new Vector3f(0.0F, 0.0F, 1.0F) : a.normalize();
   }

   public Vec3 offset(double side, double up, double ahead) {
      return this.eye
         .add(
            this.right.x * side + this.up.x * up + this.forward.x * ahead,
            this.right.y * side + this.up.y * up + this.forward.y * ahead,
            this.right.z * side + this.up.z * up + this.forward.z * ahead
         );
   }

   public Vec3 away(Vec3 to, double below, double margin, double minAhead) {
      double x = to.x - this.eye.x;
      double y = to.y - this.eye.y;
      double z = to.z - this.eye.z;
      double side = x * this.right.x + y * this.right.y + z * this.right.z;
      double ahead = Math.max(minAhead, x * this.forward.x + y * this.forward.y + z * this.forward.z);
      return this.offset(side, -(ahead * below + margin), ahead);
   }

   public Vec3[] apart(Vec3 rightHand, Vec3 leftHand, float rightShare, double gap, double soft) {
      Vec3 across = new Vec3(this.right.x, 0.0, this.right.z);
      if (across.lengthSqr() < 1.0E-6) {
         return new Vec3[]{rightHand, leftHand};
      }

      across = across.normalize();
      double now = rightHand.subtract(leftHand).dot(across);
      if (now >= gap + soft) {
         return new Vec3[]{rightHand, leftHand};
      }

      double need;
      if (now <= gap - soft) {
         need = gap - now;
      } else {
         double over = gap + soft - now;
         need = over * over / (4.0 * soft);
      }

      return new Vec3[]{rightHand.add(across.scale(need * rightShare)), leftHand.subtract(across.scale(need * (1.0 - rightShare)))};
   }
}
