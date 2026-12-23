package com.euphoriapatches.euphoria_patcher.io;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.shadow.com.google.gson.JsonElement;
import com.euphoriapatches.shadow.com.google.gson.JsonObject;
import com.euphoriapatches.shadow.com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;

public class JsonUtilReader {
   private static final String JSON_FILE_PATH = "/randomUtil.json";
   private static final Map<String, List<String>> messageCategories = new HashMap<>();
   private static final Random random = new Random();

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[JsonUtilReader] " + message);
   }

   private static void loadMessages() {
      debugLog("Loading messages from /randomUtil.json");

      try {
         InputStream inputStream = JsonUtilReader.class.getResourceAsStream("/randomUtil.json");

         try {
            assert inputStream != null;
            InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            try {
               JsonElement jsonElement = new JsonParser().parse(reader);
               JsonObject jsonObject = jsonElement.getAsJsonObject();

               for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                  String categoryName = entry.getKey();
                  List<String> messages = getStrings(entry);
                  if (!messages.isEmpty()) {
                     messageCategories.put(categoryName, messages);
                  }
               }
            } catch (Throwable var10) {
               try {
                  reader.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }

               throw var10;
            }

            reader.close();
         } catch (Throwable var11) {
            if (inputStream != null) {
               try {
                  inputStream.close();
               } catch (Throwable var8) {
                  var11.addSuppressed(var8);
               }
            }

            throw var11;
         }

         if (inputStream != null) {
            inputStream.close();
         }
      } catch (Exception e) {
         EuphoriaPatcher.log(3, 0, "Error loading messages: " + e.getMessage());
      }
   }

   private static List<String> getStrings(Entry<String, JsonElement> entry) {
      JsonElement value = entry.getValue();
      List<String> messages = new ArrayList<>();
      if (value.isJsonArray()) {
         for (JsonElement message : value.getAsJsonArray()) {
            messages.add(message.getAsString());
         }
      } else if (value.isJsonPrimitive()) {
         messages.add(value.getAsString());
      }

      return messages;
   }

   public static String getRandomMessage(String category) {
      List<String> messages = messageCategories.get(category);
      if (messages != null && !messages.isEmpty()) {
         int randomIndex = random.nextInt(messages.size());
         return messages.get(randomIndex);
      } else {
         return "No messages available for category: " + category;
      }
   }

   public static Set<String> getAllCategories() {
      return messageCategories.keySet();
   }

   public static String getString(String key) {
      debugLog("Getting string value for key: " + key);

      try {
         InputStream inputStream = JsonUtilReader.class.getResourceAsStream("/randomUtil.json");

         String var6;
         label87: {
            try {
               assert inputStream != null;
               InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

               label67: {
                  try {
                     JsonElement jsonElement = new JsonParser().parse(reader);
                     JsonObject jsonObject = jsonElement.getAsJsonObject();
                     if (!jsonObject.has(key)) {
                        break label67;
                     }

                     JsonElement element = jsonObject.get(key);
                     if (!element.isJsonPrimitive()) {
                        break label67;
                     }

                     var6 = element.getAsString();
                  } catch (Throwable var9) {
                     try {
                        reader.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }

                     throw var9;
                  }

                  reader.close();
                  break label87;
               }

               reader.close();
            } catch (Throwable var10) {
               if (inputStream != null) {
                  try {
                     inputStream.close();
                  } catch (Throwable var7) {
                     var10.addSuppressed(var7);
                  }
               }

               throw var10;
            }

            if (inputStream != null) {
               inputStream.close();
            }

            return null;
         }

         if (inputStream != null) {
            inputStream.close();
         }

         return var6;
      } catch (Exception e) {
         debugLog("Error getting string value for key " + key + ": " + e.getMessage());
         return null;
      }
   }

   static {
      loadMessages();
   }
}
