package fi.dy.masa.malilib.config.options.table.type;

import com.google.gson.JsonObject;
import fi.dy.masa.malilib.MaLiLib;

public class DoubleEntry extends Entry {
   private double value;

   public DoubleEntry(double value) {
      this.value = value;
   }

   public static DoubleEntry of(double val) {
      return new DoubleEntry(val);
   }

   public double getValue() {
      return this.value;
   }

   public void setValue(double value) {
      this.value = value;
   }

   @Override
   public EntryTypes getType() {
      return EntryTypes.DOUBLE;
   }

   @Override
   public JsonObject getAsJsonObject() {
      JsonObject obj = new JsonObject();
      obj.addProperty("type", "double");
      obj.addProperty("value", String.valueOf(this.value));
      return obj;
   }

   @Override
   public Entry copy() {
      return new DoubleEntry(this.value);
   }

   @Override
   public boolean wasConfigModified(Entry entry) {
      return entry instanceof DoubleEntry other ? this.value != other.value : true;
   }

   @Override
   public String asString() {
      return Double.toString(this.getValue());
   }

   public static DoubleEntry getFromJsonObject(JsonObject obj) {
      try {
         double val = Double.parseDouble(obj.get("value").getAsString());
         return of(val);
      } catch (NumberFormatException e) {
         MaLiLib.LOGGER.error("Failed to parse double from JSON object: [{}]; {}", obj, e.getLocalizedMessage());
         return of(0.0);
      }
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof DoubleEntry other ? other.getValue() == this.getValue() : false;
   }
}
