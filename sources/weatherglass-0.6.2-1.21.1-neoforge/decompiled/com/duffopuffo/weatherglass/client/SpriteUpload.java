package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlass;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL43;
import org.lwjgl.system.MemoryUtil;

public final class SpriteUpload {
   private static final SpriteUpload BATCH = new SpriteUpload();
   private static final ByteBuffer[] LEVELS = new ByteBuffer[8];
   private static final byte[][] MIPS = new byte[8][];
   private static final Map<Object, SpriteUpload.Staging> STAGING = new IdentityHashMap<>();
   private static final ResourceLocation PROBE = ResourceLocation.fromNamespaceAndPath("weatherglass", "block/rain_0_0");
   @Nullable
   private static TextureAtlasSprite lastProbe;
   private static int maxLevel;
   private static boolean warned;
   private static int glCopy;
   public static boolean gpuCopies = !Boolean.getBoolean("weatherglass.dev.nogpucopy");
   private TextureAtlas atlas;
   @Nullable
   private SpriteUpload.Staging staging;
   private int size0;
   private int levels;
   private int count;
   private boolean bound;

   private SpriteUpload() {
   }

   @Nullable
   public static TextureAtlas atlas(Minecraft mc) {
      return mc.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
   }

   public static Object atlasToken(TextureAtlas atlas) {
      TextureAtlasSprite probe = atlas.getSprite(PROBE);
      if (probe != lastProbe) {
         lastProbe = probe;
         GlStateManager._bindTexture(atlas.getId());
         maxLevel = GL11.glGetTexParameteri(3553, 33085);
      }

      return probe;
   }

   public static SpriteUpload begin(Object kind, TextureAtlas atlas, int size0, int sprites, int levels) {
      SpriteUpload batch = BATCH;
      batch.atlas = atlas;
      batch.size0 = size0;
      batch.levels = levels;
      batch.bound = false;
      batch.count = 0;
      batch.staging = canCopy() ? staging(kind, size0, sprites) : null;
      return batch;
   }

   public void add(ResourceLocation id, byte[] pixels) {
      TextureAtlasSprite sprite = this.atlas.getSprite(id);
      if (sprite.contents().width() == this.size0 && sprite.contents().height() == this.size0) {
         int x = sprite.getX();
         int y = sprite.getY();
         SpriteUpload.Staging staging = this.staging;
         if (staging != null && this.count < staging.x.length) {
            int cell = this.count++;
            staging.x[cell] = x;
            staging.y[cell] = y;
            int cellX = cell % 8;
            int cellY = cell / 8;
            int mips = Math.min(staging.mips, this.levels);
            byte[] level = pixels;
            int l = 0;

            for (int size = this.size0; l < mips; size /= 2) {
               if (l > 0) {
                  byte[] half = mip(l, size);
                  halve(level, size * 2, half);
                  level = half;
               }

               staging.put(l, cellX, cellY, size, level);
               l++;
            }
         } else {
            if (!this.bound) {
               bind(this.atlas.getId());
               this.bound = true;
            }

            write(0, x, y, this.size0, pixels);
            byte[] level = pixels;
            int l = 1;

            for (int size = this.size0 / 2; l <= maxLevel && l < this.levels && size >= 1; size /= 2) {
               byte[] half = mip(l, size);
               halve(level, size * 2, half);
               write(l, x >> l, y >> l, size, half);
               level = half;
               l++;
            }
         }
      } else {
         if (!warned) {
            warned = true;
            WeatherGlass.LOG
               .warn("Film sprite {} is not {}x{} in the block atlas (resource pack?), it will not show", new Object[]{id, this.size0, this.size0});
         }
      }
   }

   public void flush() {
      SpriteUpload.Staging staging = this.staging;
      if (staging != null && this.count != 0) {
         int mips = Math.min(staging.mips, this.levels);
         int rows = (this.count + 8 - 1) / 8;
         bind(staging.texture);
         int level = 0;

         for (int size = this.size0; level < mips; size /= 2) {
            int width = staging.width >> level;
            int bytes = width * rows * size * 4;
            ByteBuffer buffer = buffer(level, bytes);
            buffer.put(staging.levels[level], 0, bytes);
            buffer.flip();
            GlStateManager._texSubImage2D(3553, level, 0, 0, width, rows * size, 6408, 5121, MemoryUtil.memAddress(buffer));
            level++;
         }

         level = this.atlas.getId();

         for (int cell = 0; cell < this.count; cell++) {
            int cellX = cell % 8 * this.size0;
            int cellY = cell / 8 * this.size0;
            int levelx = 0;

            for (int size = this.size0; levelx < mips; size /= 2) {
               GL43.glCopyImageSubData(
                  staging.texture,
                  3553,
                  levelx,
                  cellX >> levelx,
                  cellY >> levelx,
                  0,
                  level,
                  3553,
                  levelx,
                  staging.x[cell] >> levelx,
                  staging.y[cell] >> levelx,
                  0,
                  size,
                  size,
                  1
               );
               levelx++;
            }
         }

         this.count = 0;
      }
   }

