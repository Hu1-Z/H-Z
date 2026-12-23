package top.cnpcplus.text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import top.cnpcplus.transport.TransportSpans;

public record StyledText(String text, String spans) {
   public StyledText {
      text = text == null ? "" : text;
      spans = spans == null ? "" : spans;
   }

   public StyledText apply(int start, int end, int rgb, int flags, boolean toggle) {
      return new StyledText(this.text, TransportSpans.apply(this.spans, Math.max(0, start), Math.min(this.text.length(), end), rgb, flags, toggle));
   }

   public StyledText edit(String next) {
      next = next == null ? "" : next;
      if (this.text.equals(next)) {
         return this;
      }

      int start = 0;
      int oldEnd = this.text.length();
      int newEnd = next.length();

      while (start < oldEnd && start < newEnd && this.text.charAt(start) == next.charAt(start)) {
         start++;
      }

      if (start > 0 && start < oldEnd && Character.isLowSurrogate(this.text.charAt(start))) {
         start--;
      }

      while (oldEnd > start && newEnd > start && this.text.charAt(oldEnd - 1) == next.charAt(newEnd - 1)) {
         oldEnd--;
         newEnd--;
      }

      if (oldEnd < this.text.length() && oldEnd > start && Character.isLowSurrogate(this.text.charAt(oldEnd))) {
         oldEnd++;
         newEnd++;
      }

      return this.replace(start, oldEnd, next.substring(start, newEnd));
   }

   public StyledText replace(int start, int end, String replacement) {
      int added = replacement.length();
      int delta = added - (end - start);
      List<TransportSpans.Span> source = TransportSpans.parse(this.spans);
      List<TransportSpans.Span> out = new ArrayList<>();

      for (TransportSpans.Span span : source) {
         int s = Math.max(0, span.start);
         int e = Math.min(this.text.length(), span.end);
         if (s < start && e > s) {
            out.add(new TransportSpans.Span(s, Math.min(e, start), span.rgb, span.flags));
         }

         if (e > end) {
            out.add(new TransportSpans.Span(Math.max(s, end) + delta, e + delta, span.rgb, span.flags));
         }
      }

      if (added > 0) {
         int at = start < this.text.length() ? start : start - 1;
         int color = TransportSpans.colorAt(source, at, -1);
         int flags = TransportSpans.flagsAt(source, at);
         if (color >= 0 || flags != 0) {
            out.add(new TransportSpans.Span(start, start + added, color, flags));
         }
      }

      return new StyledText(this.text.substring(0, start) + replacement + this.text.substring(end), TransportSpans.serialize(out));
   }

   public StyledText replaceAll(String token, String replacement) {
      if (token.isEmpty()) {
         return this;
      }

      StyledText value = this;
      int pos = 0;

      while ((pos = value.text.indexOf(token, pos)) >= 0) {
         value = value.replace(pos, pos + token.length(), replacement);
         pos += replacement.length();
      }

      return value;
   }

   public StyledText legacy() {
      String[] legacy = TransportSpans.fromLegacy(this.text);
      if (legacy[0].equals(this.text)) {
         return this;
      }

      StyledText adjusted = this;
      int source = 0;
      int removed = 0;

      while (source < this.text.length()) {
         int length = TransportSpans.legacyCodeLength(this.text, source);
         if (length > 0) {
            adjusted = adjusted.replace(source - removed, source - removed + length, "");
            source += length;
            removed += length;
         } else {
            source++;
         }
      }

      return new StyledText(legacy[0], TransportSpans.merge(legacy[1], adjusted.spans));
   }

   public Component component() {
      return this.component(0, this.text.length(), TransportSpans.parse(this.spans));
   }

   public Component component(int start, int end) {
      return this.component(start, end, TransportSpans.parse(this.spans));
   }

   private Component component(int start, int end, List<TransportSpans.Span> styles) {
      MutableComponent out = Component.empty();
      int i = start;

      while (i < end) {
         Style style = styleAt(styles, i);
         int j = i + Character.charCount(this.text.codePointAt(i));

         while (j < end && style.equals(styleAt(styles, j))) {
            j += Character.charCount(this.text.codePointAt(j));
         }

         out.append(Component.literal(this.text.substring(i, j)).setStyle(style));
         i = j;
      }

      return out;
   }

   private static Style styleAt(List<TransportSpans.Span> styles, int index) {
      int color = TransportSpans.colorAt(styles, index, -1);
      int flags = TransportSpans.flagsAt(styles, index);
      Style style = Style.EMPTY.withBold((flags & 1) != 0).withUnderlined((flags & 2) != 0).withItalic((flags & 4) != 0);
      return color < 0 ? style : style.withColor(color);
   }

   public List<StyledText.Line> lines(double maxWidth, ToDoubleFunction<Component> measure) {
      List<TransportSpans.Span> styles = TransportSpans.parse(this.spans);
      List<StyledText.Line> out = new ArrayList<>();
      int start = 0;

      while (start < this.text.length()) {
         int i = start;
         int breakAt = -1;

         while (i < this.text.length()) {
            int cp = this.text.codePointAt(i);
            if (cp == 10 || cp == 13) {
               break;
            }

            int next = i + Character.charCount(cp);
            double width = measure.applyAsDouble(this.component(start, next, styles));
            if (maxWidth > 0.0 && width > maxWidth && i > start) {
               if (breakAt > start) {
                  i = breakAt;
               }
               break;
            }

            i = next;
            if (Character.isWhitespace(cp)) {
               breakAt = i;
            }
         }

         Component line = this.component(start, i, styles);
         out.add(new StyledText.Line(start, i, line, measure.applyAsDouble(line)));
         start = i;
         if (start < this.text.length() && (this.text.charAt(start) == '\n' || this.text.charAt(start) == '\r')) {
            char newline = this.text.charAt(start++);
            if (newline == '\r' && start < this.text.length() && this.text.charAt(start) == '\n') {
               start++;
            }

            if (start == this.text.length()) {
               out.add(new StyledText.Line(start, start, Component.empty(), 0.0));
            }
         }
      }

      if (out.isEmpty()) {
         out.add(new StyledText.Line(0, 0, Component.empty(), 0.0));
      }

      return out;
   }

   public record Line(int start, int end, Component component, double width) {
   }
}
