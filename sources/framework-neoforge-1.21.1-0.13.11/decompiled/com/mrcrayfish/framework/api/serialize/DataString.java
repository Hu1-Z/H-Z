package com.mrcrayfish.framework.api.serialize;

public final class DataString extends DataEntry {
   private final String value;

   DataString(String value) {
      super(DataType.STRING);
      this.value = value;
   }

   public String asString() {
      return this.value;
   }
}
