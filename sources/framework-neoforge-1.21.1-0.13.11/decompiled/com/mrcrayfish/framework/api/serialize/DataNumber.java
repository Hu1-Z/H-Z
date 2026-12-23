package com.mrcrayfish.framework.api.serialize;

public final class DataNumber extends DataEntry {
   private final Number value;

   DataNumber(Number value) {
      super(DataType.NUMBER);
      this.value = value;
   }

   public byte asByte() {
      return this.value.byteValue();
   }

   public int asInt() {
      return this.value.intValue();
   }

   public float asFloat() {
      return this.value.floatValue();
   }

   public double asDouble() {
      return this.value.doubleValue();
   }
}
