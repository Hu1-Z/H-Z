package net.mehvahdjukaar.supplementaries.client.block_models;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.mehvahdjukaar.moonlight.api.client.model.CustomGeometry;
import net.mehvahdjukaar.moonlight.api.client.model.CustomModelLoader;
import net.mehvahdjukaar.supplementaries.SuppClientPlatformStuff;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.block.model.BlockModel.Deserializer;
import net.minecraft.util.GsonHelper;

public class AwningModelLoader implements CustomModelLoader {
   private static final Deserializer DESERIALIZER = new Deserializer();

   public CustomGeometry deserialize(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
      if (!SuppClientPlatformStuff.hasFixedAO()) {
         json.addProperty("ambientocclusion", false);
      }

      json.remove("loader");
      BlockModel modelHack = DESERIALIZER.deserialize(json, BlockModel.class, context);
      if (json.has("elements")) {
         JsonArray ja = GsonHelper.getAsJsonArray(json, "elements");

         for (int j = 0; j < ja.size() && j < modelHack.getElements().size(); j++) {
            BlockElement element = (BlockElement)modelHack.getElements().get(j);
            if (ja.get(j) instanceof JsonObject jo) {
               JsonElement rot = jo.get("extra_rotation");
               if (rot != null) {
                  element.rotation = new BlockElementRotation(
                     element.rotation.origin(), element.rotation.axis(), element.rotation.angle() - rot.getAsFloat(), element.rotation.rescale()
                  );
               }
            }
         }
      }

      return (modelBaker, spriteGetter, modelState) -> {
         if (modelState instanceof Variant bm && modelBaker.getModel(bm.getModelLocation()) instanceof BlockModel m) {
            modelHack.textureMap.putAll(m.textureMap);
         }

         return modelHack.bake(modelBaker, spriteGetter, modelState);
      };
   }
}
