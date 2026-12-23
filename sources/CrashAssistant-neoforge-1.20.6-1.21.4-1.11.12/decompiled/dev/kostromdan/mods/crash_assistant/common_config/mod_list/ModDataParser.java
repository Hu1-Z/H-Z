package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import crash_assistant_relocated_libs.nightconfig.core.Config;
import crash_assistant_relocated_libs.nightconfig.json.JsonParser;
import crash_assistant_relocated_libs.nightconfig.toml.TomlParser;
import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.JarInJarHelper;
import dev.kostromdan.mods.crash_assistant.common_config.platform.PlatformHelp;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;
import java.util.jar.Manifest;
import java.util.jar.Attributes.Name;
import java.util.stream.Collectors;

public class ModDataParser {
   public static final List<String> inJarPaths = PlatformHelp.getOrderedInJarPaths();
   private static final Path CACHE_FOLDER = Paths.get("local", "crash_assistant", "mod_data_cache_v5");
   private static final Gson GSON = new Gson();

   private static Path getCacheFilePath(Path jarPath) {
      return CACHE_FOLDER.resolve(jarPath.getFileName().toString() + ".mod_data.json");
   }

   public static Mod getModFromCache(Path jarPath) {
      Path cacheFilePath = getCacheFilePath(jarPath);
      if (!Files.exists(cacheFilePath)) {
         return null;
      }

      try (
         RandomAccessFile raf = new RandomAccessFile(cacheFilePath.toFile(), "r");
         FileChannel channel = raf.getChannel();
         FileLock lock = channel.lock(0L, Long.MAX_VALUE, true);
      ) {
         String json = new String(Files.readAllBytes(cacheFilePath), StandardCharsets.UTF_8);
         ModDataParser.CachedModData cached = (ModDataParser.CachedModData)GSON.fromJson(json, ModDataParser.CachedModData.class);
         if (cached != null && cached.mod != null && cached.fileSize != null && cached.lastModifiedMillis != null) {
            ModDataParser.FileIdentity current = readFileIdentity(jarPath);
            return cached.fileSize == current.fileSize && cached.lastModifiedMillis == current.lastModifiedMillis ? cached.mod : null;
         } else {
            return null;
         }
      } catch (Exception e) {
         JarInJarHelper.LOGGER.warn("Failed to read or parse cache file for " + jarPath, e);
         return null;
      }
   }

   private static void saveModToCache(Path jarPath, Mod mod, ModDataParser.FileIdentity identity) {
      Path cacheFilePath = getCacheFilePath(jarPath);
      ModDataParser.CachedModData cached = new ModDataParser.CachedModData(identity.fileSize, identity.lastModifiedMillis, mod);

      try (
         RandomAccessFile raf = new RandomAccessFile(cacheFilePath.toFile(), "rw");
         FileChannel ch = raf.getChannel();
         FileLock ignored = ch.lock();
      ) {
         ch.truncate(0L);
         ch.write(ByteBuffer.wrap(GSON.toJson(cached).getBytes(StandardCharsets.UTF_8)));
      } catch (Exception e) {
         JarInJarHelper.LOGGER.error("Failed to save mod data to cache for " + jarPath, e);
      }
   }

   private static ModDataParser.FileIdentity readFileIdentity(Path jarPath) throws IOException {
      BasicFileAttributes attributes = Files.readAttributes(jarPath, BasicFileAttributes.class);
      return new ModDataParser.FileIdentity(attributes.size(), attributes.lastModifiedTime().toMillis());
   }

