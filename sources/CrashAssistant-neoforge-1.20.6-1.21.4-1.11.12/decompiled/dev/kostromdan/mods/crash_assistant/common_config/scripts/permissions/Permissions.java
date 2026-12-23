package dev.kostromdan.mods.crash_assistant.common_config.scripts.permissions;

import crash_assistant_relocated_libs.jexl3.JexlBuilder;
import crash_assistant_relocated_libs.jexl3.JexlEngine;
import crash_assistant_relocated_libs.jexl3.JexlFeatures;
import crash_assistant_relocated_libs.jexl3.introspection.JexlPermissions;
import dev.kostromdan.mods.crash_assistant.common_config.scripts.JexlStreamArithmetic;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public class Permissions {
   private static JexlEngine engine = null;
   private static final Map<String, Class<?>> CLAZZ_MAP = new HashMap<>();
   private static final Set<String> WHITELISTED_CLASSES = new HashSet<>();
   private static final Set<String> WHITELISTED_PACKAGES = new HashSet<>();
   private static final boolean isDevEnvironment = Files.isRegularFile(
      Paths.get("app/src/main/java/dev/kostromdan/mods/crash_assistant/app/CrashAssistantApp.java")
   );

   public static synchronized JexlEngine getEngine() {
      if (engine != null) {
         return engine;
      }

      loadClasses();
      JexlPermissions permissions = JexlPermissions.NONE.compose(createPermissionsText());
      engine = new JexlBuilder()
         .permissions(permissions)
         .features(JexlFeatures.createDefault())
         .arithmetic(new JexlStreamArithmetic(true))
         .strict(true)
         .silent(false)
         .safe(false)
         .create();
      return engine;
   }

   public static Map<String, Class<?>> getClassMap() {
      if (CLAZZ_MAP.isEmpty()) {
         loadClasses();
      }

      return CLAZZ_MAP;
   }

   private static void loadClasses() {
      CLAZZ_MAP.clear();
      WHITELISTED_CLASSES.clear();
      WHITELISTED_PACKAGES.clear();
      Map<String, String> registeredShortNames = new HashMap<>();
      String resourcePath = "/jexl_allowed_classes.txt";

      try (InputStream is = Permissions.class.getResourceAsStream(resourcePath)) {
         if (is == null) {
            throw new RuntimeException("FATAL: Resource not found: " + resourcePath);
         }

         String line;
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            while ((line = reader.readLine()) != null) {
               String trimmed = line.trim();
               if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                  if (trimmed.endsWith(".*")) {
                     WHITELISTED_PACKAGES.add(trimmed.substring(0, trimmed.length() - 2));
                  } else {
                     if (isRelocatedCommonsPackageInDevEnv(trimmed)) {
                        trimmed = trimmed.replace("crash_assistant_relocated_libs.", "org.apache.commons.");
                     }

                     try {
                        Class<?> clazz = Class.forName(trimmed);
                        addWhitelistedClass(clazz);
                        if (clazz.getEnclosingClass() == null && Modifier.isPublic(clazz.getModifiers())) {
                           String shortName = clazz.getSimpleName();
                           if (registeredShortNames.containsKey(shortName)) {
                              throw new RuntimeException("FATAL: Simple Name collision: " + trimmed + " vs " + registeredShortNames.get(shortName));
                           }

                           registeredShortNames.put(shortName, trimmed);
                           CLAZZ_MAP.put(shortName, clazz);
                        }
                     } catch (ClassNotFoundException var35) {
                     }
                  }
               }
            }
         }
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   private static void addWhitelistedClass(Class<?> clazz) {
      String permissionClassName = clazz.isAnonymousClass() ? clazz.getEnclosingClass().getName() + "$" : clazz.getName();
      if (WHITELISTED_CLASSES.add(permissionClassName)) {
         String className = clazz.getName();
         boolean isCollectionType = Collection.class.isAssignableFrom(clazz) || Map.class.isAssignableFrom(clazz);
         boolean isCollectionFactory = className.equals("java.util.Arrays")
            || className.equals("java.util.Comparators")
            || className.equals("java.util.Collections")
            || className.equals("java.util.ImmutableCollections")
            || className.equals("java.util.Spliterators");
         if (className.startsWith("java.util.") && (isCollectionType || isCollectionFactory)) {
            for (Class<?> nestedClass : clazz.getDeclaredClasses()) {
               addWhitelistedClass(nestedClass);
            }
         }
      }
   }

   private static String createPermissionsText() {
      Map<String, Set<String>> classesByPackage = new HashMap<>();

      for (String className : WHITELISTED_CLASSES) {
         int packageEnd = className.lastIndexOf(46);
         classesByPackage.computeIfAbsent(className.substring(0, packageEnd), ignored -> new HashSet<>()).add(className.substring(packageEnd + 1));
      }

      StringBuilder rules = new StringBuilder();

      for (Entry<String, Set<String>> entry : classesByPackage.entrySet()) {
         rules.append(entry.getKey()).append(" {");

         for (String className : entry.getValue()) {
            rules.append(" +").append(className).append("{}");
         }

         if ("java.lang".equals(entry.getKey())) {
            rules.append(" +Class { getName(); getSimpleName(); }");
         }

         rules.append(" }\n");
      }

      for (String packageName : WHITELISTED_PACKAGES) {
         rules.append(packageName).append(" +{}\n");
      }

      return rules.toString();
   }

   public static void main(String[] args) throws Exception {
      Path path = Paths.get("common_config/src/main/resources/jexl_allowed_classes.txt");
      List<String> classes = Files.readAllLines(path, StandardCharsets.UTF_8);
      classes.removeIf(line -> line.trim().isEmpty() || line.trim().startsWith("#"));
      Collections.sort(classes);
      Map<String, String> registeredShortNames = new HashMap<>();

      for (String className : classes) {
         if (!className.endsWith(".*")) {
            if (isRelocatedCommonsPackageInDevEnv(className)) {
               className = className.replace("crash_assistant_relocated_libs.", "org.apache.commons.");
            }

            try {
               Class<?> clazz = Class.forName(className);
               if (!clazz.isMemberClass()) {
                  String shortName = clazz.getSimpleName();
                  if (registeredShortNames.containsKey(shortName)) {
                     throw new RuntimeException("FATAL: Simple Name collision: " + className + " vs " + registeredShortNames.get(shortName));
                  }

                  registeredShortNames.put(shortName, className);
               }
            } catch (ClassNotFoundException e) {
               System.out.println("WARNING: Class not found: " + className);
            }
         }
      }

      Files.write(path, classes, StandardCharsets.UTF_8);
   }

   public static boolean isRelocatedCommonsPackageInDevEnv(String className) {
      return isDevEnvironment
         && (className.startsWith("crash_assistant_relocated_libs.logging.") || className.startsWith("crash_assistant_relocated_libs.jexl3."));
   }

   public static boolean isDevEnvironment() {
      return isDevEnvironment;
   }
}
