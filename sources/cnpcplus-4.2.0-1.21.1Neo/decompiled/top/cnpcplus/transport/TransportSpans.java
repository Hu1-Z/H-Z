package top.cnpcplus.transport;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.nbt.CompoundTag;

public final class TransportSpans {
   public static final int FLAG_BOLD = 1;
   public static final int FLAG_UNDERLINE = 2;
   public static final int FLAG_ITALIC = 4;
   public static final int CLEAR_COLOR = -2;

   private TransportSpans() {
   }

   public static List<TransportSpans.Span> parse(String raw) {
      List<TransportSpans.Span> out = new ArrayList<>();
      if (raw != null && !raw.isEmpty()) {
         for (String part : raw.split(";")) {
            if (!part.isEmpty()) {
               String[] f = part.split(",");
               if (f.length >= 4) {
                  try {
                     int s = Integer.parseInt(f[0].trim());
                     int e = Integer.parseInt(f[1].trim());
                     int c = Integer.parseInt(f[2].trim());
                     int fl = Integer.parseInt(f[3].trim());
                     if (e > s) {
                        out.add(new TransportSpans.Span(s, e, c, fl));
                     }
                  } catch (NumberFormatException var11) {
                  }
               }
            }
         }

         return out;
      } else {
         return out;
      }
   }

   public static String serialize(List<TransportSpans.Span> spans) {
      if (spans != null && !spans.isEmpty()) {
         StringBuilder sb = new StringBuilder();

         for (TransportSpans.Span s : spans) {
            if (sb.length() > 0) {
               sb.append(';');
            }

            sb.append(s.start).append(',').append(s.end).append(',').append(s.rgb).append(',').append(s.flags);
         }

         return sb.toString();
      } else {
         return "";
      }
   }

   public static String apply(String raw, int start, int end, int rgb, int flags, boolean toggle) {
      start = Math.max(0, start);
      if (end <= start) {
         return raw == null ? "" : raw;
      }

      List<TransportSpans.Span> spans = parse(raw);
      TreeSet<Integer> edges = new TreeSet<>();
      edges.add(0);
      edges.add(start);
      edges.add(end);

      for (TransportSpans.Span s : spans) {
         edges.add(Math.max(0, s.start));
         edges.add(Math.max(0, s.end));
      }

      boolean removeFlag = toggle && flags != 0;

      for (int edge : edges) {
         if (edge >= start && edge < end && (flagsAt(spans, edge) & flags) != flags) {
            removeFlag = false;
            break;
         }
      }

      List<TransportSpans.Span> next = new ArrayList<>();
      Integer prev = null;

      for (int edge : edges) {
         if (prev != null && edge > prev) {
            int color = colorAt(spans, prev, -1);
            int format = flagsAt(spans, prev);
            if (prev >= start && prev < end) {
               if (toggle && flags == 0) {
                  color = -1;
                  format = 0;
               } else {
                  if (rgb >= 0) {
                     color = rgb & 16777215;
                  } else if (rgb == -2) {
                     color = -1;
                  }

                  format = removeFlag ? format & ~flags : format | flags;
               }
            }

            if (color >= 0 || format != 0) {
               TransportSpans.Span last = next.isEmpty() ? null : next.get(next.size() - 1);
               if (last != null && last.end == prev && last.rgb == color && last.flags == format) {
                  last.end = edge;
               } else {
                  next.add(new TransportSpans.Span(prev, edge, color, format));
               }
            }
         }

         prev = edge;
      }

      return serialize(next);
   }

