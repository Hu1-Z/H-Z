package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

final class SubLevelFoliageShader {
   private static final String WIND_DIRECTION = "const vec2 MC2_WIND_DIRECTION = vec2(-1.0, 0.0);";
   private static final String WIND_DIRECTION_NAME = "MC2_WIND_DIRECTION";
   private static final String SWAY_MOVE = "pos.xz += offset + push;";
   private static final String LEVEL_MOVE = "pos.xz += mc2_subLevelLevel(offset) + push;";
   private static final String SHADE_BEGIN = "#ifdef MC2_SUB_LEVEL_SHADE\n";
   private static final String SHADE_END = "#endif\n";
   static final String BEND_OPEN = "mc2_subLevelBend(";
   static final String BEND_CLOSE = ", SwayCell, SwayWeights, mc2_GameTime)";
   private static final String DECLARED_AHEAD = "vec2 mc2_subLevelWindDirection();\nvec2 mc2_subLevelLevel(vec2 offset);\n";

   private SubLevelFoliageShader() {
   }

   static String withSway(String sway, boolean shaded) {
      String unixSway = sway.replace("\r\n", "\n");
      if (unixSway.contains("const vec2 MC2_WIND_DIRECTION = vec2(-1.0, 0.0);")) {
         unixSway = unixSway.replace("const vec2 MC2_WIND_DIRECTION = vec2(-1.0, 0.0);", "").replace("MC2_WIND_DIRECTION", "mc2_subLevelWindDirection()");
      }

      unixSway = unixSway.replace("pos.xz += offset + push;", "pos.xz += mc2_subLevelLevel(offset) + push;");
      String source = read();
      int from = source.indexOf("#ifdef MC2_SUB_LEVEL_SHADE\n");
      int to = source.indexOf("#endif\n", Math.max(from, 0));
      if (from >= 0 && to >= 0) {
         source = source.substring(0, from)
            + (shaded ? source.substring(from + "#ifdef MC2_SUB_LEVEL_SHADE\n".length(), to) : "")
            + source.substring(to + "#endif\n".length());
      }

      return "vec2 mc2_subLevelWindDirection();\nvec2 mc2_subLevelLevel(vec2 offset);\n" + unixSway + "\n" + source;
   }

   private static String read() {
      String path = "/assets/mc2_interactivefoliage/shaders/include/sublevel.glsl";

      try (InputStream in = SubLevelFoliageShader.class.getResourceAsStream(path)) {
         if (in == null) {
            throw new IOException("Missing " + path);
         } else {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
         }
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }
   }
}
