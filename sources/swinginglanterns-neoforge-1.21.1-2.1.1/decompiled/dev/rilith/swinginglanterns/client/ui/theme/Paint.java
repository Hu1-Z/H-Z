package dev.rilith.swinginglanterns.client.ui.theme;

import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;

public final class Paint {
   private static final int[] R0 = new int[0];
   private static final int[] R1 = new int[]{1};
   private static final int[] R2 = new int[]{2, 1};
   private static final int[] R3 = new int[]{3, 1, 1};
   private static final String[] GLYPHS = new String[9728];

   private Paint() {
   }

   public static int profileRows(int radius) {
      return profile(radius).length;
   }

   public static int profileInset(int radius, int row) {
      return profile(radius)[row];
   }

   public static int fitRadius(int radius, int w, int h) {
      int r;
      for (r = Math.max(0, Math.min(radius, 3)); r > 0; r--) {
         int[] p = profile(r);
         if (h >= 2 * p.length + 1 && w >= 2 * p[0] + 1) {
            break;
         }
      }

      return r;
   }

   public static void roundRect(UiCanvas c, int x, int y, int w, int h, int radius, int argb) {
      if (w > 0 && h > 0 && argb >>> 24 != 0) {
         int[] p = profile(fitRadius(radius, w, h));
         int n = p.length;

         for (int i = 0; i < n; i++) {
            fill(c, x + p[i], y + i, x + w - p[i], y + i + 1, argb);
            fill(c, x + p[i], y + h - 1 - i, x + w - p[i], y + h - i, argb);
         }

         fill(c, x, y + n, x + w, y + h - n, argb);
      }
   }

   public static void roundBorder(UiCanvas c, int x, int y, int w, int h, int radius, int argb) {
      if (w > 0 && h > 0 && argb >>> 24 != 0) {
         if (h > 2 && w > 2) {
            int[] p = profile(fitRadius(radius, w, h));
            int n = p.length;
            int edgeInset = n == 0 ? 0 : p[0];
            fill(c, x + edgeInset, y, x + w - edgeInset, y + 1, argb);
            fill(c, x + edgeInset, y + h - 1, x + w - edgeInset, y + h, argb);

            for (int i = 1; i < n; i++) {
               int end = Math.max(p[i] + 1, p[i - 1]);
               sideStrips(c, x, y + i, w, p[i], end, argb);
               sideStrips(c, x, y + h - 1 - i, w, p[i], end, argb);
            }

            int sideTop = Math.max(n, 1);
            fill(c, x, y + sideTop, x + 1, y + h - sideTop, argb);
            fill(c, x + w - 1, y + sideTop, x + w, y + h - sideTop, argb);
         } else {
            roundRect(c, x, y, w, h, radius, argb);
         }
      }
   }

   public static void roundPanel(UiCanvas c, int x, int y, int w, int h, int radius, int fillArgb, int borderArgb) {
      if (w > 2 && h > 2) {
         int r = fitRadius(radius, w, h);
         roundBorder(c, x, y, w, h, r, borderArgb);
         roundRect(c, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fillArgb);
      } else {
         roundRect(c, x, y, w, h, radius, borderArgb);
      }
   }

   public static void dropShadow(UiCanvas c, int x, int y, int w, int h, int radius) {
      dropShadow(c, x, y, w, h, radius, 1610612736);
   }

   public static void dropShadow(UiCanvas c, int x, int y, int w, int h, int radius, int argb) {
      if (w > 0 && h > 0 && argb >>> 24 != 0) {
         int[] p = profile(fitRadius(radius, w, h));

         for (int i = 0; i < p.length; i++) {
            int own = rowInset(p, h, h - 1 - i);
            int shifted = rowInset(p, h, h - 2 - i);
            if (own > shifted) {
               sideStrips(c, x, y + h - 1 - i, w, shifted, own, argb);
            }
         }

         int last = rowInset(p, h, h - 1);
         fill(c, x + last, y + h, x + w - last, y + h + 1, argb);
      }
   }

   public static void roundGradientV(UiCanvas c, int x, int y, int w, int h, int radius, int top, int bottom) {
      gradientShape(c, x, y, w, h, radius, top, bottom, 0);
   }

   public static void roundGradientV(UiCanvas c, int x, int y, int w, int h, int radius, int top, int bottom, int lipArgb) {
      gradientShape(c, x, y, w, h, radius, top, bottom, lipArgb);
   }

