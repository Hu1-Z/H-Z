package com.typesafe.config.impl;

import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigOrigin;
import com.typesafe.config.ConfigSyntax;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public final class ConfigImplUtil {
   static boolean equalsHandlingNull(Object a, Object b) {
      if (a == null && b != null) {
         return false;
      } else if (a != null && b == null) {
         return false;
      } else {
         return a == b ? true : a.equals(b);
      }
   }

   static boolean isC0Control(int codepoint) {
      return codepoint >= 0 && codepoint <= 31;
   }

   public static String renderJsonString(String s) {
      StringBuilder sb = new StringBuilder();
      sb.append('"');

      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         switch (c) {
            case '\b':
               sb.append("\\b");
               break;
            case '\t':
               sb.append("\\t");
               break;
            case '\n':
               sb.append("\\n");
               break;
            case '\f':
               sb.append("\\f");
               break;
            case '\r':
               sb.append("\\r");
               break;
            case '"':
               sb.append("\\\"");
               break;
            case '\\':
               sb.append("\\\\");
               break;
            default:
               if (isC0Control(c)) {
                  sb.append(String.format("\\u%04x", Integer.valueOf(c)));
               } else {
                  sb.append(c);
               }
         }
      }

      sb.append('"');
      return sb.toString();
   }

   static String renderStringUnquotedIfPossible(String s) {
      if (s.length() == 0) {
         return renderJsonString(s);
      }

      int first = s.codePointAt(0);
      if (!Character.isDigit(first) && first != 45) {
         if (!s.startsWith("include") && !s.startsWith("true") && !s.startsWith("false") && !s.startsWith("null") && !s.contains("//")) {
            for (int i = 0; i < s.length(); i++) {
               char c = s.charAt(i);
               if (!Character.isLetter(c) && !Character.isDigit(c) && c != '-') {
                  return renderJsonString(s);
               }
            }

            return s;
         } else {
            return renderJsonString(s);
         }
      } else {
         return renderJsonString(s);
      }
   }

   static boolean isWhitespace(int codepoint) {
      switch (codepoint) {
         case 10:
         case 32:
         case 160:
         case 8199:
         case 8239:
         case 65279:
            return true;
         default:
            return Character.isWhitespace(codepoint);
      }
   }

   public static String unicodeTrim(String s) {
      int length = s.length();
      if (length == 0) {
         return s;
      }

      int start = 0;

      while (start < length) {
         char c = s.charAt(start);
         if (c != ' ' && c != '\n') {
            int cp = s.codePointAt(start);
            if (!isWhitespace(cp)) {
               break;
            }

            start += Character.charCount(cp);
         } else {
            start++;
         }
      }

      int end = length;

      while (end > start) {
         char c = s.charAt(end - 1);
         if (c != ' ' && c != '\n') {
            int cp;
            int delta;
            if (Character.isLowSurrogate(c)) {
               cp = s.codePointAt(end - 2);
               delta = 2;
            } else {
               cp = s.codePointAt(end - 1);
               delta = 1;
            }

            if (!isWhitespace(cp)) {
               break;
            }

            end -= delta;
         } else {
            end--;
         }
      }

      return s.substring(start, end);
   }

   public static ConfigException extractInitializerError(ExceptionInInitializerError e) {
      Throwable cause = e.getCause();
      if (cause != null && cause instanceof ConfigException) {
         return (ConfigException)cause;
      } else {
         throw e;
      }
   }

   static File urlToFile(URL url) {
      try {
         return new File(url.toURI());
      } catch (URISyntaxException e) {
         return new File(url.getPath());
      } catch (IllegalArgumentException e) {
         return new File(url.getPath());
      }
   }

   public static String joinPath(String... elements) {
      return new Path(elements).render();
   }

   public static String joinPath(List<String> elements) {
      return joinPath(elements.toArray(new String[0]));
   }

   public static List<String> splitPath(String path) {
      Path p = Path.newPath(path);
      List<String> elements = new ArrayList<>();

      while (p != null) {
         elements.add(p.first());
         p = p.remainder();
      }

      return elements;
   }

   public static ConfigOrigin readOrigin(ObjectInputStream in) throws IOException {
      return SerializedConfigValue.readOrigin(in, null);
   }

   public static void writeOrigin(ObjectOutputStream out, ConfigOrigin origin) throws IOException {
      SerializedConfigValue.writeOrigin(new DataOutputStream(out), (SimpleConfigOrigin)origin, null);
   }

   static String toCamelCase(String originalName) {
      String[] words = originalName.split("-+");
      StringBuilder nameBuilder = new StringBuilder(originalName.length());

      for (String word : words) {
         if (nameBuilder.length() == 0) {
            nameBuilder.append(word);
         } else {
            nameBuilder.append(word.substring(0, 1).toUpperCase());
            nameBuilder.append(word.substring(1));
         }
      }

      return nameBuilder.toString();
   }

   private static char underscoreMappings(int num) {
      switch (num) {
         case 1:
            return '.';
         case 2:
            return '-';
         case 3:
            return '_';
         default:
            return '\u0000';
      }
   }

   static String envVariableAsProperty(String variable, String prefix) throws ConfigException {
      StringBuilder builder = new StringBuilder();
      String strippedPrefix = variable.substring(prefix.length(), variable.length());
      int underscores = 0;

      for (char c : strippedPrefix.toCharArray()) {
         if (c == '_') {
            underscores++;
         } else {
            if (underscores > 0 && underscores < 4) {
               builder.append(underscoreMappings(underscores));
            } else if (underscores > 3) {
               throw new ConfigException.BadPath(variable, "Environment variable contains an un-mapped number of underscores.");
            }

            underscores = 0;
            builder.append(c);
         }
      }

      if (underscores > 0 && underscores < 4) {
         builder.append(underscoreMappings(underscores));
      } else if (underscores > 3) {
         throw new ConfigException.BadPath(variable, "Environment variable contains an un-mapped number of underscores.");
      }

      return builder.toString();
   }

   public static ConfigSyntax syntaxFromExtension(String filename) {
      if (filename == null) {
         return null;
      } else if (filename.endsWith(".json")) {
         return ConfigSyntax.JSON;
      } else if (filename.endsWith(".conf")) {
         return ConfigSyntax.CONF;
      } else {
         return filename.endsWith(".properties") ? ConfigSyntax.PROPERTIES : null;
      }
   }
}
