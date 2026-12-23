package com.concorddeco.client.bussol;

import com.concorddeco.block.entity.BussolBlockEntity;
import com.concorddeco.block.entity.PeriscopeBlockEntity;
import com.concorddeco.client.binoculars.BinocularsBlur;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.platform.Hud;
import com.concorddeco.util.Gunnery;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BussolOverlay implements Hud.Layer {
   public static final BussolOverlay INSTANCE = new BussolOverlay();
   private static final float EYEPIECE_SIZE = 1.1F;
   private static final float LENS_EDGE = 0.41F;
   private static final int RETICLE = 1315860;
   private static final int AMBER = 15249482;
   private static final int PALE = 15917760;
   private static final int DIM = 9075290;
   private static final int LINE = 10;
   private static final int PANEL_WIDTH = 120;

   private BussolOverlay() {
   }

   @Override
   public void render(GuiGraphics graphics, float partialTick, int width, int height) {
      Minecraft minecraft = Minecraft.getInstance();
      float view = SightView.view(partialTick);
      if (!(view <= 0.0F) && !SightView.binocular() && minecraft.player != null && !minecraft.options.hideGui) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         float scale = 1.1F * (1.0F + (1.0F - view) * 0.5F);
         float cx = width / 2.0F;
         float cy = height / 2.0F;
         BinocularsBlur.apply(graphics, width, height, cx, cy, scale, view, 0.0F);
         graphics.fill(0, 0, width, height, argb(view * 0.08F, 2109472));
         float detail = Mth.clamp((view - 0.5F) / 0.5F, 0.0F, 1.0F);
         BussolBlockEntity bussol = SightView.sight() instanceof BussolBlockEntity entity ? entity : null;
         if (detail > 0.02F && bussol != null) {
            Camera camera = minecraft.gameRenderer.getMainCamera();
            int mid = Math.round(cx);
            int centre = Math.round(cy);
            int clear = Math.round(height * scale * 0.27F);
            int edge = Math.round(height * scale * 0.41F);
            double pixelsPerRadian = height / 2.0 / Math.tan(Math.toRadians(SightView.lastFov()) / 2.0);
            double azimuth = Gunnery.azimuthOfYaw(camera.getYRot());
            BlockPos target = bussol.target();
            this.drawReticle(graphics, mid, centre, clear, pixelsPerRadian, detail);
            this.drawTape(graphics, mid, centre - Math.round(clear * 0.82F), clear, azimuth, bussol, detail);
            if (target != null) {
               this.drawMarker(graphics, camera, Gunnery.centreOf(target), mid, centre, edge, pixelsPerRadian, detail);
            }

            this.drawSightPanel(graphics, mid - edge - 10, centre, azimuth, camera.getXRot(), detail);
            this.drawTargetPanel(graphics, mid + edge + 10, centre, bussol, azimuth, detail);
            Component exit = Component.translatable("hud.concord_deco.bussol.exit");
            graphics.drawCenteredString(minecraft.font, exit, mid, height - 58, argb(detail * 0.8F, 9075290));
         } else if (detail > 0.02F && SightView.sight() instanceof PeriscopeBlockEntity && SightView.isOpen()) {
            Component exit = Component.translatable("hud.concord_deco.periscope.exit");
            graphics.drawCenteredString(minecraft.font, exit, Math.round(cx), height - 58, argb(detail * 0.8F, 9075290));
         }

         RenderSystem.enableDepthTest();
      }
   }

   private void drawReticle(GuiGraphics graphics, int cx, int cy, int reach, double pixelsPerRadian, float alpha) {
      Font font = Minecraft.getInstance().font;
      int ink = argb(alpha * 0.85F, 1315860);
      double pixelsPerMil = pixelsPerRadian * 2.0 * Math.PI / 6000.0;
      int gap = 4;
      graphics.fill(cx - reach, cy, cx - gap, cy + 1, ink);
      graphics.fill(cx + gap + 1, cy, cx + reach + 1, cy + 1, ink);
      graphics.fill(cx, cy - reach, cx + 1, cy - gap, ink);
      graphics.fill(cx, cy + gap + 1, cx + 1, cy + reach + 1, ink);
      graphics.fill(cx, cy, cx + 1, cy + 1, ink);
      int step = pixelsPerMil * 5.0 >= 4.0 ? 5 : 10;
      int mils = step;

      while (true) {
         int offset = (int)Math.round(mils * pixelsPerMil);
         if (offset > reach) {
            return;
         }

         boolean major = mils % 10 == 0;
         int length = major ? 3 : 2;
         graphics.fill(cx + offset, cy - length, cx + offset + 1, cy + length + 1, ink);
         graphics.fill(cx - offset, cy - length, cx - offset + 1, cy + length + 1, ink);
         graphics.fill(cx - length, cy + offset, cx + length + 1, cy + offset + 1, ink);
         graphics.fill(cx - length, cy - offset, cx + length + 1, cy - offset + 1, ink);
         if (major && pixelsPerMil * 10.0 >= 10.0 && offset + 8 < reach) {
            String label = Integer.toString(mils / 10);
            this.drawSmall(graphics, font, label, cx + offset + 1, cy + 3, ink);
            this.drawSmall(graphics, font, label, cx - offset + 1, cy + 3, ink);
         }

         mils += step;
      }
   }

   private void drawTape(GuiGraphics graphics, int cx, int y, int clear, double azimuth, BussolBlockEntity bussol, float alpha) {
      Font font = Minecraft.getInstance().font;
      int half = Math.round(clear * 0.62F);
      double view = Gunnery.toMils(azimuth);
      double span = 600.0;
      double pixelsPerMil = half / span;
      int amber = argb(alpha * 0.9F, 15249482);
      int dim = argb(alpha * 0.6F, 9075290);
      graphics.fill(cx - half, y, cx + half + 1, y + 1, dim);

      for (int mils = Mth.floor((view - span) / 100.0) * 100; mils <= view + span; mils += 100) {
         int x = cx + (int)Math.round((mils - view) * pixelsPerMil);
         if (x >= cx - half && x <= cx + half) {
            int bearing = Math.floorMod(mils, 6000);
            boolean labelled = bearing % 500 == 0;
            graphics.fill(x, y - (labelled ? 4 : 2), x + 1, y, labelled ? amber : dim);
            if (labelled) {
               this.drawSmallCentred(graphics, font, Integer.toString(bearing / 100), x, y - 9, amber);
            }
         }
      }

      if (bussol.target() != null) {
         double aim = Gunnery.toMils(Gunnery.azimuth(bussol.sightPosition(), Gunnery.centreOf(bussol.target())));
         double offset = Mth.wrapDegrees((aim - view) * 360.0 / 6000.0) * 6000.0 / 360.0;
         int x = cx + (int)Math.round(Mth.clamp(offset, -span, span) * pixelsPerMil);
         int pale = argb(alpha, 15917760);

         for (int i = 0; i < 3; i++) {
            graphics.fill(x - i, y + 2 + i, x + i + 1, y + 3 + i, pale);
         }
      }

      graphics.fill(cx, y - 6, cx + 1, y + 1, argb(alpha, 15917760));
      graphics.drawCenteredString(font, Gunnery.bearing(azimuth), cx, y + 6, amber);
   }

   private void drawMarker(GuiGraphics graphics, Camera camera, Vec3 point, int cx, int cy, int edge, double pixelsPerRadian, float alpha) {
      double yaw = Math.toRadians(camera.getYRot());
      double pitch = Math.toRadians(camera.getXRot());
      Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
      Vec3 right = new Vec3(-Math.cos(yaw), 0.0, -Math.sin(yaw));
      Vec3 up = right.cross(forward);
      Vec3 offset = point.subtract(camera.getPosition());
      double across = offset.dot(right);
      double above = offset.dot(up);
      double ahead = offset.dot(forward);
      int colour = argb(alpha, 15917760);
      if (ahead > 0.05) {
         float x = (float)(cx + across / ahead * pixelsPerRadian);
         float y = (float)(cy - above / ahead * pixelsPerRadian);
         if (Mth.square(x - cx) + Mth.square(y - cy) < Mth.square(edge * 0.8F)) {
            this.drawDiamond(graphics, x, y, colour);
            return;
         }
      }

      double angle = Math.atan2(-above, across);
      float radius = edge * 0.8F;
      graphics.pose().pushPose();
      graphics.pose().translate(cx + Math.cos(angle) * radius, cy + Math.sin(angle) * radius, 0.0);
      graphics.pose().mulPose(Axis.ZP.rotation((float)angle));

      for (int i = 0; i < 5; i++) {
         graphics.fill(-i, -i, -i + 1, i + 1, colour);
      }

      graphics.pose().popPose();
   }

   private void drawDiamond(GuiGraphics graphics, float x, float y, int colour) {
      graphics.pose().pushPose();
      graphics.pose().translate(x, y, 0.0F);
      graphics.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
      graphics.fill(-4, -4, 4, -3, colour);
      graphics.fill(-4, 3, 4, 4, colour);
      graphics.fill(-4, -3, -3, 3, colour);
      graphics.fill(3, -3, 4, 3, colour);
      graphics.pose().popPose();
   }

   private void drawSightPanel(GuiGraphics graphics, int right, int cy, double azimuth, float pitch, float alpha) {
      List<BussolOverlay.Row> rows = new ArrayList<>();
      rows.add(BussolOverlay.Row.title(Component.translatable("hud.concord_deco.bussol.sight")));
      rows.add(BussolOverlay.Row.gap());
      rows.add(BussolOverlay.Row.value("hud.concord_deco.bussol.azimuth", Component.literal(Gunnery.bearing(azimuth)), degrees(azimuth)));
      rows.add(
         BussolOverlay.Row.value(
            "hud.concord_deco.bussol.azimuth_signed", Component.literal(String.format(Locale.ROOT, "%+.1f°", Mth.wrapDegrees(azimuth + 180.0))), null
         )
      );
      rows.add(BussolOverlay.Row.value("hud.concord_deco.bussol.tilt", Component.literal(Gunnery.offset(-pitch)), String.format(Locale.ROOT, "%+.1f°", -pitch)));
      rows.add(BussolOverlay.Row.gap());
      rows.add(BussolOverlay.Row.note(Component.literal(String.format(Locale.ROOT, "%.1f×", SightView.magnification()))));
      this.drawRows(graphics, right, cy, rows, true, alpha);
   }

   private void drawTargetPanel(GuiGraphics graphics, int left, int cy, BussolBlockEntity bussol, double azimuth, float alpha) {
      List<BussolOverlay.Row> rows = new ArrayList<>();
      BlockPos target = bussol.target();
      Font font = Minecraft.getInstance().font;
      if (target != null) {
         Vec3 sight = bussol.sightPosition();
         Vec3 point = Gunnery.centreOf(target);
         double bearing = Gunnery.azimuth(sight, point);
         double range = Gunnery.groundRange(sight, point);
         double rise = point.y - sight.y;
         double elevation = Gunnery.elevation(sight, point);
         double turn = Mth.wrapDegrees(bearing - azimuth);
         rows.add(BussolOverlay.Row.title(Component.translatable("hud.concord_deco.bussol.target")));
         rows.add(
            BussolOverlay.Row.note(Component.translatable("hud.concord_deco.bussol.coordinates", new Object[]{target.getX(), target.getY(), target.getZ()}))
         );
         rows.add(BussolOverlay.Row.gap());
         rows.add(BussolOverlay.Row.value("hud.concord_deco.bussol.angle", Component.literal(Gunnery.bearing(bearing)), degrees(bearing)));
         rows.add(
            BussolOverlay.Row.value(
               "hud.concord_deco.bussol.range", Component.translatable("hud.concord_deco.bussol.metres", new Object[]{Math.round(range)}), null
            )
         );
         rows.add(
            BussolOverlay.Row.value(
               "hud.concord_deco.bussol.rise",
               Component.translatable("hud.concord_deco.bussol.metres", new Object[]{String.format(Locale.ROOT, "%+d", Math.round(rise))}),
               null
            )
         );
         rows.add(
            BussolOverlay.Row.value(
               "hud.concord_deco.bussol.elevation", Component.literal(Gunnery.offset(elevation)), String.format(Locale.ROOT, "%+.1f°", elevation)
            )
         );
         rows.add(BussolOverlay.Row.gap());
         Component correction = Math.abs(Gunnery.toMils(turn)) < 1
            ? Component.translatable("hud.concord_deco.bussol.on_target")
            : Component.translatable(
               turn > 0.0 ? "hud.concord_deco.bussol.turn_right" : "hud.concord_deco.bussol.turn_left",
               new Object[]{Gunnery.offset(Math.abs(turn)).substring(1)}
            );
         rows.add(BussolOverlay.Row.value("hud.concord_deco.bussol.turn", correction, null));
         this.drawRows(graphics, left, cy, rows, false, alpha);
      } else {
         rows.add(BussolOverlay.Row.title(Component.translatable("hud.concord_deco.bussol.no_target")));
         rows.add(BussolOverlay.Row.gap());

         for (FormattedCharSequence line : font.split(Component.translatable("hud.concord_deco.bussol.no_target_hint"), 120)) {
            rows.add(new BussolOverlay.Row(null, line, null, 9075290));
         }

         this.drawRows(graphics, left, cy, rows, false, alpha);
      }
   }

   private void drawRows(GuiGraphics graphics, int x, int cy, List<BussolOverlay.Row> rows, boolean alignRight, float alpha) {
      Font font = Minecraft.getInstance().font;
      int total = 0;

      for (BussolOverlay.Row row : rows) {
         total += row.height();
      }

      int y = cy - total / 2;

      for (BussolOverlay.Row row : rows) {
         if (row.label != null) {
            this.drawText(graphics, font, row.label.getVisualOrderText(), x, y, argb(alpha * 0.8F, 9075290), alignRight);
            y += 10;
         }

         if (row.value != null) {
            FormattedCharSequence value = row.value;
            if (row.note != null) {
               value = FormattedCharSequence.composite(
                  value, Component.literal("  " + row.note).withStyle(style -> style.withColor(9075290)).getVisualOrderText()
               );
            }

            this.drawText(graphics, font, value, x, y, argb(alpha, row.colour), alignRight);
            y += 10;
         } else if (row.label == null) {
            y += 5;
         }
      }
   }

   private void drawText(GuiGraphics graphics, Font font, FormattedCharSequence text, int x, int y, int colour, boolean alignRight) {
      graphics.drawString(font, text, alignRight ? x - font.width(text) : x, y, colour, true);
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

   private static String degrees(double degrees) {
      return String.format(Locale.ROOT, "%.1f°", degrees);
   }

   private static int argb(float alpha, int rgb) {
      int a = Mth.clamp(Math.round(alpha * 255.0F), 4, 255);
      return a << 24 | rgb & 16777215;
   }

   private record Row(Component label, FormattedCharSequence value, String note, int colour) {
      static BussolOverlay.Row title(Component text) {
         return new BussolOverlay.Row(null, text.getVisualOrderText(), null, 15917760);
      }

      static BussolOverlay.Row note(Component text) {
         return new BussolOverlay.Row(null, text.getVisualOrderText(), null, 9075290);
      }

      static BussolOverlay.Row value(String labelKey, Component value, String note) {
         return new BussolOverlay.Row(Component.translatable(labelKey), value.getVisualOrderText(), note, 15249482);
      }

      static BussolOverlay.Row gap() {
         return new BussolOverlay.Row(null, null, null, 0);
      }

      int height() {
         return this.label == null && this.value == null ? 5 : (this.label != null ? 10 : 0) + (this.value != null ? 10 : 0);
      }
   }
}
