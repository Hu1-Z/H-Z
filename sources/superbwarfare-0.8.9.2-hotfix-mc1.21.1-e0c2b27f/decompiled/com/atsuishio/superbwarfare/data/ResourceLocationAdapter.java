package com.atsuishio.superbwarfare.data;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;

public class ResourceLocationAdapter extends TypeAdapter<ResourceLocation> {
   public void write(JsonWriter out, ResourceLocation value) throws IOException {
      if (value == null) {
         out.nullValue();
      } else {
         out.value(value.toString());
      }
   }

   public ResourceLocation read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NULL) {
         in.nextNull();
         return null;
      } else if (in.peek() != JsonToken.STRING) {
         throw new IllegalStateException("excepted ResourceLocation to be String but was " + in.peek());
      } else {
         return ResourceLocation.tryParse(in.nextString());
      }
   }
}
