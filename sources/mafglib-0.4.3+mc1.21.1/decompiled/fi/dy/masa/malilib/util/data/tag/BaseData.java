package fi.dy.masa.malilib.util.data.tag;

import fi.dy.masa.malilib.util.data.tag.util.SizeTracker;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Optional;

public abstract class BaseData {
   protected final int type;
   protected final String displayName;

   protected BaseData(int type, String displayName) {
      this.type = type;
      this.displayName = displayName;
   }

   public int getType() {
      return this.type;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public abstract BaseData copy();

   @Override
   public abstract String toString();

   public Optional<Number> asNumber() {
      return Optional.empty();
   }

   public abstract void write(DataOutput var1) throws IOException;

   public static BaseData createTag(int tagType, DataInput input, int depth, SizeTracker sizeTracker) throws IOException {
      switch (tagType) {
         case 0:
            return EmptyData.read(input, depth, sizeTracker);
         case 1:
            return ByteData.read(input, depth, sizeTracker);
         case 2:
            return ShortData.read(input, depth, sizeTracker);
         case 3:
            return IntData.read(input, depth, sizeTracker);
         case 4:
            return LongData.read(input, depth, sizeTracker);
         case 5:
            return FloatData.read(input, depth, sizeTracker);
         case 6:
            return DoubleData.read(input, depth, sizeTracker);
         case 7:
            return ByteArrayData.read(input, depth, sizeTracker);
         case 8:
            return StringData.read(input, depth, sizeTracker);
         case 9:
            return ListData.read(input, depth, sizeTracker);
         case 10:
            return CompoundData.read(input, depth, sizeTracker);
         case 11:
            return IntArrayData.read(input, depth, sizeTracker);
         case 12:
            return LongArrayData.read(input, depth, sizeTracker);
         default:
            throw new IOException("Unknown tag type " + tagType);
      }
   }
}
