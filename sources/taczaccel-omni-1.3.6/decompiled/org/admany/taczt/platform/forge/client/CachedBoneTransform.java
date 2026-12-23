package org.admany.taczt.platform.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import org.joml.Quaternionf;

public final class CachedBoneTransform {
   private final Quaternionf rx = new Quaternionf();
   private final Quaternionf ry = new Quaternionf();
   private final Quaternionf rz = new Quaternionf();
   private float x = Float.NaN;
   private float y = Float.NaN;
   private float z = Float.NaN;
   public long reused;
   public long rebuilt;

   public void apply(BedrockPart part, PoseStack stack) {
      Quaternionf rotation = part.additionalQuaternion;
      if (part.xRot == 0.0F
         && part.yRot == 0.0F
         && part.zRot == 0.0F
         && rotation.x == 0.0F
         && rotation.y == 0.0F
         && rotation.z == 0.0F
         && rotation.w == 1.0F
         && part.xScale == 1.0F
         && part.yScale == 1.0F
         && part.zScale == 1.0F) {
         if (part.offsetX != 0.0F || part.offsetY != 0.0F || part.offsetZ != 0.0F) {
            stack.m_252880_(part.offsetX, part.offsetY, part.offsetZ);
         }

         if (part.x != 0.0F || part.y != 0.0F || part.z != 0.0F) {
            stack.m_252880_(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
         }

         this.reused++;
      } else {
         boolean updatedRotation = false;
         if (part.offsetX != 0.0F || part.offsetY != 0.0F || part.offsetZ != 0.0F) {
            stack.m_252880_(part.offsetX, part.offsetY, part.offsetZ);
         }

         if (part.x != 0.0F || part.y != 0.0F || part.z != 0.0F) {
            stack.m_252880_(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
         }

         if (part.zRot != 0.0F) {
            if (this.z != part.zRot) {
               this.z = part.zRot;
               this.rz.set(Axis.f_252403_.m_252961_(this.z));
               updatedRotation = true;
            }

            stack.m_252781_(this.rz);
         }

         if (part.yRot != 0.0F) {
            if (this.y != part.yRot) {
               this.y = part.yRot;
               this.ry.set(Axis.f_252436_.m_252961_(this.y));
               updatedRotation = true;
            }

            stack.m_252781_(this.ry);
         }

         if (part.xRot != 0.0F) {
            if (this.x != part.xRot) {
               this.x = part.xRot;
               this.rx.set(Axis.f_252529_.m_252961_(this.x));
               updatedRotation = true;
            }

            stack.m_252781_(this.rx);
         }

         if (rotation.x != 0.0F || rotation.y != 0.0F || rotation.z != 0.0F || rotation.w != 1.0F) {
            stack.m_252781_(rotation);
         }

         if (part.xScale != 1.0F || part.yScale != 1.0F || part.zScale != 1.0F) {
            stack.m_85841_(part.xScale, part.yScale, part.zScale);
         }

         if (updatedRotation) {
            this.rebuilt++;
         } else {
            this.reused++;
         }
      }
   }
}
