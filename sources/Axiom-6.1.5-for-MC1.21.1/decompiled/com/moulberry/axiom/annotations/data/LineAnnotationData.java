package com.moulberry.axiom.annotations.data;

import net.minecraft.class_2382;
import net.minecraft.class_2540;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record LineAnnotationData(class_2382 startQuantized, byte[] offsets, float lineWidth, int colour) implements AnnotationData {
   public LineAnnotationData {
      colour = 0xFF000000 | colour;
   }

   @Override
   public void setPosition(Vector3f position) {
   }

   @Override
   public void setRotation(Quaternionf rotation) {
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52997(0);
      friendlyByteBuf.method_10804(this.startQuantized.method_10263());
      friendlyByteBuf.method_10804(this.startQuantized.method_10264());
      friendlyByteBuf.method_10804(this.startQuantized.method_10260());
      friendlyByteBuf.method_52941(this.lineWidth);
      friendlyByteBuf.method_53002(this.colour);
      friendlyByteBuf.method_10813(this.offsets);
   }

   public static LineAnnotationData read(class_2540 friendlyByteBuf) {
      int x = friendlyByteBuf.method_10816();
      int y = friendlyByteBuf.method_10816();
      int z = friendlyByteBuf.method_10816();
      float lineWidth = friendlyByteBuf.readFloat();
      int colour = friendlyByteBuf.readInt();
      byte[] offsets = friendlyByteBuf.method_10795();
      return new LineAnnotationData(new class_2382(x, y, z), offsets, lineWidth, colour);
   }
}
