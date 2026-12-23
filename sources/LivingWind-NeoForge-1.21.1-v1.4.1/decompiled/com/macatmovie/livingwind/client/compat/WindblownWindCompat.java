package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;

public final class WindblownWindCompat {
   private static volatile boolean aquaticShaderSeparated;
   private static boolean warnedShader;

   private WindblownWindCompat() {
   }

   public static void adjustFrame(float[] frame, ByteBuffer buffer, Vec3 camera) {
      if (aquaticShaderSeparated
         && frame != null
         && frame.length >= 12
         && buffer != null
         && camera != null
         && frame[2] == 4321.5F
         && ClientWindState.hasServerState()
         && (Boolean)ClientWindConfig.WINDBLOWN_WIND_COMPAT.get()) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            float strength = ClientWindState.strengthAt(camera.x, camera.y, camera.z);
            strength *= frame[3] * ((Double)ClientWindConfig.WINDBLOWN_WIND_MULTIPLIER.get()).floatValue();
            if (Float.isFinite(strength)) {
               strength = Math.max(0.0F, Math.min(3.5F, strength));
               float originalWaterAngle = (float)Math.atan2(frame[9], frame[8]);
               float waterMarker = 10.0F + originalWaterAngle;
               float angle = ClientWindState.directionDegrees();
               float x = WindMath.windX(1.0F, angle);
               float z = WindMath.windZ(1.0F, angle);
               frame[1] = strength;
               frame[7] = waterMarker;
               frame[8] = x;
               frame[9] = z;
               buffer.putFloat(4, strength);
               buffer.putFloat(28, waterMarker);
               buffer.putFloat(32, x);
               buffer.putFloat(36, z);
            }
         }
      }
   }

   public static String patchAquaticShader(String source) {
      if (source == null) {
         return null;
      }

      if (source.contains("windblownWaterDir")) {
         aquaticShaderSeparated = true;
         return source;
      }

      String begin = "if (kind > 2.5) {";
      String line = "vec2 xz = (dir * sway.x + side * sway.y)";
      if (source.contains(begin) && source.contains(line) && source.contains("vec2 dir = WindblownWind.xy;")) {
         String waterVector = "vec2 windblownWaterDir = dir;\n        vec2 windblownWaterSide = side;\n        if (WindblownCamera.w > 8.0) {\n            float windblownWaterAngle = WindblownCamera.w - 10.0;\n            windblownWaterDir = vec2(cos(windblownWaterAngle), sin(windblownWaterAngle));\n            windblownWaterSide = vec2(-windblownWaterDir.y, windblownWaterDir.x);\n        }\n";
         String patched = source.replace(begin, begin + "\n        " + waterVector);
         patched = patched.replace(line, "vec2 xz = (windblownWaterDir * sway.x + windblownWaterSide * sway.y)");
         aquaticShaderSeparated = true;
         return patched;
      }

      aquaticShaderSeparated = false;
      if (!warnedShader) {
         warnedShader = true;
         LoggerFactory.getLogger("Living Wind / Windblown")
            .warn("Unknown Windblown water shader; disabled Living Wind foliage override to keep aquatic plants unaffected.");
      }

      return source;
   }
}
