package com.euphoriapatches.euphoria_patcher.features.steganography;

import com.euphoriapatches.euphoria_patcher.config.ConfigHandler;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class NativeImageEmbedHelper {
   private static final Set<Object> MARKED_SCREENSHOTS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
   private static final Set<Object> EMBEDDED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

   private NativeImageEmbedHelper() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[NativeImageEmbedHelper] " + message);
   }

   public static void markAsScreenshot(Object nativeImage) {
      if (nativeImage != null) {
         MARKED_SCREENSHOTS.add(nativeImage);
      }
   }

   public static void embed(Object nativeImage, Path path) {
      embed(nativeImage, path.toFile());
   }

   public static void createDebugScreenshot(Object nativeImage, Path path) {
      createDebugScreenshot(nativeImage, path.toFile());
   }

   public static boolean isNotScreenshotFile(Object nativeImage, File file) {
      if (nativeImage != null && MARKED_SCREENSHOTS.contains(nativeImage)) {
         debugLog("Marked NativeImage is a screenshot: " + file.getAbsolutePath());
         return false;
      }

      debugLog("NativeImage is not marked as a screenshot: " + (file != null ? file.getAbsolutePath() : "null"));
      if (file == null) {
         return true;
      }

      File parent = file.getParentFile();
      return parent == null ? true : !"screenshots".equalsIgnoreCase(parent.getName());
   }

   public static void embed(Object nativeImage, File file) {
      if (!isNotScreenshotFile(nativeImage, file)) {
         if (EMBEDDED.add(nativeImage)) {
            if ("disabled".equals(ConfigHandler.doEmbedShaderSettingsInScreenshots)) {
               debugLog("Screenshot settings embedding is disabled in config, skipping embed");
            } else {
               try {
                  Class<?> clazz = nativeImage.getClass();
                  String[] getterNames;
                  String[] setterNames;
                  String[] widthNames;
                  String[] heightNames;
                  if (ModLoaderSpecifics.isInstance("Forge")) {
                     getterNames = new String[]{"m_84985_"};
                     setterNames = new String[]{"m_84988_"};
                     widthNames = new String[]{"m_84982_"};
                     heightNames = new String[]{"m_85084_"};
                  } else if (ModLoaderSpecifics.isInstance("NeoForge")) {
                     getterNames = new String[]{"getPixelRGBA", "getPixelABGR"};
                     setterNames = new String[]{"setPixelRGBA", "setPixelABGR"};
                     widthNames = new String[]{"getWidth"};
                     heightNames = new String[]{"getHeight"};
                  } else {
                     getterNames = new String[]{"getPixelABGR", "method_4315"};
                     setterNames = new String[]{"setPixelABGR", "method_4305"};
                     widthNames = new String[]{"getWidth", "method_4307"};
                     heightNames = new String[]{"getHeight", "method_4323"};
                  }

                  Method getter = ReflectionUtils.tryDeclaredMethods(clazz, new Class[]{int.class, int.class}, getterNames);
                  Method setter = ReflectionUtils.tryMethods(clazz, new Class[]{int.class, int.class, int.class}, setterNames);
                  Method getWidth = ReflectionUtils.tryMethods(clazz, widthNames);
                  Method getHeight = ReflectionUtils.tryMethods(clazz, heightNames);
                  int width = (Integer)getWidth.invoke(nativeImage);
                  int height = (Integer)getHeight.invoke(nativeImage);
                  if ("debug".equals(ConfigHandler.doEmbedShaderSettingsInScreenshots)) {
                     ShaderSteganography.writeOriginalPixelSnapshot(nativeImage, width, height, getter, file.toPath());
                  }

                  boolean embedded = ShaderSteganography.embedCurrentShaderSettings(nativeImage, width, height, getter, setter);
                  debugLog("Embed attempt finished (embedded=" + embedded + ") for " + width + "x" + height + " image");
               } catch (Throwable t) {
                  debugLog("Failed to resolve pixel accessors, skipping embed: " + t);
               }
            }
         }
      }
   }

   public static void createDebugScreenshot(Object nativeImage, File file) {
      if ("debug".equals(ConfigHandler.doEmbedShaderSettingsInScreenshots)) {
         if (!isNotScreenshotFile(nativeImage, file)) {
            ShaderSteganography.writeDebugVisualization(file.toPath());
         }
      }
   }
}
