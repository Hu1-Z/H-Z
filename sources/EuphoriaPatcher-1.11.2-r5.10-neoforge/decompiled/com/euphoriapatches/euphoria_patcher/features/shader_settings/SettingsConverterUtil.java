package com.euphoriapatches.euphoria_patcher.features.shader_settings;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

public class SettingsConverterUtil {
   private SettingsConverterUtil() {
   }

   public static boolean shouldConvertSettings(Path shaderPath) {
      if (shaderPath == null) {
         return false;
      } else {
         EuphoriaPatcher patcher = EuphoriaPatcher.getInstance();
         ShaderDetector detector = patcher != null ? patcher.getShaderDetector() : null;
         if (detector != null && detector.isEuphoriaPatchesShader(shaderPath)) {
            String shaderVersion = detector.getEuphoriaPatchesVersionFromShader(shaderPath);
            return shaderVersion == null ? false : VersionComparator.isNewerOrEqual(shaderVersion, "_1.11.2".replace("_", ""));
         } else {
            return false;
         }
      }
   }

   public static boolean shouldNotConvertCurrentShaderSettings() {
      return !shouldConvertSettings(ShaderLoader.getCurrentShaderpackPath());
   }

   public static InputStream convertToInputStreamAndUpdateSettings(List<String> lines) {
      List<String> convertedLines = ShaderSettingsConverter.convertLines(lines);
      String content = String.join("\n", convertedLines);
      return new ByteArrayInputStream(content.getBytes(StandardCharsets.ISO_8859_1));
   }
}
