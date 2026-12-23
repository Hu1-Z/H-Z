package com.moulberry.axiom.annotations.data;

import net.minecraft.class_2350;
import net.minecraft.class_2540;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record TextAnnotationData(
   String text, Vector3f position, Quaternionf rotation, class_2350 direction, float fallbackYaw, float scale, int billboardMode, int colour, boolean shadow
) implements AnnotationData {
   @Override
   public void setPosition(Vector3f position) {
      this.position.set(position);
   }

   @Override
   public void setRotation(Quaternionf rotation) {
      this.rotation.set(rotation);
   }

   public TextAnnotationData withText(String text) {
      return new TextAnnotationData(
         text,
         new Vector3f(this.position),
         new Quaternionf(this.rotation),
         this.direction,
         this.fallbackYaw,
         this.scale,
         this.billboardMode,
         this.colour,
         this.shadow
      );
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52997(1);
      friendlyByteBuf.method_10814(this.text);
      friendlyByteBuf.method_52941(this.position.x);
      friendlyByteBuf.method_52941(this.position.y);
      friendlyByteBuf.method_52941(this.position.z);
      friendlyByteBuf.method_52941(this.rotation.x);
      friendlyByteBuf.method_52941(this.rotation.y);
      friendlyByteBuf.method_52941(this.rotation.z);
      friendlyByteBuf.method_52941(this.rotation.w);
      friendlyByteBuf.method_52997(this.direction.method_10146());
      friendlyByteBuf.method_52941(this.fallbackYaw);
      friendlyByteBuf.method_52941(this.scale);
      friendlyByteBuf.method_52997(this.billboardMode);
      friendlyByteBuf.method_53002(this.colour);
      friendlyByteBuf.method_52964(this.shadow);
   }

   public static TextAnnotationData read(class_2540 friendlyByteBuf) {
      String text = friendlyByteBuf.method_19772();
      float x = friendlyByteBuf.readFloat();
      float y = friendlyByteBuf.readFloat();
      float z = friendlyByteBuf.readFloat();
      float rotX = friendlyByteBuf.readFloat();
      float rotY = friendlyByteBuf.readFloat();
      float rotZ = friendlyByteBuf.readFloat();
      float rotW = friendlyByteBuf.readFloat();
      class_2350 direction = class_2350.method_10143(friendlyByteBuf.readByte());
      float fallbackYaw = friendlyByteBuf.readFloat();
      float scale = friendlyByteBuf.readFloat();
      int billboardMode = friendlyByteBuf.readByte();
      int colour = friendlyByteBuf.readInt();
      boolean shadow = friendlyByteBuf.readBoolean();
      return new TextAnnotationData(
         text, new Vector3f(x, y, z), new Quaternionf(rotX, rotY, rotZ, rotW), direction, fallbackYaw, scale, billboardMode, colour, shadow
      );
   }
}
