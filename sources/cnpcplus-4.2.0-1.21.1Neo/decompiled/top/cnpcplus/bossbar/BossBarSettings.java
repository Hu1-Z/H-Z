package top.cnpcplus.bossbar;

import net.minecraft.nbt.CompoundTag;

public record BossBarSettings(int mode, int rgb) {
   public static final String KEY = "CNPCPlusBossbar";
   private static final int[] LEGACY_COLORS = new int[]{16733695, 5592575, 16733525, 5635925, 16777045, 11141290, 16777215};

   public BossBarSettings {
      mode = Math.max(0, Math.min(2, mode));
      rgb &= 16777215;
   }

   public static BossBarSettings read(CompoundTag tag) {
      if (tag.contains("CNPCPlusBossbar", 10)) {
         CompoundTag settings = tag.getCompound("CNPCPlusBossbar");
         return new BossBarSettings(settings.getInt("Mode"), settings.getInt("RGB"));
      } else {
         return new BossBarSettings(tag.getInt("BossBar"), legacyColor(tag.getInt("BossColor")));
      }
   }

   public static int legacyColor(int index) {
      return LEGACY_COLORS[Math.max(0, Math.min(LEGACY_COLORS.length - 1, index))];
   }

   public void write(CompoundTag tag) {
      CompoundTag settings = new CompoundTag();
      settings.putInt("Mode", this.mode);
      settings.putInt("RGB", this.rgb);
      tag.put("CNPCPlusBossbar", settings);
   }

   public static int hsvToRgb(float hue, float saturation, float value) {
      float h = (hue - (float)Math.floor(hue)) * 6.0F;
      float s = Math.max(0.0F, Math.min(1.0F, saturation));
      float v = Math.max(0.0F, Math.min(1.0F, value));
      float p = v * (1.0F - s);
      float q = v * (1.0F - s * (h - (int)h));
      float t = v * (1.0F - s * (1.0F - h + (int)h));

      float[] channels = switch ((int)h) {
         case 0 -> new float[]{v, t, p};
         case 1 -> new float[]{q, v, p};
         case 2 -> new float[]{p, v, t};
         case 3 -> new float[]{p, q, v};
         case 4 -> new float[]{t, p, v};
         default -> new float[]{v, p, q};
      };
      return Math.round(channels[0] * 255.0F) << 16 | Math.round(channels[1] * 255.0F) << 8 | Math.round(channels[2] * 255.0F);
   }

   public static float[] rgbToHsv(int rgb) {
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float delta = max - min;
      float hue = delta == 0.0F ? 0.0F : (max == r ? ((g - b) / delta + 6.0F) % 6.0F : (max == g ? (b - r) / delta + 2.0F : (r - g) / delta + 4.0F));
      return new float[]{hue / 6.0F, max == 0.0F ? 0.0F : delta / max, max};
   }
}
