package com.yuushya.utils;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.yuushya.registries.YuushyaRegistryData;
import java.util.Map.Entry;

public class GsonTools {
   public static final Gson NormalGSON = new GsonBuilder()
      .disableHtmlEscaping()
      .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
      .setPrettyPrinting()
      .create();

   public static void extendJsonObject(JsonObject destinationObject, GsonTools.ConflictStrategy conflictResolutionStrategy, JsonObject... objs) throws GsonTools.JsonObjectExtensionConflictException {
      for (JsonObject obj : objs) {
         extendJsonObject(destinationObject, obj, conflictResolutionStrategy);
      }
   }

   private static void extendJsonObject(JsonObject leftObj, JsonObject rightObj, GsonTools.ConflictStrategy conflictStrategy) throws GsonTools.JsonObjectExtensionConflictException {
      for (Entry<String, JsonElement> rightEntry : rightObj.entrySet()) {
         String rightKey = rightEntry.getKey();
         JsonElement rightVal = rightEntry.getValue();
         if (leftObj.has(rightKey)) {
            JsonElement leftVal = leftObj.get(rightKey);
            if (leftVal.isJsonArray() && rightVal.isJsonArray()) {
               JsonArray leftArr = leftVal.getAsJsonArray();
               JsonArray rightArr = rightVal.getAsJsonArray();

               for (int i = 0; i < rightArr.size(); i++) {
                  leftArr.add(rightArr.get(i));
               }
            } else if (leftVal.isJsonObject() && rightVal.isJsonObject()) {
               extendJsonObject(leftVal.getAsJsonObject(), rightVal.getAsJsonObject(), conflictStrategy);
            } else {
               handleMergeConflict(rightKey, leftObj, leftVal, rightVal, conflictStrategy);
            }
         } else {
            leftObj.add(rightKey, rightVal);
         }
      }
   }

   public static YuushyaRegistryData.Block combineYuushyaDataBlockJson(JsonObject blockJson, JsonObject templateBlockJson) {
      try {
         extendJsonObject(blockJson, GsonTools.ConflictStrategy.PREFER_SECOND_OBJ, templateBlockJson);
      } catch (GsonTools.JsonObjectExtensionConflictException e) {
         e.printStackTrace();
      }

      return (YuushyaRegistryData.Block)NormalGSON.fromJson(blockJson, YuushyaRegistryData.Block.class);
   }

   private static void handleMergeConflict(
      String key, JsonObject leftObj, JsonElement leftVal, JsonElement rightVal, GsonTools.ConflictStrategy conflictStrategy
   ) throws GsonTools.JsonObjectExtensionConflictException {
      switch (conflictStrategy) {
         case THROW_EXCEPTION:
            throw new GsonTools.JsonObjectExtensionConflictException(
               "Key " + key + " exists in both objects and the conflict resolution strategy is " + conflictStrategy
            );
         case PREFER_FIRST_OBJ:
            break;
         case PREFER_SECOND_OBJ:
            leftObj.add(key, rightVal);
            break;
         case PREFER_NON_NULL:
            if (leftVal.isJsonNull() && !rightVal.isJsonNull()) {
               leftObj.add(key, rightVal);
            }
            break;
         default:
            throw new UnsupportedOperationException("The conflict strategy " + conflictStrategy + " is unknown and cannot be processed");
      }
   }

   public enum ConflictStrategy {
      THROW_EXCEPTION,
      PREFER_FIRST_OBJ,
      PREFER_SECOND_OBJ,
      PREFER_NON_NULL;
   }

   public static class JsonObjectExtensionConflictException extends Exception {
      public JsonObjectExtensionConflictException(String message) {
         super(message);
      }
   }
}
