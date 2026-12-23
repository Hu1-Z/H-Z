package starlight_lnk.tacz_x_guns_lights_addon.api.light;

public final class LightColor {
   public static final LightColor WHITE = new LightColor(16777215);
   public static final LightColor ORANGE = new LightColor(16752704);
   public static final LightColor RED = new LightColor(16728128);
   public static final LightColor BLUE = new LightColor(4227327);
   public static final LightColor GREEN = new LightColor(4259648);
   public static final LightColor YELLOW = new LightColor(16777024);
   private final int rgb;

   public LightColor(int rgb) {
      this.rgb = rgb & 16777215;
   }

   public int rgb() {
      return this.rgb;
   }

   public int red() {
      return this.rgb >> 16 & 0xFF;
   }

   public int green() {
      return this.rgb >> 8 & 0xFF;
   }

   public int blue() {
      return this.rgb & 0xFF;
   }

   public static LightColor fromHex(String hex) {
      if (hex == null) {
         return WHITE;
      }

      String s = hex.trim();
      if (s.isEmpty()) {
         return WHITE;
      }

      if (s.startsWith("#")) {
         s = s.substring(1);
      } else if (s.length() >= 2 && s.charAt(0) == '0' && (s.charAt(1) == 'x' || s.charAt(1) == 'X')) {
         s = s.substring(2);
      }

      if (s.length() != 6) {
         return WHITE;
      }

      try {
         int rgb = Integer.parseInt(s, 16);
         return new LightColor(rgb);
      } catch (NumberFormatException e) {
         return WHITE;
      }
   }

   @Override
   public String toString() {
      return String.format("LightColor[#%06X]", this.rgb);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof LightColor other ? this.rgb == other.rgb : false;
      }
   }

   @Override
   public int hashCode() {
      return this.rgb;
   }
}
