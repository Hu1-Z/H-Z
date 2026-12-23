package com.typesafe.config.impl;

import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigOrigin;
import com.typesafe.config.ConfigSyntax;
import com.typesafe.config.ConfigValueType;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

final class PathParser {
   static ConfigOrigin apiOrigin = SimpleConfigOrigin.newSimple("path parameter");

   static ConfigNodePath parsePathNode(String path) {
      return parsePathNode(path, ConfigSyntax.CONF);
   }

   static ConfigNodePath parsePathNode(String path, ConfigSyntax flavor) {
      StringReader reader = new StringReader(path);

      try {
         Iterator<Token> tokens = Tokenizer.tokenize(apiOrigin, reader, flavor);
         tokens.next();
         return parsePathNodeExpression(tokens, apiOrigin, path, flavor);
      } finally {
         reader.close();
      }
   }

   static Path parsePath(String path) {
      Path speculated = speculativeFastParsePath(path);
      if (speculated != null) {
         return speculated;
      }

      StringReader reader = new StringReader(path);

      try {
         Iterator<Token> tokens = Tokenizer.tokenize(apiOrigin, reader, ConfigSyntax.CONF);
         tokens.next();
         return parsePathExpression(tokens, apiOrigin, path);
      } finally {
         reader.close();
      }
   }

   protected static Path parsePathExpression(Iterator<Token> expression, ConfigOrigin origin) {
      return parsePathExpression(expression, origin, null, null, ConfigSyntax.CONF);
   }

   protected static Path parsePathExpression(Iterator<Token> expression, ConfigOrigin origin, String originalText) {
      return parsePathExpression(expression, origin, originalText, null, ConfigSyntax.CONF);
   }

   protected static ConfigNodePath parsePathNodeExpression(Iterator<Token> expression, ConfigOrigin origin) {
      return parsePathNodeExpression(expression, origin, null, ConfigSyntax.CONF);
   }

   protected static ConfigNodePath parsePathNodeExpression(Iterator<Token> expression, ConfigOrigin origin, String originalText, ConfigSyntax flavor) {
      ArrayList<Token> pathTokens = new ArrayList<>();
      Path path = parsePathExpression(expression, origin, originalText, pathTokens, flavor);
      return new ConfigNodePath(path, pathTokens);
   }

   protected static Path parsePathExpression(
      Iterator<Token> expression, ConfigOrigin origin, String originalText, ArrayList<Token> pathTokens, ConfigSyntax flavor
   ) {
      List<PathParser.Element> buf = new ArrayList<>();
      buf.add(new PathParser.Element("", false));
      if (!expression.hasNext()) {
         throw new ConfigException.BadPath(origin, originalText, "Expecting a field name or path here, but got nothing");
      }

      while (expression.hasNext()) {
         Token t = expression.next();
         if (pathTokens != null) {
            pathTokens.add(t);
         }

         if (!Tokens.isIgnoredWhitespace(t)) {
            if (Tokens.isValueWithType(t, ConfigValueType.STRING)) {
               AbstractConfigValue v = Tokens.getValue(t);
               String s = v.transformToString();
               addPathText(buf, true, s);
            } else if (t != Tokens.END) {
               String text;
               if (Tokens.isValue(t)) {
                  AbstractConfigValue v = Tokens.getValue(t);
                  if (pathTokens != null) {
                     pathTokens.remove(pathTokens.size() - 1);
                     pathTokens.addAll(splitTokenOnPeriod(t, flavor));
                  }

                  text = v.transformToString();
               } else {
                  if (!Tokens.isUnquotedText(t)) {
                     throw new ConfigException.BadPath(
                        origin, originalText, "Token not allowed in path expression: " + t + " (you can double-quote this token if you really want it here)"
                     );
                  }

                  if (pathTokens != null) {
                     pathTokens.remove(pathTokens.size() - 1);
                     pathTokens.addAll(splitTokenOnPeriod(t, flavor));
                  }

                  text = Tokens.getUnquotedText(t);
               }

               addPathText(buf, false, text);
            }
         }
      }

      PathBuilder pb = new PathBuilder();

      for (PathParser.Element e : buf) {
         if (e.sb.length() == 0 && !e.canBeEmpty) {
            throw new ConfigException.BadPath(
               origin, originalText, "path has a leading, trailing, or two adjacent period '.' (use quoted \"\" empty string if you want an empty element)"
            );
         }

         pb.appendKey(e.sb.toString());
      }

      return pb.result();
   }

