package crash_assistant_relocated_libs.jexl3;

import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import crash_assistant_relocated_libs.jexl3.introspection.JexlUberspect;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.MathContext;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class JexlConfigLoader {
   private JexlConfigLoader() {
   }

   public static JexlBuilder load(InputStream in) throws IOException {
      return load(new InputStreamReader(in, StandardCharsets.UTF_8));
   }

   public static JexlBuilder load(Reader reader) throws IOException {
      JexlBuilder builder = new JexlBuilder();
      JexlFeatures features = new JexlFeatures();
      parse(reader instanceof BufferedReader ? (BufferedReader)reader : new BufferedReader(reader), builder, features);
      return builder.features(features);
   }

   public static JexlEngine engine(InputStream in) throws IOException {
      return load(in).create();
   }

   private static void parse(BufferedReader reader, JexlBuilder builder, JexlFeatures features) throws IOException {
      String section = null;
      Map<String, Object> sectionData = null;
      List<String> currentList = null;
      String currentListKey = null;

      String raw;
      while ((raw = reader.readLine()) != null) {
         int indent = leadingSpaces(raw);
         String stripped = ltrim(raw);
         if (!stripped.isEmpty() && stripped.charAt(0) != '#') {
            String line = stripComment(stripped);
            if (!line.isEmpty()) {
               if (indent == 0) {
                  if (section != null) {
                     if (currentList != null && currentListKey != null) {
                        sectionData.put(currentListKey, currentList);
                     }

                     flushSection(section, sectionData, builder, features);
                     section = null;
                     sectionData = null;
                     currentList = null;
                     currentListKey = null;
                  }

                  int colon = line.indexOf(58);
                  String key = colon < 0 ? line : rtrim(line.substring(0, colon));
                  String val = colon < 0 ? "" : ltrim(line.substring(colon + 1));
                  if (val.isEmpty()) {
                     section = key;
                     sectionData = new LinkedHashMap<>();
                  } else {
                     applyTopLevel(key, val, builder);
                  }
               } else if (section != null) {
                  if (line.charAt(0) == '-') {
                     String item = unquote(ltrim(line.substring(1)));
                     if (currentList == null) {
                        currentList = new ArrayList<>();
                        currentListKey = section;
                     }

                     currentList.add(item);
                  } else {
                     int colon = line.indexOf(58);
                     String key = colon < 0 ? line : rtrim(line.substring(0, colon));
                     String val = colon < 0 ? "" : ltrim(line.substring(colon + 1));
                     if (val.isEmpty()) {
                        if (currentList != null && currentListKey != null) {
                           sectionData.put(currentListKey, currentList);
                        }

                        currentListKey = key;
                        currentList = new ArrayList<>();
                     } else {
                        if (currentList != null && currentListKey != null) {
                           sectionData.put(currentListKey, currentList);
                           currentList = null;
                           currentListKey = null;
                        }

                        sectionData.put(key, val);
                     }
                  }
               }
            }
         }
      }

      if (section != null) {
         if (currentList != null && currentListKey != null) {
            sectionData.put(currentListKey, currentList);
         }

         flushSection(section, sectionData, builder, features);
      }
   }

   private static void flushSection(String section, Map<String, Object> data, JexlBuilder builder, JexlFeatures features) {
      switch (section) {
         case "permissions":
            applyPermissions(data, builder);
            break;
         case "namespaces":
            applyNamespaces(data, builder);
            break;
         case "arithmetic":
            applyArithmetic(data, builder);
            break;
         case "features":
            applyFeatures(data, features);
            break;
         case "imports":
            Object list = data.get(section);
            if (list instanceof List) {
               builder.imports((List)list);
            }
      }
   }

   private static void applyTopLevel(String key, String value, JexlBuilder builder) {
      switch (key) {
         case "strict":
            builder.strict(parseBool(value));
            break;
         case "silent":
            builder.silent(parseBool(value));
            break;
         case "safe":
            builder.safe(parseBool(value));
            break;
         case "cancellable":
            builder.cancellable(parseBool(value));
            break;
         case "antish":
            builder.antish(parseBool(value));
            break;
         case "lexical":
            builder.lexical(parseBool(value));
            break;
         case "lexicalShade":
            builder.lexicalShade(parseBool(value));
            break;
         case "strictInterpolation":
            builder.strictInterpolation(parseBool(value));
            break;
         case "booleanLogical":
            builder.booleanLogical(parseBool(value));
            break;
         case "debug":
            builder.debug(parseBool(value));
            break;
         case "cache":
            builder.cache(parseInt(value));
            break;
         case "cacheThreshold":
            builder.cacheThreshold(parseInt(value));
            break;
         case "stackOverflow":
            builder.stackOverflow(parseInt(value));
            break;
         case "collectMode":
            builder.collectMode(parseInt(value));
            break;
         case "charset":
            builder.charset(Charset.forName(value));
            break;
         case "strategy":
            builder.strategy(parseStrategy(value));
      }
   }

   private static void applyPermissions(Map<String, Object> data, JexlBuilder builder) {
      Object baseVal = data.get("base");
      JexlPermissions perms = "UNRESTRICTED".equals(baseVal)
         ? JexlPermissions.UNRESTRICTED
         : ("SECURE".equals(baseVal) ? JexlPermissions.SECURE : ("RESTRICTED".equals(baseVal) ? JexlPermissions.RESTRICTED : JexlPermissions.NONE));
      Object rules = data.get("rules");
      if (rules instanceof List && !((List)rules).isEmpty()) {
         List<String> ruleList = (List<String>)rules;
         perms = perms.compose(ruleList.toArray(new String[0]));
      }

      Object classes = data.get("classes");
      if (classes instanceof List && !((List)classes).isEmpty()) {
         perms = new JexlPermissions.ClassPermissions(perms, (List)classes);
      }

      Object logging = data.get("logging");
      if (logging != null) {
         String name = logging instanceof String ? (String)logging : "";
         perms = name.isEmpty() ? perms.logging() : perms.logging(name);
      }

      builder.permissions(perms);
   }

   private static void applyNamespaces(Map<String, Object> data, JexlBuilder builder) {
      Map<String, Object> ns = new LinkedHashMap<>(data.size());

      for (Entry<String, Object> e : data.entrySet()) {
         if (e.getValue() instanceof String) {
            try {
               ns.put(e.getKey(), Class.forName((String)e.getValue()));
            } catch (ClassNotFoundException ex) {
               throw new IllegalArgumentException("namespace class not found: " + e.getValue(), ex);
            }
         }
      }

      if (!ns.isEmpty()) {
         builder.namespaces(ns);
      }
   }

   private static void applyArithmetic(Map<String, Object> data, JexlBuilder builder) {
      String className = data.containsKey("clazz") ? (String)data.get("clazz") : JexlArithmetic.class.getName();
      boolean astrict = !data.containsKey("strict") || parseBool((String)data.get("strict"));

      Class<?> clazz;
      try {
         clazz = Class.forName(className);
      } catch (ClassNotFoundException e) {
         throw new IllegalArgumentException("arithmetic class not found: " + className, e);
      }

      try {
         if (data.containsKey("mathContext")) {
            MathContext mc = (MathContext)MathContext.class.getField((String)data.get("mathContext")).get(null);
            int scale = data.containsKey("mathScale") ? parseInt((String)data.get("mathScale")) : -1;
            builder.arithmetic((JexlArithmetic)clazz.getConstructor(boolean.class, MathContext.class, int.class).newInstance(astrict, mc, scale));
         } else {
            builder.arithmetic((JexlArithmetic)clazz.getConstructor(boolean.class).newInstance(astrict));
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalArgumentException("cannot instantiate arithmetic class " + className, e);
      }
   }

   private static void applyFeatures(Map<String, Object> data, JexlFeatures features) {
      for (Entry<String, Object> e : data.entrySet()) {
         String key = e.getKey();
         Object val = e.getValue();
         if ("reservedNames".equals(key) && val instanceof List) {
            features.reservedNames((List)val);
         } else if (val instanceof String) {
            try {
               Method m = JexlFeatures.class.getMethod(key, boolean.class);
               m.invoke(features, parseBool((String)val));
            } catch (NoSuchMethodException var7) {
            } catch (IllegalAccessException | InvocationTargetException ex) {
               throw new IllegalArgumentException("cannot set feature " + key, ex);
            }
         }
      }
   }

   private static JexlUberspect.ResolverStrategy parseStrategy(String name) {
      return "MAP_STRATEGY".equals(name) ? JexlUberspect.MAP_STRATEGY : JexlUberspect.JEXL_STRATEGY;
   }

   private static boolean parseBool(String s) {
      return "true".equalsIgnoreCase(s) || "yes".equalsIgnoreCase(s) || "on".equalsIgnoreCase(s);
   }

   private static int parseInt(String s) {
      return Integer.parseInt(s.trim());
   }

   private static int leadingSpaces(String s) {
      int i = 0;

      while (i < s.length() && (s.charAt(i) == ' ' || s.charAt(i) == '\t')) {
         i++;
      }

      return i;
   }

   private static String ltrim(String s) {
      int i = 0;

      while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
         i++;
      }

      return i == 0 ? s : s.substring(i);
   }

   private static String rtrim(String s) {
      int i = s.length();

      while (i > 0 && Character.isWhitespace(s.charAt(i - 1))) {
         i--;
      }

      return i == s.length() ? s : s.substring(0, i);
   }

   private static String stripComment(String s) {
      boolean inDouble = false;
      boolean inSingle = false;

      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         if (c == '"' && !inSingle) {
            inDouble = !inDouble;
         } else if (c == '\'' && !inDouble) {
            inSingle = !inSingle;
         } else if (c == '#' && !inDouble && !inSingle && i > 0 && Character.isWhitespace(s.charAt(i - 1))) {
            return rtrim(s.substring(0, i));
         }
      }

      return s;
   }

   private static String unquote(String s) {
      if (s.length() >= 2) {
         char first = s.charAt(0);
         char last = s.charAt(s.length() - 1);
         if (first == '"' && last == '"' || first == '\'' && last == '\'') {
            return s.substring(1, s.length() - 1);
         }
      }

      return s;
   }
}
