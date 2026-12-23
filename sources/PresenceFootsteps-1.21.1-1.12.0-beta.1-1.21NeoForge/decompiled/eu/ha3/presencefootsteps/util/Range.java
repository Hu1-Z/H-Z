package eu.ha3.presencefootsteps.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Random;
import net.minecraft.util.Mth;

public record Range(float min, float max) {
   public static final Range DEFAULT = exactly(1.0F);

   public static Range exactly(float value) {
      return new Range(value, value);
   }

   public Range read(String name, JsonObject json) {
      if (!"volume".equals(name) || !json.has("vol") && !json.has("vol_min") && !json.has("vol_max")) {
         if (json.has(name)) {
            JsonElement element = json.get(name);
            return element.isJsonObject()
               ? new Range(getPercentage(element.getAsJsonObject(), "min", this.min), getPercentage(element.getAsJsonObject(), "max", this.max))
               : exactly(getPercentage(json, name, this.min));
         } else {
            return new Range(getPercentage(json, name + "_min", this.min), getPercentage(json, name + "_max", this.max));
         }
      } else {
         return this.read("vol", json);
      }
   }

   public void write(JsonObjectWriter writer) throws IOException {
      if (Mth.equal(this.min, this.max)) {
         writer.writer().value(this.min * 100.0F);
      } else {
         writer.object(() -> {
            writer.field("min", this.min * 100.0F);
            writer.field("max", this.max * 100.0F);
         });
      }
   }

   public float random(Random rand) {
      return MathUtil.randAB(rand, this.min, this.max);
   }

   public float on(float value) {
      return MathUtil.between(this.min, this.max, value);
   }

   private static float getPercentage(JsonObject object, String param, float fallback) {
      return !object.has(param) ? fallback : object.get(param).getAsFloat() / 100.0F;
   }
}
