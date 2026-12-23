package org.luaj.vm2.ast;

import java.nio.charset.StandardCharsets;
import org.luaj.vm2.LuaString;

public class Str {
   private Str() {
   }

   public static LuaString quoteString(String image) {
      String s = image.substring(1, image.length() - 1);
      byte[] bytes = unquote(s);
      return LuaString.valueUsing(bytes);
   }

   public static LuaString charString(String image) {
      String s = image.substring(1, image.length() - 1);
      byte[] bytes = unquote(s);
      return LuaString.valueUsing(bytes);
   }

   public static LuaString longString(String image) {
      int i = image.indexOf(91, image.indexOf(91) + 1) + 1;
      String[] s = image.substring(i, image.length() - i).split("^\\r?\\n?", 2);
      byte[] b = s[s.length - 1].getBytes(StandardCharsets.UTF_8);
      return LuaString.valueUsing(b);
   }

   public static byte[] unquote(String s) {
      StringBuilder builder = new StringBuilder();
      char[] c = s.toCharArray();
      int i = 0;

      for (int n = c.length; i < n; i++) {
         if (c[i] == '\\' && i < n - 1) {
            i++;
            switch (c[i]) {
               case '"':
                  builder.append('"');
                  break;
               case '#':
               case '$':
               case '%':
               case '&':
               case '(':
               case ')':
               case '*':
               case '+':
               case ',':
               case '-':
               case '.':
               case '/':
               case ':':
               case ';':
               case '<':
               case '=':
               case '>':
               case '?':
               case '@':
               case 'A':
               case 'B':
               case 'C':
               case 'D':
               case 'E':
               case 'F':
               case 'G':
               case 'H':
               case 'I':
               case 'J':
               case 'K':
               case 'L':
               case 'M':
               case 'N':
               case 'O':
               case 'P':
               case 'Q':
               case 'R':
               case 'S':
               case 'T':
               case 'U':
               case 'V':
               case 'W':
               case 'X':
               case 'Y':
               case 'Z':
               case '[':
               case ']':
               case '^':
               case '_':
               case '`':
               case 'c':
               case 'd':
               case 'e':
               case 'g':
               case 'h':
               case 'i':
               case 'j':
               case 'k':
               case 'l':
               case 'm':
               case 'o':
               case 'p':
               case 'q':
               case 's':
               case 'u':
               default:
                  builder.append(c[i]);
                  break;
               case '\'':
                  builder.append('\'');
                  break;
               case '0':
               case '1':
               case '2':
               case '3':
               case '4':
               case '5':
               case '6':
               case '7':
               case '8':
               case '9':
                  int d = c[i++] - '0';

                  for (int j = 0; i < n && j < 2 && c[i] >= '0' && c[i] <= '9'; j++) {
                     d = d * 10 + c[i] - 48;
                     i++;
                  }

                  builder.append((char)d);
                  i--;
                  break;
               case '\\':
                  builder.append('\\');
                  break;
               case 'a':
                  builder.append('\u0007');
                  break;
               case 'b':
                  builder.append('\b');
                  break;
               case 'f':
                  builder.append('\f');
                  break;
               case 'n':
                  builder.append('\n');
                  break;
               case 'r':
                  builder.append('\r');
                  break;
               case 't':
                  builder.append('\t');
                  break;
               case 'v':
                  builder.append('\u000b');
            }
         } else {
            builder.append(c[i]);
         }
      }

      return builder.toString().getBytes(StandardCharsets.UTF_8);
   }
}
