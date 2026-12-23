package bin.cnpcplus.script;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Set;

public final class ScriptLexical {
   private final List<ScriptLexical.Issue> issues = new ArrayList<>();
   private static final Set<String> PREFIX = Set.of(
      "return", "throw", "case", "delete", "typeof", "void", "new", "yield", "else", "do", "in", "of", "instanceof", "await"
   );
   private static final Set<String> CONTROL = Set.of("if", "while", "for", "switch", "catch", "with");
   private final String text;
   private final char[] out;
   private int cursor;

   private ScriptLexical(String text) {
      this.text = text;
      this.out = new char[text.length()];
      Arrays.fill(this.out, ' ');

      for (int i = 0; i < text.length(); i++) {
         if (text.charAt(i) == '\n' || text.charAt(i) == '\r') {
            this.out[i] = text.charAt(i);
         }
      }
   }

   public static String mask(String text) {
      ScriptLexical lexer = new ScriptLexical(text);
      lexer.code(false);
      return new String(lexer.out);
   }

   public static List<ScriptLexical.Issue> issues(String text) {
      ScriptLexical lexer = new ScriptLexical(text);
      lexer.code(false);
      return List.copyOf(lexer.issues);
   }

   private void code(boolean interpolation) {
      boolean regex = true;
      String previous = "";
      int braces = 0;
      Deque<Boolean> controlParens = new ArrayDeque<>();
      Deque<Boolean> objectBraces = new ArrayDeque<>();

      while (this.cursor < this.text.length()) {
         char c = this.text.charAt(this.cursor);
         char next = this.cursor + 1 < this.text.length() ? this.text.charAt(this.cursor + 1) : '\u0000';
         if (Character.isWhitespace(c)) {
            this.cursor++;
         } else if (c == '/' && next == '/') {
            while (this.cursor < this.text.length() && this.text.charAt(this.cursor) != '\n') {
               this.cursor++;
            }
         } else if (c == '/' && next == '*') {
            int start = this.cursor;
            int end = this.text.indexOf("*/", this.cursor + 2);
            if (end < 0) {
               this.issues.add(new ScriptLexical.Issue(start, 2, "unclosed_comment", "/*"));
            }

            this.cursor = end < 0 ? this.text.length() : end + 2;
         } else if (c == '\'' || c == '"') {
            int start = this.cursor;
            this.out[this.cursor] = '0';
            if (!this.quoted(c)) {
               this.issues.add(new ScriptLexical.Issue(start, 1, "unclosed_string", String.valueOf(c)));
            }

            regex = false;
            previous = "literal";
         } else if (c == '`') {
            int start = this.cursor;
            this.out[this.cursor++] = '0';
            if (!this.template()) {
               this.issues.add(new ScriptLexical.Issue(start, 1, "unclosed_string", "`"));
            } else {
               this.issues.add(new ScriptLexical.Issue(start, 1, "template_literal", "`"));
            }

            regex = false;
            previous = "literal";
         } else if (c == '/' && regex) {
            this.out[this.cursor++] = '0';
            boolean characterClass = false;

            while (true) {
               if (this.cursor < this.text.length()) {
                  char r = this.text.charAt(this.cursor++);
                  if (r == '\\') {
                     this.cursor = Math.min(this.text.length(), this.cursor + 1);
                     continue;
                  }

                  if (r == '[') {
                     characterClass = true;
                  }

                  if (r == ']') {
                     characterClass = false;
                  }

                  if (r != '\n' && r != '\r') {
                     if (r != '/' || characterClass) {
                        continue;
                     }

                     while (this.cursor < this.text.length() && Character.isLetter(this.text.charAt(this.cursor))) {
                        this.cursor++;
                     }
                  }
               }

               regex = false;
               previous = "literal";
               break;
            }
         } else if (Character.isJavaIdentifierStart(c)) {
            int start = this.cursor++;

            while (this.cursor < this.text.length() && Character.isJavaIdentifierPart(this.text.charAt(this.cursor))) {
               this.cursor++;
            }

            this.text.getChars(start, this.cursor, this.out, start);
            boolean property = previous.equals(".");
            previous = this.text.substring(start, this.cursor);
            regex = !property && PREFIX.contains(previous);
         } else if (Character.isDigit(c)) {
            int start = this.cursor++;

            while (this.cursor < this.text.length() && (Character.isJavaIdentifierPart(this.text.charAt(this.cursor)) || this.text.charAt(this.cursor) == '.')) {
               this.cursor++;
            }

            this.text.getChars(start, this.cursor, this.out, start);
            regex = false;
            previous = "literal";
         } else {
            this.out[this.cursor++] = c;
            if (c == '{') {
               braces++;
               objectBraces.push(Set.of("=", "(", "[", ",", ":", "return", "yield").contains(previous));
            }

            if (c == '}') {
               if (interpolation && braces == 0) {
                  return;
               }

               braces--;
            }

            if (c == '(') {
               controlParens.push(CONTROL.contains(previous));
            }

            if (c == ')') {
               regex = !controlParens.isEmpty() && controlParens.pop();
            } else if (c == '}') {
               regex = objectBraces.isEmpty() || !objectBraces.pop();
            } else if ((c != '+' || next != '+') && (c != '-' || next != '-')) {
               regex = c != ']' && c != '.';
            } else {
               this.out[this.cursor++] = next;
            }

            previous = String.valueOf(c);
         }
      }
   }

   private boolean quoted(char quote) {
      this.cursor++;

      while (this.cursor < this.text.length()) {
         char c = this.text.charAt(this.cursor++);
         if (c != '\\') {
            if (c == quote) {
               return true;
            }

            if (c == '\n' || c == '\r') {
               return false;
            }
         } else {
            this.cursor = Math.min(this.text.length(), this.cursor + 1);
         }
      }

      return false;
   }

   private boolean template() {
      while (this.cursor < this.text.length()) {
         char c = this.text.charAt(this.cursor++);
         if (c == '\\') {
            this.cursor = Math.min(this.text.length(), this.cursor + 1);
         } else {
            if (c == '`') {
               return true;
            }

            if (c == '$' && this.cursor < this.text.length() && this.text.charAt(this.cursor) == '{') {
               this.out[this.cursor++] = '{';
               this.code(true);
            }
         }
      }

      return false;
   }

   public record Issue(int offset, int length, String kind, String subject) {
   }
}
