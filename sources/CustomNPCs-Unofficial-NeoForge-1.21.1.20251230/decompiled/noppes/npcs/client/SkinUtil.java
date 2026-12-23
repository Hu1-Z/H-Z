package noppes.npcs.client;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.HashSet;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.data.PlayerSkinData;
import noppes.npcs.shared.common.util.LogWriter;
import org.apache.commons.compress.utils.IOUtils;
import org.lwjgl.opengl.GL11;

public class SkinUtil {
   private static final HashSet<ResourceLocation> createdSkins = new HashSet<>();

   public static ResourceLocation createPlayerSkin(PlayerSkinData skin) {
      LogWriter.debug("Check skin: " + skin);
      if (createdSkins.contains(skin.getResLoc())) {
         return skin.getResLoc();
      }

      String locSkin = String.format("assets/%s/%s", skin.getResLoc().getNamespace(), skin.getResLoc().getPath());
      File file = new File(CustomNpcs.Dir, locSkin);
      if (!file.getParentFile().exists()) {
         file.getParentFile().mkdirs();
      }

      if (file.exists() && file.isFile()) {
         return null;
      }

      TextureManager tm = Minecraft.getInstance().getTextureManager();
      ResourceManager rm = Minecraft.getInstance().getResourceManager();
      List<BufferedImage> listBuffers = Lists.newArrayList();
      BufferedImage bodyImage = readBufferedImage(rm, skin.getPartResLocByNumber(rm, "torsos", skin.getBodyType()));
      bodyImage = colorTexture(bodyImage, new Color(skin.getBodyColor()));
      BufferedImage hairImage = readBufferedImage(rm, skin.getPartResLocByNumber(rm, "hairs", skin.getHairType()));
      hairImage = colorTexture(hairImage, new Color(skin.getHairColor()));
      BufferedImage faceImage = readBufferedImage(rm, skin.getPartResLocByNumber(rm, "faces", skin.getFaceType()));
      faceImage = colorTexture(faceImage, new Color(skin.getEyesColor()));
      BufferedImage legsImage = readBufferedImage(rm, skin.getPartResLocByNumber(rm, "legs", skin.getPantsType()));
      BufferedImage jacketsImage = readBufferedImage(rm, skin.getPartResLocByNumber(rm, "jackets", skin.getJacketType()));
      BufferedImage shoesImage = readBufferedImage(rm, skin.getPartResLocByNumber(rm, "shoes", skin.getShoesType()));

      for (int pec : skin.getPeculiarities()) {
         listBuffers.add(readBufferedImage(rm, skin.getPartResLocByNumber(rm, "peculiarities", pec)));
      }

      BufferedImage skinImage = combineTextures(bodyImage, readBufferedImage(rm, skin.getPartResLocByNumber(rm, "torsos", -1)));
      skinImage = combineTextures(skinImage, faceImage);
      skinImage = combineTextures(skinImage, legsImage);
      skinImage = combineTextures(skinImage, shoesImage);
      skinImage = combineTextures(skinImage, jacketsImage);
      skinImage = combineTextures(skinImage, faceImage);
      skinImage = combineTextures(skinImage, hairImage);
      if (!listBuffers.isEmpty()) {
         for (BufferedImage buffer : listBuffers) {
            skinImage = combineTextures(skinImage, buffer);
         }
      }

      try {
         ImageIO.write(skinImage, "PNG", file);
         LogWriter.debug("Create new player skin: " + file.getAbsolutePath());
      } catch (Exception var15) {
      }

      SimpleTexture texture = new SimpleTexture(skin.getResLoc());
      TextureUtil.prepareImage(texture.getId(), skinImage.getWidth(), skinImage.getHeight());
      uploadBufferedImageContents(skinImage, texture.getId());
      tm.register(skin.getResLoc(), texture);
      createdSkins.add(skin.getResLoc());
      return skin.getResLoc();
   }

   private static BufferedImage readBufferedImage(ResourceManager rm, ResourceLocation resLoc) {
      if (resLoc == null) {
         return null;
      }

      InputStream imageStream = null;

      try {
         imageStream = ((Resource)rm.getResource(resLoc).get()).open();
         return ImageIO.read(imageStream);
      } catch (IOException e) {
         return null;
      } finally {
         IOUtils.closeQuietly(imageStream);
      }
   }

