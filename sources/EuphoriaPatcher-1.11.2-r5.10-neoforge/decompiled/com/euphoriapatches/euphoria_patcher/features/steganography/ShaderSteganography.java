package com.euphoriapatches.euphoria_patcher.features.steganography;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageWrite;

public class ShaderSteganography {
   public static final int BITS_PER_PIXEL = 1;
   private static final int BLUE_BYTE_OFFSET = 2;
   private static final int BLUE_BIT_SHIFT = 16;

   private ShaderSteganography() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderSteganography] " + message);
   }

   public static String readEmbeddableText() {
      String shaderpackName = ShaderLoader.getCurrentShaderpackName();
      if (shaderpackName == null) {
         debugLog("No shaderpack currently loaded, nothing to embed");
         return null;
      }

      Path settingsTextPath = EuphoriaPatcher.shaderpacks.resolve(shaderpackName + ".txt");
      if (!Files.exists(settingsTextPath)) {
         debugLog("No shader settings file for '" + shaderpackName + "' (looked for " + settingsTextPath.getFileName() + "), nothing to embed");
         return null;
      }

      try {
         byte[] bytes = Files.readAllBytes(settingsTextPath);
         String text = new String(bytes, StandardCharsets.UTF_8);
         debugLog("Read " + bytes.length + " byte shader settings file for '" + shaderpackName + "'");
         return text;
      } catch (IOException e) {
         debugLog("Failed to read shader settings file " + settingsTextPath + ": " + e.getMessage());
         return null;
      }
   }

   public static String decodeFromPngFile(Path pngFile) {
      if (pngFile != null && Files.exists(pngFile)) {
         ByteBuffer pixels = null;

         try {
            byte[] fileBytes = Files.readAllBytes(pngFile);
            ByteBuffer fileBuffer = ByteBuffer.allocateDirect(fileBytes.length);
            ((Buffer)fileBuffer.put(fileBytes)).flip();
            IntBuffer widthBuf = BufferUtils.createIntBuffer(1);
            IntBuffer heightBuf = BufferUtils.createIntBuffer(1);
            IntBuffer channelsInFileBuf = BufferUtils.createIntBuffer(1);
            pixels = STBImage.stbi_load_from_memory(fileBuffer, widthBuf, heightBuf, channelsInFileBuf, 3);
            if (pixels == null) {
               debugLog("STBImage failed to decode " + pngFile + ": " + STBImage.stbi_failure_reason());
               return null;
            }

            int width = widthBuf.get(0);
            int height = heightBuf.get(0);
            byte[] channelData = new byte[width * height * 1];

            for (int i = 0; i < channelData.length; i++) {
               channelData[i] = pixels.get(i * 3 + 2);
            }

            String text = SteganographyCodec.decode(channelData);
            debugLog("Decoded " + pngFile.getFileName() + " (" + width + "x" + height + "): " + (text != null ? "found payload" : "no payload"));
            return text;
         } catch (IOException e) {
            debugLog("Failed to read " + pngFile + ": " + e.getMessage());
            return null;
         } catch (Throwable t) {
            debugLog("Unexpected error decoding " + pngFile + ": " + t);
            return null;
         } finally {
            if (pixels != null) {
               STBImage.stbi_image_free(pixels);
            }
         }
      } else {
         debugLog("decodeFromPngFile() called with a missing/null file: " + pngFile);
         return null;
      }
   }

   public static void writeDebugVisualization(Path pngFile) {
      String text = readEmbeddableText();
      if (text == null) {
         debugLog("No embeddable text for " + pngFile.getFileName() + ", skipping debug visualization");
      } else {
         long neededBitsLong = SteganographyCodec.requiredChannelBits(text);
         if (neededBitsLong > 2147483647L) {
            debugLog("Required capacity absurdly large (" + neededBitsLong + " bits), skipping debug visualization");
         } else {
            int neededBits = (int)neededBitsLong;
            ByteBuffer pixels = null;

            try {
               byte[] fileBytes = Files.readAllBytes(pngFile);
               ByteBuffer fileBuffer = ByteBuffer.allocateDirect(fileBytes.length);
               ((Buffer)fileBuffer.put(fileBytes)).flip();
               IntBuffer widthBuf = BufferUtils.createIntBuffer(1);
               IntBuffer heightBuf = BufferUtils.createIntBuffer(1);
               IntBuffer channelsInFileBuf = BufferUtils.createIntBuffer(1);
               pixels = STBImage.stbi_load_from_memory(fileBuffer, widthBuf, heightBuf, channelsInFileBuf, 3);
               if (pixels == null) {
                  debugLog("STBImage failed to decode " + pngFile + " for debug visualization: " + STBImage.stbi_failure_reason());
                  return;
               }

               int width = widthBuf.get(0);
               int height = heightBuf.get(0);
               byte[] fullRgb = new byte[width * height * 3];

               for (int i = 0; i < fullRgb.length; i++) {
                  fullRgb[i] = pixels.get(i);
               }

               byte[] channelData = new byte[width * height * 1];

               for (int i = 0; i < channelData.length; i++) {
                  channelData[i] = fullRgb[i * 3 + 2];
               }

               if (neededBits <= channelData.length) {
                  byte[] amplifiedRgb = (byte[])fullRgb.clone();

                  for (int i = 0; i < neededBits; i++) {
                     int bitValue = channelData[i] & 1;
                     int lowNibble = bitValue == 1 ? 15 : 0;
                     amplifiedRgb[i * 3 + 2] = (byte)(channelData[i] & 240 | lowNibble);
                  }

                  writeRgbPng(debugFilePath(pngFile), width, height, amplifiedRgb, neededBits + " channel bytes amplified");
                  writeDecodedPayloadDump(pngFile);
                  return;
               }

               debugLog(
                  "Needed bits ("
                     + neededBits
                     + ") exceed decoded channel data ("
                     + channelData.length
                     + ") for "
                     + pngFile.getFileName()
                     + " - skipping debug visualization"
               );
            } catch (IOException e) {
               debugLog("Failed to read " + pngFile + " for debug visualization: " + e.getMessage());
               return;
            } catch (Throwable t) {
               debugLog("Unexpected error writing debug visualization for " + pngFile + ": " + t);
               return;
            } finally {
               if (pixels != null) {
                  STBImage.stbi_image_free(pixels);
               }
            }
         }
      }
   }

   private static Path debugFilePath(Path pngFile) {
      return suffixedFilePath(pngFile, "-debug.png");
   }

   private static Path withoutDataFilePath(Path pngFile) {
      return suffixedFilePath(pngFile, "-without_data.png");
   }

   private static Path suffixedFilePath(Path pngFile, String suffix) {
      String name = pngFile.getFileName().toString();
      String baseName = name.toLowerCase(Locale.ROOT).endsWith(".png") ? name.substring(0, name.length() - 4) : name;
      Path parent = pngFile.getParent();
      return parent != null ? parent.resolve(baseName + suffix) : Paths.get(baseName + suffix);
   }

   private static void writeRgbPng(Path outputFile, int width, int height, byte[] rgbData, String logDetail) {
      ByteBuffer outputBuffer = ByteBuffer.allocateDirect(rgbData.length);
      ((Buffer)outputBuffer.put(rgbData)).flip();
      boolean success = STBImageWrite.stbi_write_png(outputFile.toAbsolutePath().toString(), width, height, 3, outputBuffer, width * 3);
      if (!success) {
         debugLog("STBImageWrite failed to write " + outputFile);
      } else {
         debugLog("Wrote " + outputFile.getFileName() + " (" + logDetail + ")");
      }
   }

   private static void writeDecodedPayloadDump(Path pngFile) {
      String decoded = decodeFromPngFile(pngFile);
      if (decoded == null) {
         debugLog("Could not re-decode " + pngFile.getFileName() + " for the debug payload dump despite an embed having just happened");
      } else {
         Path txtFile = txtDumpPath(pngFile);

         try {
            Files.write(txtFile, decoded.getBytes(StandardCharsets.UTF_8));
            debugLog("Wrote decoded payload dump: " + txtFile.getFileName());
         } catch (IOException e) {
            debugLog("Failed to write decoded payload dump " + txtFile + ": " + e.getMessage());
         }
      }
   }

   private static Path txtDumpPath(Path pngFile) {
      String name = pngFile.getFileName().toString() + ".txt";
      Path parent = pngFile.getParent();
      return parent != null ? parent.resolve(name) : Paths.get(name);
   }

   public static boolean embedIntoImage(Object image, int width, int height, Method pixelGetter, Method pixelSetter, String text, boolean isEuphoriaShader) {
      if (image == null || pixelGetter == null || pixelSetter == null) {
         debugLog("embedIntoImage() called with a null image/getter/setter, aborting");
         return false;
      }

      if (!SteganographyCodec.hasCapacity(width, height, text)) {
         return false;
      }

      long neededBitsLong = SteganographyCodec.requiredChannelBits(text);
      if (neededBitsLong > 2147483646L) {
         debugLog("Required capacity absurdly large (" + neededBitsLong + " bits), aborting");
         return false;
      }

      int neededBits = (int)neededBitsLong;
      int pixelsNeeded = (neededBits + 1 - 1) / 1;
      int[] originalPixels = new int[pixelsNeeded];
      byte[] channelData = new byte[neededBits];

      try {
         int filled = 0;

         for (int pixelIndex = 0; pixelIndex < pixelsNeeded; pixelIndex++) {
            int x = pixelIndex % width;
            int y = pixelIndex / width;
            int packed = (Integer)pixelGetter.invoke(image, x, y);
            originalPixels[pixelIndex] = packed;
            if (filled < neededBits) {
               channelData[filled++] = (byte)(packed >>> 16);
            }
         }

         if (!SteganographyCodec.encode(channelData, text, isEuphoriaShader)) {
            return false;
         }

         filled = 0;

         for (int pixelIndex = 0; pixelIndex < pixelsNeeded; pixelIndex++) {
            int x = pixelIndex % width;
            int y = pixelIndex / width;
            int packed = originalPixels[pixelIndex];
            if (filled < neededBits) {
               int newByteValue = channelData[filled++] & 255;
               packed = packed & -16711681 | newByteValue << 16;
            }

            pixelSetter.invoke(image, x, y, packed);
         }

         debugLog("Embedded payload into " + pixelsNeeded + " pixel(s) starting at (0,0)");
         return true;
      } catch (Throwable t) {
         debugLog("Failed to embed payload via reflection: " + t);
         return false;
      }
   }

   public static boolean embedCurrentShaderSettings(Object image, int width, int height, Method pixelGetter, Method pixelSetter) {
      String text = readEmbeddableText();
      return text == null ? false : embedIntoImage(image, width, height, pixelGetter, pixelSetter, text, isCurrentShaderEuphoriaPatches());
   }

   public static void writeOriginalPixelSnapshot(Object image, int width, int height, Method pixelGetter, Path screenshotFile) {
      if (image != null && pixelGetter != null && width > 0 && height > 0) {
         try {
            byte[] rgb = new byte[width * height * 3];
            int i = 0;

            for (int y = 0; y < height; y++) {
               for (int x = 0; x < width; x++) {
                  int packed = (Integer)pixelGetter.invoke(image, x, y);
                  rgb[i++] = (byte)packed;
                  rgb[i++] = (byte)(packed >>> 8);
                  rgb[i++] = (byte)(packed >>> 16);
               }
            }

            writeRgbPng(withoutDataFilePath(screenshotFile), width, height, rgb, "true pre-embed pixels, " + width + "x" + height);
         } catch (Throwable t) {
            debugLog("Failed to snapshot original pixels via reflection: " + t);
         }
      } else {
         debugLog("writeOriginalPixelSnapshot() called with invalid arguments, skipping");
      }
   }

   private static boolean isCurrentShaderEuphoriaPatches() {
      EuphoriaPatcher patcher = EuphoriaPatcher.getInstance();
      ShaderDetector detector = patcher != null ? patcher.getShaderDetector() : null;
      if (detector == null) {
         debugLog("No ShaderDetector instance available yet, assuming not a Euphoria Patches shader");
         return false;
      } else {
         Path currentShaderPath = ShaderLoader.getCurrentShaderpackPath();
         boolean isEuphoria = detector.isEuphoriaPatchesShader(currentShaderPath);
         debugLog("Current shaderpack is Euphoria Patches: " + isEuphoria);
         return isEuphoria;
      }
   }
}
