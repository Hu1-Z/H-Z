package net.lionarius.skinrestorer.config.provider.collection;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CollectionSkinSourceListDeserializer implements JsonSerializer<List<CollectionSkinSource>>, JsonDeserializer<List<CollectionSkinSource>> {
   public JsonElement serialize(List<CollectionSkinSource> src, Type typeOfT, JsonSerializationContext context) {
      return context.serialize(src, List.class);
   }

   public List<CollectionSkinSource> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      List<CollectionSkinSource> sources = new ArrayList<>();
      if (json.isJsonArray()) {
         for (JsonElement element : json.getAsJsonArray()) {
            if (element.isJsonObject()) {
               JsonObject obj = element.getAsJsonObject();
               if (obj.has("url")) {
                  sources.add((CollectionSkinSource)context.deserialize(obj, CollectionSkinUrl.class));
               } else if (obj.has("path")) {
                  sources.add((CollectionSkinSource)context.deserialize(obj, CollectionSkinFile.class));
               }
            }
         }
      }

      return sources;
   }
}
