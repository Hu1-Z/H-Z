package top.cnpcplus.transport;

public final class TransportKeys {
   public static final String ICON = "Icon";
   public static final String ICON_SEL = "IconSel";
   public static final String IMAGE = "Image";
   public static final String IMAGE_MODE = "ImageMode";
   public static final String DESC = "Desc";
   public static final String ICON_SIZE = "IconSize";
   public static final String IMAGE_ZOOM = "ImageZoom";
   public static final String TEXT_COLOR = "TextColor";
   public static final String TEXT_SIZE = "TextSize";
   public static final String NAME = "Name";
   public static final String DELETE = "Delete";
   public static final String IMG_X = "ImgX";
   public static final String IMG_Y = "ImgY";
   public static final String IMG_SCALE = "ImgScale";
   public static final String SRC_W = "SrcW";
   public static final String SRC_H = "SrcH";
   public static final String DESC_SPANS = "DescSpans";
   public static final String NAME_SPANS = "NameSpans";
   public static final int MODE_FILL = 0;
   public static final int MODE_STRETCH = 1;
   public static final int MODE_TILE = 2;
   public static final int MODE_CENTER = 3;
   public static final int MODE_FIT = 4;
   public static final int MODE_COUNT = 5;
   public static final String DIR_NAME = "cnpcplus_transport";
   public static final int MAX_IMAGE_BYTES = 4194304;
   public static final int MAX_IMAGE_DIM = 2048;

   private TransportKeys() {
   }

   public static String sanitize(String raw) {
      if (raw != null && !raw.isEmpty()) {
         StringBuilder sb = new StringBuilder(64);

         for (int i = 0; i < raw.length() && sb.length() < 64; i++) {
            char c = raw.charAt(i);
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_' || c == '-') {
               sb.append(c);
            }
         }

         return sb.toString();
      } else {
         return "";
      }
   }
}
