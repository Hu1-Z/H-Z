package com.moulberry.axiom.tools.text;

import com.moulberry.axiom.block_maps.HDVoxelMap;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.utils.BlockHelper;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.MissingResourceException;
import java.util.Optional;
import net.minecraft.class_2350;
import net.minecraft.class_2470;
import net.minecraft.class_2482;
import net.minecraft.class_2510;
import net.minecraft.class_2680;
import net.minecraft.class_2760;
import net.minecraft.class_2771;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTAlignedQuad;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTTPackContext;
import org.lwjgl.stb.STBTTPackedchar;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.stb.STBTTPackedchar.Buffer;

public class TextDrawing {
   @Nullable
   private static ByteBuffer loadFont(Path path) {
      byte[] bytes;
      if (path == null) {
         Optional<class_3298> resource = class_310.method_1551().method_1478().method_14486(class_2960.method_60655("axiom", "inter-medium.ttf"));
         if (resource.isEmpty()) {
            throw new MissingResourceException("Missing font: inter-medium.ttf", "Font", "");
         }

         try (InputStream is = resource.get().method_14482()) {
            bytes = is.readAllBytes();
         } catch (IOException e) {
            e.printStackTrace();
            return null;
         }
      } else {
         if (!Files.exists(path)) {
            return null;
         }

         try {
            bytes = Files.readAllBytes(path);
         } catch (IOException e) {
            e.printStackTrace();
            return null;
         }
      }

      ByteBuffer data = BufferUtils.createByteBuffer(bytes.length);
      data.put(bytes);
      data.flip();
      return data;
   }

   public static void drawSimple(ChunkedBlockRegion chunkedBlockRegion, Path path, class_2680 blockState, String text, int direction, float pixelHeight) {
      if (pixelHeight > 256.0F) {
         pixelHeight = 256.0F;
      }

      if (pixelHeight < 8.0F) {
         pixelHeight = 8.0F;
      }

      ByteBuffer data = loadFont(path);
      if (data != null) {
         STBTTFontinfo info = STBTTFontinfo.malloc();
         STBTruetype.stbtt_InitFont(info, data);
         data.rewind();

         record CharacterData(Buffer chardata, ByteBuffer bitmap) {
         }

         Int2ObjectMap<CharacterData> characterData = new Int2ObjectOpenHashMap();
         ByteBuffer currentBitmap = BufferUtils.createByteBuffer(1048576);
         STBTTPackContext packContext = STBTTPackContext.malloc();
         STBTruetype.stbtt_PackBegin(packContext, currentBitmap, 1024, 1024, 0, 1, 0L);
         int[] codepoint = new int[]{0};
         int i = 0;

         while (i < text.length()) {
            i += getCodepoint(text, i, codepoint);
            if (!characterData.containsKey(codepoint[0])) {
               Buffer packedchar = STBTTPackedchar.malloc(1);
               if (STBTruetype.stbtt_PackFontRange(packContext, data, 0, pixelHeight, codepoint[0], packedchar)) {
                  characterData.put(codepoint[0], new CharacterData(packedchar, currentBitmap));
               } else {
                  currentBitmap = BufferUtils.createByteBuffer(1048576);
                  STBTruetype.stbtt_PackEnd(packContext);
                  packContext.free();
                  packContext = STBTTPackContext.malloc();
                  STBTruetype.stbtt_PackBegin(packContext, currentBitmap, 1024, 1024, 0, 1, 0L);
                  if (!STBTruetype.stbtt_PackFontRange(packContext, data, 0, pixelHeight, codepoint[0], packedchar)) {
                     throw new Error("Failed to allocate a second time");
                  }

                  characterData.put(codepoint[0], new CharacterData(packedchar, currentBitmap));
               }
            }
         }

         STBTruetype.stbtt_PackEnd(packContext);
         packContext.free();
         STBTTAlignedQuad quad = STBTTAlignedQuad.malloc();
         float scale = STBTruetype.stbtt_ScaleForPixelHeight(info, pixelHeight);
         float[] locx = new float[]{0.0F};
         float[] locy = new float[]{0.0F};
         int ix = 0;

         while (ix < text.length()) {
            ix += getCodepoint(text, ix, codepoint);
            CharacterData charData = (CharacterData)characterData.get(codepoint[0]);
            if (charData == null) {
               throw new FaultyImplementationError();
            }

            STBTruetype.stbtt_GetPackedQuad(charData.chardata, 1024, 1024, 0, locx, locy, quad, true);
            if (ix < text.length()) {
               int currentCodepoint = codepoint[0];
               getCodepoint(text, ix, codepoint);
               locx[0] += STBTruetype.stbtt_GetCodepointKernAdvance(info, currentCodepoint, codepoint[0]) * scale;
            }

            for (int x = (int)quad.x0(); x < (int)quad.x1(); x++) {
               for (int y = (int)quad.y0(); y < (int)quad.y1(); y++) {
                  float value = lookup(charData.bitmap, quad, x, y);
                  if (value > 0.5) {
                     switch (direction) {
                        case 1:
                           chunkedBlockRegion.addBlock(0, -y, x, blockState);
                           break;
                        case 2:
                           chunkedBlockRegion.addBlock(-x, -y, 0, blockState);
                           break;
                        case 3:
                           chunkedBlockRegion.addBlock(0, -y, -x, blockState);
                           break;
                        default:
                           chunkedBlockRegion.addBlock(x, -y, 0, blockState);
                     }
                  }
               }
            }
         }

         quad.free();
         info.free();
         ObjectIterator var23 = characterData.values().iterator();

         while (var23.hasNext()) {
            CharacterData value = (CharacterData)var23.next();
            value.chardata.free();
         }
      }
   }

