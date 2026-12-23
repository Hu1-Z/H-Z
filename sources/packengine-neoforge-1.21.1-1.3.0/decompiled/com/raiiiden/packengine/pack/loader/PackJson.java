package com.raiiiden.packengine.pack.loader;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

public final class PackJson {
   private static final Gson GSON = new Gson();
   private final JsonObject json;
   private final List<String> lines;
   private final String fileName;

   private PackJson(JsonObject json, List<String> lines, String fileName) {
      this.json = json;
      this.lines = lines;
      this.fileName = fileName;
   }

   public static PackJson read(Path path) throws IOException {
      String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
      List<String> lines = List.of(text.split("\n", -1));
      String fileName = path.getFileName().toString();

      JsonElement parsed;
      try {
         parsed = (JsonElement)GSON.fromJson(text, JsonElement.class);
      } catch (JsonParseException e) {
         throw syntaxError(fileName, lines, e);
      }

      if (parsed == null || parsed.isJsonNull()) {
         throw new PackLoadException(fileName + " — file is empty or contains only 'null'.");
      } else if (!parsed.isJsonObject()) {
         throw new PackLoadException(fileName + " — top-level JSON must be an object '{ ... }', but was " + describe(parsed) + ".");
      } else {
         return new PackJson(parsed.getAsJsonObject(), lines, fileName);
      }
   }

   public String fileName() {
      return this.fileName;
   }

   public int lineOf(String key) {
      Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:");

      for (int i = 0; i < this.lines.size(); i++) {
         if (p.matcher(this.lines.get(i)).find()) {
            return i + 1;
         }
      }

      return -1;
   }

   public boolean has(String key) {
      return this.json.has(key) && !this.json.get(key).isJsonNull();
   }

   public boolean hasStringValue(String key, String value) {
      return this.has(key) && isString(this.json.get(key)) && this.json.get(key).getAsString().equals(value);
   }

   public boolean hasNumber(String key) {
      return this.has(key) && isNumber(this.json.get(key));
   }

   private JsonElement require(String key) {
      if (!this.json.has(key)) {
         throw this.error(key, "is required but missing");
      } else {
         JsonElement el = this.json.get(key);
         if (el.isJsonNull()) {
            throw this.error(key, "is required but set to null");
         } else {
            return el;
         }
      }
   }

   public String requireString(String key) {
      JsonElement el = this.require(key);
      if (!isString(el)) {
         throw this.error(key, "must be a string, but was " + describe(el));
      } else {
         String s = el.getAsString();
         if (s.isBlank()) {
            throw this.error(key, "must not be empty");
         } else {
            return s;
         }
      }
   }

   public String optString(String key, String fallback) {
      if (!this.has(key)) {
         return fallback;
      } else {
         JsonElement el = this.json.get(key);
         if (!isString(el)) {
            throw this.error(key, "must be a string, but was " + describe(el));
         } else {
            return el.getAsString();
         }
      }
   }

   public int optInt(String key, int fallback) {
      if (!this.has(key)) {
         return fallback;
      }

      JsonElement el = this.json.get(key);
      if (!isNumber(el)) {
         throw this.error(key, "must be a whole number, but was " + describe(el));
      }

      try {
         return el.getAsBigDecimal().intValueExact();
      } catch (ArithmeticException | NumberFormatException e) {
         throw this.error(key, "must be a whole number in the 32-bit integer range");
      }
   }

   public float optFloat(String key, float fallback) {
      if (!this.has(key)) {
         return fallback;
      } else {
         JsonElement el = this.json.get(key);
         if (!isNumber(el)) {
            throw this.error(key, "must be a number, but was " + describe(el));
         } else {
            return el.getAsFloat();
         }
      }
   }

   public boolean optBoolean(String key, boolean fallback) {
      if (!this.has(key)) {
         return fallback;
      } else {
         JsonElement el = this.json.get(key);
         if (!isBoolean(el)) {
            throw this.error(key, "must be true or false, but was " + describe(el));
         } else {
            return el.getAsBoolean();
         }
      }
   }

   public ResourceLocation requireResourceLocation(String key) {
      String raw = this.requireString(key);

      try {
         return ResourceLocation.parse(raw);
      } catch (ResourceLocationException e) {
         throw this.error(
            key,
            "is not a valid resource location: \""
               + raw
               + "\"\n    (allowed: lowercase a-z, 0-9, '_', '.', '-', '/', and a single ':' separating namespace:path)"
         );
      }
   }

