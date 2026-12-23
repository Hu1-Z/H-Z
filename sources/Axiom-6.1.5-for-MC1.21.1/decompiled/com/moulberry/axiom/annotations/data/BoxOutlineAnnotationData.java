package com.moulberry.axiom.annotations.data;

import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record BoxOutlineAnnotationData(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, int colour) implements OutlineAnnotationData {
   public BoxOutlineAnnotationData {
      colour = 0xFF000000 | colour;
   }

   @Override
   public void setPosition(Vector3f position) {
   }

   @Override
   public void setRotation(Quaternionf rotation) {
   }

   @Override
   public class_2338 start() {
      return new class_2338(this.fromX, this.fromY, this.fromZ);
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52997(5);
      friendlyByteBuf.method_10804(this.fromX);
      friendlyByteBuf.method_10804(this.fromY);
      friendlyByteBuf.method_10804(this.fromZ);
      friendlyByteBuf.method_10804(this.toX);
      friendlyByteBuf.method_10804(this.toY);
      friendlyByteBuf.method_10804(this.toZ);
      friendlyByteBuf.method_53002(this.colour);
   }

   public static BoxOutlineAnnotationData read(class_2540 friendlyByteBuf) {
      int fromX = friendlyByteBuf.method_10816();
      int fromY = friendlyByteBuf.method_10816();
      int fromZ = friendlyByteBuf.method_10816();
      int toX = friendlyByteBuf.method_10816();
      int toY = friendlyByteBuf.method_10816();
      int toZ = friendlyByteBuf.method_10816();
      int colour = friendlyByteBuf.readInt();
      return new BoxOutlineAnnotationData(fromX, fromY, fromZ, toX, toY, toZ, colour);
   }

   @Override
   public int getColour() {
      return this.colour;
   }

   @Override
   public void iteratePositions(TriIntConsumer consumer) {
      for (int x = this.fromX; x <= this.toX; x++) {
         for (int y = this.fromY; y <= this.toY; y++) {
            for (int z = this.fromZ; z <= this.toZ; z++) {
               consumer.accept(x, y, z);
            }
         }
      }
   }
}
