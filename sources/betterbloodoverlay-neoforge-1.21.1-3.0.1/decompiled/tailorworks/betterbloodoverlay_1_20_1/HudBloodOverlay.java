package tailorworks.betterbloodoverlay_1_20_1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", bus = Bus.MOD, value = Dist.CLIENT)
public class HudBloodOverlay {
   private static final Random RNG = new Random();
   private static final List<HudBloodOverlay.Splat> splats = new ArrayList<>();
   private static final int MAX_SPLATS = 24;
   private static long lastSelfMs = 0L;
   private static float submergeBlood = 0.0F;
   private static float bloodLoss = 0.0F;
   private static final float[] STEP_A = new float[]{0.0F, 0.45F, 0.72F, 0.9F};

   public static float bloodLoss() {
      return bloodLoss;
   }

   static void debugSetBloodLoss(float v) {
      bloodLoss = v;
   }

   private static boolean shockOn() {
      try {
         return (Boolean)BloodConfig.CLIENT.shockEffects.get();
      } catch (Exception e) {
         return true;
      }
   }

   static boolean selfSpatterOn() {
      try {
         return (Boolean)BloodConfig.CLIENT.selfSpatter.get();
      } catch (Exception e) {
         return true;
      }
   }

   public static void spatterOnScreen(float sx, float sy, float vol, float speed, float[] color) {
      if (BloodVisuals.screenSplats() && selfSpatterOn() && !(vol < 0.25F)) {
         long nowMs = System.currentTimeMillis();
         if (nowMs - lastSelfMs >= 150L || !(RNG.nextFloat() < 0.6F)) {
            lastSelfMs = nowMs;
            float r = Math.max(0.6F, Math.min(5.5F, 0.8F + (float)Math.cbrt(vol) * 1.6F + speed * 2.0F));
            add(sx, sy, r, color, 4200 + RNG.nextInt(1800), 1.0F);
         }
      }
   }

   public static void triggerBloodyHands(float strength) {
   }

   public static void dripOnScreen() {
      dripOnScreen(BloodTypeRegistry.RED, 1.0F);
   }

   public static void dripOnScreen(float[] color, float vol) {
      if (BloodVisuals.screenSplats() && selfSpatterOn()) {
         add(0.25F + RNG.nextFloat() * 0.5F, 0.05F + RNG.nextFloat() * 0.25F, 1.6F + (float)Math.cbrt(vol) * 1.4F, color, 5000 + RNG.nextInt(1500), 1.0F);
      }
   }