   public ResourceLocation optResourceLocation(String key, ResourceLocation fallback) {
      return !this.has(key) ? fallback : this.requireResourceLocation(key);
   }

   public <E extends Enum<E>> E optEnum(String key, Class<E> enumType, E fallback) {
      if (!this.has(key)) {
         return fallback;
      }

      String raw = this.requireString(key);

      try {
         return Enum.valueOf(enumType, raw.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException e) {
         throw this.error(key, "has unknown value \"" + raw + "\"\n    valid values: " + validValues(enumType));
      }
   }

   public float[] optFloatArray(String key, int size, float[] fallback) {
      if (!this.has(key)) {
         return fallback;
      }

      JsonElement el = this.json.get(key);
      if (!el.isJsonArray()) {
         throw this.error(key, "must be an array of " + size + " numbers, but was " + describe(el));
      }

      JsonArray arr = el.getAsJsonArray();
      if (arr.size() != size) {
         throw this.error(key, "must have exactly " + size + " numbers, but has " + arr.size());
      }

      float[] out = new float[size];

      for (int i = 0; i < size; i++) {
         JsonElement e = arr.get(i);
         if (!isNumber(e)) {
            throw this.error(key, "element " + i + " must be a number, but was " + describe(e));
         }

         out[i] = e.getAsFloat();
      }

      return out;
   }

   public List<String> optStringArray(String key, List<String> fallback) {
      if (!this.has(key)) {
         return fallback;
      }

      JsonElement el = this.json.get(key);
      if (isString(el)) {
         String s = el.getAsString();
         return s.isBlank() ? List.of() : List.of(s);
      }

      if (!el.isJsonArray()) {
         throw this.error(key, "must be a string or an array of strings, but was " + describe(el));
      }

      JsonArray arr = el.getAsJsonArray();
      List<String> out = new ArrayList<>(arr.size());

      for (int i = 0; i < arr.size(); i++) {
         JsonElement e = arr.get(i);
         if (!isString(e)) {
            throw this.error(key, "element " + i + " must be a string, but was " + describe(e));
         }

         String s = e.getAsString();
         if (!s.isBlank()) {
            out.add(s);
         }
      }

      return out;
   }

   public JsonObject optObject(String key) {
      if (!this.has(key)) {
         return null;
      } else {
         JsonElement el = this.json.get(key);
         if (!el.isJsonObject()) {
            throw this.error(key, "must be an object '{ ... }', but was " + describe(el));
         } else {
            return el.getAsJsonObject();
         }
      }
   }

   public PackJson.Element optElement(String key) {
      JsonObject object = this.optObject(key);
      return object == null ? null : new PackJson.Element(this, object, key, -1);
   }

   public Set<String> keys() {
      return this.json.keySet();
   }

   public JsonElement get(String key) {
      return this.has(key) ? this.json.get(key) : null;
   }

   public List<PackJson.Element> optObjectArray(String key) {
      if (!this.has(key)) {
         return List.of();
      }

      JsonElement el = this.json.get(key);
      if (!el.isJsonArray()) {
         throw this.error(key, "must be an array of objects '[ { ... } ]', but was " + describe(el));
      }

      JsonArray arr = el.getAsJsonArray();
      List<PackJson.Element> out = new ArrayList<>(arr.size());

      for (int i = 0; i < arr.size(); i++) {
         JsonElement e = arr.get(i);
         if (!e.isJsonObject()) {
            throw this.error(key, "element " + i + " must be an object '{ ... }', but was " + describe(e));
         }

         out.add(new PackJson.Element(this, e.getAsJsonObject(), key, i));
      }

      return out;
   }

   public PackLoadException error(String key, String problem) {
      int line = this.lineOf(key);
      StringBuilder sb = new StringBuilder();
      sb.append(this.fileName);
      if (line > 0) {
         sb.append(" line ").append(line);
      }

      sb.append(" — field '").append(key).append("' ").append(problem);
      appendSource(sb, this.lines, line);
      return new PackLoadException(sb.toString());
   }

   private static PackLoadException syntaxError(String fileName, List<String> lines, JsonParseException e) {
      String raw = e.getMessage() == null ? e.toString() : e.getMessage();
      Matcher m = Pattern.compile("line (\\d+) column (\\d+)").matcher(raw);
      StringBuilder sb = new StringBuilder();
      if (m.find()) {
         int line = Integer.parseInt(m.group(1));
         sb.append(fileName).append(" line ").append(line).append(" — malformed JSON: ").append(cleanMessage(raw));
         appendSource(sb, lines, line);
      } else {
         sb.append(fileName).append(" — malformed JSON: ").append(cleanMessage(raw));
      }

      return new PackLoadException(sb.toString());
   }

   private static void appendSource(StringBuilder sb, List<String> lines, int line) {
      if (line > 0 && line <= lines.size()) {
         String src = lines.get(line - 1).replace("\r", "");
         sb.append("\n    > ").append(line).append(" | ").append(src);
      }
   }

   private static String cleanMessage(String gsonMessage) {
      String s = gsonMessage;
      int colon = s.indexOf("Exception: ");
      if (colon >= 0) {
         s = s.substring(colon + "Exception: ".length());
      }

      int path = s.indexOf(" path $");
      if (path >= 0) {
         s = s.substring(0, path);
      }

      return s.trim();
   }

   private static <E extends Enum<E>> String validValues(Class<E> enumType) {
      StringBuilder sb = new StringBuilder();

      for (E c : (Enum[])enumType.getEnumConstants()) {
         if (sb.length() > 0) {
            sb.append(", ");
         }

         sb.append(c.name().toLowerCase(Locale.ROOT));
      }

      return sb.toString();
   }

   private static boolean isString(JsonElement el) {
      return el.isJsonPrimitive() && el.getAsJsonPrimitive().isString();
   }

   private static boolean isNumber(JsonElement el) {
      return el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber();
   }

   private static boolean isBoolean(JsonElement el) {
      return el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean();
   }

   private static String describe(JsonElement el) {
      if (el == null || el.isJsonNull()) {
         return "null";
      }

      if (el.isJsonArray()) {
         return "an array";
      }

      if (el.isJsonObject()) {
         return "an object";
      }

      if (el.isJsonPrimitive()) {
         JsonPrimitive p = el.getAsJsonPrimitive();
         if (p.isString()) {
            return "a string (\"" + p.getAsString() + "\")";
         }

         if (p.isBoolean()) {
            return "a boolean";
         }

         if (p.isNumber()) {
            return "a number";
         }
      }

      return "an unknown value";
   }

   public static final class Element {
      private final PackJson owner;
      private final JsonObject obj;
      private final String key;
      private final int index;

      private Element(PackJson owner, JsonObject obj, String key, int index) {
         this.owner = owner;
         this.obj = obj;
         this.key = key;
         this.index = index;
      }

      public boolean has(String field) {
         return this.obj.has(field) && !this.obj.get(field).isJsonNull();
      }

      public String requireString(String field) {
         if (!this.has(field)) {
            throw this.error(field, "is required but missing");
         } else {
            JsonElement el = this.obj.get(field);
            if (!PackJson.isString(el)) {
               throw this.error(field, "must be a string, but was " + PackJson.describe(el));
            } else {
               String s = el.getAsString();
               if (s.isBlank()) {
                  throw this.error(field, "must not be empty");
               } else {
                  return s;
               }
            }
         }
      }

      public String optString(String field, String fallback) {
         if (!this.has(field)) {
            return fallback;
         } else {
            JsonElement el = this.obj.get(field);
            if (!PackJson.isString(el)) {
               throw this.error(field, "must be a string, but was " + PackJson.describe(el));
            } else {
               return el.getAsString();
            }
         }
      }

      public int optInt(String field, int fallback) {
         if (!this.has(field)) {
            return fallback;
         }

         JsonElement el = this.obj.get(field);
         if (!PackJson.isNumber(el)) {
            throw this.error(field, "must be a whole number, but was " + PackJson.describe(el));
         }

         try {
            return el.getAsBigDecimal().intValueExact();
         } catch (ArithmeticException | NumberFormatException e) {
            throw this.error(field, "must be a whole number in the 32-bit integer range");
         }
      }

      public float optFloat(String field, float fallback) {
         if (!this.has(field)) {
            return fallback;
         } else {
            JsonElement el = this.obj.get(field);
            if (!PackJson.isNumber(el)) {
               throw this.error(field, "must be a number, but was " + PackJson.describe(el));
            } else {
               return el.getAsFloat();
            }
         }
      }

      public boolean optBoolean(String field, boolean fallback) {
         if (!this.has(field)) {
            return fallback;
         } else {
            JsonElement el = this.obj.get(field);
            if (!PackJson.isBoolean(el)) {
               throw this.error(field, "must be true or false, but was " + PackJson.describe(el));
            } else {
               return el.getAsBoolean();
            }
         }
      }

      public <E extends Enum<E>> E optEnum(String field, Class<E> enumType, E fallback) {
         if (!this.has(field)) {
            return fallback;
         }

         String raw = this.requireString(field);

         try {
            return Enum.valueOf(enumType, raw.toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException e) {
            throw this.error(field, "has unknown value \"" + raw + "\"\n    valid values: " + PackJson.validValues(enumType));
         }
      }

      public List<String> optStringArray(String field, List<String> fallback) {
         if (!this.has(field)) {
            return fallback;
         }

         JsonElement el = this.obj.get(field);
         if (PackJson.isString(el)) {
            String value = el.getAsString();
            return value.isBlank() ? List.of() : List.of(value);
         }

         if (!el.isJsonArray()) {
            throw this.error(field, "must be a string or an array of strings, but was " + PackJson.describe(el));
         }

         List<String> out = new ArrayList<>();

         for (JsonElement value : el.getAsJsonArray()) {
            if (!PackJson.isString(value)) {
               throw this.error(field, "must contain only strings");
            }

            if (!value.getAsString().isBlank()) {
               out.add(value.getAsString());
            }
         }

         return out;
      }

      public List<PackJson.Element> optObjectArray(String field) {
         if (!this.has(field)) {
            return List.of();
         }

         JsonElement el = this.obj.get(field);
         if (!el.isJsonArray()) {
            throw this.error(field, "must be an array of objects");
         }

         List<PackJson.Element> out = new ArrayList<>();
         int child = 0;

         for (JsonElement value : el.getAsJsonArray()) {
            if (!value.isJsonObject()) {
               throw this.error(field, "must contain only objects");
            }

            out.add(new PackJson.Element(this.owner, value.getAsJsonObject(), this.path() + "." + field, child++));
         }

         return out;
      }

      public PackJson.Element optElement(String field) {
         if (!this.has(field)) {
            return null;
         } else {
            JsonElement el = this.obj.get(field);
            if (!el.isJsonObject()) {
               throw this.error(field, "must be an object '{ ... }', but was " + PackJson.describe(el));
            } else {
               return new PackJson.Element(this.owner, el.getAsJsonObject(), this.path() + "." + field, -1);
            }
         }
      }

      public ResourceLocation optResourceLocation(String field, ResourceLocation fallback) {
         return !this.has(field) ? fallback : this.requireResourceLocation(field);
      }

      public float[] optFloatArray(String field, int size, float[] fallback) {
         if (!this.has(field)) {
            return fallback;
         }

         JsonElement el = this.obj.get(field);
         if (el.isJsonArray() && el.getAsJsonArray().size() == size) {
            float[] out = new float[size];

            for (int i = 0; i < size; i++) {
               JsonElement e = el.getAsJsonArray().get(i);
               if (!PackJson.isNumber(e)) {
                  throw this.error(field, "element " + i + " must be a number, but was " + PackJson.describe(e));
               }

               out[i] = e.getAsFloat();
            }

            return out;
         } else {
            throw this.error(field, "must be an array of exactly " + size + " numbers");
         }
      }

      public Set<String> keys() {
         return this.obj.keySet();
      }

      public JsonElement get(String field) {
         return this.has(field) ? this.obj.get(field) : null;
      }

      private String path() {
         return this.index < 0 ? this.key : this.key + "[" + this.index + "]";
      }

      public ResourceLocation requireResourceLocation(String field) {
         String raw = this.requireString(field);

         try {
            return ResourceLocation.parse(raw);
         } catch (ResourceLocationException e) {
            throw this.error(field, "is not a valid resource location: \"" + raw + "\"\n    (expected something like \"minecraft:regeneration\")");
         }
      }

      public JsonObject rawObject() {
         return this.obj.deepCopy();
      }

      public boolean hasStringValue(String field, String value) {
         return this.has(field) && PackJson.isString(this.obj.get(field)) && this.obj.get(field).getAsString().equals(value);
      }

      public boolean hasNumber(String field) {
         return this.has(field) && PackJson.isNumber(this.obj.get(field));
      }

      public PackLoadException error(String field, String problem) {
         return this.index < 0
            ? this.owner.error(this.key, "'" + field + "' " + problem)
            : this.owner.error(this.key, "element " + this.index + ": '" + field + "' " + problem);
      }

      public PackLoadException elementError(String problem) {
         return this.index < 0 ? this.owner.error(this.key, problem) : this.owner.error(this.key, "element " + this.index + " " + problem);
      }
   }
}