   public static Mod parseModData(Path jarPath) {
      Mod cached = getModFromCache(jarPath);
      if (cached != null) {
         return cached;
      }

      ModDataParser.ParseAttempt lastAttempt = null;

      for (int attempt = 0; attempt < 2; attempt++) {
         ModDataParser.FileIdentity before;
         try {
            before = readFileIdentity(jarPath);
         } catch (IOException e) {
            JarInJarHelper.LOGGER.warn("Failed to read file metadata before parsing " + jarPath, e);
            return parseModDataWithoutCache(jarPath).mod;
         }

         lastAttempt = parseModDataWithoutCache(jarPath);

         ModDataParser.FileIdentity after;
         try {
            after = readFileIdentity(jarPath);
         } catch (IOException e) {
            JarInJarHelper.LOGGER.warn("Failed to read file metadata after parsing " + jarPath + "; parsed data will not be cached", e);
            return lastAttempt.mod;
         }

         if (before.matches(after)) {
            if (lastAttempt.cacheable) {
               saveModToCache(jarPath, lastAttempt.mod, before);
            }

            return lastAttempt.mod;
         }

         JarInJarHelper.LOGGER
            .warn("Mod file changed while being parsed: " + jarPath + (attempt == 0 ? "; retrying once" : "; parsed data will not be cached"));
      }

      return lastAttempt.mod;
   }

   private static ModDataParser.ParseAttempt parseModDataWithoutCache(Path jarPath) {
      ModFingerprinter.IdentificationResult fingerprints = fingerprintJar(jarPath);

      try (JarFile jarFile = new JarFile(jarPath.toFile())) {
         return new ModDataParser.ParseAttempt(parseJarFile(jarFile, jarPath.getFileName().toString(), null, fingerprints), true);
      } catch (Exception e) {
         JarInJarHelper.LOGGER.warn("Failed to parse " + jarPath.getFileName() + ": ", e);
         return new ModDataParser.ParseAttempt(
            new Mod(
               jarPath.getFileName().toString(),
               null,
               null,
               null,
               null,
               null,
               new HashSet<>(),
               new ArrayList<>(),
               null,
               getCurseForgeHash(fingerprints, null),
               getModrinthHash(fingerprints, null)
            ),
            false
         );
      }
   }

   private static ModFingerprinter.IdentificationResult fingerprintJar(Path jarPath) {
      try {
         return ModFingerprinter.identify(jarPath);
      } catch (Exception e) {
         JarInJarHelper.LOGGER.warn("Failed to fingerprint " + jarPath.getFileName() + ": ", e);
         return null;
      }
   }

   private static Long getCurseForgeHash(ModFingerprinter.IdentificationResult fingerprints, String jarJarPath) {
      return jarJarPath == null && fingerprints != null ? fingerprints.getCurseForgeHash() : null;
   }

   private static String getModrinthHash(ModFingerprinter.IdentificationResult fingerprints, String jarJarPath) {
      return jarJarPath == null && fingerprints != null ? fingerprints.getModrinthHash() : null;
   }

