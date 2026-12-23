package com.github.rinorsi.cadeditor.client.util.texteditor;

import com.github.franckyi.guapi.api.node.TextField;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class SNBTSyntaxHighlighter implements TextField.TextRenderer {
   private String source = "";
   private List<SNBTSyntaxHighlighter.Token> tokens = List.of();

   public void setSource(String text) {
      String updated = text == null ? "" : text;
      if (!Objects.equals(this.source, updated)) {
         this.source = updated;
         this.tokens = List.copyOf(tokenize(this.source));
      }
   }

   @Override
   public Component render(String view, int firstCharacterIndex) {
      if (view != null && !view.isEmpty()) {
         int absoluteStart = Math.max(0, firstCharacterIndex);
         int absoluteEnd = Math.min(this.source.length(), absoluteStart + view.length());
         if (absoluteStart >= absoluteEnd) {
            return Component.literal(view);
         }

         MutableComponent result = Component.empty();
         int cursor = absoluteStart;
         SyntaxHighlightingPalette palette = SyntaxHighlightingPreset.resolveCurrent().palette();

         for (SNBTSyntaxHighlighter.Token token : this.tokens) {
            if (token.end > absoluteStart) {
               if (token.start >= absoluteEnd) {
                  break;
               }

               if (cursor < Math.min(token.start, absoluteEnd)) {
                  int plainEnd = Math.min(token.start, absoluteEnd);
                  if (plainEnd > cursor) {
                     result.append(Component.literal(this.source.substring(cursor, plainEnd)));
                     cursor = plainEnd;
                  }
               }

               int colouredStart = Math.max(token.start, absoluteStart);
               int colouredEnd = Math.min(token.end, absoluteEnd);
               if (colouredEnd > colouredStart) {
                  result.append(Component.literal(this.source.substring(colouredStart, colouredEnd)).withStyle(palette.colour(token.type)));
                  cursor = colouredEnd;
               }
            }
         }

         if (cursor < absoluteEnd) {
            result.append(Component.literal(this.source.substring(cursor, absoluteEnd)));
         }

         return result;
      } else {
         return Component.empty();
      }
   }

   public List<SNBTSyntaxHighlighter.Token> getTokens() {
      return this.tokens;
   }

   private static List<SNBTSyntaxHighlighter.Token> tokenize(String text) {
      int length = text.length();
      if (length == 0) {
         return List.of();
      }

      List<SNBTSyntaxHighlighter.Token> result = new ArrayList<>();
      int i = 0;

      label125:
      while (i < length) {
         char c = text.charAt(i);
         if (Character.isWhitespace(c)) {
            i++;
         } else if (c != '"' && c != '\'') {
            if (isNumberStart(c, text, i)) {
               int start = i;
               if (c == '-') {
                  i++;
               }

               while (i < length && Character.isDigit(text.charAt(i))) {
                  i++;
               }

               if (i < length && text.charAt(i) == '.') {
                  i++;

                  while (i < length && Character.isDigit(text.charAt(i))) {
                     i++;
                  }
               }

               if (i < length && isNumericSuffix(text.charAt(i))) {
                  i++;
               }

               result.add(new SNBTSyntaxHighlighter.Token(start, i, SNBTSyntaxHighlighter.TokenType.NUMBER));
            } else if (isIdentifierStart(c)) {
               int start = i++;

               while (i < length && isIdentifierPart(text.charAt(i))) {
                  i++;
               }

               String word = text.substring(start, i);
               String lower = word.toLowerCase(Locale.ROOT);
               if ("true".equals(lower) || "false".equals(lower)) {
                  result.add(new SNBTSyntaxHighlighter.Token(start, i, SNBTSyntaxHighlighter.TokenType.BOOLEAN));
               } else if ("null".equals(lower)) {
                  result.add(new SNBTSyntaxHighlighter.Token(start, i, SNBTSyntaxHighlighter.TokenType.NULL));
               } else if (lookaheadIsKey(text, i)) {
                  result.add(new SNBTSyntaxHighlighter.Token(start, i, SNBTSyntaxHighlighter.TokenType.KEY));
               }
            } else if ("{}[]()".indexOf(c) >= 0) {
               result.add(new SNBTSyntaxHighlighter.Token(i, i + 1, SNBTSyntaxHighlighter.TokenType.SYMBOL));
               i++;
            } else if (":,=".indexOf(c) >= 0) {
               result.add(new SNBTSyntaxHighlighter.Token(i, i + 1, SNBTSyntaxHighlighter.TokenType.SEPARATOR));
               i++;
            } else {
               i++;
            }
         } else {
            int start = i++;
            boolean escape = false;

            while (i < length) {
               char ch = text.charAt(i);
               if (escape) {
                  escape = false;
               } else if (ch == '\\') {
                  escape = true;
               } else if (ch == c) {
                  i++;
                  SNBTSyntaxHighlighter.TokenType type = lookaheadIsKey(text, i) ? SNBTSyntaxHighlighter.TokenType.KEY : SNBTSyntaxHighlighter.TokenType.STRING;
                  result.add(new SNBTSyntaxHighlighter.Token(start, Math.min(i, length), type));
                  continue label125;
               }

               i++;
            }
            break;
         }
      }

      return result;
   }

   private static boolean lookaheadIsKey(String text, int index) {
      int i = index;

      while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
         i++;
      }

      return i < text.length() && (text.charAt(i) == ':' || text.charAt(i) == '=');
   }

   private static boolean isIdentifierStart(char c) {
      return Character.isLetter(c) || c == '_' || c == '$';
   }

   private static boolean isIdentifierPart(char c) {
      return Character.isLetterOrDigit(c) || c == '_' || c == '-' || c == '$';
   }

   private static boolean isNumberStart(char c, String text, int index) {
      return Character.isDigit(c) || c == '-' && index + 1 < text.length() && Character.isDigit(text.charAt(index + 1));
   }

   private static boolean isNumericSuffix(char c) {
      return "bBsSlLfFdD".indexOf(c) >= 0;
   }

   public static final class Token {
      private final int start;
      private final int end;
      private final SNBTSyntaxHighlighter.TokenType type;

      Token(int start, int end, SNBTSyntaxHighlighter.TokenType type) {
         this.start = start;
         this.end = end;
         this.type = type;
      }

      public int start() {
         return this.start;
      }

      public int end() {
         return this.end;
      }

      public SNBTSyntaxHighlighter.TokenType type() {
         return this.type;
      }
   }

   public enum TokenType {
      KEY,
      STRING,
      NUMBER,
      BOOLEAN,
      NULL,
      SYMBOL,
      SEPARATOR;
   }
}
