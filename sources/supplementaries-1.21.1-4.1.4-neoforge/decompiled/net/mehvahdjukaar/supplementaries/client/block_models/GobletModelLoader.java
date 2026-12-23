package net.mehvahdjukaar.supplementaries.client.block_models;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.mehvahdjukaar.moonlight.api.client.model.CustomGeometry;
import net.mehvahdjukaar.moonlight.api.client.model.CustomModelLoader;
import net.minecraft.client.resources.model.BakedModel;

public class GobletModelLoader implements CustomModelLoader {
   public CustomGeometry deserialize(JsonObject json, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
      JsonElement goblet = json.get("model");
      JsonElement liquid = json.get("liquid");
      return (modelBaker, spriteGetter, transform) -> {
         BakedModel g = CustomModelLoader.parseModel(goblet, modelBaker, spriteGetter, transform);
         BakedModel l = CustomModelLoader.parseModel(liquid, modelBaker, spriteGetter, transform);
         return new GobletBakedModel(g, l, transform);
      };
   }
}