   public static void drawFancy(
      ChunkedBlockRegion chunkedBlockRegion, Path path, HDVoxelMap.HDVoxelBaseBlocks blocks, String text, int direction, float pixelHeight
   ) {
      if (pixelHeight > 256.0F) {
         pixelHeight = 256.0F;
      }

      if (pixelHeight < 8.0F) {
         pixelHeight = 8.0F;
      }

      ByteBuffer data = loadFont(path);
      if (data != null) {
         STBTTFontinfo info = STBTTFontinfo.malloc();
         STBTruetype.stbtt_InitFont(info, data);
         data.rewind();

         record CharacterData(Buffer chardata, ByteBuffer bitmap) {
         }

         Int2ObjectMap<CharacterData> characterData = new Int2ObjectOpenHashMap();
         ByteBuffer currentBitmap = BufferUtils.createByteBuffer(1048576);
         STBTTPackContext packContext = STBTTPackContext.malloc();
         STBTruetype.stbtt_PackBegin(packContext, currentBitmap, 1024, 1024, 0, 1, 0L);
         int[] codepoint = new int[]{0};
         int i = 0;

         while (i < text.length()) {
            i += getCodepoint(text, i, codepoint);
            if (!characterData.containsKey(codepoint[0])) {
               Buffer packedchar = STBTTPackedchar.malloc(1);
               if (STBTruetype.stbtt_PackFontRange(packContext, data, 0, pixelHeight, codepoint[0], packedchar)) {
                  characterData.put(codepoint[0], new CharacterData(packedchar, currentBitmap));
               } else {
                  currentBitmap = BufferUtils.createByteBuffer(1048576);
                  STBTruetype.stbtt_PackEnd(packContext);
                  packContext.free();
                  packContext = STBTTPackContext.malloc();
                  STBTruetype.stbtt_PackBegin(packContext, currentBitmap, 1024, 1024, 0, 1, 0L);
                  if (!STBTruetype.stbtt_PackFontRange(packContext, data, 0, pixelHeight, codepoint[0], packedchar)) {
                     throw new Error("Failed to allocate a second time");
                  }

                  characterData.put(codepoint[0], new CharacterData(packedchar, currentBitmap));
               }
            }
         }

         STBTruetype.stbtt_PackEnd(packContext);
         packContext.free();
         STBTTAlignedQuad quad = STBTTAlignedQuad.malloc();
         float scale = STBTruetype.stbtt_ScaleForPixelHeight(info, pixelHeight);
         float[] locx = new float[]{0.0F};
         float[] locy = new float[]{0.0F};
         int lastXEnd = 0;
         int ix = 0;

         while (ix < text.length()) {
            ix += getCodepoint(text, ix, codepoint);
            float lastLocX = locx[0];
            CharacterData charData = (CharacterData)characterData.get(codepoint[0]);
            if (charData == null) {
               throw new FaultyImplementationError();
            }

            STBTruetype.stbtt_GetPackedQuad(charData.chardata, 1024, 1024, 0, locx, locy, quad, true);
            if (ix < text.length()) {
               int currentCodepoint = codepoint[0];
               getCodepoint(text, ix, codepoint);
               locx[0] += STBTruetype.stbtt_GetCodepointKernAdvance(info, currentCodepoint, codepoint[0]) * scale;
            }

            TextDrawing.RenderedGlyph first = renderFancy(charData.bitmap, blocks, quad, 0);
            TextDrawing.RenderedGlyph second = renderFancy(charData.bitmap, blocks, quad, 1);
            TextDrawing.RenderedGlyph renderedGlyph = first;
            if (second.error < first.error) {
               renderedGlyph = second;
            }

            int x0 = (int)quad.x0();
            int y0 = (int)quad.y0();
            int width = (int)Math.ceil((quad.x1() - quad.x0()) / 2.0F);
            int height = (int)Math.ceil(((int)quad.y1() - quad.y0()) / 2.0F);
            if (lastLocX < locx[0] && x0 / 2 <= lastXEnd + 1) {
               x0 += 2;
               locx[0] += 2.0F;
            }

            for (int x = 0; x < width; x++) {
               for (int y = 0; y < height; y++) {
                  class_2680 block = renderedGlyph.blockStates()[x + y * width];
                  if (block != null) {
                     switch (direction) {
                        case 1:
                           chunkedBlockRegion.addBlock(0, -(y + y0 / 2), x + x0 / 2, BlockHelper.rotateY(block, class_2470.field_11463));
                           break;
                        case 2:
                           chunkedBlockRegion.addBlock(-(x + x0 / 2), -(y + y0 / 2), 0, BlockHelper.rotateY(block, class_2470.field_11464));
                           break;
                        case 3:
                           chunkedBlockRegion.addBlock(0, -(y + y0 / 2), -(x + x0 / 2), BlockHelper.rotateY(block, class_2470.field_11465));
                           break;
                        default:
                           chunkedBlockRegion.addBlock(x + x0 / 2, -(y + y0 / 2), 0, block);
                     }

                     lastXEnd = x + x0 / 2;
                  }
               }
            }
         }

         quad.free();
         info.free();
         ObjectIterator var32 = characterData.values().iterator();

         while (var32.hasNext()) {
            CharacterData value = (CharacterData)var32.next();
            value.chardata.free();
         }
      }
   }

