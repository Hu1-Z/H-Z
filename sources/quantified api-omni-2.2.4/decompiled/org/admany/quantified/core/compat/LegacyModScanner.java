package org.admany.quantified.core.compat;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LegacyModScanner {
   private static final Logger LOGGER = LoggerFactory.getLogger(LegacyModScanner.class);
   private static final String QUANTIFIED_MOD_ID = "quantified";
   private static final String[] LEGACY_BYTECODE_MARKERS = new String[]{
      "org/admany/quantified/api/TaskGraphExecutor",
      "org/admany/quantified/api/vulkan/McDensityProgram",
      "Lorg/admany/quantified/api/TaskGraphExecutor;",
      "Lorg/admany/quantified/api/vulkan/McDensityProgram;"
   };

   private LegacyModScanner() {
   }

   public static void scanLoadedMods() {
      for (LegacyModScanner.ModCandidate candidate : collectModCandidates()) {
         if (!"quantified".equals(candidate.modId())
            && (
               !LegacyApiRegistry.snapshot().containsKey(candidate.modId())
                  || LegacyApiRegistry.snapshot().get(candidate.modId()).binding() != LegacyApiBinding.V2
            )) {
            String reason = detectLegacyReason(candidate);
            if (reason != null) {
               LegacyApiRegistry.markDetected(candidate.modId(), candidate.displayName(), reason);
            }
         }
      }

      LegacyApiRegistry.logSummary();
   }

   private static String detectLegacyReason(LegacyModScanner.ModCandidate candidate) {
      if (candidate.declaresLegacyQuantifiedDependency()) {
         return "depends on Quantified API < 2.0.0";
      } else if (candidate.jarPath() != null && jarContainsLegacyMarkers(candidate.jarPath())) {
         return "bytecode references removed v1.x API types";
      } else {
         return candidate.jarPath() != null && jarReferencesQuantifiedApi(candidate.jarPath()) ? "references Quantified API without v2 registration" : null;
      }
   }

   private static boolean jarContainsLegacyMarkers(Path jarPath) {
      return scanJar(jarPath, LegacyModScanner::entryHasLegacyMarker);
   }

   private static boolean jarReferencesQuantifiedApi(Path jarPath) {
      return scanJar(
         jarPath,
         bytes -> !containsAscii(bytes, "org/admany/quantified/api")
            ? false
            : containsAscii(bytes, "QuantifiedAPI") || containsAscii(bytes, "QuantifiedHandle")
      );
   }

   private static boolean scanJar(Path jarPath, LegacyModScanner.EntryPredicate predicate) {
      if (jarPath != null && Files.isRegularFile(jarPath)) {
         try (JarFile jar = new JarFile(jarPath.toFile())) {
            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
               JarEntry entry = entries.nextElement();
               if (!entry.isDirectory() && entry.getName().endsWith(".class")) {
                  try (InputStream in = jar.getInputStream(entry)) {
                     byte[] bytes = in.readAllBytes();
                     if (predicate.test(bytes)) {
                        return true;
                     }
                  }
               }
            }
         } catch (IOException ex) {
            LOGGER.debug("Legacy scan skipped unreadable jar {}: {}", jarPath, ex.toString());
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean entryHasLegacyMarker(byte[] bytes) {
      for (String marker : LEGACY_BYTECODE_MARKERS) {
         if (containsAscii(bytes, marker)) {
            return true;
         }
      }

      return false;
   }

   private static boolean containsAscii(byte[] bytes, String needle) {
      if (bytes != null && bytes.length != 0 && needle != null && !needle.isEmpty()) {
         byte[] pattern = needle.getBytes(StandardCharsets.US_ASCII);

         label29:
         for (int i = 0; i <= bytes.length - pattern.length; i++) {
            for (int j = 0; j < pattern.length; j++) {
               if (bytes[i + j] != pattern[j]) {
                  continue label29;
               }
            }

            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   private static List<LegacyModScanner.ModCandidate> collectModCandidates() {
      List<LegacyModScanner.ModCandidate> out = new ArrayList<>();
      out.addAll(collectForgeLikeMods("net.minecraftforge.fml.ModList"));
      out.addAll(collectForgeLikeMods("net.neoforged.fml.ModList"));
      out.addAll(collectFabricMods());
      return out;
   }

   private static List<LegacyModScanner.ModCandidate> collectForgeLikeMods(String modListClassName) {
      List<LegacyModScanner.ModCandidate> out = new ArrayList<>();

      try {
         Class<?> modListClass = Class.forName(modListClassName);
         Object modList = modListClass.getMethod("get").invoke(null);
         if (modList == null) {
            return out;
         }

         for (Object modInfo : (Iterable)modListClass.getMethod("getMods").invoke(modList)) {
            String modId = stringValue(invoke(modInfo, "getModId"));
            String displayName = stringValue(invoke(modInfo, "getDisplayName"));
            Path jarPath = extractForgeJarPath(modInfo);
            boolean legacyDep = declaresLegacyQuantifiedDependency(modInfo);
            if (modId != null && !modId.isBlank()) {
               out.add(new LegacyModScanner.ModCandidate(modId, displayName, jarPath, legacyDep));
            }
         }
      } catch (ReflectiveOperationException var11) {
      }

      return out;
   }

   private static List<LegacyModScanner.ModCandidate> collectFabricMods() {
      List<LegacyModScanner.ModCandidate> out = new ArrayList<>();

      try {
         Object loader = Class.forName("net.fabricmc.loader.api.FabricLoader").getMethod("getInstance").invoke(null);

         for (Object container : (Iterable)loader.getClass().getMethod("getAllMods").invoke(loader)) {
            Object metadata = invoke(container, "getMetadata");
            String modId = stringValue(invoke(metadata, "getId"));
            String displayName = stringValue(invoke(metadata, "getName"));
            Path jarPath = extractFabricJarPath(container);
            boolean legacyDep = fabricDeclaresLegacyQuantifiedDependency(metadata);
            if (modId != null && !modId.isBlank()) {
               out.add(new LegacyModScanner.ModCandidate(modId, displayName, jarPath, legacyDep));
            }
         }
      } catch (ReflectiveOperationException var10) {
      }

      return out;
   }

   private static boolean declaresLegacyQuantifiedDependency(Object modInfo) {
      try {
         Object deps = invoke(modInfo, "getDependencies");
         if (!(deps instanceof Iterable)) {
            return false;
         }

         for (Object dep : (Iterable)deps) {
            String modId = stringValue(invoke(dep, "getModId"));
            if ("quantified".equals(modId)) {
               String version = stringValue(invoke(dep, "getVersionRange"));
               if (version == null || !version.contains("[2") && !version.contains("2.")) {
                  return true;
               }

               return false;
            }
         }
      } catch (ReflectiveOperationException var7) {
      }

      return false;
   }

   private static boolean fabricDeclaresLegacyQuantifiedDependency(Object metadata) {
      try {
         Object deps = invoke(metadata, "getDependencies");
         if (!(deps instanceof Iterable)) {
            return false;
         }

         for (Object dep : (Iterable)deps) {
            String modId = stringValue(invoke(dep, "getModId"));
            if ("quantified".equals(modId)) {
               String version = stringValue(invoke(dep, "getVersion"));
               if (version != null && !version.isBlank() && !version.startsWith("2")) {
                  return true;
               }
            }
         }
      } catch (ReflectiveOperationException var7) {
      }

      return false;
   }

   private static Path extractForgeJarPath(Object modInfo) {
      try {
         Object owningFile = invoke(modInfo, "getOwningFile");
         if (owningFile == null) {
            return null;
         }

         Path path = toPath(invoke(owningFile, "getFilePath"));
         if (path != null) {
            return path;
         }

         Object file = invoke(owningFile, "getFile");
         path = toPath(invoke(file, "getFilePath"));
         if (path != null) {
            return path;
         }

         Object secureJar = invoke(file, "getSecureJar");
         return toPath(invoke(secureJar, "getPrimaryPath"));
      } catch (ReflectiveOperationException ignored) {
         return null;
      }
   }

   private static Path extractFabricJarPath(Object container) {
      try {
         for (Object root : (Iterable)container.getClass().getMethod("getRootPaths").invoke(container)) {
            if (root instanceof Path path) {
               Path normalized = path.toAbsolutePath().normalize();
               if (Files.isRegularFile(normalized)) {
                  return normalized;
               }

               Path parent = normalized.getParent();
               if (parent != null) {
                  try (ZipFile zip = openZipIfPresent(parent)) {
                     if (zip != null) {
                        return parent;
                     }
                  } catch (IOException var12) {
                  }
               }
            }
         }
      } catch (ReflectiveOperationException var13) {
      }

      return null;
   }

   private static ZipFile openZipIfPresent(Path path) throws IOException {
      return path != null && Files.isRegularFile(path) && path.toString().endsWith(".jar") ? new ZipFile(path.toFile()) : null;
   }

   private static Object invoke(Object target, String method) throws ReflectiveOperationException {
      return target == null ? null : target.getClass().getMethod(method).invoke(target);
   }

   private static String stringValue(Object value) {
      return value == null ? null : value.toString();
   }

   private static Path toPath(Object value) {
      if (value instanceof Path path) {
         return path;
      } else if (value instanceof File file) {
         return file.toPath();
      } else {
         if (value != null) {
            try {
               return Path.of(value.toString());
            } catch (RuntimeException var2) {
            }
         }

         return null;
      }
   }

   @FunctionalInterface
   private interface EntryPredicate {
      boolean test(byte[] var1);
   }

   private record ModCandidate(String modId, String displayName, Path jarPath, boolean declaresLegacyQuantifiedDependency) {
   }
}
