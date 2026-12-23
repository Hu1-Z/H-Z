package fi.dy.masa.litematica.selection;

import net.minecraft.core.Direction;

public class BoxSliced extends Box {
   private Direction sliceDirection = Direction.EAST;
   private int sliceStart = 0;
   private int sliceEnd = 1;
   private int sliceCount;

   public Direction getSliceDirection() {
      return this.sliceDirection;
   }

   public int getSliceStart() {
      return this.sliceStart;
   }

   public int getSliceEnd() {
      return this.sliceEnd;
   }

   public int getSliceCount() {
      return this.sliceCount;
   }

   public int getMaxSliceLength() {
      switch (this.sliceDirection.getAxis()) {
         case X:
            return this.getSize().getX();
         case Y:
            return this.getSize().getY();
         case Z:
            return this.getSize().getZ();
         default:
            return 1;
      }
   }

   public void setSliceDirection(Direction sliceDirection) {
      this.sliceDirection = sliceDirection;
   }

   public void setSliceStart(int sliceStart) {
      this.sliceStart = Math.min(sliceStart, this.getMaxSliceLength() - 1);
   }

   public void setSliceEnd(int sliceEnd) {
      this.sliceEnd = Math.min(sliceEnd, this.getMaxSliceLength());
   }

   public void setSliceCount(int sliceCount) {
      this.sliceCount = sliceCount;
   }
}
