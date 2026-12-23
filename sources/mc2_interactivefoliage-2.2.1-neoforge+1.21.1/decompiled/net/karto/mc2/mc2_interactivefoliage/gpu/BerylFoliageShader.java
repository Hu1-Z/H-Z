package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class BerylFoliageShader {
   static final int REGION_BINDING = 2;
   static final int REGION_SIZE = 160;
   static final int GLOBALS_SIZE = 56;
   private static final int FOLIAGE_MATERIAL = 13;
   static final int LIGHT_BITS = 8;
   private static final int LIGHT_MASK = 255;
   private static final String INPUTS = "layout(location = %d) in float SwayCell;\nlayout(location = %d) in float SwayWeights;\n";
   private static final String NO_NORMAL = "const vec3 Normal = vec3(0.0);\n";
   private static final String UNIFORMS = "\n// The mod's: where the region is, what the sway goes by, and sway.glsl.\nlayout(binding = %d) uniform MC2Region {\n    mat4 mc2_RegionView;\n    vec4 mc2_RegionColor;\n    vec3 mc2_RegionOffset;\n    mat4 mc2_RegionTexture;\n};\n\nlayout(binding = %d) uniform MC2Globals {\n    ivec3 mc2_CameraBlockPos;\n    vec3 mc2_CameraOffset;\n    vec2 mc2_ScreenSize;\n    float mc2_GlintAlpha;\n    float mc2_GameTime;\n    int mc2_MenuBlurRadius;\n    int mc2_UseRgss;\n};\n\nlayout(binding = %d) uniform FoliageSway {\n    float mc2_SwayIntensity;\n    float mc2_CalmSway;\n    vec4 mc2_SwayEdge;\n    vec4 mc2_Weather;\n};\n\n#define MC2_MAX_CELLS 128\nlayout(binding = %d) uniform FoliageInteraction {\n    int mc2_CellCount;\n    vec4 mc2_CellBoundsMin;\n    vec4 mc2_CellBoundsMax;\n    vec4 mc2_CellPosition[MC2_MAX_CELLS];\n    vec4 mc2_CellForce[MC2_MAX_CELLS];\n};\n\n";
   private static final String POSITION = "vec4 position = vec4(mc2_sway(Position + mc2_RegionOffset, mc2_RegionOffset, mc2_CameraBlockPos, mc2_CameraOffset, mc2_GameTime, SwayCell, SwayWeights), 1.0);";

   private BerylFoliageShader() {
   }

   static String vertex(String terrain, String sway, int firstFreeBinding, int normalLocation, int swayLocation) {
      return copy(
         terrain,
         declarations(sway, firstFreeBinding),
         "vec4 position = vec4(mc2_sway(Position + mc2_RegionOffset, mc2_RegionOffset, mc2_CameraBlockPos, mc2_CameraOffset, mc2_GameTime, SwayCell, SwayWeights), 1.0);",
         normalLocation,
         swayLocation,
         true
      );
   }

   static String shadowVertex(String shadow, String sway, int firstFreeBinding, int normalLocation, int swayLocation) {
      return copy(
         shadow,
         declarations(sway, firstFreeBinding),
         "vec4 position = vec4(mc2_sway(Position + mc2_RegionOffset, mc2_RegionOffset, mc2_CameraBlockPos, mc2_CameraOffset, mc2_GameTime, SwayCell, SwayWeights), 1.0);",
         normalLocation,
         swayLocation,
         false
      );
   }

   static String legacyVertex(String beryls, String swayDeclarations, String swayed, int normalLocation, int swayLocation, boolean lit) {
      return copy(beryls, "\n" + swayDeclarations, "vec4 position = vec4(" + swayed + ", 1.0);", normalLocation, swayLocation, lit);
   }

   private static String declarations(String sway, int firstFreeBinding) {
      return "\n// The mod's: where the region is, what the sway goes by, and sway.glsl.\nlayout(binding = %d) uniform MC2Region {\n    mat4 mc2_RegionView;\n    vec4 mc2_RegionColor;\n    vec3 mc2_RegionOffset;\n    mat4 mc2_RegionTexture;\n};\n\nlayout(binding = %d) uniform MC2Globals {\n    ivec3 mc2_CameraBlockPos;\n    vec3 mc2_CameraOffset;\n    vec2 mc2_ScreenSize;\n    float mc2_GlintAlpha;\n    float mc2_GameTime;\n    int mc2_MenuBlurRadius;\n    int mc2_UseRgss;\n};\n\nlayout(binding = %d) uniform FoliageSway {\n    float mc2_SwayIntensity;\n    float mc2_CalmSway;\n    vec4 mc2_SwayEdge;\n    vec4 mc2_Weather;\n};\n\n#define MC2_MAX_CELLS 128\nlayout(binding = %d) uniform FoliageInteraction {\n    int mc2_CellCount;\n    vec4 mc2_CellBoundsMin;\n    vec4 mc2_CellBoundsMax;\n    vec4 mc2_CellPosition[MC2_MAX_CELLS];\n    vec4 mc2_CellForce[MC2_MAX_CELLS];\n};\n\n"
            .formatted(2, firstFreeBinding, firstFreeBinding + 1, firstFreeBinding + 2)
         + sway.replace("\r\n", "\n");
   }

   private static String copy(String terrain, String declarations, String position, int normalLocation, int swayLocation, boolean lit) {
      String inputs = "layout(location = %d) in float SwayCell;\nlayout(location = %d) in float SwayWeights;\n".formatted(swayLocation, swayLocation + 1);
      String normal = normalLocation < 0 ? "const vec3 Normal = vec3(0.0);\n" : "layout(location = " + normalLocation + ") in vec3 Normal;\n";
      String material = normalLocation < 0 ? "getMaterial(13)" : "getMaterial(mc2_UV2.x >> 8)";
      String source = terrain.replace("\r\n", "\n");
      String[][] changes = new String[][]{
         {"(?m)^#define COMPRESSED_VERTEX[ \\t]*\\n", ""},
         {"(?s)(?://)?layout\\s*\\(binding = 2\\) uniform UBO2 \\{.*?\\};\\n", "", "optional"},
         {"(?s)layout\\s*\\(push_constant\\) uniform pushConstant \\{.*?\\};\\n", ""},
         {"(?s)vec3 getVertexPosition\\(\\) \\{.*?\\n\\}\\n", ""},
         {"(?m)^layout\\s*\\(location = 5\\) in int BlockId;\\n", Matcher.quoteReplacement(inputs)},
         {"(?m)^layout\\s*\\(location = 4\\) in vec3 Normal;\\n", Matcher.quoteReplacement(normal)},
         {"(?m)^layout\\s*\\(location = 3\\) in ivec2 UV2;\\n", "layout(location = 3) in ivec2 mc2_UV2;\n"},
         lit ? new String[]{"getMaterial\\(BlockId\\)", Matcher.quoteReplacement(material)} : null,
         {"(?m)^\\s*const vec4 Color = unpackUnorm4x8\\(PackedColor\\);\\n", ""},
         {"(?m)^\\s*const uint uv = Position\\.a;\\n", ""},
         {"(?m)^\\s*const ivec2 UV2 = ivec2\\(bitfieldExtract\\(uv, 0, 8\\), bitfieldExtract\\(uv, 8, 8\\)\\);\\n", "    const ivec2 UV2 = mc2_UV2 & 255;\n"},
         {"texCoord0 = UV0 \\* UV_INV;", "texCoord0 = UV0;"},
         {"vec4 position = vec4\\(getVertexPosition\\(\\), 1\\.0\\);", Matcher.quoteReplacement(position)},
         {"(?m)^void main\\(\\) \\{", Matcher.quoteReplacement(declarations + "\nvoid main() {")}
      };

      for (String[] change : changes) {
         if (change != null) {
            Matcher matcher = Pattern.compile(change[0]).matcher(source);
            int found = 0;

            while (matcher.find()) {
               found++;
            }

            if (found != 0 || change.length <= 2) {
               if (found != 1) {
                  return null;
               }

               source = matcher.replaceFirst(change[1]);
            }
         }
      }

      return source;
   }
}
