package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;

final class PolytoneColoredLight {
   private static final String PATCHER = "net.mehvahdjukaar.polytone.content.shaders.light.LightShaderPatcher";
   static final String TINTED_READ = "_polyColoredLightmap";
   private static final MethodHandle PATCH_SODIUM = find("patchSodiumChunkShader");
   private static boolean failed;
   private static final Pattern VERSION = Pattern.compile("^\\s*#version[^\\n]*\\n", 8);
   private static final Pattern GLOBALS = Pattern.compile("layout\\s*\\(\\s*std140\\s*\\)\\s*uniform\\s+Globals\\s*\\{([^}]*)\\}\\s*;");
   private static final Pattern MEMBER = Pattern.compile("\\b\\w+\\s+(\\w+)\\s*;");

   private PolytoneColoredLight() {
   }

   private static MethodHandle find(String name) {
      if (!ModTemplate.xplat().isModLoaded("polytone")) {
         return null;
      }

      try {
         Class<?> patcher = Class.forName(
            "net.mehvahdjukaar.polytone.content.shaders.light.LightShaderPatcher", false, PolytoneColoredLight.class.getClassLoader()
         );
         return MethodHandles.publicLookup().findStatic(patcher, name, MethodType.methodType(String.class, String.class));
      } catch (ReflectiveOperationException | LinkageError e) {
         return null;
      }
   }

   static String tintSodiumVertex(String vertex, String terrainVertex, String globalsBlock) {
      if (PATCH_SODIUM != null && !failed && vertex != null && terrainVertex != null && terrainVertex.contains("_polyColoredLightmap")) {
         try {
            return shareGlobals(vertex, (String)PATCH_SODIUM.invokeExact((String)vertex), globalsBlock);
         } catch (Throwable e) {
            failed = true;
            ModTemplate.LOGGER
               .warn("Polytone's coloured lights could not be added to the GPU foliage's shaders; the foliage near the player keeps the game's light", e);
            return vertex;
         }
      } else {
         return vertex;
      }
   }

   private static String shareGlobals(String original, String tinted, String globalsBlock) {
      Matcher version = VERSION.matcher(original);
      if (!version.find()) {
         return tinted;
      }

      int afterVersion = version.end();
      String following = original.substring(afterVersion, Math.min(original.length(), afterVersion + 400));
      int copyStarts = tinted.indexOf(following, afterVersion);
      int ownBlock = copyStarts < 0 ? -1 : tinted.indexOf(globalsBlock, copyStarts);
      if (ownBlock < 0) {
         return tinted;
      }

      String polytone = tinted.substring(afterVersion, copyStarts);
      Matcher block = GLOBALS.matcher(polytone);
      if (!block.find()) {
         return tinted;
      }

      StringBuilder renames = new StringBuilder();
      Matcher member = MEMBER.matcher(block.group(1));

      while (member.find()) {
         String name = member.group(1);
         if (!globalsBlock.contains(" mc2_" + name + ";")) {
            return tinted;
         }

         renames.append("#define ").append(name).append(" mc2_").append(name).append('\n');
      }

      String rest = tinted.substring(copyStarts);
      int inRest = ownBlock - copyStarts;
      return tinted.substring(0, afterVersion)
         + globalsBlock
         + renames
         + polytone.substring(0, block.start())
         + polytone.substring(block.end())
         + "\n"
         + rest.substring(0, inRest)
         + rest.substring(inRest + globalsBlock.length());
   }
}
