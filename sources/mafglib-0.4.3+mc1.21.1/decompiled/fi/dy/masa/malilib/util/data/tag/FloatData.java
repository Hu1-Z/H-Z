package fi.dy.masa.malilib.util.data.tag;

import fi.dy.masa.malilib.util.data.tag.util.SizeTracker;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Optional;

public class FloatData extends BaseData implements NumberData {
   public static final String TAG_NAME = "TAG_Float";
   public final float value;

   public FloatData(float value) {
      super(5, "TAG_Float");
      this.value = value;
   }

   public float getFloat() {
      return this.value;
   }

   public FloatData copy() {
      return this;
   }

   @Override
   public String toString() {
      return this.value + "f";
   }

   @Override
   public Optional<Number> asNumber() {
      return Optional.of(this.value);
   }

   @Override
   public void write(DataOutput output) throws IOException {
      output.writeFloat(this.value);
   }

   public static FloatData read(DataInput input, int depth, SizeTracker sizeTracker) throws IOException {
      sizeTracker.increment(4);
      return new FloatData(input.readFloat());
   }
}
