package fi.dy.masa.malilib.util;

import java.util.Objects;

@Deprecated
public class Color4f {
   public static final Color4f WHITE = new Color4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static final Color4f ZERO = new Color4f(0.0F, 0.0F, 0.0F, 0.0F);
   public final float r;
   public final float g;
   public final float b;
   public final float a;
   public final int intValue;

   public Color4f(float r, float g, float b) {
      this(r, g, b, 1.0F);
   }

   public Color4f(float r, float g, float b, float a) {
      if (r == -0.0F) {
         r = 0.0F;
      }

      if (g == -0.0F) {
         g = 0.0F;
      }

      if (b == -0.0F) {
         b = 0.0F;
      }

      if (a == -0.0F) {
         a = 0.0F;
      }

      this.r = r;
      this.g = g;
      this.b = b;
      this.a = a;
      this.intValue = (int)(a * 255.0F) << 24 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
   }

   public static Color4f fromColor(int color) {
      float alpha = ((color & 0xFF000000) >>> 24) / 255.0F;
      return fromColor(color, alpha);
   }

   public static Color4f fromColor(int color, float alpha) {
      float r = ((color & 0xFF0000) >>> 16) / 255.0F;
      float g = ((color & 0xFF00) >>> 8) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      return new Color4f(r, g, b, alpha);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj == null) {
         return false;
      }

      if (this.getClass() != obj.getClass()) {
         return false;
      }

      Color4f other = (Color4f)obj;
      return this.intValue == other.intValue;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.intValue);
   }

   public String toHexString() {
      return String.format("#%08X", this.intValue);
   }

   @Override
   public String toString() {
      return this.toHexString();
   }

   public static Color4f fromColor(Color4f color, float alpha) {
      return new Color4f(color.r, color.g, color.b, alpha);
   }
}
