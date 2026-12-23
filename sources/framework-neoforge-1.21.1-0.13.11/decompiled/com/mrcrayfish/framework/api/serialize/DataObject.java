package com.mrcrayfish.framework.api.serialize;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Set;
import java.util.function.BiConsumer;
import org.jetbrains.annotations.Nullable;

public final class DataObject extends DataEntry {
   public static final DataObject EMPTY = new DataObject(ImmutableMap.of());
   private final ImmutableMap<String, DataEntry> children;

   DataObject(JsonObject object) {
      this(construct(object));
   }

   private DataObject(ImmutableMap<String, DataEntry> children) {
      super(DataType.OBJECT);
      this.children = children;
   }

   public boolean isEmpty() {
      return this.children.isEmpty();
   }

   public Set<String> keys() {
      return this.children.keySet();
   }

   public Collection<DataEntry> values() {
      return this.children.values();
   }

   public void forEach(BiConsumer<String, DataEntry> consumer) {
      this.children.forEach(consumer);
   }

   public boolean has(String key, DataType type) {
      DataEntry entry = (DataEntry)this.children.get(key);
      return entry != null && entry.getType() == type;
   }

   @Nullable
   public DataEntry get(String key) {
      return (DataEntry)this.children.get(key);
   }

   @Nullable
   public DataObject getDataObject(String key) {
      return (DataObject)this.children.get(key);
   }

   @Nullable
   public DataArray getDataArray(String key) {
      return (DataArray)this.children.get(key);
   }

   @Nullable
   public DataString getDataString(String key) {
      return (DataString)this.children.get(key);
   }

   @Nullable
   public DataNumber getDataNumber(String key) {
      return (DataNumber)this.children.get(key);
   }

   @Nullable
   public DataBoolean getDataBoolean(String key) {
      return (DataBoolean)this.children.get(key);
   }

   @Nullable
   public static DataObject convert(@Nullable JsonElement element) {
      return element != null && element.isJsonObject() ? new DataObject(element.getAsJsonObject()) : null;
   }

   private static ImmutableMap<String, DataEntry> construct(JsonObject object) {
      Builder<String, DataEntry> builder = new Builder();
      object.entrySet().forEach(mapEntry -> {
         DataEntry entry = convertElement((JsonElement)mapEntry.getValue());
         if (entry != null) {
            builder.put((String)mapEntry.getKey(), entry);
         }
      });
      return builder.build();
   }
}
