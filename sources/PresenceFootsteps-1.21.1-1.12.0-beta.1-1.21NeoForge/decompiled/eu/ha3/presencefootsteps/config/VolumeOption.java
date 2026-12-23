package eu.ha3.presencefootsteps.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.Mth;

public class VolumeOption {
   private final transient JsonFile config;
   private int value;

   public VolumeOption(JsonFile config, int value) {
      this.config = config;
      this.value = value;
   }

   public int get() {
      return Mth.clamp(this.value, 0, 100);
   }

   public float getPercentage() {
      return this.get() / 100.0F;
   }

   public float set(float volume) {
      this.value = volumeScaleToInt(volume);
      this.config.save();
      return this.get();
   }

   @Override
   public String toString() {
      return String.valueOf(this.value);
   }

   private static int volumeScaleToInt(float volume) {
      return volume > 97.0F ? 100 : (volume < 3.0F ? 0 : (int)volume);
   }

   static class Adapter implements JsonSerializer<VolumeOption>, JsonDeserializer<VolumeOption> {
      private final JsonFile file;

      Adapter(JsonFile file) {
         this.file = file;
      }

      public JsonElement serialize(VolumeOption src, Type typeOfSrc, JsonSerializationContext context) {
         return context.serialize(src.get());
      }

      public VolumeOption deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
         return new VolumeOption(this.file, (Integer)context.deserialize(json, int.class));
      }
   }
}
