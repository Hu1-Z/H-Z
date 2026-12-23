package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL31;

final class LegacyTerrainShader {
   private static final String[] LAYERS = new String[]{"rendertype_cutout", "rendertype_solid"};
   private static final String[] NAMES = new String[]{"mc2_foliage_cutout", "mc2_foliage_solid"};
   private static final String CORE = "shaders/core/";
   private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(?:void\\s*)?\\)");
   private static final Pattern POSITION = Pattern.compile("\\bPosition\\b");
   private static final Pattern RENAMED_INPUT = Pattern.compile("((?:layout\\s*\\([^)]*\\)\\s*)?)in\\s+vec3\\s+mc2_Position\\s*;");
   private static final String ADDITIONS = "in float SwayCell;\nin float SwayWeights;\nuniform float mc2_SwayIntensity;\nuniform float mc2_CalmSway;\nuniform vec4 mc2_SwayEdge;\nuniform vec4 mc2_Weather;\nuniform ivec3 mc2_CameraBlockPos;\nuniform vec3 mc2_CameraOffset;\nuniform float mc2_GameTime;\n#define MC2_MAX_CELLS 128\nlayout(std140) uniform FoliageInteraction {\n    int mc2_CellCount;\n    vec4 mc2_CellBoundsMin;\n    vec4 mc2_CellBoundsMax;\n    vec4 mc2_CellPosition[MC2_MAX_CELLS];\n    vec4 mc2_CellForce[MC2_MAX_CELLS];\n};\n";
   private static final String SWAYED_MAIN = "\nvoid main() {\n    mc2_Position = %smc2_sway(Position + ChunkOffset, ChunkOffset, mc2_CameraBlockPos, mc2_CameraOffset,\n            mc2_GameTime, SwayCell, SwayWeights)%s - ChunkOffset;\n    mc2_terrainMain();\n%s}\n";
   private static final boolean SUB_LEVELS = true;
   private static final Pattern NORMAL_INPUT = Pattern.compile("\\bin\\s+vec3\\s+Normal\\s*;");
   private static final Pattern COLOUR_OUTPUT = Pattern.compile("\\bout\\s+vec4\\s+vertexColor\\s*;");
   private static final String[][] UNIFORMS = new String[][]{
      {"mc2_SwayIntensity", "float", "1"},
      {"mc2_CalmSway", "float", "1"},
      {"mc2_SwayEdge", "float", "4"},
      {"mc2_Weather", "float", "4"},
      {"mc2_CameraBlockPos", "int", "3"},
      {"mc2_CameraOffset", "float", "3"},
      {"mc2_GameTime", "float", "1"},
      {"ChunkOffset", "float", "3"},
      {"mc2_SubLevelTurn", "float", "4"},
      {"mc2_SubLevelShade", "float", "4"},
      {"mc2_SubLevelDown", "float", "3"},
      {"mc2_SubLevelWind", "float", "2"},
      {"mc2_SubLevelHang", "float", "3"}
   };
   private static final ShaderInstance[] SHADERS = new ShaderInstance[LAYERS.length];
   private static final boolean[] STALE = new boolean[]{true, true};

   private LegacyTerrainShader() {
   }

   static void invalidate() {
      Arrays.fill(STALE, true);
   }

   static ShaderInstance get(VertexFormat format, int interactionBinding, boolean solid) {
      int layer = solid ? 1 : 0;
      if (STALE[layer]) {
         STALE[layer] = false;
         if (SHADERS[layer] != null) {
            SHADERS[layer].close();
            SHADERS[layer] = null;
         }

         ShaderInstance shader = build(Minecraft.getInstance().getResourceManager(), format, layer);
         if (shader != null) {
            int index = GL31.glGetUniformBlockIndex(shader.getId(), "FoliageInteraction");
            if (index != -1) {
               GL31.glUniformBlockBinding(shader.getId(), index, interactionBinding);
            }
         }

         SHADERS[layer] = shader;
      }

      return SHADERS[layer];
   }

   private static ShaderInstance build(ResourceManager resources, VertexFormat format, int layer) {
      String name = NAMES[layer];

      try {
         Resource json = resources.getResourceOrThrow(vanilla("shaders/core/" + LAYERS[layer] + ".json"));
         JsonObject cutout = JsonParser.parseString(read(json)).getAsJsonObject();
         String vertex = splice(read(resources, source(cutout, "vertex", ".vsh")), readSway());
         if (vertex == null) {
            ModTemplate.LOGGER
               .warn(
                  "The {} vertex shader in use can't be read by the GPU foliage renderer; foliage near the player is drawn with the renderer's own shader, which may not match a resource pack's look",
                  LAYERS[layer]
               );
            return null;
         } else {
            String program = programJson(cutout, name);
            String fragment = read(resources, source(cutout, "fragment", ".fsh"));
            ResourceProvider provider = location -> {
               if (location.getNamespace().equals("minecraft")) {
                  String path = location.getPath();
                  if (path.equals("shaders/core/" + name + ".json")) {
                     return Optional.of(served(json, program));
                  }

                  if (path.equals("shaders/core/" + name + ".vsh")) {
                     return Optional.of(served(json, vertex));
                  }

                  if (path.equals("shaders/core/" + name + ".fsh")) {
                     return Optional.of(served(json, fragment));
                  }
               }

               return resources.getResource(location);
            };
            return new ShaderInstance(provider, name, format);
         }
      } catch (Exception e) {
         ModTemplate.LOGGER
            .warn(
               "The GPU foliage renderer couldn't build its shader from the {} shaders in use; foliage near the player is drawn with the renderer's own shader",
               LAYERS[layer],
               e
            );
         return null;
      }
   }

   private static ResourceLocation vanilla(String path) {
      return ResourceLocation.withDefaultNamespace(path);
   }

   private static Resource served(Resource like, String text) {
      byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
      return new Resource(like.source(), () -> new ByteArrayInputStream(bytes));
   }

   private static ResourceLocation source(JsonObject program, String which, String extension) {
      String name = program.get(which).getAsString();
      int colon = name.indexOf(58);
      return colon < 0
         ? ResourceLocation.withDefaultNamespace("shaders/core/" + name + extension)
         : ResourceLocation.fromNamespaceAndPath(name.substring(0, colon), "shaders/core/" + name.substring(colon + 1) + extension);
   }

   private static String read(ResourceManager resources, ResourceLocation file) throws IOException {
      return read(resources.getResourceOrThrow(file));
   }

   private static String read(Resource resource) throws IOException {
      try (Reader reader = resource.openAsReader()) {
         return IOUtils.toString(reader);
      }
   }

   private static String programJson(JsonObject cutout, String name) {
      JsonObject json = cutout.deepCopy();
      json.addProperty("vertex", name);
      json.addProperty("fragment", name);
      JsonArray uniforms = json.has("uniforms") ? json.getAsJsonArray("uniforms") : new JsonArray();

      for (String[] uniform : UNIFORMS) {
         boolean present = false;

         for (JsonElement existing : uniforms) {
            present |= uniform[0].equals(existing.getAsJsonObject().get("name").getAsString());
         }

         if (!present) {
            JsonObject added = new JsonObject();
            added.addProperty("name", uniform[0]);
            added.addProperty("type", uniform[1]);
            int count = Integer.parseInt(uniform[2]);
            added.addProperty("count", count);
            JsonArray values = new JsonArray();

            for (int i = 0; i < count; i++) {
               values.add(0.0);
            }

            added.add("values", values);
            uniforms.add(added);
         }
      }

      json.add("uniforms", uniforms);
      return json.toString();
   }

   static String splice(String cutout, String sway) {
      if (MAIN.matcher(cutout).find() && Pattern.compile("\\bChunkOffset\\b").matcher(cutout).find()) {
         String renamed = POSITION.matcher(MAIN.matcher(cutout).replaceFirst("void mc2_terrainMain()")).replaceAll("mc2_Position");
         Matcher input = RENAMED_INPUT.matcher(renamed);
         if (!input.find()) {
            return null;
         }

         boolean shaded = NORMAL_INPUT.matcher(cutout).find() && COLOUR_OUTPUT.matcher(cutout).find();
         String declarations = input.group(1)
            + "in vec3 Position;\nvec3 mc2_Position;\nin float SwayCell;\nin float SwayWeights;\nuniform float mc2_SwayIntensity;\nuniform float mc2_CalmSway;\nuniform vec4 mc2_SwayEdge;\nuniform vec4 mc2_Weather;\nuniform ivec3 mc2_CameraBlockPos;\nuniform vec3 mc2_CameraOffset;\nuniform float mc2_GameTime;\n#define MC2_MAX_CELLS 128\nlayout(std140) uniform FoliageInteraction {\n    int mc2_CellCount;\n    vec4 mc2_CellBoundsMin;\n    vec4 mc2_CellBoundsMax;\n    vec4 mc2_CellPosition[MC2_MAX_CELLS];\n    vec4 mc2_CellForce[MC2_MAX_CELLS];\n};\n"
            + SubLevelFoliageShader.withSway(sway, shaded)
            + "\n";
         return renamed.substring(0, input.start())
            + declarations
            + renamed.substring(input.end())
            + "\nvoid main() {\n    mc2_Position = %smc2_sway(Position + ChunkOffset, ChunkOffset, mc2_CameraBlockPos, mc2_CameraOffset,\n            mc2_GameTime, SwayCell, SwayWeights)%s - ChunkOffset;\n    mc2_terrainMain();\n%s}\n"
               .formatted("mc2_subLevelBend(", ", SwayCell, SwayWeights, mc2_GameTime)", shaded ? "    vertexColor.rgb *= mc2_subLevelShade(Normal);\n" : "");
      } else {
         return null;
      }
   }

   private static String readSway() throws IOException {
      String path = "/assets/mc2_interactivefoliage/shaders/include/sway.glsl";

      try (InputStream in = LegacyTerrainShader.class.getResourceAsStream(path)) {
         if (in == null) {
            throw new IOException("Missing " + path);
         } else {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
         }
      }
   }
}
