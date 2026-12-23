package bin.cnpcplus.util;

import net.minecraft.ChatFormatting;

public final class FormatUtil {
   private FormatUtil() {
   }

   public static String toSection(String text) {
      return text != null && !text.isEmpty() ? text.replace('&', '§') : "";
   }

   public static boolean hasFormatCodes(String text) {
      if (text != null && !text.isEmpty()) {
         for (int i = 0; i < text.length() - 1; i++) {
            char c = text.charAt(i);
            if (c == '&' || c == 167) {
               char next = Character.toLowerCase(text.charAt(i + 1));
               if ("0123456789abcdefklmnor".indexOf(next) >= 0) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static String applyDefault(String text, String format) {
      if (text == null) {
         text = "";
      }

      if (format == null || format.isEmpty()) {
         return toSection(text);
      } else {
         return hasFormatCodes(text) ? toSection(text) : toSection(format + text);
      }
   }

   public static int parseHexColor(String hex, int fallback) {
      if (hex != null && !hex.isEmpty()) {
         String s = hex.trim();
         if (s.startsWith("#")) {
            s = s.substring(1);
         }

         if (s.startsWith("0x") || s.startsWith("0X")) {
            s = s.substring(2);
         }

         try {
            if (s.length() == 6) {
               return Integer.parseInt(s, 16) & 16777215;
            }

            if (s.length() == 8) {
               return Integer.parseInt(s, 16);
            }

            if (s.length() <= 6) {
               return Integer.parseInt(s, 16) & 16777215;
            }
         } catch (NumberFormatException var4) {
         }

         return fallback;
      } else {
         return fallback;
      }
   }

   public static int firstColorOr(String format, int fallback) {
      if (format != null && !format.isEmpty()) {
         String s = toSection(format);

         for (int i = 0; i < s.length() - 1; i++) {
            if (s.charAt(i) == 167) {
               char code = Character.toLowerCase(s.charAt(i + 1));
               ChatFormatting fmt = ChatFormatting.getByCode(code);
               if (fmt != null && fmt.isColor() && fmt.getColor() != null) {
                  return fmt.getColor();
               }
            }
         }

         return fallback;
      } else {
         return fallback;
      }
   }

   public static int resolveColor(int hexColor, String format, int fallback) {
      return hexColor != fallback && hexColor != 0 ? hexColor & 16777215 : firstColorOr(format, fallback);
   }
}
