package fi.dy.masa.malilib.config.options.table.type;

import com.google.gson.JsonObject;
import fi.dy.masa.malilib.MaLiLib;

public class IntegerEntry extends Entry {
   private int value;

   public IntegerEntry(int value) {
      this.value = value;
   }

   public static IntegerEntry of(int val) {
      return new IntegerEntry(val);
   }

   public int getValue() {
      return this.value;
   }

   public void setValue(int value) {
      this.value = value;
   }

   @Override
   public EntryTypes getType() {
      return EntryTypes.INTEGER;
   }

   @Override
   public JsonObject getAsJsonObject() {
      JsonObject obj = new JsonObject();
      obj.addProperty("type", "integer");
      obj.addProperty("value", String.valueOf(this.value));
      return obj;
   }

   @Override
   public Entry copy() {
      return new IntegerEntry(this.value);
   }

   @Override
   public boolean wasConfigModified(Entry entry) {
      return entry instanceof IntegerEntry other ? this.value != other.value : true;
   }

   @Override
   public String asString() {
      return Integer.toString(this.getValue());
   }

   public static IntegerEntry getFromJsonObject(JsonObject obj) {
      try {
         int val = Integer.parseInt(obj.get("value").getAsString());
         return of(val);
      } catch (NumberFormatException e) {
         MaLiLib.LOGGER.error("Failed to parse integer from JSON object: [{}]; {}", obj, e.getLocalizedMessage());
         return of(0);
      }
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof IntegerEntry other ? other.getValue() == this.getValue() : false;
   }
}