   public static void dashedOutline(UiCanvas c, int x, int y, int w, int h, int radius, int argb) {
      if (w > 0 && h > 0 && argb >>> 24 != 0) {
         int r = Math.max(0, Math.min(radius, 3));
         dashesH(c, x + r, x + w - r, y, argb);
         if (h > 1) {
            dashesH(c, x + r, x + w - r, y + h - 1, argb);
         }

         int v = Math.max(r, 1);
         dashesV(c, x, y + v, y + h - v, argb);
         if (w > 1) {
            dashesV(c, x + w - 1, y + v, y + h - v, argb);
         }
      }
   }

   public static void hairlineH(UiCanvas c, int x0, int x1, int y, int argb) {
      if (argb >>> 24 != 0) {
         fill(c, x0, y, x1, y + 1, argb);
      }
   }

   public static void hairlineV(UiCanvas c, int x, int y0, int y1, int argb) {
      if (argb >>> 24 != 0) {
         fill(c, x, y0, x + 1, y1, argb);
      }
   }

   public static void steppedLine(UiCanvas c, int x0, int y0, int x1, int y1, int argb) {
      if (argb >>> 24 != 0) {
         int dx = x1 - x0;
         int dy = y1 - y0;
         if (dx != 0 && dy != 0) {
            if (Math.abs(dy) >= Math.abs(dx)) {
               int step = dy > 0 ? 1 : -1;
               int runStart = y0;
               int runX = x0;
               int y = y0 + step;

               while (true) {
                  boolean end = y == y1 + step;
                  int x = end ? Integer.MIN_VALUE : x0 + Math.round((float)(y - y0) * dx / dy);
                  if (end || x != runX) {
                     int last = y - step;
                     fill(c, runX, Math.min(runStart, last), runX + 1, Math.max(runStart, last) + 1, argb);
                     if (end) {
                        return;
                     }

                     runStart = y;
                     runX = x;
                  }

                  y += step;
               }
            } else {
               int step = dx > 0 ? 1 : -1;
               int runStart = x0;
               int runY = y0;
               int x = x0 + step;

               while (true) {
                  boolean end = x == x1 + step;
                  int y = end ? Integer.MIN_VALUE : y0 + Math.round((float)(x - x0) * dy / dx);
                  if (end || y != runY) {
                     int last = x - step;
                     fill(c, Math.min(runStart, last), runY, Math.max(runStart, last) + 1, runY + 1, argb);
                     if (end) {
                        return;
                     }

                     runStart = x;
                     runY = y;
                  }

                  x += step;
               }
            }
         } else {
            fill(c, Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1) + 1, Math.max(y0, y1) + 1, argb);
         }
      }
   }

   public static void dot(UiCanvas c, int x, int y, int size, int argb) {
      roundRect(c, x, y, size, size, 3, argb);
   }

   public static void disc(UiCanvas c, int cx, int cy, int r, int argb) {
      if (r >= 0 && argb >>> 24 != 0) {
         for (int dy = -r; dy <= r; dy++) {
            int half = halfWidth(r, dy);
            fill(c, cx - half, cy + dy, cx + half + 1, cy + dy + 1, argb);
         }
      }
   }

   public static void ring(UiCanvas c, int cx, int cy, int r, int argb) {
      if (r >= 0 && argb >>> 24 != 0) {
         for (int dy = -r; dy <= r; dy++) {
            int outer = halfWidth(r, dy);
            int inner = Math.abs(dy) <= r - 1 ? halfWidth(r - 1, dy) : -1;
            if (inner < 0) {
               fill(c, cx - outer, cy + dy, cx + outer + 1, cy + dy + 1, argb);
            } else {
               int width = Math.max(1, outer - inner);
               fill(c, cx - outer, cy + dy, cx - outer + width, cy + dy + 1, argb);
               fill(c, cx + outer + 1 - width, cy + dy, cx + outer + 1, cy + dy + 1, argb);
            }
         }
      }
   }

   public static void triangleDown(UiCanvas c, int cx, int y, int rows, int argb) {
      for (int i = 0; i < rows; i++) {
         int half = rows - 1 - i;
         fill(c, cx - half, y + i, cx + half + 1, y + i + 1, argb);
      }
   }

   public static void triangleUp(UiCanvas c, int cx, int y, int rows, int argb) {
      for (int i = 0; i < rows; i++) {
         fill(c, cx - i, y + i, cx + i + 1, y + i + 1, argb);
      }
   }

   public static void focusRing(UiCanvas c, int x, int y, int w, int h, int radius) {
      roundBorder(c, x - 1, y - 1, w + 2, h + 2, Math.min(3, radius + 1), -8054);
   }

   public static void pill(UiCanvas c, int x, int y, int w, Sprites.Sprite leftCap, Sprites.Sprite rightCap, int argb) {
      if (argb >>> 24 != 0 && w > 0) {
         if (w < leftCap.w() + rightCap.w()) {
            roundRect(c, x, y, w, leftCap.h(), 2, argb);
         } else {
            Sprites.draw(c, leftCap, x, y, argb);
            fill(c, x + leftCap.w(), y, x + w - rightCap.w(), y + leftCap.h(), argb);
            Sprites.draw(c, rightCap, x + w - rightCap.w(), y, argb);
         }
      }
   }

   public static int trackedText(UiCanvas c, String s, int x, int y, int argb, int tracking, boolean shadow) {
      int at = x;
      int i = 0;
      int len = s.length();

      while (i < len) {
         int cp = s.codePointAt(i);
         String glyph = glyph(s, i, cp);
         c.text(glyph, at, y, argb, shadow);
         at += c.textWidth(glyph);
         i += Character.charCount(cp);
         if (i < len) {
            at += tracking;
         }
      }

      return at - x;
   }

   public static int trackedWidth(UiCanvas c, String s, int tracking) {
      int width = 0;
      int glyphs = 0;
      int i = 0;
      int len = s.length();

      while (i < len) {
         int cp = s.codePointAt(i);
         width += c.textWidth(glyph(s, i, cp));
         glyphs++;
         i += Character.charCount(cp);
      }

      return glyphs == 0 ? 0 : width + tracking * (glyphs - 1);
   }

   private static String glyph(String s, int index, int cp) {
      if (cp < GLYPHS.length) {
         String cached = GLYPHS[cp];
         if (cached == null) {
            cached = String.valueOf((char)cp);
            GLYPHS[cp] = cached;
         }

         return cached;
      } else {
         return s.substring(index, index + Character.charCount(cp));
      }
   }

   private static void gradientShape(UiCanvas c, int x, int y, int w, int h, int radius, int top, int bottom, int lip) {
      if (w > 0 && h > 0) {
         boolean hasLip = lip >>> 24 != 0;
         int[] p = profile(fitRadius(radius, w, h));
         int n = p.length;

         for (int i = 0; i < n; i++) {
            fill(c, x + p[i], y + i, x + w - p[i], y + i + 1, rowColour(top, bottom, i, h));
            int row = h - 1 - i;
            int colour = hasLip && row == h - 1 ? lip : rowColour(top, bottom, row, h);
            fill(c, x + p[i], y + row, x + w - p[i], y + row + 1, colour);
         }

         int middleTop = n;
         int middleBottom = h - n;
         if (hasLip && n == 0) {
            middleBottom = h - 1;
            fill(c, x, y + h - 1, x + w, y + h, lip);
         }

         if (middleBottom > middleTop) {
            c.gradientV(
               x,
               y + middleTop,
               x + w,
               y + middleBottom,
               Theme.lerpArgb(top, bottom, (float)middleTop / h),
               Theme.lerpArgb(top, bottom, (float)middleBottom / h)
            );
         }
      }
   }

   private static int rowColour(int top, int bottom, int row, int h) {
      return Theme.lerpArgb(top, bottom, (row + 0.5F) / h);
   }

   private static void dashesH(UiCanvas c, int x0, int x1, int y, int argb) {
      for (int x = x0; x < x1; x += 4) {
         fill(c, x, y, Math.min(x + 2, x1), y + 1, argb);
      }
   }

   private static void dashesV(UiCanvas c, int x, int y0, int y1, int argb) {
      for (int y = y0; y < y1; y += 4) {
         fill(c, x, y, x + 1, Math.min(y + 2, y1), argb);
      }
   }

   private static void sideStrips(UiCanvas c, int x, int rowY, int w, int from, int to, int argb) {
      fill(c, x + from, rowY, x + to, rowY + 1, argb);
      fill(c, x + w - to, rowY, x + w - from, rowY + 1, argb);
   }

   private static int rowInset(int[] p, int h, int row) {
      if (row < p.length) {
         return p[row];
      } else {
         return row >= h - p.length ? p[h - 1 - row] : 0;
      }
   }

   private static int halfWidth(int r, int dy) {
      return (int)Math.floor(Math.sqrt((double)r * r - (double)dy * dy) + 0.5);
   }

   private static int[] profile(int radius) {
      return switch (radius) {
         case 1 -> R1;
         case 2 -> R2;
         default -> radius >= 3 ? R3 : R0;
      };
   }

   private static void fill(UiCanvas c, int x0, int y0, int x1, int y1, int argb) {
      if (x1 > x0 && y1 > y0) {
         c.fill(x0, y0, x1, y1, argb);
      }
   }
}
