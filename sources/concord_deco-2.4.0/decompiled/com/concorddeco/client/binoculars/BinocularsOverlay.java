package com.concorddeco.client.binoculars;

import com.concorddeco.client.ClientConfig;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.platform.Hud;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class BinocularsOverlay implements Hud.Layer {
   public static final BinocularsOverlay INSTANCE = new BinocularsOverlay();
   private static final int RETICLE = 1315860;
   private static final int AMBER = 15249482;
   private static final int PALE = 15917760;
   private static final int DIM = 9075290;
   private static final double MILS = 6000.0;
   private float swayX;
   private float swayY;
   private float lastYaw = Float.NaN;
   private float lastPitch;
   private long lastFrame;

   private BinocularsOverlay() {
   }

   @Override
   public void render(GuiGraphics graphics, float partialTick, int width, int height) {
      float view = BinocularsClient.view(partialTick);
      LocalPlayer player = Minecraft.getInstance().player;
      if (!(view <= 0.0F) && player != null && !Minecraft.getInstance().options.hideGui) {
         float yaw = player.getViewYRot(partialTick);
         float pitch = player.getViewXRot(partialTick);
         float zoom = BinocularsClient.zoom(partialTick);
         this.updateSway(yaw, pitch, zoom);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         float scale = ((Double)ClientConfig.EYEPIECE_SIZE.get()).floatValue() * (1.0F + (1.0F - view) * 0.6F);
         float cx = width / 2.0F;
         float cy = height / 2.0F;
         this.drawLenses(graphics, width, height, cx + this.swayX, cy + this.swayY, scale, view);
         float detail = Mth.clamp((view - 0.6F) / 0.4F, 0.0F, 1.0F);
         if (detail > 0.02F) {
            int mid = Math.round(cx);
            int centre = Math.round(cy);
            float lens = height * ((Double)ClientConfig.EYEPIECE_SIZE.get()).floatValue() * 0.8F;
            this.drawReticle(graphics, mid, centre, height, detail);
            this.drawCompass(graphics, mid, centre - Math.round(lens * 0.25F), lens, yaw, detail);
            this.drawReadouts(graphics, mid, centre + Math.round(lens * 0.17F), lens, pitch, detail);
            this.drawZoomLadder(graphics, mid + Math.round(lens * 0.52F), centre, detail);
            if (SightView.binocular() && SightView.isOpen()) {
               Component exit = Component.translatable("hud.concord_deco.stereotruba.exit");
               graphics.drawCenteredString(Minecraft.getInstance().font, exit, mid, height - 58, argb(detail * 0.8F, 9075290));
            }
         }

         RenderSystem.enableDepthTest();
      } else {
         this.lastYaw = Float.NaN;
      }
   }

   private void updateSway(float yaw, float pitch, float zoom) {
      boolean mounted = BinocularsClient.mounted();
      long now = Util.getMillis();
      float seconds = Mth.clamp((float)(now - this.lastFrame) / 1000.0F, 0.001F, 0.1F);
      this.lastFrame = now;
      float targetX = 0.0F;
      float targetY = 0.0F;
      if (!Float.isNaN(this.lastYaw)) {
         float lag = mounted ? 0.015F : 0.05F;
         targetX = Mth.clamp(-Mth.wrapDegrees(yaw - this.lastYaw) / seconds * lag, -16.0F, 16.0F);
         targetY = Mth.clamp(-(pitch - this.lastPitch) / seconds * lag, -12.0F, 12.0F);
      }

      this.lastYaw = yaw;
      this.lastPitch = pitch;
      float time = (float)now / 1000.0F;
      float breath = mounted ? 0.0F : 0.6F + zoom * 0.1F;
      targetX += Mth.sin(time * 1.1F) * breath;
      targetY += Mth.sin(time * 0.7F + 1.3F) * breath * 0.8F;
      float follow = 1.0F - (float)Math.exp(-seconds * 8.0F);
      this.swayX = this.swayX + (targetX - this.swayX) * follow;
      this.swayY = this.swayY + (targetY - this.swayY) * follow;
   }

   private void drawLenses(GuiGraphics graphics, int width, int height, float cx, float cy, float scale, float alpha) {
      BinocularsBlur.apply(graphics, width, height, cx, cy, scale, alpha, 0.24F);
      graphics.fill(0, 0, width, height, argb(alpha * 0.1F, 1586216));
   }

   private void drawReticle(GuiGraphics graphics, int cx, int cy, int height, float alpha) {
      double fov = Math.toRadians(BinocularsClient.lastFov());
      double pixelsPerRadian = height / 2.0 / Math.tan(fov / 2.0);
      double pixelsPerMil = pixelsPerRadian * 2.0 * Math.PI / 6000.0;
      int step = pixelsPerMil * 5.0 >= 5.0 ? 5 : 10;
      int ink = argb(alpha * 0.85F, 1315860);
      Font font = Minecraft.getInstance().font;

      for (int mils = step; mils <= 40; mils += step) {
         int offset = (int)Math.round(mils * pixelsPerMil);
         boolean major = mils % 10 == 0;
         int length = major ? 5 : 3;
         graphics.fill(cx + offset, cy - length, cx + offset + 1, cy, ink);
         graphics.fill(cx - offset, cy - length, cx - offset + 1, cy, ink);
         if (major && pixelsPerMil * 10.0 >= 9.0) {
            String label = Integer.toString(mils / 10);
            this.drawSmall(graphics, font, label, cx + offset + 1, cy - length - 5, ink);
            this.drawSmall(graphics, font, label, cx - offset + 1, cy - length - 5, ink);
         }
      }

      for (int i = 0; i < 4; i++) {
         graphics.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, ink);
         graphics.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, ink);
      }

      for (int mils = 5; mils <= 20; mils += 5) {
         int offset = (int)Math.round(mils * pixelsPerMil);
         int half = mils % 10 == 0 ? 3 : 1;
         if (offset > 4) {
            graphics.fill(cx - half, cy + offset, cx + half + 1, cy + offset + 1, ink);
         }
      }
   }

   private void drawCompass(GuiGraphics graphics, int cx, int y, float lens, float yaw, float alpha) {
      Font font = Minecraft.getInstance().font;
      float azimuth = Mth.positiveModulo(yaw + 180.0F, 360.0F);
      int half = Math.round(lens * 0.24F);
      float pixelsPerDegree = half / 35.0F;
      int amber = argb(alpha * 0.9F, 15249482);
      int dim = argb(alpha * 0.6F, 9075290);
      graphics.fill(cx - half, y, cx + half + 1, y + 1, dim);
      int first = Mth.floor((azimuth - 35.0F) / 5.0F) * 5;

      for (int degree = first; degree <= azimuth + 35.0F; degree += 5) {
         int x = cx + Math.round((degree - azimuth) * pixelsPerDegree);
         if (x >= cx - half && x <= cx + half) {
            int bearing = Math.floorMod(degree, 360);
            boolean labelled = bearing % 15 == 0;
            graphics.fill(x, y - (labelled ? 4 : 2), x + 1, y, labelled ? amber : dim);
            if (labelled) {
               String label = bearing % 90 == 0 ? Component.translatable("hud.concord_deco.binoculars." + bearing / 90).getString() : Integer.toString(bearing);
               int colour = bearing % 90 == 0 ? argb(alpha, 15917760) : amber;
               this.drawSmallCentred(graphics, font, label, x, y - 10, colour);
            }
         }
      }

      graphics.fill(cx, y - 6, cx + 1, y + 3, argb(alpha, 15917760));
      int thousandths = (int)Math.round(azimuth / 360.0 * 6000.0) % 6000;
      String bearing = String.format(Locale.ROOT, "%03d°  %02d-%02d", Math.round(azimuth) % 360, thousandths / 100, thousandths % 100);
      graphics.drawCenteredString(font, bearing, cx, y + 5, amber);
   }

   private void drawReadouts(GuiGraphics graphics, int cx, int y, float lens, float pitch, float alpha) {
      Font font = Minecraft.getInstance().font;
      int amber = argb(alpha, 15249482);
      int pale = argb(alpha, 15917760);
      double range = BinocularsClient.range();
      Component rangeText = range < 0.0
         ? Component.translatable("hud.concord_deco.binoculars.no_range")
         : Component.translatable("hud.concord_deco.binoculars.range", new Object[]{Math.round(range)});
      graphics.drawCenteredString(font, rangeText, cx, y, pale);
      Component target = BinocularsClient.target();
      if (target != null) {
         graphics.drawCenteredString(font, target, cx, y + 11, amber);
      }

      int side = Math.round(lens * 0.33F);
      Component elevation = Component.translatable("hud.concord_deco.binoculars.elevation", new Object[]{String.format(Locale.ROOT, "%+.1f", -pitch)});
      graphics.drawCenteredString(font, elevation, cx - side, y, amber);
      String zoom = String.format(Locale.ROOT, "%.0f×", BinocularsClient.zooms()[BinocularsClient.zoomIndex()]);
      graphics.drawCenteredString(font, zoom, cx + side, y, amber);
   }

   private void drawZoomLadder(GuiGraphics graphics, int x, int cy, float alpha) {
      Font font = Minecraft.getInstance().font;
      float[] zooms = BinocularsClient.zooms();
      int spacing = 10;
      int top = cy - (zooms.length - 1) * spacing / 2;

      for (int i = 0; i < zooms.length; i++) {
         int index = zooms.length - 1 - i;
         int y = top + i * spacing;
         boolean selected = index == BinocularsClient.zoomIndex();
         String label = String.format(Locale.ROOT, "%.0f", zooms[index]);
         if (selected) {
            graphics.drawString(font, ">", x - 8, y - 4, argb(alpha, 15917760), true);
            graphics.drawString(font, label, x, y - 4, argb(alpha, 15917760), true);
         } else {
            graphics.fill(x, y, x + 3, y + 1, argb(alpha * 0.7F, 9075290));
            this.drawSmall(graphics, font, label, x + 5, y - 2, argb(alpha * 0.7F, 9075290));
         }
      }
   }

   private void drawSmall(GuiGraphics graphics, Font font, String text, int x, int y, int colour) {
      graphics.pose().pushPose();
      graphics.pose().translate(x, y, 0.0F);
      graphics.pose().scale(0.5F, 0.5F, 1.0F);
      graphics.drawString(font, text, 0, 0, colour, false);
      graphics.pose().popPose();
   }

   private void drawSmallCentred(GuiGraphics graphics, Font font, String text, int x, int y, int colour) {
      this.drawSmall(graphics, font, text, x - font.width(text) / 4, y, colour);
   }

   private static int argb(float alpha, int rgb) {
      int a = Mth.clamp(Math.round(alpha * 255.0F), 4, 255);
      return a << 24 | rgb & 16777215;
   }
}