   private static Mod parseJarFile(JarFile jarFile, String currentJarName, String jarJarPath, ModFingerprinter.IdentificationResult fingerprints) {
      Boolean isMCreator = null;
      Boolean isLoadedByConnector = null;
      boolean hasEssentialLoader = false;
      HashSet<String> mixinConfigs = new HashSet<>();
      List<Mod> jarInJarMods = new ArrayList<>();

      try {
         if (jarFile.getEntry("net/mcreator/") != null) {
            isMCreator = true;
         }

         if (jarFile.getEntry("essential-loader.properties") != null) {
            hasEssentialLoader = true;
         }

         Enumeration<JarEntry> entries = jarFile.entries();

         while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();
            if (!entry.isDirectory()) {
               if (name.startsWith("META-INF/") && name.endsWith(".jar")) {
                  processNestedJar(name, () -> readEntryBytes(jarFile, entry), jarInJarMods);
               } else if (name.endsWith(".json") && name.substring(name.lastIndexOf(47) + 1).contains("mixin") && !name.startsWith("data/")) {
                  mixinConfigs.add(name);
               }
            }
         }

         Map<String, byte[]> descriptorBytes = new HashMap<>();
         Manifest manifest = null;

         for (String descriptorPath : inJarPaths) {
            JarEntry entry = jarFile.getJarEntry(descriptorPath);
            if (entry != null) {
               descriptorBytes.put(descriptorPath, readEntryBytes(jarFile, entry));
            }
         }

         ModDataParser.ManifestProvider manifestProvider = () -> manifest == null ? jarFile.getManifest() : manifest;
         if (descriptorBytes.isEmpty()) {
            JarInJarHelper.LOGGER.warn("No descriptors found in " + currentJarName);
         }

         if (PlatformHelp.isForgeBased()) {
            boolean hasFabricModJson = descriptorBytes.containsKey("fabric.mod.json");
            boolean hasQuiltModJson = descriptorBytes.containsKey("quilt.mod.json");
            boolean hasForgeModsToml = descriptorBytes.containsKey("META-INF/mods.toml");
            boolean hasNeoForgeModsToml = descriptorBytes.containsKey("META-INF/neoforge.mods.toml");
            isLoadedByConnector = (hasFabricModJson || hasQuiltModJson) && !hasForgeModsToml && !hasNeoForgeModsToml;
            if (!isLoadedByConnector) {
               isLoadedByConnector = null;
            }
         }

         return parseDescriptorsAndBuildMod(
            descriptorBytes,
            manifestProvider,
            currentJarName,
            jarJarPath,
            isMCreator,
            isLoadedByConnector,
            hasEssentialLoader,
            mixinConfigs,
            jarInJarMods,
            fingerprints
         );
      } catch (Exception e) {
         JarInJarHelper.LOGGER.warn("Failed while processing " + currentJarName, e);
         return new Mod(
            currentJarName,
            null,
            null,
            null,
            isMCreator,
            isLoadedByConnector,
            mixinConfigs,
            jarInJarMods,
            jarJarPath,
            getCurseForgeHash(fingerprints, jarJarPath),
            getModrinthHash(fingerprints, jarJarPath)
         );
      }
   }

   private static Mod parseJarFile(JarInputStream jis, String currentJarName, String jarJarPath) {
      Boolean isMCreator = null;
      boolean hasEssentialLoader = false;
      HashSet<String> mixinConfigs = new HashSet<>();
      List<Mod> jarInJarMods = new ArrayList<>();
      Map<String, byte[]> descriptorBytes = new HashMap<>();

      JarEntry entry;
      try {
         while ((entry = jis.getNextJarEntry()) != null) {
            if (!entry.isDirectory()) {
               String name = entry.getName();
               if (isMCreator == null && name.startsWith("net/mcreator")) {
                  isMCreator = true;
               }

               if ("essential-loader.properties".equals(name)) {
                  hasEssentialLoader = true;
               }

               if (name.startsWith("META-INF/") && name.endsWith(".jar")) {
                  processNestedJar(name, () -> readEntryBytes(jis), jarInJarMods);
               } else if (inJarPaths.contains(name)) {
                  descriptorBytes.put(name, readEntryBytes(jis));
               } else if (name.endsWith(".json") && name.substring(name.lastIndexOf(47) + 1).contains("mixin") && !name.startsWith("data/")) {
                  mixinConfigs.add(name);
               }
            }
         }
      } catch (Exception e) {
         JarInJarHelper.LOGGER.warn("Failed while streaming entries of " + currentJarName, e);
      }

      ModDataParser.ManifestProvider manifestProvider = () -> jis.getManifest();
      return parseDescriptorsAndBuildMod(
         descriptorBytes, manifestProvider, currentJarName, jarJarPath, isMCreator, null, hasEssentialLoader, mixinConfigs, jarInJarMods, null
      );
   }

   private static void processNestedJar(String name, ModDataParser.ByteSupplier byteSupplier, List<Mod> jarInJarMods) {
      String nestedJarName = name.substring(name.lastIndexOf(47) + 1);
      String normalizedNestedJarName = nestedJarName.toLowerCase();
      if (!normalizedNestedJarName.contains("mixinextras") && !normalizedNestedJarName.contains("mixinsquared")) {
         String nestedJarPath = "/" + (name.contains("/") ? name.substring(0, name.lastIndexOf(47) + 1) : "");

         try {
            byte[] nestedBytes = byteSupplier.get();

            try (JarInputStream nestedJis = new JarInputStream(new ByteArrayInputStream(nestedBytes))) {
               Mod nested = parseJarFile(nestedJis, nestedJarName, nestedJarPath);
               jarInJarMods.add(nested);
            }
         } catch (Exception e) {
            JarInJarHelper.LOGGER.warn("Error processing nested jar " + name + ": " + e.getMessage());
            jarInJarMods.add(new Mod(nestedJarName, null, null, null, null, null, new HashSet<>(), new ArrayList<>(), nestedJarPath, null, null));
         }
      }
   }

   private static Mod parseDescriptorsAndBuildMod(
      Map<String, byte[]> descriptorBytes,
      ModDataParser.ManifestProvider manifestProvider,
      String currentJarName,
      String jarJarPath,
      Boolean isMCreator,
      Boolean isLoadedByConnector,
      boolean hasEssentialLoader,
      HashSet<String> mixinConfigs,
      List<Mod> jarInJarMods,
      ModFingerprinter.IdentificationResult fingerprints
   ) {
      for (String descriptorPath : inJarPaths) {
         byte[] bytes = descriptorBytes.get(descriptorPath);
         if (bytes != null) {
            try {
               Config cfg = loadConfigFromBytes(currentJarName + "/" + descriptorPath, bytes);
               if (cfg != null) {
                  ModDataParser.ParsedModInfo modInfo = parseModConfig(cfg, descriptorPath, manifestProvider, mixinConfigs);
                  if (modInfo != null) {
                     if (modInfo.version == null && modInfo.modId == null) {
                        throw new Exception("Failed to parse mod data (version AND modId) from " + descriptorPath + " of " + currentJarName);
                     }

                     if (modInfo.version == null) {
                        JarInJarHelper.LOGGER.warn("Failed to parse version from " + descriptorPath + " of " + currentJarName);
                     }

                     if (modInfo.modId == null) {
                        JarInJarHelper.LOGGER.warn("Failed to parse modId from " + descriptorPath + " of " + currentJarName);
                     }

                     if (modInfo.name == null) {
                        JarInJarHelper.LOGGER.warn("Failed to parse mod name from " + descriptorPath + " of " + currentJarName);
                     }

                     return new Mod(
                        currentJarName,
                        modInfo.modId,
                        modInfo.name,
                        modInfo.version,
                        isMCreator,
                        isLoadedByConnector,
                        mixinConfigs,
                        jarInJarMods,
                        jarJarPath,
                        getCurseForgeHash(fingerprints, jarJarPath),
                        getModrinthHash(fingerprints, jarJarPath)
                     );
                  }
               }
            } catch (Exception e) {
               JarInJarHelper.LOGGER.warn("Error parsing " + descriptorPath + " of " + currentJarName + ": ", e);
            }
         }
      }

      return currentJarName.toLowerCase().contains("essential") && hasEssentialLoader
         ? new Mod(
            currentJarName,
            "essential-container",
            "Essential",
            null,
            isMCreator,
            isLoadedByConnector,
            mixinConfigs,
            jarInJarMods,
            jarJarPath,
            getCurseForgeHash(fingerprints, jarJarPath),
            getModrinthHash(fingerprints, jarJarPath)
         )
         : new Mod(
            currentJarName,
            null,
            null,
            null,
            isMCreator,
            isLoadedByConnector,
            mixinConfigs,
            jarInJarMods,
            jarJarPath,
            getCurseForgeHash(fingerprints, jarJarPath),
            getModrinthHash(fingerprints, jarJarPath)
         );
   }

   private static ModDataParser.ParsedModInfo parseModConfig(
      Config cfg, String descriptorPath, ModDataParser.ManifestProvider manifestProvider, HashSet<String> mixinConfigs
   ) throws IOException {
      ModDataParser.ManifestParsingResult mp = null;
      Config mods;
      String modId;
      String mod_name;
      if (descriptorPath.endsWith(".toml")) {
         List<Object> modsList = cfg.get("mods");
         if (modsList == null || modsList.isEmpty()) {
            return null;
         }

         mods = (Config)modsList.get(0);
         modId = mods.get("modId");
         mod_name = mods.get("displayName");
         if ("META-INF/neoforge.mods.toml".equals(descriptorPath)) {
            List<Object> mixinsList = cfg.get("mixins");
            if (mixinsList != null) {
               for (Object obj : mixinsList) {
                  if (obj instanceof Config) {
                     String c = ((Config)obj).get("config");
                     if (c != null) {
                        mixinConfigs.add(c);
                     }
                  }
               }
            }
         } else {
            mp = parseManifest(manifestProvider.get());
            if (mp != null) {
               mixinConfigs.addAll(mp.getMixinConfigs());
            }
         }
      } else if (descriptorPath.endsWith(".json")) {
         mods = cfg;
         modId = mods.get("id");
         mod_name = mods.get("name");
         Object mixinsObj = mods.get("mixins");
         if (mixinsObj instanceof List) {
            mixinConfigs.addAll(((List)mixinsObj).stream().filter(String.class::isInstance).map(String.class::cast).collect(Collectors.toList()));
         }
      } else {
         if (!descriptorPath.endsWith(".info")) {
            throw new IllegalArgumentException("Unsupported descriptor file extension: " + descriptorPath);
         }

         List<Object> modsList = cfg.get("mods");
         if (modsList == null || modsList.isEmpty()) {
            return null;
         }

         mods = (Config)modsList.get(0);
         modId = mods.get("modid");
         mod_name = mods.get("name");
      }

      String version = mods.get("version");
      if (Objects.equals(version, "${file.jarVersion}")) {
         if (mp == null) {
            mp = parseManifest(manifestProvider.get());
         }

         version = mp == null ? null : mp.getImplementationVersion();
      } else if (Objects.equals(version, "${modVersion}")) {
         version = null;
      }

      return new ModDataParser.ParsedModInfo(modId, mod_name, version);
   }

   private static byte[] readEntryBytes(JarInputStream jis) throws Exception {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buf = new byte[4096];

      int r;
      while ((r = jis.read(buf)) != -1) {
         out.write(buf, 0, r);
      }

      return out.toByteArray();
   }

   private static byte[] readEntryBytes(JarFile jarFile, JarEntry entry) throws Exception {
      try (InputStream is = jarFile.getInputStream(entry)) {
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] buf = new byte[4096];

         int r;
         while ((r = is.read(buf)) != -1) {
            out.write(buf, 0, r);
         }

         return out.toByteArray();
      }
   }

   private static Config loadConfigFromBytes(String descriptorPath, byte[] bytes) {
      try {
         if (descriptorPath.endsWith(".toml")) {
            try (Reader reader = new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8)) {
               return new TomlParser().parse(reader);
            }
         } else if (descriptorPath.endsWith(".json")) {
            try (Reader reader = new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8)) {
               return new JsonParser().parse(reader);
            }
         } else if (descriptorPath.endsWith(".info")) {
            String content = new String(bytes, StandardCharsets.UTF_8);
            String modId = null;
            String name = null;
            String version = null;
            JsonElement root = new com.google.gson.JsonParser().parse(content);
            JsonObject obj = null;
            if (root.isJsonArray()) {
               JsonArray arr = root.getAsJsonArray();
               if (arr.size() > 0 && arr.get(0).isJsonObject()) {
                  obj = arr.get(0).getAsJsonObject();
               }
            } else if (root.isJsonObject()) {
               JsonObject rootObject = root.getAsJsonObject();
               if (rootObject.has("modList")) {
                  JsonArray arr = rootObject.getAsJsonArray("modList");
                  if (arr.size() > 0 && arr.get(0).isJsonObject()) {
                     obj = arr.get(0).getAsJsonObject();
                  }
               }
            }

            if (obj != null) {
               if (obj.has("modid") && !obj.get("modid").isJsonNull()) {
                  modId = obj.get("modid").getAsString();
               }

               if (obj.has("name") && !obj.get("name").isJsonNull()) {
                  name = obj.get("name").getAsString();
               }

               if (obj.has("version") && !obj.get("version").isJsonNull()) {
                  version = obj.get("version").getAsString();
               }
            }

            List<String> needed = new ArrayList<>();
            if (modId != null) {
               needed.add("\"modid\": \"" + modId + "\"");
            }

            if (name != null) {
               needed.add("\"name\": \"" + name + "\"");
            }

            if (version != null) {
               needed.add("\"version\": \"" + version + "\"");
            }

            content = "{\"mods\":[{" + String.join(",", needed) + "}]}";

            try (Reader reader = new StringReader(content)) {
               return new JsonParser().parse(reader);
            }
         } else {
            throw new IllegalArgumentException("Unsupported descriptor file extension: " + descriptorPath);
         }
      } catch (Exception e) {
         JarInJarHelper.LOGGER.warn("Failed to parse descriptor " + descriptorPath + " in‑memory", e);
         return null;
      }
   }

   private static ModDataParser.ManifestParsingResult parseManifest(Manifest manifest) {
      if (manifest == null) {
         return null;
      }

      Attributes a = manifest.getMainAttributes();
      String implVer = a.getValue(Name.IMPLEMENTATION_VERSION);
      List<String> mixin = new ArrayList<>();
      String mixinCfgs = a.getValue("MixinConfigs");
      if (mixinCfgs != null) {
         for (String s : mixinCfgs.split(",")) {
            String t = s.trim();
            if (!t.isEmpty()) {
               mixin.add(t);
            }
         }
      }

      return new ModDataParser.ManifestParsingResult(implVer, mixin);
   }

   static {
      try {
         Files.createDirectories(CACHE_FOLDER);
      } catch (Exception e) {
         JarInJarHelper.LOGGER.error("Failed to create cache directory", e);
      }
   }

   private interface ByteSupplier {
      byte[] get() throws Exception;
   }

   private static final class CachedModData {
      private Long fileSize;
      private Long lastModifiedMillis;
      private Mod mod;

      private CachedModData(long fileSize, long lastModifiedMillis, Mod mod) {
         this.fileSize = fileSize;
         this.lastModifiedMillis = lastModifiedMillis;
         this.mod = mod;
      }
   }

   private static final class FileIdentity {
      private final long fileSize;
      private final long lastModifiedMillis;

      private FileIdentity(long fileSize, long lastModifiedMillis) {
         this.fileSize = fileSize;
         this.lastModifiedMillis = lastModifiedMillis;
      }

      private boolean matches(ModDataParser.FileIdentity other) {
         return other != null && this.fileSize == other.fileSize && this.lastModifiedMillis == other.lastModifiedMillis;
      }
   }

   public static class ManifestParsingResult {
      private final String implementationVersion;
      private final List<String> mixinConfigs;

      public ManifestParsingResult(String implementationVersion, List<String> mixinConfigs) {
         this.implementationVersion = implementationVersion;
         this.mixinConfigs = mixinConfigs;
      }

      public String getImplementationVersion() {
         return this.implementationVersion;
      }

      public List<String> getMixinConfigs() {
         return this.mixinConfigs;
      }
   }

   private interface ManifestProvider {
      Manifest get() throws IOException;
   }

   private static final class ParseAttempt {
      private final Mod mod;
      private final boolean cacheable;

      private ParseAttempt(Mod mod, boolean cacheable) {
         this.mod = mod;
         this.cacheable = cacheable;
      }
   }

   private static class ParsedModInfo {
      final String modId;
      final String name;
      final String version;

      ParsedModInfo(String modId, String name, String version) {
         this.modId = modId;
         this.name = name;
         this.version = version;
      }
   }
}