   public static String[] fromLegacy(String text) {
      if (text != null && !text.isEmpty()) {
         if (text.indexOf(167) < 0) {
            return new String[]{text, ""};
         }

         StringBuilder clean = new StringBuilder();
         List<int[]> events = new ArrayList<>();
         int curColor = -1;
         int curFlags = 0;
         int i = 0;
         int n = text.length();

         while (i < n) {
            char c = text.charAt(i);
            if (c == 167 && i + 1 < n) {
               char k = text.charAt(i + 1);
               if (k == 'x') {
                  int[] rgb = parseHexColor(text, i);
                  if (rgb != null) {
                     curColor = rgb[0];
                     events.add(new int[]{clean.length(), curColor, curFlags});
                     i += 14;
                     continue;
                  }
               }

               if (k == 'r') {
                  curColor = -1;
                  curFlags = 0;
                  events.add(new int[]{clean.length(), -1, 0});
                  i += 2;
               } else if (k != 'l' && k != 'n' && k != 'o') {
                  clean.append(c);
                  i++;
               } else {
                  curFlags |= k == 'l' ? 1 : (k == 'n' ? 2 : 4);
                  events.add(new int[]{clean.length(), curColor, curFlags});
                  i += 2;
               }
            } else {
               clean.append(c);
               i++;
            }
         }

         List<TransportSpans.Span> spans = new ArrayList<>();
         int start = 0;
         int color = -1;
         int flags = 0;

         for (int[] e : events) {
            if (e[0] > start && (color >= 0 || flags != 0)) {
               spans.add(new TransportSpans.Span(start, e[0], color, flags));
            }

            start = e[0];
            color = e[1];
            flags = e[2];
         }

         if (clean.length() > start && (color >= 0 || flags != 0)) {
            spans.add(new TransportSpans.Span(start, clean.length(), color, flags));
         }

         return new String[]{clean.toString(), serialize(spans)};
      } else {
         return new String[]{text == null ? "" : text, ""};
      }
   }

   public static int legacyCodeLength(String text, int pos) {
      if (pos + 1 < text.length() && text.charAt(pos) == 167) {
         char code = Character.toLowerCase(text.charAt(pos + 1));
         if (code == 'x' && parseHexColor(text, pos) != null) {
            return 14;
         } else {
            return "0123456789abcdeflnor".indexOf(code) >= 0 ? 2 : 0;
         }
      } else {
         return 0;
      }
   }

   private static int[] parseHexColor(String text, int pos) {
      int[] digits = new int[6];
      int p = pos + 2;

      for (int i = 0; i < 6; i++) {
         if (p + 1 >= text.length() || text.charAt(p) != 167) {
            return null;
         }

         int v = Character.digit(text.charAt(p + 1), 16);
         if (v < 0) {
            return null;
         }

         digits[i] = v;
         p += 2;
      }

      int rgb = digits[0] << 20 | digits[1] << 16 | digits[2] << 12 | digits[3] << 8 | digits[4] << 4 | digits[5];
      return new int[]{rgb & 16777215};
   }

   public static void cleanLegacy(CompoundTag meta) {
      if (meta != null) {
         TransportKeys keys = null;
         String desc = meta.getString("Desc");
         if (desc.indexOf(167) >= 0) {
            String[] r = fromLegacy(desc);
            meta.putString("Desc", r[0]);
            String merged = merge(r[1], meta.getString("DescSpans"));
            meta.putString("DescSpans", merged);
         }

         String tab = meta.getString("TabText");
         if (tab.indexOf(167) >= 0) {
            String[] r = fromLegacy(tab);
            meta.putString("TabText", r[0]);
            meta.putString("TabSpans", merge(r[1], meta.getString("TabSpans")));
         }
      }
   }

   public static String merge(String a, String b) {
      if (a == null || a.isEmpty()) {
         return b == null ? "" : b;
      } else {
         return b != null && !b.isEmpty() ? a + ";" + b : a;
      }
   }

   public static int colorAt(List<TransportSpans.Span> spans, int index, int fallback) {
      int rgb = fallback;
      if (spans != null) {
         for (TransportSpans.Span s : spans) {
            if (index >= s.start && index < s.end && s.rgb >= 0) {
               rgb = s.rgb;
            }
         }
      }

      return rgb;
   }

   public static int flagsAt(List<TransportSpans.Span> spans, int index) {
      int f = 0;
      if (spans != null) {
         for (TransportSpans.Span s : spans) {
            if (index >= s.start && index < s.end) {
               f |= s.flags;
            }
         }
      }

      return f;
   }

   public static final class Span {
      public int start;
      public int end;
      public int rgb;
      public int flags;

      public Span(int start, int end, int rgb, int flags) {
         this.start = start;
         this.end = end;
         this.rgb = rgb;
         this.flags = flags;
      }
   }
}