   private static Collection<Token> splitTokenOnPeriod(Token t, ConfigSyntax flavor) {
      String tokenText = t.tokenText();
      if (tokenText.equals(".")) {
         return Collections.singletonList(t);
      }

      String[] splitToken = tokenText.split("\\.");
      ArrayList<Token> splitTokens = new ArrayList<>();

      for (String s : splitToken) {
         if (flavor == ConfigSyntax.CONF) {
            splitTokens.add(Tokens.newUnquotedText(t.origin(), s));
         } else {
            splitTokens.add(Tokens.newString(t.origin(), s, "\"" + s + "\""));
         }

         splitTokens.add(Tokens.newUnquotedText(t.origin(), "."));
      }

      if (tokenText.charAt(tokenText.length() - 1) != '.') {
         splitTokens.remove(splitTokens.size() - 1);
      }

      return splitTokens;
   }

   private static void addPathText(List<PathParser.Element> buf, boolean wasQuoted, String newText) {
      int i = wasQuoted ? -1 : newText.indexOf(46);
      PathParser.Element current = buf.get(buf.size() - 1);
      if (i < 0) {
         current.sb.append(newText);
         if (wasQuoted && current.sb.length() == 0) {
            current.canBeEmpty = true;
         }
      } else {
         current.sb.append(newText.substring(0, i));
         buf.add(new PathParser.Element("", false));
         addPathText(buf, false, newText.substring(i + 1));
      }
   }

   private static boolean looksUnsafeForFastParser(String s) {
      boolean lastWasDot = true;
      int len = s.length();
      if (s.isEmpty()) {
         return true;
      }

      if (s.charAt(0) == '.') {
         return true;
      }

      if (s.charAt(len - 1) == '.') {
         return true;
      }

      for (int i = 0; i < len; i++) {
         char c = s.charAt(i);
         if ((c < 'a' || c > 'z') && (c < 'A' || c > 'Z') && c != '_') {
            if (c == '.') {
               if (lastWasDot) {
                  return true;
               }

               lastWasDot = true;
            } else {
               if (c != '-') {
                  return true;
               }

               if (lastWasDot) {
                  return true;
               }
            }
         } else {
            lastWasDot = false;
         }
      }

      return lastWasDot;
   }

   private static Path fastPathBuild(Path tail, String s, int end) {
      int splitAt = s.lastIndexOf(46, end - 1);
      ArrayList<Token> tokens = new ArrayList<>();
      tokens.add(Tokens.newUnquotedText(null, s));
      Path withOneMoreElement = new Path(s.substring(splitAt + 1, end), tail);
      return splitAt < 0 ? withOneMoreElement : fastPathBuild(withOneMoreElement, s, splitAt);
   }

   private static Path speculativeFastParsePath(String path) {
      String s = ConfigImplUtil.unicodeTrim(path);
      return looksUnsafeForFastParser(s) ? null : fastPathBuild(null, s, s.length());
   }

   static class Element {
      StringBuilder sb;
      boolean canBeEmpty;

      Element(String initial, boolean canBeEmpty) {
         this.canBeEmpty = canBeEmpty;
         this.sb = new StringBuilder(initial);
      }

      @Override
      public String toString() {
         return "Element(" + this.sb.toString() + "," + this.canBeEmpty + ")";
      }
   }
}