   private static void uploadBufferedImageContents(BufferedImage bufferedimage, int id) {
      int j = bufferedimage.getWidth();
      int k = bufferedimage.getHeight();
      int[] lvt_8_1_ = new int[j * k];
      bufferedimage.getRGB(0, 0, j, k, lvt_8_1_, 0, j);
      IntBuffer intbuffer = ByteBuffer.allocateDirect(4 * j * k).order(ByteOrder.nativeOrder()).asIntBuffer();
      intbuffer.put(lvt_8_1_);
      intbuffer.flip();
      RenderSystem.activeTexture(33984);
      RenderSystem.bindTexture(id);
      initTexture(intbuffer, j, k);
   }

   public static void initTexture(IntBuffer p_225685_0_, int p_225685_1_, int p_225685_2_) {
      GL11.glPixelStorei(3312, 0);
      GL11.glPixelStorei(3313, 0);
      GL11.glPixelStorei(3314, 0);
      GL11.glPixelStorei(3315, 0);
      GL11.glPixelStorei(3316, 0);
      GL11.glPixelStorei(3317, 4);
      GL11.glTexImage2D(3553, 0, 6408, p_225685_1_, p_225685_2_, 0, 32993, 33639, p_225685_0_);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10241, 9729);
   }

   private static BufferedImage colorTexture(BufferedImage buffer, Color color) {
      if (buffer != null && color != null) {
         for (int v = 0; v < buffer.getHeight(); v++) {
            for (int u = 0; u < buffer.getWidth(); u++) {
               int c = buffer.getRGB(u, v);
               int al = c >> 24 & 0xFF;
               if (al != 0) {
                  int r0 = c >> 16 & 0xFF;
                  int g0 = c >> 8 & 0xFF;
                  int b0 = c & 0xFF;
                  String a = Integer.toHexString(Math.min(al + color.getAlpha(), 255));
                  if (a.length() == 1) {
                     a = "0" + a;
                  }

                  String r = Integer.toHexString((r0 + color.getRed()) / 2);
                  if (r.length() == 1) {
                     r = "0" + r;
                  }

                  String g = Integer.toHexString((g0 + color.getGreen()) / 2);
                  if (g.length() == 1) {
                     g = "0" + g;
                  }

                  String b = Integer.toHexString((b0 + color.getBlue()) / 2);
                  if (b.length() == 1) {
                     b = "0" + b;
                  }

                  buffer.setRGB(u, v, (int)Long.parseLong(a + r + g + b, 16));
               }
            }
         }

         return buffer;
      } else {
         return buffer;
      }
   }

   private static BufferedImage combineTextures(BufferedImage buffer_0, BufferedImage buffer_1) {
      if (buffer_0 == null) {
         return buffer_1;
      }

      if (buffer_1 == null) {
         return buffer_0;
      }

      int w0 = buffer_0.getWidth();
      int w1 = buffer_1.getWidth();
      int h0 = buffer_0.getHeight();
      int h1 = buffer_1.getHeight();
      int w = Math.max(w0, w1);
      int h = Math.max(h0, h1);
      float sw0 = (float)w0 / w;
      float sh0 = (float)h0 / h;
      float sw1 = (float)w1 / w;
      float sh1 = (float)h1 / h;
      BufferedImage total = new BufferedImage(w, h, 6);

      for (int v = 0; v < h; v++) {
         for (int u = 0; u < w; u++) {
            int c0 = buffer_0.getRGB((int)(u * sw0), (int)(v * sh0));
            int a0 = c0 >> 24 & 0xFF;
            if (a0 != 0) {
               total.setRGB(u, v, c0);
            }

            int c1 = buffer_1.getRGB((int)(u * sw1), (int)(v * sh1));
            int a1 = c1 >> 24 & 0xFF;
            if (a1 != 0) {
               if (a1 == 255) {
                  total.setRGB(u, v, c1);
               } else {
                  int r0 = c0 >> 16 & 0xFF;
                  int g0 = c0 >> 8 & 0xFF;
                  int b0 = c0 & 0xFF;
                  int r1 = c1 >> 16 & 0xFF;
                  int g1 = c1 >> 8 & 0xFF;
                  int b1 = c1 & 0xFF;
                  String a = Integer.toHexString(Math.min(a0 + a1, 255));
                  if (a.length() == 1) {
                     a = "0" + a;
                  }

                  String r = Integer.toHexString((r0 + r1) / 2);
                  if (r.length() == 1) {
                     r = "0" + r;
                  }

                  String g = Integer.toHexString((g0 + g1) / 2);
                  if (g.length() == 1) {
                     g = "0" + g;
                  }

                  String b = Integer.toHexString((b0 + b1) / 2);
                  if (b.length() == 1) {
                     b = "0" + b;
                  }

                  total.setRGB(u, v, (int)Long.parseLong(a + r + g + b, 16));
               }
            }
         }
      }

      return total;
   }
}
