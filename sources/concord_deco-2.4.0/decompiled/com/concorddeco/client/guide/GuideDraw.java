package com.concorddeco.client.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

final class GuideDraw {
   static final int PAPER_TOP = -14789230;
   static final int PAPER_BOTTOM = -15319184;
   static final int INK = -854017;
   static final int ACCENT = -854017;
   static final int ACCENT_DIM = -7951400;
   static final int WHITE = -854017;
   static final int MUTED = -5256986;
   static final int HIGHLIGHT = -7275;
   static final int CYAN = -6101761;
   static final int GREEN = -5312324;
   static final int RED = -22374;
   static final int PURPLE = -2702593;
   static final int PANEL = -367904151;
   static final int PANEL_EDGE = -655953665;
   static final int DEEP = -15848110;
   static final int MOUSE_WIDTH = 13;

   private GuideDraw() {
   }

   static float clamp01(float value) {
      return Mth.clamp(value, 0.0F, 1.0F);
   }

   static float easeOut(float t) {
      t = clamp01(t);
      float inv = 1.0F - t;
      return 1.0F - inv * inv * inv;
   }

   static float easeInOut(float t) {
      t = clamp01(t);
      return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float)Math.pow(-2.0F * t + 2.0F, 3.0) / 2.0F;
   }

   static float easeOutBack(float t) {
      t = clamp01(t);
      float c1 = 1.70158F;
      float c3 = c1 + 1.0F;
      return 1.0F + c3 * (float)Math.pow(t - 1.0F, 3.0) + c1 * (float)Math.pow(t - 1.0F, 2.0);
   }

   static int fade(int color, float alpha) {
      int a = (int)((color >>> 24 & 0xFF) * clamp01(alpha));
      return Math.max(a, 0) << 24 | color & 16777215;
   }

   static void line(GuiGraphics g, float x1, float y1, float x2, float y2, float width, int color) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float length = Mth.sqrt(dx * dx + dy * dy);
      if (!(length < 0.01F) && (color >>> 24 & 0xFF) != 0) {
         PoseStack pose = g.pose();
         pose.pushPose();
         pose.translate(x1, y1, 0.0F);
         pose.mulPose(Axis.ZP.rotation((float)Math.atan2(dy, dx)));
         pose.translate(0.0F, -width / 2.0F, 0.0F);
         pose.scale(length, width, 1.0F);
         g.fill(0, 0, 1, 1, color);
         pose.popPose();
      }
   }

   static void dashed(GuiGraphics g, float x1, float y1, float x2, float y2, float width, float dash, float phase, int color) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float length = Mth.sqrt(dx * dx + dy * dy);
      if (!(length < 0.01F)) {
         float period = dash * 2.0F;
         float start = -((phase % period + period) % period);

         for (float s = start; s < length; s += period) {
            float a = Math.max(0.0F, s);
            float b = Math.min(length, s + dash);
            if (b > a) {
               line(g, x1 + dx * a / length, y1 + dy * a / length, x1 + dx * b / length, y1 + dy * b / length, width, color);
            }
         }
      }
   }

   static void arrowHead(GuiGraphics g, float fromX, float fromY, float tipX, float tipY, float size, int color) {
      float angle = (float)Math.atan2(tipY - fromY, tipX - fromX);

      for (float side : new float[]{2.7F, -2.7F}) {
         line(g, tipX, tipY, tipX + Mth.cos(angle + side) * size, tipY + Mth.sin(angle + side) * size, 1.5F, color);
      }
   }

   static void ring(GuiGraphics g, float x, float y, float radius, float width, int color) {
      int segments = Math.max(12, (int)(radius * 1.2F));

      for (int i = 0; i < segments; i++) {
         float a = (float) (Math.PI * 2) * i / segments;
         float b = (float) (Math.PI * 2) * (i + 1) / segments;
         line(g, x + Mth.cos(a) * radius, y + Mth.sin(a) * radius, x + Mth.cos(b) * radius, y + Mth.sin(b) * radius, width, color);
      }
   }

   static void disc(GuiGraphics g, int x, int y, int radius, int color) {
      for (int dy = -radius; dy <= radius; dy++) {
         int half = (int)Math.sqrt(radius * radius - dy * dy);
         g.fill(x - half, y + dy, x + half + 1, y + dy + 1, color);
      }
   }

   static void diamond(GuiGraphics g, int x, int y, int radius, int color) {
      for (int dy = -radius; dy <= radius; dy++) {
         int half = radius - Math.abs(dy);
         g.fill(x - half, y + dy, x + half + 1, y + dy + 1, color);
      }
   }

   static void polygon(GuiGraphics g, Vector3f[] corners, int color) {
      float top = Float.MAX_VALUE;
      float bottom = -Float.MAX_VALUE;

      for (Vector3f corner : corners) {
         top = Math.min(top, corner.y);
         bottom = Math.max(bottom, corner.y);
      }

      for (int row = Mth.floor(top); row <= Mth.ceil(bottom); row++) {
         float y = row + 0.5F;
         float left = Float.MAX_VALUE;
         float right = -Float.MAX_VALUE;

         for (int i = 0; i < corners.length; i++) {
            Vector3f a = corners[i];
            Vector3f b = corners[(i + 1) % corners.length];
            if (a.y <= y && b.y > y || b.y <= y && a.y > y) {
               float x = a.x + (y - a.y) / (b.y - a.y) * (b.x - a.x);
               left = Math.min(left, x);
               right = Math.max(right, x);
            }
         }

         if (right > left) {
            g.fill(Math.round(left), row, Math.round(right), row + 1, color);
         }
      }
   }

   static void frame(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
      g.fill(x1, y1, x2, y1 + 1, color);
      g.fill(x1, y2 - 1, x2, y2, color);
      g.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
      g.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
   }

   static void cornerMarks(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
      int[][] corners = new int[][]{{x1, y1, -1, -1}, {x2, y1, 1, -1}, {x1, y2, -1, 1}, {x2, y2, 1, 1}};

      for (int[] c : corners) {
         int x = c[0] + (c[2] > 0 ? 1 : -2);
         int y = c[1] + (c[3] > 0 ? 1 : -2);
         g.fill(Math.min(x, x + c[2] * 3), y, Math.max(x, x + c[2] * 3) + 1, y + 1, color);
         g.fill(x, Math.min(y, y + c[3] * 3), x + 1, Math.max(y, y + c[3] * 3) + 1, color);
      }
   }

   static void panel(GuiGraphics g, int x1, int y1, int x2, int y2, int accent, float alpha) {
      g.fill(x1, y1, x2, y2, fade(-367904151, alpha));
      frame(g, x1, y1, x2, y2, fade(-655953665, alpha * 0.85F));
      g.fill(x1 + 1, y1 + 1, x1 + 3, y2 - 1, fade(accent, alpha));
      cornerMarks(g, x1, y1, x2, y2, fade(-854017, alpha * 0.5F));
   }

   static void slot(GuiGraphics g, int x, int y, float alpha) {
      g.fill(x + 1, y + 1, x + 17, y + 17, fade(587202559, alpha));
      frame(g, x, y, x + 18, y + 18, fade(1895825407, alpha));
   }

   static void text(GuiGraphics g, Font font, Component text, int x, int y, int color, float alpha) {
      if (alpha > 0.05F) {
         g.drawString(font, text, x, y, fade(color, alpha), false);
      }
   }

   static void keyCap(GuiGraphics g, Font font, String label, int x, int y, boolean pressed, float alpha) {
      int width = font.width(label) + 8;
      int sink = pressed ? 1 : 0;
      if (pressed) {
         g.fill(x, y + sink, x + width, y + 12 + sink, fade(-7275, alpha));
      } else {
         g.fill(x, y, x + width, y + 12, fade(-15848110, alpha));
         g.fill(x, y + 12, x + width, y + 13, fade(-854017, alpha * 0.5F));
      }

      frame(g, x, y + sink, x + width, y + 12 + sink, fade(pressed ? -7275 : -854017, alpha));
      if (alpha > 0.05F) {
         g.drawString(font, label, x + 4, y + 2 + sink, fade(pressed ? -15848110 : -854017, alpha), false);
      }
   }

   static void mouse(GuiGraphics g, int x, int y, int button, float press, int wheel, float alpha) {
      int ink = fade(-854017, alpha);
      g.fill(x + 1, y + 1, x + 12, y + 18, fade(-15848110, alpha));
      if (button >= 0 && press > 0.0F) {
         int color = fade(-7275, alpha * press);
         int left = button == 0 ? x + 1 : x + 7;
         g.fill(left, y + 1, left + 5, y + 8, color);
      }

      g.fill(x + 2, y, x + 11, y + 1, ink);
      g.fill(x + 2, y + 18, x + 11, y + 19, ink);
      g.fill(x, y + 2, x + 1, y + 17, ink);
      g.fill(x + 12, y + 2, x + 13, y + 17, ink);
      g.fill(x + 1, y + 1, x + 2, y + 2, ink);
      g.fill(x + 11, y + 1, x + 12, y + 2, ink);
      g.fill(x + 1, y + 17, x + 2, y + 18, ink);
      g.fill(x + 11, y + 17, x + 12, y + 18, ink);
      g.fill(x + 6, y + 1, x + 7, y + 8, ink);
      g.fill(x + 1, y + 8, x + 12, y + 9, ink);
      int wheelColor = fade(wheel == 0 ? -854017 : -7275, alpha);
      g.fill(x + 5, y + 2 - Math.max(0, wheel), x + 8, y + 7 + Math.max(0, -wheel), fade(-15848110, alpha));
      g.fill(x + 6, y + 3 - Math.max(0, wheel), x + 7, y + 6 + Math.max(0, -wheel), wheelColor);
   }

   static void dimension(GuiGraphics g, Font font, Vector3f a, Vector3f b, Vector3f aOut, Vector3f bOut, Component label, float grow, float alpha) {
      int ink = fade(-854017, alpha);
      int faint = fade(-854017, alpha * 0.55F);
      line(g, a.x, a.y, aOut.x, aOut.y, 1.0F, faint);
      line(g, b.x, b.y, bOut.x, bOut.y, 1.0F, faint);
      float midX = (aOut.x + bOut.x) / 2.0F;
      float midY = (aOut.y + bOut.y) / 2.0F;
      float fromX = Mth.lerp(grow, midX, aOut.x);
      float fromY = Mth.lerp(grow, midY, aOut.y);
      float toX = Mth.lerp(grow, midX, bOut.x);
      float toY = Mth.lerp(grow, midY, bOut.y);
      line(g, fromX, fromY, toX, toY, 1.0F, ink);
      if (grow > 0.9F) {
         arrowHead(g, midX, midY, aOut.x, aOut.y, 4.0F, ink);
         arrowHead(g, midX, midY, bOut.x, bOut.y, 4.0F, ink);
      }

      if (grow > 0.6F) {
         int width = font.width(label);
         int lx = Math.round(midX) - width / 2;
         int ly = Math.round(midY) - 4;
         g.fill(lx - 2, ly - 1, lx + width + 2, ly + 9, fade(-15319184, alpha));
         text(g, font, label, lx, ly, -854017, alpha * clamp01((grow - 0.6F) / 0.4F));
      }
   }
}
