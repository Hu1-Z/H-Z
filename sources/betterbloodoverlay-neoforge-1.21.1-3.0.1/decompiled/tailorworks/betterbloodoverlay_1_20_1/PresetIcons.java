package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PresetIcons {
   public static final int COUNT = 8;
   public static final String[] NAMES = new String[]{
      "Drip particles", "Damage vignette", "Screen splatter", "Ground pools", "Wall splatter", "Bloody weapons", "Blood on skin overlay", "Blood trails"
   };
   private static ResourceLocation[] icons;
   public static final int EXTRA_COUNT = 6;
   private static ResourceLocation[] extra;

   public static ResourceLocation get(int index) {
      ensure();
      return icons[index];
   }

   public static ResourceLocation getExtra(int index) {
      if (extra == null) {
         extra = new ResourceLocation[6];
         NativeImage[] imgs = new NativeImage[]{drawScreenBlood(), drawWriting(), drawBulletHole(), drawHealMist(), drawKillFeedback(), drawEpicFight()};

         for (int i = 0; i < 6; i++) {
            extra[i] = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "setup/xicon_" + i);
            Minecraft.getInstance().getTextureManager().register(extra[i], new DynamicTexture(imgs[i]));
         }
      }

      return extra[index];
   }

   private static void ensure() {
      if (icons == null) {
         icons = new ResourceLocation[8];
         NativeImage[] imgs = new NativeImage[]{
            drawDrips(), drawVignette(), drawScreenSplat(), drawPool(), drawWallSplat(), drawWeapon(), drawOverlay(), drawTrails()
         };

         for (int i = 0; i < 8; i++) {
            icons[i] = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "setup/icon_" + i);
            Minecraft.getInstance().getTextureManager().register(icons[i], new DynamicTexture(imgs[i]));
         }
      }
   }

   private static NativeImage drawDrips() {
      NativeImage img = blank();
      drop(img, 9, 6);
      drop(img, 20, 12);
      drop(img, 14, 21);
      return img;
   }

   private static void drop(NativeImage img, int cx, int cy) {
      px(img, cx, cy - 3, 176, 192);
      px(img, cx, cy - 2, 208, 200);
      fillCircle(img, cx, cy, 2, 232, 204);
      px(img, cx - 1, cy - 1, 255, 226);
   }

   private static NativeImage drawVignette() {
      NativeImage img = blank();

      for (int y = 0; y < 32; y++) {
         for (int x = 0; x < 32; x++) {
            double dx = (x - 15.5) / 15.5;
            double dy = (y - 15.5) / 15.5;
            double dist = Math.sqrt(dx * dx + dy * dy);
            double edge = Math.max(0.0, (dist - 0.45) / 0.75);
            int a = (int)(Math.min(1.0, Math.pow(edge, 1.5)) * 235.0);
            if (a > 8) {
               img.setPixelRGBA(x, y, abgr(a, 132, 2, 2));
            }
         }
      }

      return img;
   }

   private static NativeImage drawScreenSplat() {
      NativeImage img = blank();
      Random rng = new Random(24301L);
      fillCircle(img, 15, 12, 6, 216, 168);
      fillCircle(img, 11, 10, 3, 224, 184);
      fillCircle(img, 20, 14, 3, 208, 160);

      for (int i = 0; i < 3; i++) {
         int x = 10 + i * 5 + rng.nextInt(2);
         int len = 6 + rng.nextInt(7);

         for (int j = 0; j < len; j++) {
            int a = 200 - j * 12;
            if (a < 40) {
               break;
            }

            px(img, x, 17 + j, a, 160 + rng.nextInt(40));
         }
      }

      return img;
   }

   private static NativeImage drawPool() {
      NativeImage img = blank();
      Random rng = new Random(45325L);

      for (int y = 14; y <= 26; y++) {
         double rel = (y - 20.0) / 6.5;
         int half = (int)(13.0 * Math.sqrt(Math.max(0.0, 1.0 - rel * rel)));

         for (int x = 16 - half; x <= 16 + half; x++) {
            if (x >= 0 && x <= 31) {
               int edge = Math.min(Math.abs(x - (16 - half)), Math.abs(x - (16 + half)));
               int a = edge == 0 ? 144 : 224;
               img.setPixelRGBA(x, y, abgr(a, 134 + rng.nextInt(32), 2, 2));
            }
         }
      }

      return img;
   }

   private static NativeImage drawWallSplat() {
      NativeImage img = blank();
      Random rng = new Random(20903L);
      fillCircle(img, 16, 15, 3, 224, 176);

      for (int i = 0; i < 16; i++) {
         double ang = rng.nextDouble() * 2.0 * Math.PI;
         double dist = 4.0 + rng.nextDouble() * 9.0;
         int x = 16 + (int)(Math.cos(ang) * dist);
         int y = 15 + (int)(Math.sin(ang) * dist);
         if (x >= 0 && x <= 31 && y >= 0 && y <= 31) {
            px(img, x, y, 128 + rng.nextInt(112), 150 + rng.nextInt(48));
         }
      }

      return img;
   }

   private static NativeImage drawWeapon() {
      NativeImage img = blank();

      for (int i = 0; i < 14; i++) {
         int x = 24 - i;
         int y = 5 + i;
         gray(img, x, y, 232);
         gray(img, x + 1, y, 200);
      }

      for (int j = -2; j <= 2; j++) {
         gray(img, 11 + j, 18 + j, 154);
         gray(img, 12 + j, 18 + j, 154);
      }

      for (int i = 0; i < 5; i++) {
         int x = 9 - i;
         int y = 20 + i;
         px2(img, x, y, 255, 107, 70, 33);
         px2(img, x + 1, y, 255, 89, 56, 27);
      }

      for (int i = 3; i < 12; i += 2) {
         int x = 24 - i;
         int y = 6 + i;
         px(img, x - 1, y + 1, 216, 180);
      }

      drop(img, 17, 22);
      drop(img, 22, 27);
      return img;
   }

   private static NativeImage drawOverlay() {
      NativeImage img = blank();

      for (int y = 8; y <= 24; y++) {
         for (int x = 8; x <= 20; x++) {
            gray(img, x, y, 110);
         }
      }

      for (int y = 6; y <= 22; y++) {
         for (int x = 12; x <= 24; x++) {
            gray(img, x, y, 166);
         }
      }

      fillCircle(img, 18, 12, 3, 224, 192);
      px(img, 19, 16, 192, 176);
      px(img, 18, 18, 144, 160);
      return img;
   }

   private static NativeImage drawTrails() {
      NativeImage img = blank();
      int[][] steps = new int[][]{{7, 25, 240}, {12, 21, 208}, {16, 16, 176}, {20, 12, 144}, {24, 8, 96}};
      boolean left = false;

      for (int[] s : steps) {
         int off = left ? -2 : 2;
         left = !left;
         fillCircle(img, s[0] + off, s[1], 2, s[2], 196);
         px(img, s[0] + off, s[1] - 2, Math.max(64, s[2] - 32), 176);
      }

      return img;
   }

   private static NativeImage drawScreenBlood() {
      NativeImage img = blank();

      for (int i = 4; i <= 27; i++) {
         gray(img, i, 4, 80);
         gray(img, i, 27, 80);
         gray(img, 4, i, 80);
         gray(img, 27, i, 80);
      }

      fillCircle(img, 7, 7, 5, 216, 176);
      fillCircle(img, 25, 6, 4, 200, 168);
      fillCircle(img, 6, 25, 4, 192, 160);
      fillCircle(img, 26, 26, 3, 184, 156);
      Random rng = new Random(2832L);

      for (int i = 0; i < 4; i++) {
         int x = 6 + i * 6;
         int len = 5 + rng.nextInt(6);

         for (int j = 0; j < len; j++) {
            px(img, x, 11 + j, 192 - j * 12, 168);
         }
      }

      return img;
   }

   private static NativeImage drawWriting() {
      NativeImage img = blank();

      for (int i = 0; i < 12; i++) {
         fillCircle(img, 9 + i / 2, 8 + i, 1, 224 - i * 4, 192);
      }

      for (int i = 0; i < 10; i++) {
         fillCircle(img, 15 + i, 19 - i, 1, 224 - i * 6, 192);
      }

      px(img, 9, 21, 160, 176);
      px(img, 10, 22, 112, 160);
      px(img, 24, 11, 144, 176);
      return img;
   }

   private static NativeImage drawBulletHole() {
      NativeImage img = blank();
      fillCircle(img, 16, 16, 6, 255, 154);
      recolorGray(img, 16, 16, 6, 154);

      for (int dy = -4; dy <= 4; dy++) {
         for (int dx = -4; dx <= 4; dx++) {
            if (dx * dx + dy * dy <= 16) {
               px2(img, 16 + dx, 16 + dy, 255, 38, 32, 30);
            }
         }
      }

      int[][] dirs = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
      Random rng = new Random(32945L);

      for (int[] d : dirs) {
         int len = 5 + rng.nextInt(5);

         for (int j = 5; j < 5 + len; j++) {
            px2(img, 16 + d[0] * j, 16 + d[1] * j, 224, 58, 51, 48);
         }
      }

      return img;
   }

   private static NativeImage drawHealMist() {
      NativeImage img = blank();
      fillCircle(img, 16, 24, 3, 192, 176);
      Random rng = new Random(20129L);

      for (int i = 0; i < 22; i++) {
         int y = 6 + rng.nextInt(16);
         int spread = 2 + (22 - y) / 3;
         int x = 16 + rng.nextInt(spread * 2 + 1) - spread;
         int a = Math.max(48, 192 - (24 - y) * 6);
         px2(img, x, y, a, 224, 20, 20);
      }

      return img;
   }

   private static NativeImage drawKillFeedback() {
      NativeImage img = blank();
      fillCircle(img, 16, 16, 4, 232, 192);
      Random rng = new Random(61453L);

      for (int i = 0; i < 8; i++) {
         double ang = i * Math.PI / 4.0 + 0.15;
         int len = 8 + rng.nextInt(5);

         for (int j = 3; j < len; j++) {
            int x = 16 + (int)(Math.cos(ang) * j);
            int y = 16 + (int)(Math.sin(ang) * j);
            px(img, x, y, Math.max(64, 224 - j * 12), 192);
         }
      }

      return img;
   }

   private static NativeImage drawEpicFight() {
      NativeImage img = blank();

      for (int i = 0; i < 20; i++) {
         gray(img, 7 + i, 26 - i, 218);
         gray(img, 8 + i, 26 - i, 176);
      }

      for (int i = 0; i < 20; i++) {
         gray(img, 6 + i, 7 + i, 218);
         gray(img, 7 + i, 7 + i, 176);
      }

      for (int i = 0; i < 12; i++) {
         fillCircle(img, 10 + i, 20 - i, 1, 224 - i * 6, 196);
      }

      return img;
   }

   private static void recolorGray(NativeImage img, int cx, int cy, int r, int v) {
      for (int dy = -r; dy <= r; dy++) {
         for (int dx = -r; dx <= r; dx++) {
            int d2 = dx * dx + dy * dy;
            if (d2 <= r * r && d2 > (r - 2) * (r - 2)) {
               gray(img, cx + dx, cy + dy, v);
            }
         }
      }
   }

   private static NativeImage blank() {
      NativeImage img = new NativeImage(Format.RGBA, 32, 32, false);

      for (int y = 0; y < 32; y++) {
         for (int x = 0; x < 32; x++) {
            img.setPixelRGBA(x, y, 0);
         }
      }

      return img;
   }

   private static void px(NativeImage img, int x, int y, int a, int red) {
      if (x >= 0 && x <= 31 && y >= 0 && y <= 31) {
         img.setPixelRGBA(x, y, abgr(a, red, 2, 2));
      }
   }

   private static void px2(NativeImage img, int x, int y, int a, int r, int g, int b) {
      if (x >= 0 && x <= 31 && y >= 0 && y <= 31) {
         img.setPixelRGBA(x, y, abgr(a, r, g, b));
      }
   }

   private static void gray(NativeImage img, int x, int y, int v) {
      if (v != 0) {
         px2(img, x, y, 255, v, v, v + 8 > 255 ? 255 : v + 8);
      }
   }

   private static void fillCircle(NativeImage img, int cx, int cy, int r, int a, int red) {
      for (int dy = -r; dy <= r; dy++) {
         for (int dx = -r; dx <= r; dx++) {
            if (dx * dx + dy * dy <= r * r) {
               px(img, cx + dx, cy + dy, a, red);
            }
         }
      }
   }

   private static int abgr(int a, int r, int g, int b) {
      return BloodColors.abgr(a, r, g, b);
   }
}
