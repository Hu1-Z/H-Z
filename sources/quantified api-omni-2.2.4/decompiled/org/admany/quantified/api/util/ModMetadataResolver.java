package org.admany.quantified.api.util;

import java.io.File;
import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ModMetadataResolver {
   private static final StackWalker STACK_WALKER = StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);
   private static final ConcurrentMap<String, ModMetadataResolver.ResolvedMod> MOD_CACHE = new ConcurrentHashMap<>();
   private static final ConcurrentMap<Class<?>, Optional<ModMetadataResolver.ResolvedMod>> CALLER_CACHE = new ConcurrentHashMap<>();
   private static final String INTERNAL_PACKAGE = "org.admany.quantified.";

   private ModMetadataResolver() {
   }

   public static ModMetadataResolver.ResolvedMod resolveByModId(String modId) {
      return modId != null && !modId.isBlank() ? MOD_CACHE.computeIfAbsent(modId, ModMetadataResolver::resolveByModIdUncached) : null;
   }

   public static ModMetadataResolver.ResolvedMod resolveCallerMod() {
      Class<?> caller = STACK_WALKER.walk(
         stream -> stream.map(StackFrame::getDeclaringClass).filter(Objects::nonNull).filter(ModMetadataResolver::isExternalCaller).findFirst().orElse(null)
      );
      return caller == null ? null : CALLER_CACHE.computeIfAbsent(caller, ModMetadataResolver::resolveByCallerClass).orElse(null);
   }

   private static Optional<ModMetadataResolver.ResolvedMod> resolveByCallerClass(Class<?> callerClass) {
      ModMetadataResolver.ResolvedMod fabric = resolveFabricBySource(callerClass);
      if (fabric != null) {
         MOD_CACHE.putIfAbsent(fabric.modId(), fabric);
         return Optional.of(fabric);
      } else {
         ModMetadataResolver.ResolvedMod forge = resolveForgeLikeBySource(callerClass, "net.minecraftforge.fml.ModList");
         if (forge != null) {
            MOD_CACHE.putIfAbsent(forge.modId(), forge);
            return Optional.of(forge);
         } else {
            ModMetadataResolver.ResolvedMod neoForge = resolveForgeLikeBySource(callerClass, "net.neoforged.fml.ModList");
            if (neoForge != null) {
               MOD_CACHE.putIfAbsent(neoForge.modId(), neoForge);
               return Optional.of(neoForge);
            } else {
               return Optional.empty();
            }
         }
      }
   }

   private static ModMetadataResolver.ResolvedMod resolveByModIdUncached(String modId) {
      ModMetadataResolver.ResolvedMod fabric = resolveFabricByModId(modId);
      if (fabric != null) {
         return fabric;
      }

      ModMetadataResolver.ResolvedMod forge = resolveForgeLikeByModId(modId, "net.minecraftforge.fml.ModList");
      if (forge != null) {
         return forge;
      }

      ModMetadataResolver.ResolvedMod neoForge = resolveForgeLikeByModId(modId, "net.neoforged.fml.ModList");
      return neoForge != null ? neoForge : new ModMetadataResolver.ResolvedMod(modId, fallbackDisplayName(modId), "unknown");
   }

   private static ModMetadataResolver.ResolvedMod resolveFabricByModId(String modId) {
      try {
         Object loader = Class.forName("net.fabricmc.loader.api.FabricLoader").getMethod("getInstance").invoke(null);
         Object optional = loader.getClass().getMethod("getModContainer", String.class).invoke(loader, modId);
         if (!(Boolean)optional.getClass().getMethod("isPresent").invoke(optional)) {
            return null;
         }

         Object container = optional.getClass().getMethod("get").invoke(optional);
         return toResolvedMod(readFabricMetadata(container, modId));
      } catch (ReflectiveOperationException ignored) {
         return null;
      }
   }

   private static ModMetadataResolver.ResolvedMod resolveFabricBySource(Class<?> callerClass) {
      Path callerPath = codeSourcePath(callerClass);
      if (callerPath == null) {
         return null;
      }

      try {
         Object loader = Class.forName("net.fabricmc.loader.api.FabricLoader").getMethod("getInstance").invoke(null);

         for (Object container : (Iterable)loader.getClass().getMethod("getAllMods").invoke(loader)) {
            for (Object root : (Iterable)container.getClass().getMethod("getRootPaths").invoke(container)) {
               Path rootPath = normalizePath(root instanceof Path p ? p : null);
               if (pathMatches(rootPath, callerPath)) {
                  return toResolvedMod(readFabricMetadata(container, null));
               }
            }
         }
      } catch (ReflectiveOperationException var11) {
      }

      return null;
   }

   private static ModMetadataResolver.MetadataRecord readFabricMetadata(Object container, String fallbackModId) throws ReflectiveOperationException {
      Object metadata = container.getClass().getMethod("getMetadata").invoke(container);
      String modId = stringValue(invokeNoArg(metadata, "getId"));
      if (modId == null || modId.isBlank()) {
         modId = fallbackModId;
      }

      String displayName = stringValue(invokeNoArg(metadata, "getName"));
      String version = versionString(invokeNoArg(metadata, "getVersion"));
      return new ModMetadataResolver.MetadataRecord(modId, displayName, version);
   }

   private static ModMetadataResolver.ResolvedMod resolveForgeLikeByModId(String modId, String modListClassName) {
      try {
         Object modInfo = getForgeLikeModInfoById(modId, modListClassName);
         return modInfo == null ? null : toResolvedMod(readForgeLikeMetadata(modInfo, modId));
      } catch (ReflectiveOperationException ignored) {
         return null;
      }
   }

   private static ModMetadataResolver.ResolvedMod resolveForgeLikeBySource(Class<?> callerClass, String modListClassName) {
      Path callerPath = codeSourcePath(callerClass);
      if (callerPath == null) {
         return null;
      }

      try {
         Class<?> modListClass = Class.forName(modListClassName);
         Object modList = modListClass.getMethod("get").invoke(null);
         if (modList == null) {
            return null;
         }

         for (Object modInfo : (Iterable)modListClass.getMethod("getMods").invoke(modList)) {
            Path modPath = extractForgeLikePath(modInfo);
            if (pathMatches(modPath, callerPath)) {
               return toResolvedMod(readForgeLikeMetadata(modInfo, null));
            }
         }
      } catch (ReflectiveOperationException var9) {
      }

      return null;
   }

   private static Object getForgeLikeModInfoById(String modId, String modListClassName) throws ReflectiveOperationException {
      Class<?> modListClass = Class.forName(modListClassName);
      Object modList = modListClass.getMethod("get").invoke(null);
      if (modList == null) {
         return null;
      }

      Object containerOptional = modListClass.getMethod("getModContainerById", String.class).invoke(modList, modId);
      if (!(Boolean)containerOptional.getClass().getMethod("isPresent").invoke(containerOptional)) {
         return null;
      }

      Object container = containerOptional.getClass().getMethod("get").invoke(containerOptional);
      return container.getClass().getMethod("getModInfo").invoke(container);
   }

   private static ModMetadataResolver.MetadataRecord readForgeLikeMetadata(Object modInfo, String fallbackModId) throws ReflectiveOperationException {
      String modId = stringValue(invokeNoArg(modInfo, "getModId"));
      if (modId == null || modId.isBlank()) {
         modId = fallbackModId;
      }

      String displayName = stringValue(invokeNoArg(modInfo, "getDisplayName"));
      String version = versionString(invokeNoArg(modInfo, "getVersion"));
      return new ModMetadataResolver.MetadataRecord(modId, displayName, version);
   }

   private static Path extractForgeLikePath(Object modInfo) {
      try {
         Object owningFile = invokeNoArg(modInfo, "getOwningFile");
         if (owningFile == null) {
            return null;
         }

         Path directPath = normalizePath(pathValue(invokeNoArg(owningFile, "getFilePath")));
         if (directPath != null) {
            return directPath;
         }

         Object file = invokeNoArg(owningFile, "getFile");
         Path filePath = normalizePath(pathValue(invokeNoArg(file, "getFilePath")));
         if (filePath != null) {
            return filePath;
         }

         Object secureJar = invokeNoArg(file, "getSecureJar");
         Path rootPath = normalizePath(pathValue(invokeNoArg(secureJar, "getRootPath")));
         return rootPath != null ? rootPath : normalizePath(pathValue(invokeNoArg(secureJar, "getPrimaryPath")));
      } catch (ReflectiveOperationException ignored) {
         return null;
      }
   }

   private static boolean isExternalCaller(Class<?> type) {
      String name = type.getName();
      return !name.startsWith("org.admany.quantified.")
         && !name.startsWith("java.")
         && !name.startsWith("javax.")
         && !name.startsWith("jdk.")
         && !name.startsWith("sun.");
   }

   private static ModMetadataResolver.ResolvedMod toResolvedMod(ModMetadataResolver.MetadataRecord metadata) {
      if (metadata != null && metadata.modId != null && !metadata.modId.isBlank()) {
         String displayName = metadata.displayName != null && !metadata.displayName.isBlank() ? metadata.displayName : fallbackDisplayName(metadata.modId);
         String version = metadata.version != null && !metadata.version.isBlank() ? metadata.version : "unknown";
         return new ModMetadataResolver.ResolvedMod(metadata.modId, displayName, version);
      } else {
         return null;
      }
   }

   private static Object invokeNoArg(Object target, String method) throws ReflectiveOperationException {
      return target == null ? null : target.getClass().getMethod(method).invoke(target);
   }

   private static Path codeSourcePath(Class<?> callerClass) {
      try {
         URL location = callerClass.getProtectionDomain() != null && callerClass.getProtectionDomain().getCodeSource() != null
            ? callerClass.getProtectionDomain().getCodeSource().getLocation()
            : null;
         return location == null ? null : normalizePath(Paths.get(toUri(location)));
      } catch (URISyntaxException | RuntimeException ignored) {
         return null;
      }
   }

   private static URI toUri(URL url) throws URISyntaxException {
      return url.toURI();
   }

   private static Path pathValue(Object value) {
      if (value instanceof Path path) {
         return path;
      } else if (value instanceof File file) {
         return file.toPath();
      } else if (value != null) {
         try {
            return Paths.get(value.toString());
         } catch (RuntimeException ignored) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static Path normalizePath(Path path) {
      if (path == null) {
         return null;
      }

      try {
         return path.toAbsolutePath().normalize();
      } catch (RuntimeException ignored) {
         return path.normalize();
      }
   }

   private static boolean pathMatches(Path modPath, Path callerPath) {
      if (modPath != null && callerPath != null) {
         Path left = normalizePath(modPath);
         Path right = normalizePath(callerPath);
         return left != null && right != null
            ? right.startsWith(left) || left.startsWith(right) || left.equals(right) || left.toString().equalsIgnoreCase(right.toString())
            : false;
      } else {
         return false;
      }
   }

   private static String stringValue(Object value) {
      return value == null ? null : value.toString();
   }

   private static String versionString(Object versionObject) {
      if (versionObject == null) {
         return null;
      }

      try {
         Object friendly = invokeNoArg(versionObject, "getFriendlyString");
         if (friendly != null) {
            return friendly.toString();
         }
      } catch (ReflectiveOperationException var2) {
      }

      return versionObject.toString();
   }

   private static String fallbackDisplayName(String modId) {
      return modId != null && !modId.isBlank() ? modId.substring(0, 1).toUpperCase() + modId.substring(1).replace('_', ' ') : "unknown";
   }

   private record MetadataRecord(String modId, String displayName, String version) {
   }

   public record ResolvedMod(String modId, String displayName, String version) {
   }
}
