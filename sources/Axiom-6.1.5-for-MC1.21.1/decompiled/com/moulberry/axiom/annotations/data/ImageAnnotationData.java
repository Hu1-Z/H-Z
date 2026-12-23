package com.moulberry.axiom.annotations.data;

import net.minecraft.class_2350;
import net.minecraft.class_2540;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record ImageAnnotationData(
   String imageUrl, Vector3f position, Quaternionf rotation, class_2350 direction, float fallbackYaw, float width, float opacity, int billboardMode
) implements AnnotationData {
   @Override
   public void setPosition(Vector3f position) {
      this.position.set(position);
   }

   @Override
   public void setRotation(Quaternionf rotation) {
      this.rotation.set(rotation);
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52997(2);
      friendlyByteBuf.method_10814(this.imageUrl);
      friendlyByteBuf.method_52941(this.position.x);
      friendlyByteBuf.method_52941(this.position.y);
      friendlyByteBuf.method_52941(this.position.z);
      friendlyByteBuf.method_52941(this.rotation.x);
      friendlyByteBuf.method_52941(this.rotation.y);
      friendlyByteBuf.method_52941(this.rotation.z);
      friendlyByteBuf.method_52941(this.rotation.w);
      friendlyByteBuf.method_52997(this.direction.method_10146());
      friendlyByteBuf.method_52941(this.fallbackYaw);
      friendlyByteBuf.method_52941(this.width);
      friendlyByteBuf.method_52941(this.opacity);
      friendlyByteBuf.method_52997(this.billboardMode);
   }

   public static ImageAnnotationData read(class_2540 friendlyByteBuf) {
      String imageUrl = friendlyByteBuf.method_19772();
      float x = friendlyByteBuf.readFloat();
      float y = friendlyByteBuf.readFloat();
      float z = friendlyByteBuf.readFloat();
      float rotX = friendlyByteBuf.readFloat();
      float rotY = friendlyByteBuf.readFloat();
      float rotZ = friendlyByteBuf.readFloat();
      float rotW = friendlyByteBuf.readFloat();
      class_2350 direction = class_2350.method_10143(friendlyByteBuf.readByte());
      float fallbackYaw = friendlyByteBuf.readFloat();
      float width = friendlyByteBuf.readFloat();
      float opacity = friendlyByteBuf.readFloat();
      int billboardMode = friendlyByteBuf.readByte();
      return new ImageAnnotationData(
         imageUrl, new Vector3f(x, y, z), new Quaternionf(rotX, rotY, rotZ, rotW), direction, fallbackYaw, width, opacity, billboardMode
      );
   }
}
