package org.admany.taczt.platform.fabric.v21.client;

import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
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

   public void apply(BedrockPart part, class_4587 stack) {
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
            stack.method_46416(part.offsetX, part.offsetY, part.offsetZ);
         }

         if (part.x != 0.0F || part.y != 0.0F || part.z != 0.0F) {
            stack.method_46416(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
         }

         this.reused++;
      } else {
         boolean updatedRotation = false;
         if (part.offsetX != 0.0F || part.offsetY != 0.0F || part.offsetZ != 0.0F) {
            stack.method_46416(part.offsetX, part.offsetY, part.offsetZ);
         }

         if (part.x != 0.0F || part.y != 0.0F || part.z != 0.0F) {
            stack.method_46416(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
         }

         if (part.zRot != 0.0F) {
            if (this.z != part.zRot) {
               this.z = part.zRot;
               this.rz.set(class_7833.field_40718.rotation(this.z));
               updatedRotation = true;
            }

            stack.method_22907(this.rz);
         }

         if (part.yRot != 0.0F) {
            if (this.y != part.yRot) {
               this.y = part.yRot;
               this.ry.set(class_7833.field_40716.rotation(this.y));
               updatedRotation = true;
            }

            stack.method_22907(this.ry);
         }

         if (part.xRot != 0.0F) {
            if (this.x != part.xRot) {
               this.x = part.xRot;
               this.rx.set(class_7833.field_40714.rotation(this.x));
               updatedRotation = true;
            }

            stack.method_22907(this.rx);
         }

         if (rotation.x != 0.0F || rotation.y != 0.0F || rotation.z != 0.0F || rotation.w != 1.0F) {
            stack.method_22907(rotation);
         }

         if (part.xScale != 1.0F || part.yScale != 1.0F || part.zScale != 1.0F) {
            stack.method_22905(part.xScale, part.yScale, part.zScale);
         }

         if (updatedRotation) {
            this.rebuilt++;
         } else {
            this.reused++;
         }
      }
   }
}
