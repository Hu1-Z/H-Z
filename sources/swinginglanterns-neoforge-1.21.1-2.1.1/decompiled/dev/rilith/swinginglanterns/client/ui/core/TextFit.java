package dev.rilith.swinginglanterns.client.ui.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

public final class TextFit {
   public static final String ELLIPSIS = "...";

   private TextFit() {
   }

   public static String trim(String s, int maxWidth, ToIntFunction<String> width) {
      if (s == null) {
         return "";
      }

      if (width.applyAsInt(s) <= maxWidth) {
         return s;
      }

      int ellipsis = width.applyAsInt("...");
      return maxWidth < ellipsis ? prefixFitting(s, maxWidth, width) : stripTrailingSpaces(prefixFitting(s, maxWidth - ellipsis, width)) + "...";
   }

   public static List<String> wrap(String s, int maxWidth, ToIntFunction<String> width) {
      List<String> lines = new ArrayList<>();
      if (s != null && !s.isEmpty()) {
         int max = Math.max(1, maxWidth);

         for (String paragraph : s.split("\n", -1)) {
            wrapParagraph(paragraph, max, width, lines);
         }

         return lines;
      } else {
         lines.add("");
         return lines;
      }
   }

   static String prefixFitting(String s, int maxWidth, ToIntFunction<String> width) {
      if (!s.isEmpty() && width.applyAsInt(s) > maxWidth) {
         int lo = 0;
         int hi = s.codePointCount(0, s.length());

         while (hi - lo > 1) {
            int mid = lo + hi >>> 1;
            if (width.applyAsInt(s.substring(0, s.offsetByCodePoints(0, mid))) <= maxWidth) {
               lo = mid;
            } else {
               hi = mid;
            }
         }

         return s.substring(0, s.offsetByCodePoints(0, lo));
      } else {
         return s;
      }
   }

   private static void wrapParagraph(String paragraph, int maxWidth, ToIntFunction<String> width, List<String> out) {
      String[] words = paragraph.trim().split(" +");
      String line = "";
      boolean any = false;

      for (String word : words) {
         if (!word.isEmpty()) {
            any = true;
            if (!line.isEmpty()) {
               String joined = line + " " + word;
               if (width.applyAsInt(joined) <= maxWidth) {
                  line = joined;
                  continue;
               }

               out.add(line);
               line = "";
            }

            String rest = word;

            while (width.applyAsInt(rest) > maxWidth) {
               String piece = prefixFitting(rest, maxWidth, width);
               if (piece.isEmpty()) {
                  piece = rest.substring(0, rest.offsetByCodePoints(0, 1));
               }

               out.add(piece);
               rest = rest.substring(piece.length());
            }

            line = rest;
         }
      }

      if (!line.isEmpty() || !any) {
         out.add(line);
      }
   }

   private static String stripTrailingSpaces(String s) {
      int end = s.length();

      while (end > 0 && s.charAt(end - 1) == ' ') {
         end--;
      }

      return s.substring(0, end);
   }
}
