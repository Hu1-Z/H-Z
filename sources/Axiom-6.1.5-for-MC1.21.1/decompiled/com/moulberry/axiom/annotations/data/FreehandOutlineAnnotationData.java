package com.moulberry.axiom.annotations.data;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2540;
import net.minecraft.class_2338.class_2339;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record FreehandOutlineAnnotationData(class_2338 start, byte[] offsets, int offsetCount, int colour) implements OutlineAnnotationData {
   public FreehandOutlineAnnotationData {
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
      friendlyByteBuf.method_52997(3);
      friendlyByteBuf.method_10804(this.start.method_10263());
      friendlyByteBuf.method_10804(this.start.method_10264());
      friendlyByteBuf.method_10804(this.start.method_10260());
      friendlyByteBuf.method_10804(this.offsetCount);
      friendlyByteBuf.method_53002(this.colour);
      friendlyByteBuf.method_10813(this.offsets);
   }

   public static FreehandOutlineAnnotationData read(class_2540 friendlyByteBuf) {
      int x = friendlyByteBuf.method_10816();
      int y = friendlyByteBuf.method_10816();
      int z = friendlyByteBuf.method_10816();
      int offsetCount = friendlyByteBuf.method_10816();
      int colour = friendlyByteBuf.readInt();
      byte[] offsets = friendlyByteBuf.method_10795();
      return new FreehandOutlineAnnotationData(new class_2338(x, y, z), offsets, offsetCount, colour);
   }

   @Override
   public int getColour() {
      return this.colour;
   }

   @Override
   public void iteratePositions(TriIntConsumer consumer) {
      class_2339 position = new class_2339(this.start.method_10263(), this.start.method_10264(), this.start.method_10260());
      PositionSet visited = new PositionSet();
      if (visited.add(position.method_10263(), position.method_10264(), position.method_10260())) {
         consumer.accept(position.method_10263(), position.method_10264(), position.method_10260());
      }

      for (int i = 0; i < this.offsetCount; i += 3) {
         int offset = this.offsets[i / 3] & 255;
         position.method_10098(class_2350.method_10143(offset % 6));
         if (visited.add(position.method_10263(), position.method_10264(), position.method_10260())) {
            consumer.accept(position.method_10263(), position.method_10264(), position.method_10260());
         }

         if (i + 1 < this.offsetCount) {
            position.method_10098(class_2350.method_10143(offset / 6 % 6));
            if (visited.add(position.method_10263(), position.method_10264(), position.method_10260())) {
               consumer.accept(position.method_10263(), position.method_10264(), position.method_10260());
            }
         }

         if (i + 2 < this.offsetCount) {
            position.method_10098(class_2350.method_10143(offset / 36 % 6));
            if (visited.add(position.method_10263(), position.method_10264(), position.method_10260())) {
               consumer.accept(position.method_10263(), position.method_10264(), position.method_10260());
            }
         }
      }
   }
}
