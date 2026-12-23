package crash_assistant_relocated_libs.jexl3.parser;

import java.util.Objects;

public class StringParser {
   private static final int UCHAR_LEN = 4;
   private static final int SHIFT = 12;
   private static final int BASE10 = 10;
   private static final char LAST_ASCII = '\u007f';
   private static final char FIRST_ASCII = ' ';

   public static String buildRegex(CharSequence str) {
      return buildString(str.subSequence(1, str.length()), true);
   }

   public static String buildString(CharSequence str, boolean eatsep) {
      return buildString(str, eatsep, true);
   }

   private static String buildString(CharSequence str, boolean eatsep, boolean esc) {
      StringBuilder strb = new StringBuilder(str.length());
      char sep = eatsep ? str.charAt(0) : '\u0000';
      int end = str.length() - (eatsep ? 1 : 0);
      int begin = eatsep ? 1 : 0;
      read(strb, str, begin, end, sep, esc);
      return strb.toString();
   }

   public static String buildTemplate(CharSequence str, boolean eatsep) {
      return buildString(str, eatsep, false);
   }

   public static String escapeIdentifier(String str) {
      StringBuilder strb = null;
      if (str != null) {
         int n = 0;

         for (int last = str.length(); n < last; n++) {
            char c = str.charAt(n);
            switch (c) {
               case ' ':
               case '"':
               case '\'':
               case '\\':
                  if (strb == null) {
                     strb = new StringBuilder(last);
                     strb.append(str, 0, n);
                  }

                  strb.append('\\');
                  strb.append(c);
                  break;
               default:
                  if (strb != null) {
                     strb.append(c);
                  }
            }
         }
      }

      return Objects.toString(strb, str);
   }

   public static String escapeString(CharSequence str, char delim) {
      if (str == null) {
         return null;
      }

      int length = str.length();
      StringBuilder strb = new StringBuilder(length + 2);
      if (delim > 0) {
         strb.append(delim);
      }

      for (int i = 0; i < length; i++) {
         char c = str.charAt(i);
         String hex;
         int h;
         switch (c) {
            case '\u0000':
               continue;
            case '\b':
               strb.append('\\');
               strb.append('b');
               continue;
            case '\t':
               strb.append('\\');
               strb.append('t');
               continue;
            case '\n':
               strb.append('\\');
               strb.append('n');
               continue;
            case '\f':
               strb.append('\\');
               strb.append('f');
               continue;
            case '\r':
               strb.append('\\');
               strb.append('r');
               continue;
            case '\\':
               if (delim > 0) {
                  strb.append('\\');
               }

               strb.append('\\');
               continue;
            default:
               if (c == delim) {
                  strb.append('\\');
                  strb.append(delim);
                  continue;
               }

               if (c >= ' ' && c <= 127) {
                  strb.append(c);
                  continue;
               }

               strb.append('\\');
               strb.append('u');
               hex = Integer.toHexString(c);
               h = hex.length();
         }

         while (h < 4) {
            strb.append('0');
            h++;
         }

         strb.append(hex);
      }

      if (delim > 0) {
         strb.append(delim);
      }

      return strb.toString();
   }

   private static int read(StringBuilder strb, CharSequence str, int begin, int end, char sep, boolean esc) {
      boolean escape = false;

      int index;
      for (index = begin; index < end; index++) {
         char c = str.charAt(index);
         if (escape) {
            if (c == 'u' && index + 4 < end && readUnicodeChar(strb, str, index + 1) > 0) {
               index += 4;
            } else {
               boolean notSeparator = sep == 0 ? c != '\'' && c != '"' : c != sep;
               if (!notSeparator || c == '\\') {
                  strb.append(c);
               } else if (!esc) {
                  strb.append('\\').append(c);
               } else {
                  switch (c) {
                     case 'b':
                        strb.append('\b');
                        break;
                     case 'f':
                        strb.append('\f');
                        break;
                     case 'n':
                        strb.append('\n');
                        break;
                     case 'r':
                        strb.append('\r');
                        break;
                     case 't':
                        strb.append('\t');
                        break;
                     default:
                        strb.append('\\').append(c);
                  }
               }
            }

            escape = false;
         } else if (c == '\\') {
            escape = true;
         } else {
            strb.append(c);
            if (c == sep) {
               break;
            }
         }
      }

      return index;
   }

   public static int readString(StringBuilder strb, CharSequence str, int index, char sep) {
      return read(strb, str, index, str.length(), sep, true);
   }

   private static int readUnicodeChar(StringBuilder strb, CharSequence str, int begin) {
      char xc = 0;
      int bits = 12;

      for (int offset = 0; offset < 4; offset++) {
         char c = str.charAt(begin + offset);
         int value;
         if (c >= '0' && c <= '9') {
            value = c - '0';
         } else if (c >= 'a' && c <= 'h') {
            value = c - 'a' + 10;
         } else {
            if (c < 'A' || c > 'H') {
               return 0;
            }

            value = c - 'A' + 10;
         }

         xc = (char)(xc | value << bits);
         bits -= 4;
      }

      strb.append(xc);
      return 4;
   }

   public static String unescapeIdentifier(String str) {
      StringBuilder strb = null;
      if (str != null) {
         int n = 0;

         for (int last = str.length(); n < last; n++) {
            char c = str.charAt(n);
            if (c == '\\') {
               if (strb == null) {
                  strb = new StringBuilder(last);
                  strb.append(str, 0, n);
               }
            } else if (strb != null) {
               strb.append(c);
            }
         }
      }

      return Objects.toString(strb, str);
   }

   protected StringParser() {
   }
}
