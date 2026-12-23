package com.moulberry.axiom.annotations.data;

import com.moulberry.axiom.rasterization.Rasterization3D;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2338.class_2339;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record LinesOutlineAnnotationData(long[] positions, int colour) implements OutlineAnnotationData {
   public LinesOutlineAnnotationData {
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
      return class_2338.method_10092(this.positions[0]);
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52997(4);
      friendlyByteBuf.method_10804(this.positions.length);

      for (long position : this.positions) {
         friendlyByteBuf.method_52974(position);
      }

      friendlyByteBuf.method_53002(this.colour);
   }

   public static LinesOutlineAnnotationData read(class_2540 friendlyByteBuf) {
      int positionCount = friendlyByteBuf.method_10816();
      long[] positions = new long[positionCount];

      for (int i = 0; i < positionCount; i++) {
         positions[i] = friendlyByteBuf.readLong();
      }

      int colour = friendlyByteBuf.readInt();
      return new LinesOutlineAnnotationData(positions, colour);
   }

   @Override
   public int getColour() {
      return this.colour;
   }

   @Override
   public void iteratePositions(TriIntConsumer consumer) {
      class_2339 from = new class_2339();
      class_2339 to = null;

      for (long pos : this.positions) {
         int x = class_2338.method_10061(pos);
         int y = class_2338.method_10071(pos);
         int z = class_2338.method_10083(pos);
         if (to == null) {
            to = new class_2339(x, y, z);
            consumer.accept(x, y, z);
         } else {
            from.method_10101(to);
            to.method_10103(x, y, z);
            Rasterization3D.ddaSkipFrom(from, to, consumer);
         }
      }
   }
}