   private static TextDrawing.RenderedGlyph renderFancy(ByteBuffer bitmap, HDVoxelMap.HDVoxelBaseBlocks blocks, STBTTAlignedQuad quad, int xOffset) {
      int x0 = (int)quad.x0() + xOffset;
      int y0 = (int)quad.y0();
      int width = (int)Math.ceil((quad.x1() - quad.x0()) / 2.0F);
      int height = (int)Math.ceil(((int)quad.y1() - quad.y0()) / 2.0F);
      float[] errors = new float[width * height * 4];
      boolean[] pixels = new boolean[width * height * 4];

      for (int x = 0; x < width; x++) {
         for (int y = 0; y < height; y++) {
            float one = lookup(bitmap, quad, x * 2 + x0, y * 2 + y0);
            float two = lookup(bitmap, quad, x * 2 + x0 + 1, y * 2 + y0);
            float three = lookup(bitmap, quad, x * 2 + x0, y * 2 + y0 + 1);
            float four = lookup(bitmap, quad, x * 2 + x0 + 1, y * 2 + y0 + 1);
            if (one > 0.5) {
               one = 1.0F;
            }

            if (two > 0.5) {
               two = 1.0F;
            }

            if (three > 0.5) {
               three = 1.0F;
            }

            if (four > 0.5) {
               four = 1.0F;
            }

            float lowestError = one * one + two * two + three * three + four * four;
            int lowestErrorPixels = 0;
            float fullBlockError = (1.0F - one) * (1.0F - one) + (1.0F - two) * (1.0F - two) + (1.0F - three) * (1.0F - three) + (1.0F - four) * (1.0F - four);
            if (fullBlockError < lowestError) {
               lowestError = fullBlockError;
               lowestErrorPixels = 15;
            }

            float topSlabError = (1.0F - one) * (1.0F - one) + (1.0F - two) * (1.0F - two) + three * three + four * four;
            if (topSlabError < lowestError) {
               lowestError = topSlabError;
               lowestErrorPixels = 12;
            }

            float bottomSlabError = (1.0F - three) * (1.0F - three) + (1.0F - four) * (1.0F - four) + one * one + two * two;
            if (bottomSlabError < lowestError) {
               lowestError = bottomSlabError;
               lowestErrorPixels = 3;
            }

            float topWestStairError = (1.0F - one) * (1.0F - one) + (1.0F - two) * (1.0F - two) + (1.0F - three) * (1.0F - three) + four * four;
            if (topWestStairError < lowestError) {
               lowestError = topWestStairError;
               lowestErrorPixels = 14;
            }

            float botWestStairError = (1.0F - one) * (1.0F - one) + (1.0F - three) * (1.0F - three) + (1.0F - four) * (1.0F - four) + two * two;
            if (botWestStairError < lowestError) {
               lowestError = botWestStairError;
               lowestErrorPixels = 11;
            }

            float topEastStairError = (1.0F - one) * (1.0F - one) + (1.0F - two) * (1.0F - two) + (1.0F - four) * (1.0F - four) + three * three;
            if (topEastStairError < lowestError) {
               lowestError = topEastStairError;
               lowestErrorPixels = 13;
            }

            float botEastStairError = (1.0F - two) * (1.0F - two) + (1.0F - three) * (1.0F - three) + (1.0F - four) * (1.0F - four) + one * one;
            if (botEastStairError < lowestError) {
               lowestErrorPixels = 7;
            }

            int oneIdx = x * 2 + y * 2 * width * 2;
            if ((lowestErrorPixels & 8) != 0) {
               pixels[oneIdx] = true;
               errors[oneIdx] = 1.0F - one;
            } else {
               errors[oneIdx] = one;
            }

            int twoIdx = x * 2 + 1 + y * 2 * width * 2;
            if ((lowestErrorPixels & 4) != 0) {
               pixels[twoIdx] = true;
               errors[twoIdx] = 1.0F - two;
            } else {
               errors[twoIdx] = two;
            }

            int threeIdx = x * 2 + (y * 2 + 1) * width * 2;
            if ((lowestErrorPixels & 2) != 0) {
               pixels[threeIdx] = true;
               errors[threeIdx] = 1.0F - three;
            } else {
               errors[threeIdx] = three;
            }

            int fourIdx = x * 2 + 1 + (y * 2 + 1) * width * 2;
            if ((lowestErrorPixels & 1) != 0) {
               pixels[fourIdx] = true;
               errors[fourIdx] = 1.0F - four;
            } else {
               errors[fourIdx] = four;
            }
         }
      }

      for (int x = 0; x < width * 2; x++) {
         for (int y = 2; y < height * 2 - 2; y += 2) {
            int otherSideOffsetX = 1 - x % 2 * 2;
            boolean top = pixels[x + y * width * 2];
            boolean bottom = pixels[x + (y + 1) * width * 2];
            if (top != bottom
               && errors[x + y * width * 2] == 1.0F - errors[x + (y + 1) * width * 2]
               && pixels[x + otherSideOffsetX + y * width * 2]
               && pixels[x + otherSideOffsetX + (y + 1) * width * 2]) {
               boolean topEmpty = !pixels[x + otherSideOffsetX + (y - 1) * width * 2] && !pixels[x + (y - 1) * width * 2];
               boolean bottomEmpty = !pixels[x + otherSideOffsetX + (y + 2) * width * 2] && !pixels[x + (y + 2) * width * 2];
               if (topEmpty || bottomEmpty) {
                  boolean halfTop;
                  if (topEmpty && bottomEmpty) {
                     halfTop = y > height / 2;
                  } else if (topEmpty) {
                     halfTop = false;
                  } else {
                     halfTop = true;
                  }

                  if (halfTop != top) {
                     pixels[x + y * width * 2] = !top;
                     errors[x + y * width * 2] = 1.0F - errors[x + y * width * 2];
                     pixels[x + (y + 1) * width * 2] = !bottom;
                     errors[x + (y + 1) * width * 2] = 1.0F - errors[x + (y + 1) * width * 2];
                  }
               }
            }
         }
      }

      for (int x = 0; x < width * 2; x++) {
         for (int y = 0; y < height * 2 - 2; y++) {
            if ((x > 0 && pixels[x - 1 + (y + 1) * width * 2] || x < width * 2 - 1 && pixels[x + 1 + (y + 1) * width * 2])
               && pixels[x + y * width * 2]
               && !pixels[x + (y + 1) * width * 2]
               && pixels[x + (y + 2) * width * 2]
               && (errors[x + y * width * 2] >= 0.5 || errors[x + (y + 2) * width * 2] >= 0.5)) {
               pixels[x + (y + 1) * width * 2] = true;
               errors[x + (y + 1) * width * 2] = 1.0F - errors[x + (y + 1) * width * 2];
            }
         }
      }

      class_2680[] blockArray = new class_2680[width * height];
      float totalError = 0.0F;

      for (int x = 0; x < width; x++) {
         for (int y = 0; y < height; y++) {
            totalError += errors[x * 2 + y * 2 * width * 2] * errors[x * 2 + y * 2 * width * 2];
            totalError += errors[x * 2 + 1 + y * 2 * width * 2] * errors[x * 2 + 1 + y * 2 * width * 2];
            totalError += errors[x * 2 + (y * 2 + 1) * width * 2] * errors[x * 2 + (y * 2 + 1) * width * 2];
            totalError += errors[x * 2 + 1 + (y * 2 + 1) * width * 2] * errors[x * 2 + 1 + (y * 2 + 1) * width * 2];
            int b = 0;
            if (pixels[x * 2 + y * 2 * width * 2]) {
               b |= 8;
            }

            if (pixels[x * 2 + 1 + y * 2 * width * 2]) {
               b |= 4;
            }

            if (pixels[x * 2 + (y * 2 + 1) * width * 2]) {
               b |= 2;
            }

            if (pixels[x * 2 + 1 + (y * 2 + 1) * width * 2]) {
               b |= 1;
            }
            blockArray[x + y * width] = switch (b) {
               case 0 -> null;
               default -> throw new FaultyImplementationError("Unknown: " + b);
               case 3 -> (class_2680)blocks.slab().method_9564().method_11657(class_2482.field_11501, class_2771.field_12681);
               case 7 -> (class_2680)((class_2680)blocks.stair().method_9564().method_11657(class_2510.field_11571, class_2350.field_11034))
                  .method_11657(class_2510.field_11572, class_2760.field_12617);
               case 11 -> (class_2680)((class_2680)blocks.stair().method_9564().method_11657(class_2510.field_11571, class_2350.field_11039))
                  .method_11657(class_2510.field_11572, class_2760.field_12617);
               case 12 -> (class_2680)blocks.slab().method_9564().method_11657(class_2482.field_11501, class_2771.field_12679);
               case 13 -> (class_2680)((class_2680)blocks.stair().method_9564().method_11657(class_2510.field_11571, class_2350.field_11034))
                  .method_11657(class_2510.field_11572, class_2760.field_12619);
               case 14 -> (class_2680)((class_2680)blocks.stair().method_9564().method_11657(class_2510.field_11571, class_2350.field_11039))
                  .method_11657(class_2510.field_11572, class_2760.field_12619);
               case 15 -> blocks.full().method_9564();
            };
         }
      }

      return new TextDrawing.RenderedGlyph(totalError, blockArray);
   }

