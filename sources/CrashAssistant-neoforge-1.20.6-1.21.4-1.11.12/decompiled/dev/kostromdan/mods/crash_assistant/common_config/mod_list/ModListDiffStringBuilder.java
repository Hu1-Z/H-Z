package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ModListDiffStringBuilder {
   public List<ModListDiffStringBuilder.ColoredString> sb = new ArrayList<>();

   public void append(String text, String color, boolean endsWithNewLine) {
      this.sb.add(new ModListDiffStringBuilder.ColoredString(text, color, endsWithNewLine));
   }

   public void append(String text, String color) {
      this.append(text, color, true);
   }

   public void append(String text, boolean endsWithNewLine) {
      this.append(text, "", false);
   }

   public void append(String text) {
      this.append(text, "");
   }

   public String toText() {
      StringBuilder result = new StringBuilder();

      for (ModListDiffStringBuilder.ColoredString cs : this.sb) {
         result.append(cs.getText());
         if (cs.isEndsWithNewLine()) {
            result.append("\n");
         }
      }

      return result.toString().trim();
   }

   public String toHtml() {
      StringBuilder result = new StringBuilder();
      result.append("<html><body style='font-family: Arial; font-size: 12px;white-space: nowrap;'>");

      for (ModListDiffStringBuilder.ColoredString cs : this.sb) {
         result.append("<span" + (cs.getColor().isEmpty() ? "" : " style='color: " + cs.getColor() + ";'") + ">" + cs.getText() + "</span>");
         if (cs.isEndsWithNewLine()) {
            result.append("<br>");
         }
      }

      result.append("</body></html>");
      return result.toString();
   }

   public String toAnsi() {
      return this.toAnsi(false);
   }

   public String toAnsi(boolean withoutFirstString) {
      return this.toAnsi(withoutFirstString, CrashAssistantConfig.get("generated_message.ansi_block_pattern", false));
   }

   public String toAnsi(boolean withoutFirstString, String pattern) {
      String prefix = withoutFirstString ? "" : ModListDiff.getFilePrefix();
      String header = withoutFirstString ? "" : ModListDiff.getFirstString(true, false, null);
      return this.toFormattedString(pattern, prefix, header, !withoutFirstString);
   }

   public String toFormattedString(String pattern, String prefix, String header, boolean skipFirstInSb) {
      StringBuilder contentBuilder = new StringBuilder();
      boolean color_message = CrashAssistantConfig.getBoolean("generated_message.color_message");
      boolean first = skipFirstInSb;

      for (ModListDiffStringBuilder.ColoredString cs : this.sb) {
         if (first) {
            first = false;
         } else {
            if (!cs.getColor().isEmpty() && color_message) {
               contentBuilder.append(Enum.valueOf(AnsiColor.class, cs.getColor().toUpperCase()).getColorPrefix());
               contentBuilder.append(cs.getText());
               contentBuilder.append("\u001b[0m");
            } else {
               contentBuilder.append(cs.getText());
            }

            if (cs.isEndsWithNewLine()) {
               contentBuilder.append("\n");
            }
         }
      }

      String content = contentBuilder.toString();
      int start = 0;

      while (start < content.length() && Character.isWhitespace(content.charAt(start))) {
         start++;
      }

      int end = content.length();

      while (end > start && Character.isWhitespace(content.charAt(end - 1))) {
         end--;
      }

      content = content.substring(start, end);
      return pattern.replace("$PREFIX$", prefix).replace("$HEADER$", header).replace("$CONTENT$", content);
   }

   public static class ColoredString {
      private final String text;
      private final String color;
      private final boolean endsWithNewLine;

      public ColoredString(String text, String color, boolean endsWithNewLine) {
         this.text = text;
         this.color = color;
         this.endsWithNewLine = endsWithNewLine;
      }

      public String getText() {
         return this.text;
      }

      public String getColor() {
         return this.color;
      }

      public boolean isEndsWithNewLine() {
         return this.endsWithNewLine;
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ModListDiffStringBuilder.ColoredString that = (ModListDiffStringBuilder.ColoredString)o;
            return this.endsWithNewLine == that.endsWithNewLine && Objects.equals(this.text, that.text) && Objects.equals(this.color, that.color);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.text, this.color, this.endsWithNewLine);
      }

      @Override
      public String toString() {
         return "ColoredString{text='" + this.text + '\'' + ", color='" + this.color + '\'' + ", endsWithNewLine=" + this.endsWithNewLine + '}';
      }
   }
}
