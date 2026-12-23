package fi.dy.masa.malilib.util.data.tag;

import fi.dy.masa.malilib.util.data.tag.util.SizeTracker;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Optional;

public class ShortData extends BaseData implements NumberData {
   public static final String TAG_NAME = "TAG_Short";
   public final short value;

   public ShortData(short value) {
      super(2, "TAG_Short");
      this.value = value;
   }

   public short getShort() {
      return this.value;
   }

   public ShortData copy() {
      return this;
   }

   @Override
   public String toString() {
      return this.value + "s";
   }

   @Override
   public Optional<Number> asNumber() {
      return Optional.of(this.value);
   }

   @Override
   public void write(DataOutput output) throws IOException {
      output.writeShort(this.value);
   }

   public static ShortData read(DataInput input, int depth, SizeTracker sizeTracker) throws IOException {
      sizeTracker.increment(2);
      return new ShortData(input.readShort());
   }
}
