package com.euphoriapatches.euphoria_patcher.features.shader_settings;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.integration.iris.IrisReloadManager;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class UpdateShaderLoaderConfig {
   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[UpdateShaderLoaderConfig] " + message);
   }

   public static void updateShaderLoaderConfig(boolean styleUnbound, boolean styleReimagined) {
      debugLog("Starting updateShaderLoaderConfig - Unbound: " + styleUnbound + ", Reimagined: " + styleReimagined);
      Path shaderLoaderConfig = ShaderLoader.getShaderLoaderConfigPath();
      if (shaderLoaderConfig == null) {
         debugLog("No shader loader config found");
         EuphoriaPatcher.log(0, "No shader loader config found");
      } else {
         debugLog("Found shader loader config at: " + shaderLoaderConfig);
         String shaderLoaderName = shaderLoaderConfig.toString().contains("iris")
            ? "iris.properties"
            : (shaderLoaderConfig.toString().contains("oculus") ? "oculus.properties" : "OptiFine's optionsshaders.txt");
         debugLog("Identified shader loader: " + shaderLoaderName);
         File fileToBeModified = shaderLoaderConfig.toFile();
         StringBuilder oldContent = new StringBuilder();

         try {
            BufferedReader reader = new BufferedReader(new FileReader(fileToBeModified));

            label91: {
               try {
                  label107: {
                     debugLog("Reading shader loader config file");

                     String line;
                     while ((line = reader.readLine()) != null) {
                        oldContent.append(line).append(System.lineSeparator());
                     }

                     debugLog("Successfully read shader loader config file");
                     boolean hasPatchName = oldContent.toString().contains("EuphoriaPatches");
                     boolean hasPatchVersion = oldContent.toString().contains("_1.11.2");
                     debugLog("Config contains patch name: " + hasPatchName + ", contains patch version: " + hasPatchVersion);
                     if (!hasPatchName || hasPatchVersion) {
                        debugLog("No update needed for shader config");
                        break label91;
                     }

                     debugLog("Need to update shader config - found old version reference");
                     String newContent = setNewShaderLoaderSelectedPackName(oldContent, styleUnbound, styleReimagined);
                     debugLog("Generated new content for config file");

                     try {
                        FileWriter writer = new FileWriter(fileToBeModified);

                        try {
                           debugLog("Writing updated content to config file");
                           writer.write(newContent);
                           debugLog("Successfully wrote updated content");
                        } catch (Throwable var16) {
                           try {
                              writer.close();
                           } catch (Throwable var15) {
                              var16.addSuppressed(var15);
                           }

                           throw var16;
                        }

                        writer.close();
                     } catch (IOException e) {
                        debugLog("Error writing to config file: " + e.getMessage());
                        EuphoriaPatcher.log(3, 0, "Error writing to " + shaderLoaderName + " config file: " + e.getMessage());
                        break label107;
                     }

                     String oldPack = oldContent.toString().contains("shaderPack=")
                        ? oldContent.toString().split("shaderPack=")[1].split("\n")[0].trim()
                        : "unknown";
                     String newPack = newContent.contains("shaderPack=") ? newContent.split("shaderPack=")[1].split("\n")[0].trim() : "unknown";
                     debugLog("Updated shader pack reference from '" + oldPack + "' to '" + newPack + "'");
                     EuphoriaPatcher.log(0, "Successfully applied new version in " + shaderLoaderName + " config file!");
                     EuphoriaPatcher.log(0, oldPack + " -> " + newPack);
                     break label91;
                  }
               } catch (Throwable var18) {
                  try {
                     reader.close();
                  } catch (Throwable var14) {
                     var18.addSuppressed(var14);
                  }

                  throw var18;
               }

               reader.close();
               return;
            }

            reader.close();
         } catch (IOException e) {
            debugLog("Error accessing shader loader config file: " + e.getMessage());
            EuphoriaPatcher.log(3, 0, "Error reading or writing to " + shaderLoaderName + " config file: " + e.getMessage());
            return;
         }

         debugLog("Attempting to schedule shader reload");
         IrisReloadManager.findAndScheduleReload();
      }
   }

   private static String setNewShaderLoaderSelectedPackName(StringBuilder oldContent, boolean styleUnbound, boolean styleReimagined) {
      String style = styleUnbound ? "Unbound" : "Reimagined";
      if (styleUnbound && styleReimagined) {
         style = oldContent.toString().contains("EuphoriaPatches") && !oldContent.toString().contains("_1.11.2") && oldContent.toString().contains("Unbound")
            ? "Unbound"
            : "Reimagined";
      }

      String newName = "Complementary" + style + "_r5.10" + " + " + "EuphoriaPatches" + "_1.11.2";
      return oldContent.toString().replaceAll("shaderPack=.*", "shaderPack=" + newName);
   }
}