   private static boolean canCopy() {
      if (!gpuCopies) {
         return false;
      }

      if (glCopy == 0) {
         glCopy = GL.getCapabilities().glCopyImageSubData != 0L ? 1 : -1;
         WeatherGlass.LOG.info("Weather Glass: film sprites {}", glCopy > 0 ? "sent in one block a tick, copied on the GPU" : "written one by one");
      }

      return glCopy > 0;
   }

   private static SpriteUpload.Staging staging(Object kind, int size0, int sprites) {
      SpriteUpload.Staging staging = STAGING.get(kind);
      if (staging == null || staging.size0 != size0 || staging.atlasMips != maxLevel + 1 || staging.x.length < sprites) {
         if (staging != null) {
            GlStateManager._deleteTexture(staging.texture);
         }

         staging = new SpriteUpload.Staging(sprites, size0, maxLevel + 1);
         STAGING.put(kind, staging);
      }

      return staging;
   }

   private static void bind(int texture) {
      GlStateManager._bindTexture(texture);
      GlStateManager._pixelStore(3314, 0);
      GlStateManager._pixelStore(3316, 0);
      GlStateManager._pixelStore(3315, 0);
      GlStateManager._pixelStore(3317, 4);
   }

   private static void write(int level, int x, int y, int size, byte[] pixels) {
      ByteBuffer buffer = buffer(level, size * size * 4);
      buffer.put(pixels, 0, size * size * 4);
      buffer.flip();
      GlStateManager._texSubImage2D(3553, level, x, y, size, size, 6408, 5121, MemoryUtil.memAddress(buffer));
   }

   private static byte[] mip(int level, int size) {
      byte[] pixels = MIPS[level];
      if (pixels == null || pixels.length < size * size * 4) {
         pixels = new byte[size * size * 4];
         MIPS[level] = pixels;
      }

      return pixels;
   }

   private static ByteBuffer buffer(int level, int bytes) {
      ByteBuffer buffer = LEVELS[level];
      if (buffer == null || buffer.capacity() < bytes) {
         if (buffer != null) {
            MemoryUtil.memFree(buffer);
         }

         buffer = MemoryUtil.memAlloc(bytes);
         LEVELS[level] = buffer;
      }

      buffer.clear();
      return buffer;
   }

   static void halve(byte[] src, int srcSize, byte[] dst) {
      int size = srcSize / 2;
      int out = 0;

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            int r = 0;
            int g = 0;
            int b = 0;
            int a = 0;
            int max = 0;

            for (int dy = 0; dy < 2; dy++) {
               int o = ((y * 2 + dy) * srcSize + x * 2) * 4;

               for (int dx = 0; dx < 2; o += 4) {
                  int pa = src[o + 3] & 255;
                  r += (src[o] & 255) * pa;
                  g += (src[o + 1] & 255) * pa;
                  b += (src[o + 2] & 255) * pa;
                  a += pa;
                  max = Math.max(max, pa);
                  dx++;
               }
            }

            if (a > 0) {
               dst[out] = (byte)((r + a / 2) / a);
               dst[out + 1] = (byte)((g + a / 2) / a);
               dst[out + 2] = (byte)((b + a / 2) / a);
            } else {
               dst[out] = src[0];
               dst[out + 1] = src[1];
               dst[out + 2] = src[2];
            }

            dst[out + 3] = (byte)Math.max((a + 2) / 4, max * 4 / 5);
            out += 4;
         }
      }
   }

   private static final class Staging {
      static final int COLUMNS = 8;
      final int texture;
      final int size0;
      final int width;
      final int mips;
      final int atlasMips;
      final byte[][] levels;
      final int[] x;
      final int[] y;

      Staging(int sprites, int size0, int atlasMips) {
         this.size0 = size0;
         this.atlasMips = atlasMips;
         this.width = 8 * size0;
         int height = (sprites + 8 - 1) / 8 * size0;
         this.mips = Math.max(1, Math.min(atlasMips, Integer.numberOfTrailingZeros(size0) + 1));
         this.texture = GlStateManager._genTexture();
         GlStateManager._bindTexture(this.texture);
         GlStateManager._texParameter(3553, 33085, this.mips - 1);
         GlStateManager._texParameter(3553, 10241, 9728);
         GlStateManager._texParameter(3553, 10240, 9728);
         this.levels = new byte[this.mips][];

         for (int level = 0; level < this.mips; level++) {
            GlStateManager._texImage2D(3553, level, 32856, this.width >> level, height >> level, 0, 6408, 5121, null);
            this.levels[level] = new byte[(this.width >> level) * (height >> level) * 4];
         }

         this.x = new int[sprites];
         this.y = new int[sprites];
      }

      void put(int level, int cellX, int cellY, int size, byte[] pixels) {
         int rowBytes = (this.width >> level) * 4;
         int start = cellY * size * rowBytes + cellX * size * 4;

         for (int row = 0; row < size; row++) {
            System.arraycopy(pixels, row * size * 4, this.levels[level], start + row * rowBytes, size * 4);
         }
      }
   }
}
