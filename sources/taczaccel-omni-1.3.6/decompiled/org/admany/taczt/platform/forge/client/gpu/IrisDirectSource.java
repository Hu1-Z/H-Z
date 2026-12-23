package org.admany.taczt.platform.forge.client.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.ShaderInstance;
import org.admany.taczt.platform.forge.TacztForge;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public final class IrisDirectSource {
   private IrisDirectSource() {
   }

   public static boolean enabled() {
      return GpuRenderPolicy.shaderDirectEnabled(System.getProperty("taczt.render.irisDirect"))
         && !"false".equalsIgnoreCase(System.getProperty("taczt.render.shaderGpu"));
   }

   static boolean supportedPack(String pack) {
      return "ComplementaryReimagined_r5.5.1.zip".equals(pack) || "ComplementaryUnbound_r5.1.1.zip".equals(pack);
   }

   public static void initialize(ShaderInstance shader) {
      if (enabled()) {
         int program = shader.m_108943_();
         int source = GL20.glGetUniformLocation(program, "taczt_Source");
         int palette = GL20.glGetUniformLocation(program, "taczt_Palette");
         if (source >= 0 && palette >= 0) {
            IrisTextureUnits.Pair units = IrisTextureUnits.forProgram(program);
            if (units != null) {
               int previous = GL11.glGetInteger(35725);
               GlStateManager._glUseProgram(program);

               try {
                  GL20.glUniform1i(source, units.source());
                  GL20.glUniform1i(palette, units.palette());
               } finally {
                  GlStateManager._glUseProgram(previous);
               }
            }
         }
      }
   }

   public static String patch(String source) {
      if (source != null && Boolean.getBoolean("taczt.iris.dumpSources")) {
         try {
            Path folder = Path.of("logs", "taczt-iris-sources");
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(Integer.toUnsignedString(source.hashCode(), 16) + ".vsh"), source);
         } catch (IOException failure) {
            TacztForge.logBenchmark("IRIS_SOURCE_DUMP_FAILED " + failure);
         }
      }

      return !enabled() ? source : transform(source);
   }

   public static String transform(String source) {
      if (source != null && !source.contains("taczt_DirectEnabled")) {
         Matcher version = Pattern.compile("#version\\s+(\\d+)").matcher(source);
         if (version.find() && Integer.parseInt(version.group(1)) >= 330) {
            int glslVersion = Integer.parseInt(version.group(1));
            Map<String, String> attributes = new LinkedHashMap<>();
            attributes.put("iris_Position", "vec3");
            attributes.put("iris_Color", "vec4");
            attributes.put("iris_Normal", "vec3");
            attributes.put("iris_UV0", "vec2");
            attributes.put("iris_UV1", "ivec2");
            attributes.put("iris_UV2", "ivec2");
            attributes.put("iris_Entity", "ivec3");

            for (Entry<String, String> entry : attributes.entrySet()) {
               if (!declaration(entry.getValue(), entry.getKey()).matcher(source).find()) {
                  return source;
               }
            }

            for (String optional : new String[]{"mc_midTexCoord", "at_tangent"}) {
               if (declaration("vec4", optional).matcher(source).find()) {
                  attributes.put(optional, "vec4");
               } else if (Pattern.compile("\\b" + optional + "\\b").matcher(source).find()) {
                  return source;
               }
            }

            Matcher main = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(?:void\\s*)?\\)").matcher(source);
            if (!main.find()) {
               return source;
            }

            String patched = main.replaceFirst("void taczt_pack_main()");
            StringBuilder initialize = new StringBuilder();

            for (Entry<String, String> entry : attributes.entrySet()) {
               String value = "taczt_value_" + entry.getKey();
               patched = patched.replaceAll("\\b" + entry.getKey() + "\\b", value);
               patched = declaration(entry.getValue(), value)
                  .matcher(patched)
                  .replaceFirst("in " + entry.getValue() + " " + entry.getKey() + ";\n" + entry.getValue() + " " + value + ";");
               initialize.append(value).append(" = ").append(entry.getKey()).append(";\n");
            }

            try (InputStream stream = IrisDirectSource.class.getResourceAsStream("/assets/taczaccelerated/shaders/iris_direct.glsl")) {
               if (stream == null) {
                  return source;
               }

               String code = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
               if (glslVersion < 400) {
                  code = code.replaceAll("\\bprecise\\s+", "");
               }

               String optional = (attributes.containsKey("mc_midTexCoord") ? "mc_midTexCoord = vec4(mid, 0.0, 1.0);\n" : "")
                  + (attributes.containsKey("at_tangent") ? "at_tangent = vec4(ivec4(clamp(vec4(t, handed), -1.0, 1.0) * 127.0)) / 127.0;\n" : "");
               code = code.replace("TACZT_OPTIONAL", optional);

               for (String name : attributes.keySet()) {
                  code = code.replaceAll("\\b" + name + "\\b", "taczt_value_" + name);
               }

               return patched + "\n" + code.replace("TACZT_INITIALIZE", initialize);
            } catch (IOException failure) {
               return source;
            }
         } else {
            return source;
         }
      } else {
         return source;
      }
   }

   private static Pattern declaration(String type, String name) {
      return Pattern.compile("(?m)^\\s*in\\s+" + type + "\\s+" + name + "\\s*;");
   }
}
