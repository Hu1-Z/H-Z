package com.macatmovie.livingwind.client.compat;

public final class InteractiveFoliageShaderPatch {
   public static final InteractiveFoliageShaderPatch.Names SWAY = new InteractiveFoliageShaderPatch.Names(
      "MC2_WIND_DIRECTION", "mc2_Weather", "MC2_SWAY_SCALE", "gameTime", "MC2_GUST_SPEED", "mc2_wind(world, phase, gameTime, reach, shake)"
   );
   public static final InteractiveFoliageShaderPatch.Names LEGACY = new InteractiveFoliageShaderPatch.Names(
      "WIND_DIRECTION", "Weather", "SWAY_SCALE", "GameTime", "GUST_SPEED", "wind(world, phase, reach, shake)"
   );
   public static final float ANGLE_OFFSET = 10.0F;
   public static final float SHAKE_START_LEAN = 0.4F;
   public static final float SHAKE_FULL_LEAN = 0.8F;
   public static final int GUST_SECTORS = 16;
   private static final String FADE_BLOCKS = "4.0";

   private InteractiveFoliageShaderPatch() {
   }

   public static String patch(String source, InteractiveFoliageShaderPatch.Names names) {
      String w = names.weather() + ".w";
      String constant = "const vec2 " + names.direction() + " = vec2(-1.0, 0.0);";
      String sublevelMacro = "#define WIND_DIRECTION (mc2_SubLevelDown == vec3(0.0) ? vec2(-1.0, 0.0) : mc2_SubLevelWind)";
      boolean sublevel = names == LEGACY && source.contains(sublevelMacro);
      String directionTarget = sublevel ? sublevelMacro : constant;
      String fade = names.weather() + ".z - " + w;
      String gustOriginal = "0.5 + 0.5 * sin(along * " + names.scale() + " + " + names.time() + " * " + names.gustSpeed() + ")";
      String gustLine = "float gust = " + gustOriginal + ";";
      if (count(source, directionTarget) == 1 && count(source, fade) == 1 && count(source, gustLine) == 1 && count(source, names.windCall()) == 1) {
         String encoded = sublevel ? "(" + w + " < 0.0 && mc2_SubLevelDown == vec3(0.0))" : w + " < 0.0";
         String fadeEncoded = w + " < 0.0";
         String angle = "(-" + w + " - 10.0)";
         String define = "#define " + names.direction() + " (" + encoded + " ? vec2(cos" + angle + ", sin" + angle + ") : vec2(-1.0, 0.0))";
         if (sublevel) {
            define = "#define WIND_DIRECTION (mc2_SubLevelDown == vec3(0.0) ? ("
               + encoded
               + " ? vec2(cos"
               + angle
               + ", sin"
               + angle
               + ") : vec2(-1.0, 0.0)) : mc2_SubLevelWind)";
         }

         String fadeWithSentinel = names.weather() + ".z - (" + fadeEncoded + " ? 4.0 : " + w + ")";
         String sectorWidth = Float.toString((float) (Math.PI / 8));
         String crossfade = "float livingwind_sector = "
            + angle
            + " / "
            + sectorWidth
            + ";\n    float livingwind_base = floor(livingwind_sector);\n    float livingwind_blend = livingwind_sector - livingwind_base;\n    vec2 livingwind_axisA = vec2(cos(livingwind_base * "
            + sectorWidth
            + "), sin(livingwind_base * "
            + sectorWidth
            + "));\n    vec2 livingwind_axisB = vec2(cos((livingwind_base + 1.0) * "
            + sectorWidth
            + "), sin((livingwind_base + 1.0) * "
            + sectorWidth
            + "));\n    float gust = "
            + encoded
            + "\n            ? mix("
            + gustAlong("livingwind_axisA", names)
            + ",\n                  "
            + gustAlong("livingwind_axisB", names)
            + ", livingwind_blend)\n            : "
            + gustOriginal
            + ";";
         String shakeRamp = "(" + encoded + " ? smoothstep(0.4, 0.8, " + names.weather() + ".x) : 1.0)";
         String windCallRamped = names.windCall().replace("shake)", "shake * " + shakeRamp + ")");
         return source.replace(names.windCall(), windCallRamped).replace(gustLine, crossfade).replace(fade, fadeWithSentinel).replace(directionTarget, define);
      } else {
         return null;
      }
   }

   private static String gustAlong(String axis, InteractiveFoliageShaderPatch.Names names) {
      return "0.5 + 0.5 * sin(-dot(world.xz, " + axis + ") * " + names.scale() + " + " + names.time() + " * " + names.gustSpeed() + ")";
   }

   public static float encodeAngle(double travelX, double travelZ) {
      return -((float)Math.atan2(travelZ, travelX) + 10.0F);
   }

   private static int count(String text, String target) {
      int count = 0;

      for (int at = text.indexOf(target); at >= 0; at = text.indexOf(target, at + target.length())) {
         count++;
      }

      return count;
   }

   public record Names(String direction, String weather, String scale, String time, String gustSpeed, String windCall) {
   }
}
