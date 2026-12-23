package com.mrcrayfish.framework.api.serialize;

public final class DataBoolean extends DataEntry {
   static final DataBoolean TRUE = new DataBoolean(true);
   static final DataBoolean FALSE = new DataBoolean(false);
   private final boolean value;

   private DataBoolean(boolean value) {
      super(DataType.BOOLEAN);
      this.value = value;
   }

   public boolean asBoolean() {
      return this.value;
   }
}
