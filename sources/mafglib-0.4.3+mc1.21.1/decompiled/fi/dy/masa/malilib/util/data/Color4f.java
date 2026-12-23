package fi.dy.masa.malilib.util.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fi.dy.masa.malilib.util.MathUtils;
import io.netty.buffer.ByteBuf;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.FastColor.ARGB32;

public class Color4f {
   public static final Codec<Color4f> RGBA_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            PrimitiveCodec.FLOAT.fieldOf("red").forGetter(get -> get.r),
            PrimitiveCodec.FLOAT.fieldOf("green").forGetter(get -> get.g),
            PrimitiveCodec.FLOAT.fieldOf("blue").forGetter(get -> get.b),
            PrimitiveCodec.FLOAT.fieldOf("alpha").forGetter(get -> get.a)
         )
         .apply(instance, Color4f::new)
   );
   public static final Codec<Color4f> RGB_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            PrimitiveCodec.FLOAT.fieldOf("red").forGetter(get -> get.r),
            PrimitiveCodec.FLOAT.fieldOf("green").forGetter(get -> get.g),
            PrimitiveCodec.FLOAT.fieldOf("blue").forGetter(get -> get.b)
         )
         .apply(instance, Color4f::new)
   );
   public static final Codec<Color4f> CODEC = RGBA_CODEC;
   public static final Codec<List<Color4f>> LIST_CODEC = CODEC.listOf();
   public static final StreamCodec<ByteBuf, Color4f> PACKET_CODEC = new StreamCodec<ByteBuf, Color4f>() {
      public void encode(ByteBuf buf, Color4f value) {
         ByteBufCodecs.FLOAT.encode(buf, value.r);
         ByteBufCodecs.FLOAT.encode(buf, value.g);
         ByteBufCodecs.FLOAT.encode(buf, value.b);
         ByteBufCodecs.FLOAT.encode(buf, value.a);
      }

      public Color4f decode(ByteBuf buf) {
         return new Color4f(
            (Float)ByteBufCodecs.FLOAT.decode(buf),
            (Float)ByteBufCodecs.FLOAT.decode(buf),
            (Float)ByteBufCodecs.FLOAT.decode(buf),
            (Float)ByteBufCodecs.FLOAT.decode(buf)
         );
      }
   };
   public static final Pattern HEX_8 = Pattern.compile("(?:0x|#)([a-fA-F0-9]{8})");
   public static final Pattern HEX_6 = Pattern.compile("(?:0x|#)([a-fA-F0-9]{6})");
   public static final Pattern HEX_4 = Pattern.compile("(?:0x|#)([a-fA-F0-9]{4})");
   public static final Pattern HEX_3 = Pattern.compile("(?:0x|#)([a-fA-F0-9]{3})");
   public static final Color4f WHITE = new Color4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static final Color4f ZERO = new Color4f(0.0F, 0.0F, 0.0F, 0.0F);
   public final float r;
   public final float g;
   public final float b;
   public final float a;
   public final int ri;
   public final int gi;
   public final int bi;
   public final int ai;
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

      r = MathUtils.clamp(r, 0.0F, 1.0F);
      g = MathUtils.clamp(g, 0.0F, 1.0F);
      b = MathUtils.clamp(b, 0.0F, 1.0F);
      a = MathUtils.clamp(a, 0.0F, 1.0F);
      this.r = r;
      this.g = g;
      this.b = b;
      this.a = a;
      this.ai = (int)(a * 255.0F);
      this.ri = (int)(r * 255.0F);
      this.gi = (int)(g * 255.0F);
      this.bi = (int)(b * 255.0F);
      this.intValue = this.ai << 24 | this.ri << 16 | this.gi << 8 | this.bi;
   }

   public Color4f withAlpha(float alpha) {
      return fromColor(this.intValue, alpha);
   }

   public int getIntValue() {
      return this.intValue;
   }

   @Override
   public String toString() {
      return getHexColorString(this.intValue);
   }

   public String getDebugString() {
      return String.format(
         "Color4f{hex=%s, a = %f, r = %f, g = %f, b = %f, intValue = %d}", getHexColorString(this.intValue), this.a, this.r, this.g, this.b, this.intValue
      );
   }

   public String toHexString() {
      return String.format("#%08X", this.intValue);
   }

   public int toVanillaArgb() {
      return ARGB32.colorFromFloat(this.a, this.r, this.g, this.b);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Color4f color4f = (Color4f)o;
         return this.intValue == color4f.intValue;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.intValue);
   }

   public static Color4f fromColor(int color) {
      float alpha = ((color & 0xFF000000) >>> 24) / 255.0F;
      return fromColor(color, alpha);
   }

   public static Color4f fromColor(Color4f color) {
      return fromColor(color.intValue);
   }

   public static Color4f fromString(String str) {
      return fromColor(getColorFromString(str, -1));
   }

   public static Color4f fromColor(int color, float alpha) {
      float r = ((color & 0xFF0000) >>> 16) / 255.0F;
      float g = ((color & 0xFF00) >>> 8) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      return new Color4f(r, g, b, alpha);
   }

   public static Color4f fromColor(Color4f color, float alpha) {
      return fromColor(color.intValue, alpha);
   }

   public static String getHexColorString(int color) {
      return String.format("#%08X", color);
   }

   public static int getColorFromString(String colorStr, int defaultColor) {
      Matcher matcher = HEX_8.matcher(colorStr);
      if (matcher.matches()) {
         try {
            return (int)Long.parseLong(matcher.group(1), 16);
         } catch (NumberFormatException var13) {
         }
      }

      matcher = HEX_6.matcher(colorStr);
      if (matcher.matches()) {
         try {
            return 0xFF000000 | (int)Long.parseLong(matcher.group(1), 16);
         } catch (NumberFormatException ignore) {
            return defaultColor;
         }
      } else {
         matcher = HEX_4.matcher(colorStr);
         if (matcher.matches()) {
            try {
               String str = matcher.group(1);
               int orig = Integer.parseInt(str, 16);
               int a = ((orig & 61440) >>> 12) * 17;
               int r = ((orig & 3840) >>> 8) * 17;
               int g = ((orig & 240) >>> 4) * 17;
               int b = (orig & 15) * 17;
               return a << 24 | r << 16 | g << 8 | b;
            } catch (NumberFormatException var12) {
            }
         }

         matcher = HEX_3.matcher(colorStr);
         if (matcher.matches()) {
            try {
               String str = matcher.group(1);
               int orig = Integer.parseInt(str, 16);
               int r = ((orig & 3840) >>> 8) * 17;
               int g = ((orig & 240) >>> 4) * 17;
               int b = (orig & 15) * 17;
               return 0xFF000000 | r << 16 | g << 8 | b;
            } catch (NumberFormatException var11) {
            }
         }

         try {
            return Integer.parseInt(colorStr, 10);
         } catch (NumberFormatException e) {
            return defaultColor;
         }
      }
   }

   public static int getColorFromHue(int hue) {
      return 0xFF000000 | Color.HSBtoRGB(hue % 360 / 360.0F, 1.0F, 1.0F) & 16777215;
   }

   public static float[] convertRgb2Hsv(int color) {
      float[] hsv = new float[3];
      int r = color >>> 16 & 0xFF;
      int g = color >>> 8 & 0xFF;
      int b = color & 0xFF;
      Color.RGBtoHSB(r, g, b, hsv);
      return hsv;
   }

   public static int toArgbInt(float a, float r, float g, float b) {
      int ai = (int)(a * 255.0F);
      int ri = (int)(r * 255.0F);
      int gi = (int)(g * 255.0F);
      int bi = (int)(b * 255.0F);
      return ai << 24 | ri << 16 | gi << 8 | bi;
   }
}
