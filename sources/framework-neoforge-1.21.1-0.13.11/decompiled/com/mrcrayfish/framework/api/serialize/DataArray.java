package com.mrcrayfish.framework.api.serialize;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonArray;
import java.util.function.Consumer;

public final class DataArray extends DataEntry {
   private final ImmutableList<DataEntry> values;

   DataArray(JsonArray array) {
      super(DataType.ARRAY);
      this.values = construct(array);
   }

   public int length() {
      return this.values.size();
   }

   public void forEach(Consumer<DataEntry> consumer) {
      this.values.forEach(consumer);
   }

   public DataEntry get(int index) {
      return (DataEntry)this.values.get(index);
   }

   public ImmutableList<DataEntry> values() {
      return this.values;
   }

   private static ImmutableList<DataEntry> construct(JsonArray array) {
      Builder<DataEntry> builder = new Builder();
      array.forEach(element -> {
         DataEntry entry = convertElement(element);
         if (entry != null) {
            builder.add(entry);
         }
      });
      return builder.build();
   }
}
