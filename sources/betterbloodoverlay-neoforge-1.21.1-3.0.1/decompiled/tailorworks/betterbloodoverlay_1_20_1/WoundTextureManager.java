package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WoundTextureManager {
   static final int TICKS_PER_PIXEL = 2;
   private static final int[] BLOOD_COLORS = new int[]{abgr(255, 204, 0, 0), abgr(255, 104, 0, 0), abgr(255, 51, 0, 0)};
   private static final float GEN_RED = 204.0F;
   private static final float CHEM_RED = BloodChemistry.redBlood(0.0F, 0.15F)[0] * 255.0F;

   public static WoundStore.ClientWound create(UUID uuid, WoundRecord wound, MobWoundProfiles.MobProfile profile) {
      return create(uuid, wound, profile, "wound/", BloodTypeRegistry.colorForUuid(uuid));
   }

   public static WoundStore.ClientWound createColored(UUID uuid, WoundRecord wound, MobWoundProfiles.MobProfile profile, float[] color) {
      return create(uuid, wound, profile, "wound/", color);
   }

   public static WoundStore.ClientWound createTextureless(WoundRecord wound) {
      WoundStore.ClientWound cw = new WoundStore.ClientWound(wound, null, null, new ArrayList<>(), MobWoundProfiles.PLAYER);
      cw.animationDone = true;
      return cw;
   }

   public static WoundStore.ClientWound createForCorpse(UUID uuid, WoundRecord wound) {
      return create(uuid, wound, MobWoundProfiles.PLAYER, "corpse_wound/", BloodTypeRegistry.RED);
   }

   private static WoundStore.ClientWound create(UUID uuid, WoundRecord wound, MobWoundProfiles.MobProfile profile, String prefix, float[] bloodColor) {
      NativeImage img = blankRGBA(profile.texW(), profile.texH());
      List<int[]> path = computePath(wound, profile);
      if (wound.category() == DamageCategory.BLOOD && !BloodTypeRegistry.isRed(bloodColor)) {
         recolorBlood(path, bloodColor);
      } else if (wound.category() == DamageCategory.BLOOD || wound.category() == DamageCategory.BULLET) {
         for (int[] px : path) {
            px[2] = driedColor(px[2], 0.0F, true);
         }
      }

      ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(
         "betterbloodoverlay_1_20_1", prefix + uuid.toString().replace("-", "") + "/" + wound.woundId()
      );
      DynamicTexture tex = new DynamicTexture(img);
      Minecraft.getInstance().getTextureManager().register(loc, tex);
      WoundStore.ClientWound cw = new WoundStore.ClientWound(wound, tex, loc, path, profile);
      cw.bloodColor = bloodColor;
      if (wound.category() != DamageCategory.BLOOD) {
         for (int[] px : path) {
            img.setPixelRGBA(px[0], px[1], px[2]);
         }

         tex.upload();
         cw.revealedPixels = path.size();
         cw.animationDone = true;
      }

      return cw;
   }

   public static void revealAll(WoundStore.ClientWound cw) {
      if (!cw.released && !cw.animationDone) {
         NativeImage img = cw.texture.getPixels();
         if (img != null) {
            for (int i = cw.revealedPixels; i < cw.dripPath.size(); i++) {
               int[] px = cw.dripPath.get(i);
               img.setPixelRGBA(px[0], px[1], px[2]);
            }

            cw.revealedPixels = cw.dripPath.size();
            cw.texture.upload();
            cw.animationDone = true;
         }
      }
   }

   public static void advanceAnimation(WoundStore.ClientWound cw, long now) {
      if (!cw.released && !cw.animationDone && !cw.isDry) {
         int target = (int)((float)(now - cw.createdAt) / 2.0F);
         if (target > cw.revealedPixels) {
            NativeImage img = cw.texture.getPixels();
            if (img != null) {
               int end = Math.min(target, cw.dripPath.size());

               for (int i = cw.revealedPixels; i < end; i++) {
                  int[] px = cw.dripPath.get(i);
                  img.setPixelRGBA(px[0], px[1], px[2]);
               }

               cw.revealedPixels = end;
               cw.texture.upload();
               if (cw.revealedPixels >= cw.dripPath.size()) {
                  cw.animationDone = true;
               }
            }
         }
      }
   }

   public static void updateDryness(WoundStore.ClientWound cw, long now) {
      if (!cw.released && cw.animationDone && !cw.isDry && cw.texture != null) {
         DamageCategory cat = cw.data.category();
         if (cat != DamageCategory.BURN) {
            long animEnd = cw.createdAt + cw.dripPath.size() * 2L;
            long elapsed = now - animEnd;
            if (elapsed >= 0L) {
               boolean bloodLike = cat == DamageCategory.BLOOD || cat == DamageCategory.BULLET;
               float progress = bloodLike
                  ? BloodChemistry.dryness((float)elapsed, cw.data.severity() * 1.5F)
                  : Math.min(1.0F, (float)elapsed / BloodConfig.bruiseAgeTicks());
               if (!(Math.abs(progress - cw.lastDryness) < 0.015F)) {
                  cw.lastDryness = progress;
                  NativeImage img = cw.texture.getPixels();
                  if (img != null) {
                     boolean colored = bloodLike && !BloodTypeRegistry.isRed(cw.bloodColor);

                     for (int[] px : cw.dripPath) {
                        int aged = colored ? driedColorHue(px[2], progress) : (bloodLike ? driedColor(px[2], progress) : agedBruiseColor(px[2], progress));
                        img.setPixelRGBA(px[0], px[1], aged);
                     }

                     cw.texture.upload();
                  }
               }
            }
         }
      }
   }

   public static void applyDryScar(WoundStore.ClientWound cw) {
      if (!cw.released && !cw.isDry) {
         cw.isDry = true;
         if (cw.texture != null) {
            NativeImage img = cw.texture.getPixels();
            if (img != null) {
               boolean colored = !BloodTypeRegistry.isRed(cw.bloodColor);
               int sr = 108;
               int sg = 54;
               int sb = 44;
               if (colored) {
                  sr = clamp8((int)(cw.bloodColor[0] * 102.0F));
                  sg = clamp8((int)(cw.bloodColor[1] * 102.0F));
                  sb = clamp8((int)(cw.bloodColor[2] * 102.0F));
               }

               for (int i = 0; i < cw.revealedPixels; i++) {
                  int[] px = cw.dripPath.get(i);
                  int oa = px[2] >>> 24 & 0xFF;
                  int na = Math.max(0, (int)(oa * 0.8F));
                  int scar = na << 24 | sb << 16 | sg << 8 | sr;
                  img.setPixelRGBA(px[0], px[1], scar);
               }

               cw.texture.upload();
            }
         }
      }
   }

   public static void release(WoundStore.ClientWound cw) {
      cw.released = true;
      if (cw.texture != null) {
         Minecraft.getInstance().getTextureManager().release(cw.texLocation);
         cw.texture.close();
      }
   }

   private static List<int[]> computePath(WoundRecord wound, MobWoundProfiles.MobProfile profile) {
      List<int[]> path = new ArrayList<>();
      List<MobWoundProfiles.WoundSite> sites = profile.sites().get(wound.limb());
      if (sites == null) {
         return path;
      }

      for (MobWoundProfiles.WoundSite site : sites) {
         int[] face = site.faceUvs()[Math.min(wound.faceIndex(), site.faceUvs().length - 1)];
         int fx = face[0];
         int fy = face[1];
         int fw = face[2];
         int fh = face[3];
         int sx = fx + Math.min(fw - 1, (int)(wound.normU() * fw));
         int sy = fy + Math.min(fh - 1, (int)(wound.normV() * fh));

         path.addAll(
            switch (wound.category()) {
               case BLOOD -> wound.shape() == WoundShape.PUNCTURE
                  ? bulletPath(sx, sy, fx, fy, fw, fh, wound.seed(), wound.severity())
                  : bloodPath(sx, sy, fx, fy, fw, fh, wound.seed(), wound.severity(), wound.shape());
               case BURN -> burnPath(sx, sy, fx, fy, fw, fh, wound.severity(), wound.seed());
               case BRUISE -> bruisePath(sx, sy, fx, fy, fw, fh, wound.severity());
               case BULLET -> bulletPath(sx, sy, fx, fy, fw, fh, wound.seed(), wound.severity());
            }
         );
      }

      return path;
   }

   private static List<int[]> bloodPath(int sx, int sy, int fx, int fy, int fw, int fh, long seed, float severity, WoundShape shape) {
      List<int[]> path = new ArrayList<>();
      Random rng = new Random(seed);
      int bottom = fy + fh;
      boolean chop = shape == WoundShape.CHOP;
      int poolR = severity > 0.6F ? 2 : (severity > 0.28F ? 1 : 0);
      if (chop) {
         poolR = Math.min(3, poolR + 1);
      }

      for (int pdx = -poolR; pdx <= poolR; pdx++) {
         for (int pdy = 0; pdy <= poolR && sy + pdy < bottom; pdy++) {
            double dist = Math.sqrt((double)pdx * pdx + (double)pdy * pdy);
            if (!(dist > poolR + 0.6)) {
               int px = Math.max(fx, Math.min(fx + fw - 1, sx + pdx));
               int a = (int)(255.0 * Math.max(0.35, 1.0 - dist / (poolR + 1.0)));
               int vR = Math.max(32, Math.min(255, (BLOOD_COLORS[0] & 0xFF) + rng.nextInt(40) - 20));
               path.add(new int[]{px, sy + pdy, abgr(a, vR, 0, 0)});
            }
         }
      }

      boolean heavy = severity > 0.62F;
      float bleedChance = 0.16F + severity * 0.62F + (chop ? 0.14F : 0.0F);
      boolean wideColumn = severity > 0.32F || chop;
      int x = sx;
      int x2 = Math.max(fx, Math.min(fx + fw - 1, sx + (rng.nextBoolean() ? 1 : -1)));
      int y = sy + poolR + 1;
      int nextClot = !chop && !heavy ? 2 + rng.nextInt(4) : 1 + rng.nextInt(3);

      while (y < bottom) {
         double t = (double)(y - sy) / Math.max(1, bottom - sy);
         int col = t < 0.25 ? 0 : (t < 0.6 ? 1 : 2);
         int baseR = BLOOD_COLORS[col] & 0xFF;
         int varyR = Math.max(24, Math.min(255, baseR + rng.nextInt(48) - 24));
         int varyA = 168 + rng.nextInt(88);
         if (rng.nextFloat() < 0.06F) {
            varyA = 64 + rng.nextInt(48);
         }

         path.add(new int[]{x, y, abgr(varyA, varyR, 0, 0)});
         if (wideColumn && x2 != x) {
            int vR2 = Math.max(24, Math.min(255, baseR + rng.nextInt(32)));
            path.add(new int[]{x2, y, abgr(128 + rng.nextInt(85), vR2, 0, 0)});
         }

         if (rng.nextFloat() < bleedChance) {
            int dir = rng.nextBoolean() ? 1 : -1;
            int side = x + dir;
            if (side >= fx && side < fx + fw) {
               int vR3 = Math.max(24, Math.min(255, baseR + rng.nextInt(32)));
               int a3 = 56 + rng.nextInt(96);
               path.add(new int[]{side, y, abgr(a3, vR3, 0, 0)});
               if (severity > 0.45F && rng.nextFloat() < 0.4F) {
                  int side2 = side + dir;
                  if (side2 >= fx && side2 < fx + fw) {
                     path.add(new int[]{side2, y, abgr(32 + rng.nextInt(48), vR3, 0, 0)});
                  }
               }
            }
         }

         if (--nextClot <= 0) {
            nextClot = !chop && !heavy ? 3 + rng.nextInt(5) : 2 + rng.nextInt(3);
            int clotDir = rng.nextBoolean() ? 1 : -1;
            int cx2 = x + clotDir;
            if (cx2 >= fx && cx2 < fx + fw) {
               int vRc = Math.max(32, Math.min(255, baseR + rng.nextInt(24)));
               path.add(new int[]{cx2, y, abgr(204 + rng.nextInt(51), vRc, 0, 0)});
               int cx3 = Math.max(fx, Math.min(fx + fw - 1, x + clotDir * 2));
               if (cx3 != cx2) {
                  path.add(new int[]{cx3, y, abgr(136 + rng.nextInt(51), vRc, 0, 0)});
               }
            }
         }

         float w = rng.nextFloat();
         float dc = 0.16F + severity * 0.12F;
         if (w < dc && x > fx) {
            x--;
            if (wideColumn) {
               x2 = Math.max(fx, x2 - 1);
            }
         } else if (w < dc * 2.0F && x < fx + fw - 1) {
            x++;
            if (wideColumn) {
               x2 = Math.min(fx + fw - 1, x2 + 1);
            }
         }

         y++;
      }

      return path;
   }

   private static List<int[]> burnPath(int cx, int cy, int fx, int fy, int fw, int fh, float severity, long seed) {
      List<int[]> path = new ArrayList<>();
      Random rng = new Random(seed);
      int maxRadius = Math.max(2, Math.round(Math.min(fw, fh) * 0.42F));
      int baseRadius = Math.min(maxRadius, Math.max(2, Math.round(severity * (Math.min(fw, fh) / 2.0F + 2.5F))));
      int ANGLES = 32;
      float[] radProfile = new float[32];
      int lobes = 3 + rng.nextInt(3);
      float lobePhase = rng.nextFloat() * (float) (Math.PI * 2);

      for (int i = 0; i < 32; i++) {
         double angle = i * 2.0 * Math.PI / 32.0;
         float lobe = 0.85F + 0.15F * (float)Math.sin(lobes * angle + lobePhase);
         float rough = 0.9F + rng.nextFloat() * 0.2F;
         radProfile[i] = baseRadius * lobe * rough;
      }

      int search = baseRadius + 2;

      for (int dy = -search; dy <= search; dy++) {
         for (int dx = -search; dx <= search; dx++) {
            int px = cx + dx;
            int py = cy + dy;
            if (px >= fx && px < fx + fw && py >= fy && py < fy + fh) {
               double dist = Math.sqrt((double)dx * dx + (double)dy * dy);
               double angle = Math.atan2(dy, dx) + Math.PI;
               int ai = (int)(angle / (Math.PI * 2) * 32.0) % 32;
               float effR = radProfile[ai];
               if (!(dist > effR)) {
                  double rel = dist / effR;
                  int a;
                  int r;
                  int g;
                  int b;
                  if (rel < 0.2) {
                     a = 255;
                     r = 204 + rng.nextInt(34);
                     g = 85 + rng.nextInt(42);
                     b = 8 + rng.nextInt(8);
                  } else if (rel < 0.48) {
                     a = 240;
                     r = 114 + rng.nextInt(46);
                     g = 38 + rng.nextInt(24);
                     b = 5 + rng.nextInt(6);
                  } else if (rel < 0.76) {
                     a = 200;
                     r = 51 + rng.nextInt(28);
                     g = 22 + rng.nextInt(16);
                     b = 6 + rng.nextInt(4);
                  } else {
                     a = 112 + rng.nextInt(40);
                     r = 34 + rng.nextInt(20);
                     g = 18 + rng.nextInt(10);
                     b = 6;
                  }

                  path.add(new int[]{px, py, abgr(a, r, g, b)});
               }
            }
         }
      }

      return path;
   }

   private static List<int[]> bruisePath(int cx, int cy, int fx, int fy, int fw, int fh, float severity) {
      List<int[]> path = new ArrayList<>();
      int maxRadius = Math.max(2, Math.round(Math.min(fw, fh) * 0.42F));
      int radius = Math.min(maxRadius, Math.max(2, Math.round(severity * (Math.min(fw, fh) / 2.0F + 2.0F))));

      for (int dy = -radius; dy <= radius; dy++) {
         for (int dx = -radius; dx <= radius; dx++) {
            int px = cx + dx;
            int py = cy + dy;
            if (px >= fx && px < fx + fw && py >= fy && py < fy + fh) {
               double dist = Math.sqrt((double)dx * dx + (double)dy * dy);
               if (!(dist > radius)) {
                  double rel = dist / radius;
                  int a = rel < 0.35 ? 255 : (rel < 0.65 ? 238 : (rel < 0.85 ? 204 : 153));
                  int r = rel < 0.35 ? 85 : (rel < 0.65 ? 69 : 53);
                  int g = rel < 0.35 ? 0 : (rel < 0.65 ? 8 : 24);
                  int b = rel < 0.35 ? 204 : (rel < 0.65 ? 170 : (rel < 0.85 ? 144 : 120));
                  path.add(new int[]{px, py, abgr(a, r, g, b)});
               }
            }
         }
      }

      return path;
   }

   private static List<int[]> bulletPath(int sx, int sy, int fx, int fy, int fw, int fh, long seed, float severity) {
      List<int[]> path = new ArrayList<>();
      Random rng = new Random(seed);
      int bottom = fy + fh;
      int holeR = Math.max(0, Math.min(2, Math.round(severity * 2.0F)));

      for (int dy = -holeR; dy <= holeR; dy++) {
         for (int dx = -holeR; dx <= holeR; dx++) {
            int px = sx + dx;
            int py = sy + dy;
            if (px >= fx && px < fx + fw && py >= fy && py < fy + fh) {
               double dist = Math.sqrt((double)dx * dx + (double)dy * dy);
               if (!(dist > holeR + 0.4)) {
                  if (!(dist <= holeR - 0.5) && holeR != 0) {
                     path.add(new int[]{px, py, abgr(240, 110 + rng.nextInt(34), 5, 5)});
                  } else {
                     path.add(new int[]{px, py, abgr(255, 22 + rng.nextInt(14), 7, 7)});
                  }
               }
            }
         }
      }

      int specks = 3 + rng.nextInt(4);

      for (int i = 0; i < specks; i++) {
         int px = sx + rng.nextInt(holeR * 2 + 3) - (holeR + 1);
         int py = sy + rng.nextInt(holeR * 2 + 3) - (holeR + 1);
         if (px >= fx && px < fx + fw && py >= fy && py < fy + fh) {
            path.add(new int[]{px, py, abgr(128 + rng.nextInt(80), 136 + rng.nextInt(36), 5, 5)});
         }
      }

      int trickle = Math.max(2, Math.round(severity * fh * 0.45F));
      int tx = sx;

      for (int i = 1; i <= trickle && sy + i < bottom; i++) {
         int a = Math.max(64, 208 - i * 12);
         int r = 136 + rng.nextInt(40);
         path.add(new int[]{tx, sy + i, abgr(a, r, 2, 2)});
         if (rng.nextFloat() < 0.25F && tx > fx) {
            tx--;
         } else if (rng.nextFloat() < 0.25F && tx < fx + fw - 1) {
            tx++;
         }
      }

      return path;
   }

   private static List<int[]> scarPath(int cx, int cy, int fx, int fy, int fw, int fh, long seed, float severity) {
      List<int[]> path = new ArrayList<>();
      Random rng = new Random(seed);
      int scarLen = Math.max(3, (int)(severity * fh * 0.75F));
      float angle = (rng.nextFloat() - 0.5F) * 1.4F;
      float cos = (float)Math.cos(angle);
      float sin = (float)Math.sin(angle);

      for (int i = 0; i < scarLen; i++) {
         float prog = (float)i / scarLen;
         float curve = (float)Math.sin(prog * Math.PI) * 0.5F;
         int px = cx + Math.round((i - scarLen / 2.0F) * cos + curve * sin);
         int py = cy + Math.round((i - scarLen / 2.0F) * sin - curve * cos);
         if (px >= fx && px < fx + fw && py >= fy && py < fy + fh) {
            float edge = 1.0F - Math.abs(prog - 0.5F) * 2.0F;
            int r = Math.min(255, 153 + (int)(edge * 68.0F) + rng.nextInt(32));
            int g = Math.min(255, 119 + (int)(edge * 34.0F) + rng.nextInt(24));
            int bv = Math.min(255, 117 + (int)(edge * 34.0F) + rng.nextInt(24));
            path.add(new int[]{px, py, abgr(255, r, g, bv)});
            if (severity > 0.4F) {
               int px2 = px + Math.round(sin);
               int py2 = py - Math.round(cos);
               if (px2 >= fx && px2 < fx + fw && py2 >= fy && py2 < fy + fh) {
                  int r2 = Math.min(255, 136 + rng.nextInt(34));
                  int g2 = Math.min(255, 104 + rng.nextInt(24));
                  int b2 = Math.min(255, 102 + rng.nextInt(24));
                  path.add(new int[]{px2, py2, abgr(204, r2, g2, b2)});
               }
            }
         }
      }

      return path;
   }

   private static int driedColor(int freshABGR, float dryness) {
      return driedColor(freshABGR, dryness, false);
   }

   private static int driedColor(int freshABGR, float dryness, boolean fromGenerated) {
      int a = freshABGR >>> 24 & 0xFF;
      float k = (freshABGR & 0xFF) / (fromGenerated ? 204.0F : CHEM_RED);
      float[] c = BloodChemistry.redBlood(dryness, 0.15F * (1.0F - dryness));
      return abgr(a, clamp8((int)(c[0] * k * 255.0F)), clamp8((int)(c[1] * k * 255.0F)), clamp8((int)(c[2] * k * 255.0F)));
   }

   private static int driedColorHue(int freshABGR, float dryness) {
      int a = freshABGR >> 24 & 0xFF;
      int b = freshABGR >> 16 & 0xFF;
      int g = freshABGR >> 8 & 0xFF;
      int r = freshABGR & 0xFF;
      float dark = 1.0F - dryness * 0.35F;
      float desat = dryness * 0.25F;
      float lum = 0.3F * r + 0.59F * g + 0.11F * b;
      int nr = clamp8((int)((r + (lum - r) * desat) * dark));
      int ng = clamp8((int)((g + (lum - g) * desat) * dark));
      int nb = clamp8((int)((b + (lum - b) * desat) * dark));
      return abgr(a, nr, ng, nb);
   }

   private static int clamp8(int v) {
      return Math.max(0, Math.min(255, v));
   }

   private static int agedBruiseColor(int freshABGR, float age) {
      int a = freshABGR >> 24 & 0xFF;
      int b = freshABGR >> 16 & 0xFF;
      int g = freshABGR >> 8 & 0xFF;
      int r = freshABGR & 0xFF;
      int tr = 112;
      int tg = 104;
      int tb = 36;
      int na = (int)(a * (1.0F - age * 0.45F));
      return abgr(na, r + (int)((tr - r) * age), g + (int)((tg - g) * age), b + (int)((tb - b) * age));
   }

   private static NativeImage blankRGBA(int w, int h) {
      NativeImage img = new NativeImage(Format.RGBA, w, h, false);

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            img.setPixelRGBA(x, y, 0);
         }
      }

      return img;
   }

   private static int abgr(int a, int r, int g, int b) {
      return BloodColors.abgr(a, r, g, b);
   }

   private static void recolorBlood(List<int[]> path, float[] c) {
      for (int[] px : path) {
         int col = px[2];
         int a = col >>> 24 & 0xFF;
         int lum = col & 0xFF;
         int r = Math.max(0, Math.min(255, Math.round(lum * c[0])));
         int g = Math.max(0, Math.min(255, Math.round(lum * c[1])));
         int b = Math.max(0, Math.min(255, Math.round(lum * c[2])));
         px[2] = abgr(a, r, g, b);
      }
   }
}
