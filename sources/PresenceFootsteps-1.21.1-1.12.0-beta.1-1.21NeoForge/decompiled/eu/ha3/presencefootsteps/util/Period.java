package eu.ha3.presencefootsteps.util;

import com.google.gson.JsonObject;
import eu.ha3.presencefootsteps.sound.Options;
import java.io.IOException;
import java.util.Random;
import net.minecraft.util.GsonHelper;

public record Period(long min, long max) implements Options {
   public static final Period ZERO = new Period(0L, 0L);

   public static Period of(long value) {
      return of(value, value);
   }

   public static Period of(long min, long max) {
      return min == max && max == 0L ? ZERO : new Period(min, max);
   }

   public static Period fromJson(JsonObject json, String key) {
      return json.has(key) ? of(json.get(key).getAsLong()) : of(GsonHelper.getAsLong(json, key + "_min", 0L), GsonHelper.getAsLong(json, key + "_max", 0L));
   }

   public float random(Random rand) {
      return (float)MathUtil.randAB(rand, this.min, this.max);
   }

   public float on(float value) {
      return MathUtil.between((float)this.min, (float)this.max, value);
   }

   public void write(JsonObjectWriter writer) throws IOException {
      if (this.min == this.max) {
         writer.writer().value(this.min);
      } else {
         writer.object(() -> {
            writer.field("min", this.min);
            writer.field("max", this.max);
         });
      }
   }

   @Override
   public boolean containsKey(String option) {
      return "delay_min".equals(option) || "delay_max".equals(option);
   }

   @Override
   public float get(String option) {
      return "delay_min".equals(option) ? (float)this.min : ("delay_max".equals(option) ? (float)this.max : 0.0F);
   }
}