   public static void notifyWound(UUID uuid, WoundRecord wound) {
      if (BloodVisuals.screenSplats()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.player.getUUID().equals(uuid)) {
            if (wound.category() == DamageCategory.BLOOD) {
               boolean head = wound.limb() == Limb.HEAD;
               if (head || !(wound.severity() < 0.6F)) {
                  float[] own = BloodTypeRegistry.colorFor(mc.player.getType());
                  int n = head ? 1 + Math.round(wound.severity() * 2.0F) : 1;

                  for (int i = 0; i < n; i++) {
                     add(
                        0.15F + RNG.nextFloat() * 0.7F,
                        head ? 0.02F + RNG.nextFloat() * 0.2F : 0.2F + RNG.nextFloat() * 0.6F,
                        2.0F + wound.severity() * 3.0F,
                        own,
                        5500 + RNG.nextInt(2000),
                        1.0F
                     );
                  }
               }
            }
         }
      }
   }

   private static void add(float sx, float sy, float r, float[] color, float lifeMs, float scale) {
      HudBloodOverlay.Splat s = new HudBloodOverlay.Splat();
      s.nx = Math.max(0.03F, Math.min(0.97F, sx));
      s.ny = Math.max(0.02F, Math.min(0.97F, sy));
      s.color = color == null ? BloodTypeRegistry.RED : color;
      s.born = System.currentTimeMillis();
      s.lifeMs = lifeMs;
      s.scale = scale;
      build(s, r, RNG.nextLong());
      splats.add(s);

      while (splats.size() > 24) {
         splats.remove(0);
      }
   }

   private static void build(HudBloodOverlay.Splat s, float r, long seed) {
      Random g = new Random(seed);
      List<Integer> cells = new ArrayList<>();
      int R = (int)Math.ceil(r) + 1;
      int[] bottom = new int[2 * R + 1];
      Arrays.fill(bottom, Integer.MIN_VALUE);

      for (int dy = -R; dy <= R; dy++) {
         for (int dx = -R; dx <= R; dx++) {
            double d = Math.sqrt(dx * dx + dy * dy * 1.15) + (g.nextDouble() - 0.5) * 0.9;
            int step = d <= r - 0.4 ? 3 : (d <= r + 0.5 ? 2 : 0);
            if (step != 0) {
               cells.add(pack(dx, dy, step));
               if (step == 3) {
                  bottom[dx + R] = Math.max(bottom[dx + R], dy);
               }
            }
         }
      }

      if (cells.isEmpty()) {
         cells.add(pack(0, 0, 3));
      }

      int sats = (int)(r * 0.8F) + g.nextInt(2);

      for (int k = 0; k < sats; k++) {
         double a = g.nextDouble() * Math.PI * 2.0;
         double dist = r + 1.5 + g.nextDouble() * (2.0F + r);
         int x = (int)Math.round(Math.cos(a) * dist);
         int y = (int)Math.round(Math.sin(a) * dist);
         cells.add(pack(x, y, g.nextFloat() < 0.6F ? 3 : 2));
      }

      s.cells = cells.stream().mapToInt(Integer::intValue).toArray();
      int nr = r < 1.8F ? 0 : 1 + g.nextInt(r > 3.5F ? 3 : 2);
      s.runners = new int[nr][];

      for (int k = 0; k < nr; k++) {
         int x = -R + 1 + g.nextInt(Math.max(1, 2 * R - 1));
         int y0 = bottom[x + R] == Integer.MIN_VALUE ? 0 : bottom[x + R];
         int len = 3 + g.nextInt(4 + (int)(r * 3.0F));
         s.runners[k] = new int[]{x, y0 + 1, len, 120 + g.nextInt(260)};
      }
   }

   private static int pack(int dx, int dy, int step) {
      return (dx & 0xFF) << 16 | (dy & 0xFF) << 8 | step;
   }

   public static void tick(Minecraft mc, long now) {
      if (mc.player != null) {
         if (!splats.isEmpty() && mc.level != null && (mc.player.isUnderWater() || mc.level.isRainingAt(BlockPos.containing(mc.player.getEyePosition())))) {
            long nowMs = System.currentTimeMillis();

            for (HudBloodOverlay.Splat s : splats) {
               s.lifeMs = Math.min(s.lifeMs, (float)(nowMs - s.born) + 2500.0F);
            }
         }

         if (!mc.player.isAlive()) {
            bloodLoss = 0.0F;
         } else {
            float bleed = 0.0F;

            for (WoundStore.ClientWound cw : WoundStore.getWounds(mc.player.getUUID())) {
               if (!cw.isDry && !cw.smear && (cw.data.category() == DamageCategory.BLOOD || cw.data.category() == DamageCategory.BULLET)) {
                  long age = now - cw.createdAt;
                  if (age <= 200L) {
                     float sev = cw.data.severity();
                     bleed += sev > 0.72F && age < 140L ? sev * 2.2F : sev;
                  }
               }
            }

            if (bleed > 0.0F) {
               bloodLoss = Math.min(1.0F, bloodLoss + bleed * 0.0012F);
            } else {
               bloodLoss = Math.max(0.0F, bloodLoss - 4.0E-4F);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRegisterOverlays(RegisterGuiLayersEvent event) {
      event.registerAboveAll(
         ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "blood_overlay"),
         (graphics, delta) -> render(graphics, graphics.guiWidth(), graphics.guiHeight())
      );
   }

   private static void render(GuiGraphics gfx, int width, int height) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.options.hideGui) {
         if (WoundStore.hasServerMod()) {
            int px = Math.max(1, Math.round(height / 110.0F));
            long nowMs = System.currentTimeMillis();
            gfx.drawManaged(() -> {
               if (BloodVisuals.bloodScreen()) {
                  float target = mc.player.isUnderWater() ? BloodDecalManager.waterBloodAt(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ()) : 0.0F;
                  submergeBlood = submergeBlood + (target - submergeBlood) * (target > submergeBlood ? 0.35F : 0.03F);
                  if (submergeBlood > 0.02F) {
                     int a = (int)(Math.min(0.6F, submergeBlood * 0.6F) * 255.0F);
                     gfx.fill(0, 0, width, height, a << 24 | 7208960);
                  }
               }

               float maxHp = mc.player.getMaxHealth();
               float hpFrac = maxHp > 0.0F ? mc.player.getHealth() / maxHp : 1.0F;
               float lowHp = hpFrac < 0.35F ? (0.35F - hpFrac) / 0.35F : 0.0F;
               float loss = shockOn() ? bloodLoss : 0.0F;
               double bps = 1.0 + lowHp * 1.0 + loss * 1.4;
               double phase = nowMs / 1000.0 * bps * 2.0 * Math.PI;
               float beat = (float)Math.min(1.0, Math.max(0.0, Math.sin(phase)) + 0.5 * Math.max(0.0, Math.sin(phase - 1.2)));
               float shock = loss > 0.2F ? (loss - 0.2F) / 0.8F : 0.0F;
               if (shock > 0.01F) {
                  int wash = (int)(Math.min(0.35F, shock * 0.35F) * 255.0F);
                  gfx.fill(0, 0, width, height, wash << 24 | 5921370);
                  float a = Math.min(0.97F, 0.35F + shock * (0.55F + 0.1F * beat));
                  vignette(gfx, width, height, px * 2, 0.8F - shock * 0.62F, a, 526344);
               }

               if (BloodVisuals.vignette()) {
                  float total = 0.0F;

                  for (WoundStore.ClientWound cw : WoundStore.getWounds(mc.player.getUUID())) {
                     if (!cw.isDry && !cw.smear) {
                        float sev = cw.data.severity();
                        total += cw.data.category() == DamageCategory.BLOOD ? sev * 0.45F : sev * 0.2F;
                     }
                  }

                  float wound = Math.min(1.0F, total);
                  float intensity = Math.max(wound, lowHp * 0.9F);
                  if (intensity > 0.03F) {
                     float alpha = intensity * BloodVisuals.vignetteMaxAlpha();
                     if (lowHp > 0.01F) {
                        alpha *= 0.55F + 0.45F * beat * (0.4F + 0.6F * lowHp);
                     } else if (wound > 0.55F) {
                        alpha *= 0.85F + 0.15F * beat;
                     }

                     vignette(gfx, width, height, px * 2, 0.62F, alpha, 6946816);
                  }
               }

               if (!splats.isEmpty()) {
                  Iterator<HudBloodOverlay.Splat> it = splats.iterator();

                  while (it.hasNext()) {
                     HudBloodOverlay.Splat s = it.next();
                     float t = (float)(nowMs - s.born) / s.lifeMs;
                     if (t >= 1.0F) {
                        it.remove();
                     } else {
                        drawSplat(gfx, s, t, (float)(nowMs - s.born) / 1000.0F, width, height, Math.max(1, Math.round(px * s.scale)));
                     }
                  }
               }
            });
         }
      }
   }

   private static void vignette(GuiGraphics gfx, int w, int h, int cell, float inner, float maxA, int rgb) {
      if (!(maxA <= 0.01F)) {
         float cx = w / 2.0F;
         float cy = h / 2.0F;
         int y = 0;

         while (y < h) {
            for (int x = 0; x < w; x += cell) {
               float dx = (x + cell / 2.0F - cx) / cx;
               float dy = (y + cell / 2.0F - cy) / cy;
               float d = (float)Math.sqrt(dx * dx * 0.85F + dy * dy);
               float e = (d - inner) / (1.25F - inner);
               if (!(e <= 0.0F)) {
                  float a = (float)Math.pow(Math.min(1.0F, e), 1.4);
                  float lv = a * 4.0F;
                  int q = Math.max(0, Math.min(4, (int)Math.floor(lv + 0.35F)));
                  if (q != 0) {
                     gfx.fill(x, y, Math.min(w, x + cell), Math.min(h, y + cell), (int)(q / 4.0F * maxA * 255.0F) << 24 | rgb);
                  }
               }
            }

            y += cell;
         }
      }
   }

   private static void drawSplat(GuiGraphics gfx, HudBloodOverlay.Splat s, float t, float secs, int w, int h, int c) {
      float dry = Math.min(0.9F, t * 1.1F);
      float[] col = BloodChemistry.blood(s.color, dry, 0.6F * (1.0F - t));
      float fade = t < 0.8F ? 1.0F : (t < 0.88F ? 0.75F : (t < 0.95F ? 0.5F : 0.25F));
      int cx = Math.round(s.nx * w);
      int cy = Math.round(s.ny * h);
      cx -= cx % c;
      cy -= cy % c;
      int slide = (int)(Math.min(1.0F, t * 1.6F) * 2.0F) * c;

      for (int pc : s.cells) {
         int dx = (byte)(pc >> 16);
         int dy = (byte)(pc >> 8);
         int st = pc & 0xFF;
         float shade = st == 2 ? 0.82F : 1.0F;
         if (st == 3 && t < 0.4F && ((dx * 73856093 ^ dy * 19349663) & 15) == 0) {
            shade = 1.3F;
         }

         int x = cx + dx * c;
         int y = cy + dy * c + slide;
         gfx.fill(x, y, x + c, y + c, argb(STEP_A[st] * fade, col, shade));
      }

      for (int[] r : s.runners) {
         float maxLen = r[2];
         float sp = r[3] / 100.0F;
         int len = (int)(maxLen * (1.0 - Math.exp(-secs * sp / maxLen)));
         if (len > 0) {
            int x = cx + r[0] * c;
            int y0 = cy + r[1] * c + slide;
            gfx.fill(x, y0, x + c, y0 + (len - 1) * c, argb(STEP_A[2] * fade, col, 0.9F));
            gfx.fill(x, y0 + (len - 1) * c, x + c, y0 + len * c, argb(STEP_A[3] * fade, col, 0.75F));
         }
      }
   }

   private static int argb(float a, float[] c, float shade) {
      int A = Math.max(0, Math.min(255, (int)(a * 255.0F)));
      int R = Math.max(0, Math.min(255, (int)(c[0] * shade * 255.0F)));
      int G = Math.max(0, Math.min(255, (int)(c[1] * shade * 255.0F)));
      int B = Math.max(0, Math.min(255, (int)(c[2] * shade * 255.0F)));
      return A << 24 | R << 16 | G << 8 | B;
   }

   private static final class Splat {
      float nx;
      float ny;
      int[] cells;
      int[][] runners;
      float[] color;
      long born;
      float lifeMs;
      float scale;
   }
}