   private static float lookup(ByteBuffer bitmap, STBTTAlignedQuad quad, int x, int y) {
      if (x >= quad.x1()) {
         return 0.0F;
      }

      if (y >= quad.y1()) {
         return 0.0F;
      }

      if (x < quad.x0()) {
         return 0.0F;
      }

      if (y < quad.y0()) {
         return 0.0F;
      }

      float sf = (quad.x1() - x) / (quad.x1() - quad.x0());
      float s = (quad.s0() * sf + quad.s1() * (1.0F - sf)) * 1023.0F;
      float tf = (quad.y1() - y) / (quad.y1() - quad.y0());
      float t = (quad.t0() * tf + quad.t1() * (1.0F - tf)) * 1023.0F;
      float sFrac = s - (float)Math.floor(s);
      float tFrac = t - (float)Math.floor(t);
      float total = 0.0F;
      total += (bitmap.get((int)Math.floor(s) + (int)Math.floor(t) * 1024) & 0xFF) * (1.0F - sFrac) * (1.0F - tFrac);
      total += (bitmap.get((int)Math.floor(s) + (int)Math.ceil(t) * 1024) & 0xFF) * (1.0F - sFrac) * tFrac;
      total += (bitmap.get((int)Math.ceil(s) + (int)Math.floor(t) * 1024) & 0xFF) * sFrac * (1.0F - tFrac);
      total += (bitmap.get((int)Math.ceil(s) + (int)Math.ceil(t) * 1024) & 0xFF) * sFrac * tFrac;
      return total / 255.0F;
   }

   private static int getCodepoint(String text, int i, int[] out) {
      char c1 = text.charAt(i);
      if (Character.isHighSurrogate(c1) && i + 1 < text.length()) {
         char c2 = text.charAt(i + 1);
         if (Character.isLowSurrogate(c2)) {
            out[0] = Character.toCodePoint(c1, c2);
            return 2;
         }
      }

      out[0] = c1;
      return 1;
   }

   private record RenderedGlyph(float error, class_2680[] blockStates) {
   }
}
