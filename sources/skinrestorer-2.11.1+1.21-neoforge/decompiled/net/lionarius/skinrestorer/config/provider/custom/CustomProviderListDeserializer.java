package net.lionarius.skinrestorer.config.provider.custom;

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

public final class CustomProviderListDeserializer implements JsonSerializer<List<CustomProviderConfig>>, JsonDeserializer<List<CustomProviderConfig>> {
   public JsonElement serialize(List<CustomProviderConfig> src, Type typeOfT, JsonSerializationContext context) {
      return context.serialize(src, List.class);
   }

   public List<CustomProviderConfig> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      ArrayList<CustomProviderConfig> result = new ArrayList<>();
      if (!json.isJsonArray()) {
         return result;
      }

      for (JsonElement element : json.getAsJsonArray()) {
         if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            CustomProviderType providerType = this.extractProviderType(object, context);

            CustomProviderConfig provider = switch (providerType) {
               case YGGDRASIL -> (CustomProviderConfig)context.deserialize(object, CustomYggdrasilProviderConfig.class);
               case AUTHLIB_INJECTOR -> (CustomProviderConfig)context.deserialize(object, CustomAuthlibInjectorProviderConfig.class);
               case USERNAME_URL -> (CustomProviderConfig)context.deserialize(object, CustomUsernameUrlProviderConfig.class);
               default -> (CustomProviderConfig)context.deserialize(object, UnknownCustomProviderConfig.class);
            };
            result.add(provider);
         }
      }

      return result;
   }

   private CustomProviderType extractProviderType(JsonObject provider, JsonDeserializationContext context) {
      if (provider.has("type")) {
         try {
            CustomProviderType type = (CustomProviderType)context.deserialize(provider.get("type"), CustomProviderType.class);
            if (type != null) {
               return type;
            }
         } catch (Exception ignored) {
            return CustomProviderType.UNKNOWN;
         }
      }

      return CustomProviderType.UNKNOWN;
   }
}
