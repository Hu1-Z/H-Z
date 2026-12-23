package com.atsuishio.superbwarfare.data;

import com.google.gson.JsonObject;
import java.io.Serializable;
import org.jetbrains.annotations.NotNull;

public interface IDBasedData<T extends IDBasedData<T>> extends Serializable {
   @NotNull
   String getId();

   void setId(@NotNull String var1);

   default JsonObject toJson() {
      return (JsonObject)DataLoader.JSON_OBJECT_CACHE.getUnchecked(this);
   }

   default T fromJson(JsonObject json) {
      return (T)DataLoader.GSON.fromJson(json, this.getClass());
   }

   default T copy() {
      return this.fromJson(this.toJson());
   }

   default void limit() {
   }
}
