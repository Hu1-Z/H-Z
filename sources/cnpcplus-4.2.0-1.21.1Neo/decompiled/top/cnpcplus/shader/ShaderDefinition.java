package top.cnpcplus.shader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public final class ShaderDefinition {
   public final String id;
   public final String type;
   public final String description;
   public final String shaderResource;
   public final boolean remote;
   public final boolean multiple;
   public final boolean loop;
   public final int duration;
   public final int priority;
   public final Map<String, ShaderDefinition.Parameter> uniforms = new LinkedHashMap<>();
   public final Map<String, String> samplers = new LinkedHashMap<>();
   public final JsonObject json;
   final Vec3 defaultWorldPosition;

   public ShaderDefinition(String id, JsonObject json) {
      this.id = resource(id);
      this.json = json.deepCopy();
      this.type = json.get("type").getAsString();
      if (!this.type.equals("POST") && !this.type.equals("RENDER")) {
         throw new IllegalArgumentException("Shader type must be POST or RENDER");
      }

      this.shaderResource = resource(json.get("shaderResource").getAsString());
      this.description = json.has("description") ? json.get("description").getAsString() : id;
      this.remote = json.has("remote") && json.get("remote").getAsBoolean();
      this.multiple = json.has("supportsMultipleInstances") && json.get("supportsMultipleInstances").getAsBoolean();
      this.loop = json.has("supportsLoop") && json.get("supportsLoop").getAsBoolean();
      this.duration = json.has("defaultDuration") ? json.get("defaultDuration").getAsInt() : 200;
      this.priority = json.has("priority") ? json.get("priority").getAsInt() : 0;
      if ((this.duration == -1 || this.duration >= 1 && this.duration <= 1000000) && Math.abs((long)this.priority) <= 1000000L) {
         Vec3 worldPosition = null;
         if (json.has("uniforms")) {
            for (JsonElement element : json.getAsJsonArray("uniforms")) {
               JsonObject value = element.getAsJsonObject();
               String name = value.get("name").getAsString();
               String kind = value.get("type").getAsString();
               int length = length(kind);
               JsonElement defaults = value.get("default");
               float[] data = new float[length];
               if (defaults.isJsonArray()) {
                  if (defaults.getAsJsonArray().size() != length) {
                     throw new IllegalArgumentException("Wrong default length: " + name);
                  }

                  for (int i = 0; i < length; i++) {
                     data[i] = defaults.getAsJsonArray().get(i).getAsFloat();
                  }

                  if (name.equals("WorldPosition") && kind.equals("vec3")) {
                     JsonArray xyz = defaults.getAsJsonArray();
                     worldPosition = new Vec3(xyz.get(0).getAsDouble(), xyz.get(1).getAsDouble(), xyz.get(2).getAsDouble());
                  }
               } else {
                  if (length != 1) {
                     throw new IllegalArgumentException("Vector default required: " + name);
                  }

                  data[0] = kind.equals("bool") ? (defaults.getAsBoolean() ? 1 : 0) : defaults.getAsFloat();
               }

               float min = value.has("min") ? value.get("min").getAsFloat() : -1000000.0F;
               float max = value.has("max") ? value.get("max").getAsFloat() : 1000000.0F;
               if (!name.matches("[A-Za-z_][A-Za-z0-9_]*") || this.uniforms.containsKey(name) || !Float.isFinite(min) || !Float.isFinite(max) || min > max) {
                  throw new IllegalArgumentException("Invalid/duplicate parameter: " + name);
               }

               this.uniforms.put(name, new ShaderDefinition.Parameter(kind, data, min, max));
               this.validate(name, data);
            }
         }

         this.defaultWorldPosition = worldPosition;
         if (this.uniforms.size() > 64) {
            throw new IllegalArgumentException("At most 64 uniforms");
         }

         if (json.has("samplers")) {
            for (JsonElement element : json.getAsJsonArray("samplers")) {
               JsonObject value = element.getAsJsonObject();
               this.samplers.put(value.get("name").getAsString(), resource(value.get("default").getAsString()));
            }
         }

         if (this.samplers.size() > 8) {
            throw new IllegalArgumentException("At most 8 samplers");
         }
      } else {
         throw new IllegalArgumentException("Invalid duration/priority");
      }
   }

   public static String resource(String id) {
      ResourceLocation key = id == null ? null : ResourceLocation.tryParse(id);
      if (key != null && id.length() <= 256 && !key.getPath().contains("..")) {
         return key.toString();
      } else {
         throw new IllegalArgumentException("Invalid shader resource ID: " + id);
      }
   }

   public static int length(String type) {
      return switch (type) {
         case "int", "float", "bool" -> 1;
         case "vec2" -> 2;
         case "vec3" -> 3;
         case "vec4" -> 4;
         case "matrix4" -> 16;
         default -> throw new IllegalArgumentException("Unsupported uniform type: " + type);
      };
   }

   public void validate(String name, float[] values) {
      ShaderDefinition.Parameter parameter = this.uniforms.get(name);
      if (parameter == null) {
         throw new IllegalArgumentException(this.id + ": unknown uniform " + name);
      }

      if (values.length != length(parameter.type)) {
         throw new IllegalArgumentException(this.id + ": wrong length for " + name);
      }

      for (float value : values) {
         if (!Float.isFinite(value) || value < parameter.min || value > parameter.max) {
            throw new IllegalArgumentException(this.id + ": out of range " + name);
         }

         if ((parameter.type.equals("int") || parameter.type.equals("bool")) && value != Math.rint(value)) {
            throw new IllegalArgumentException(this.id + ": integer required " + name);
         }

         if (parameter.type.equals("bool") && value != 0.0F && value != 1.0F) {
            throw new IllegalArgumentException(this.id + ": boolean required " + name);
         }
      }
   }

   public String getId() {
      return this.id;
   }

   public String getType() {
      return this.type;
   }

   public String getDescription() {
      return this.description;
   }

   public String[] getUniformNames() {
      return this.uniforms.keySet().toArray(String[]::new);
   }

   public String[] getSamplerNames() {
      return this.samplers.keySet().toArray(String[]::new);
   }

   public boolean supports(String feature) {
      return switch (feature) {
         case "fade" -> this.uniforms.containsKey("Opacity");
         case "loop" -> this.loop;
         case "multipleInstances" -> this.multiple;
         case "remote" -> this.remote;
         default -> false;
      };
   }

   public boolean validate() {
      return true;
   }

   public record Parameter(String type, float[] defaults, float min, float max) {
   }
}
