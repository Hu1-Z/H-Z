package net.karto.mc2.mc2_interactivefoliage.gpu;

final class VulkanFoliageShader {
   static final int CELL_MATRICES = 32;
   static final String[][] SWAY_FIELDS = new String[][]{
      {"vec4", "mc2_RegionOffset"},
      {"vec4", "mc2_CameraBlock"},
      {"vec4", "mc2_CameraOffset"},
      {"vec4", "mc2_SwayEdge"},
      {"vec4", "mc2_Weather"},
      {"float", "mc2_GameTime"},
      {"float", "mc2_SwayIntensity"},
      {"float", "mc2_CalmSway"}
   };
   static final String[][] VERTEX_FIELDS = withMatrix();
   static final String[][] FRAGMENT_FIELDS = new String[][]{{"vec4", "FogColor"}, {"float", "FogStart"}, {"float", "FogEnd"}, {"float", "mc2_AlphaCutout"}};
   static final int VERTEX_BINDING = 0;
   static final int CELLS_BINDING = 1;
   static final int FRAGMENT_BINDING = 2;
   static final int TEXTURE_BINDING = 3;
   static final int LIGHTMAP_BINDING = 4;
   static final String SWAYED = "mc2_sway(Position + mc2_RegionOffset.xyz, mc2_RegionOffset.xyz, ivec3(mc2_CameraBlock.xyz), mc2_CameraOffset.xyz, mc2_GameTime, SwayCell, SwayWeights)";

   private VulkanFoliageShader() {
   }

   private static String[][] withMatrix() {
      String[][] fields = new String[SWAY_FIELDS.length + 1][];
      fields[0] = new String[]{"mat4", "MVP"};
      System.arraycopy(SWAY_FIELDS, 0, fields, 1, SWAY_FIELDS.length);
      return fields;
   }

   static String[][] cellFields() {
      String[][] fields = new String[67][];
      fields[0] = new String[]{"int", "mc2_CellCount"};
      fields[1] = new String[]{"vec4", "mc2_CellBoundsMin"};
      fields[2] = new String[]{"vec4", "mc2_CellBoundsMax"};

      for (int i = 0; i < 32; i++) {
         fields[3 + i] = new String[]{"mat4", "mc2_CellPosition" + i};
         fields[35 + i] = new String[]{"mat4", "mc2_CellForce" + i};
      }

      return fields;
   }

   static String swayDeclarations(String sway, String blockName, String[][] fields, int binding, int cellsBinding) {
      StringBuilder source = new StringBuilder();
      block(source, binding, blockName, fields);
      block(source, cellsBinding, "FoliageInteraction", cellFields());
      source.append("#define MC2_MAX_CELLS ").append(128).append('\n');
      source.append("#define MC2_NO_UNIFORM_ARRAYS\n\n");
      cells(source, "mc2_cellPosition", "mc2_CellPosition");
      cells(source, "mc2_cellForce", "mc2_CellForce");
      source.append(sway.replace("\r\n", "\n")).append('\n');
      return source.toString();
   }

   static String vertex(String sway, int swayLocation) {
      StringBuilder source = new StringBuilder("#version 450\n\n#include \"light.glsl\"\n#include \"fog.glsl\"\n\n");
      source.append("layout(binding = ").append(4).append(") uniform sampler2D Sampler2;\n\n");
      source.append(
         "layout(location = 0) in vec3 Position;\nlayout(location = 1) in vec4 Color;\nlayout(location = 2) in vec2 UV0;\nlayout(location = 3) in ivec2 UV2;\n"
      );
      source.append("layout(location = ").append(swayLocation).append(") in float SwayCell;\n");
      source.append("layout(location = ").append(swayLocation + 1).append(") in float SwayWeights;\n\n");
      source.append(swayDeclarations(sway, "MC2Foliage", VERTEX_FIELDS, 0, 1));
      source.append(
         "\nlayout(location = 0) out vec4 vertexColor;\nlayout(location = 1) out vec2 texCoord0;\nlayout(location = 2) out float vertexDistance;\n\nvoid main() {\n"
      );
      source.append("    vec3 pos = ")
         .append(
            "mc2_sway(Position + mc2_RegionOffset.xyz, mc2_RegionOffset.xyz, ivec3(mc2_CameraBlock.xyz), mc2_CameraOffset.xyz, mc2_GameTime, SwayCell, SwayWeights)"
         )
         .append(";\n");
      source.append(
         "    gl_Position = MVP * vec4(pos, 1.0);\n\n    vertexDistance = fog_distance(pos, 0);\n    // The light is the low eight bits of each number: under Beryl a block's id is written above it.\n    vertexColor = Color * sample_lightmap(Sampler2, UV2 & 255);\n    texCoord0 = UV0;\n}\n"
      );
      return source.toString();
   }

   static String fragment() {
      StringBuilder source = new StringBuilder("#version 450\n\n#include \"fog.glsl\"\n\n");
      source.append("layout(binding = ").append(3).append(") uniform sampler2D Sampler0;\n\n");
      block(source, 2, "MC2FoliageFog", FRAGMENT_FIELDS);
      source.append(
         "layout(location = 0) in vec4 vertexColor;\nlayout(location = 1) in vec2 texCoord0;\nlayout(location = 2) in float vertexDistance;\n\nlayout(location = 0) out vec4 fragColor;\n\nvoid main() {\n    vec4 color = texture(Sampler0, texCoord0) * vertexColor;\n    if (color.a < mc2_AlphaCutout) {\n        discard;\n    }\n    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);\n}\n"
      );
      return source.toString();
   }

   private static void block(StringBuilder source, int binding, String name, String[][] fields) {
      source.append("layout(binding = ").append(binding).append(") uniform ").append(name).append(" {\n");

      for (String[] field : fields) {
         source.append("    ").append(field[0]).append(' ').append(field[1]).append(";\n");
      }

      source.append("};\n\n");
   }

   private static void cells(StringBuilder source, String function, String field) {
      source.append("vec4 ").append(function).append("(int i) {\n    int column = i & 3;\n    switch (i >> 2) {\n");

      for (int i = 0; i < 32; i++) {
         source.append("        case ").append(i).append(": return ").append(field).append(i).append("[column];\n");
      }

      source.append("    }\n    return vec4(0.0);\n}\n\n");
   }
}
