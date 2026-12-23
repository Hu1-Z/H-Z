package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import crash_assistant_relocated_libs.jexl3.annotations.NoJexl;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Map.Entry;

public class Mod {
   private final String jarName;
   private final String modId;
   private final String name;
   private final String version;
   private final Boolean isMCreator;
   private final Boolean isLoadedByConnector;
   private final HashSet<String> mixinConfigs;
   private final List<Mod> jarJarMods;
   private final String pathFromJarJar;
   private final Long curseForgeHash;
   private final String modrinthHash;
   public static final Type TYPE = (new TypeToken<LinkedHashSet<Mod>>() {}).getType();
   public static final Gson GSON = new GsonBuilder().registerTypeAdapter(TYPE, new Mod.ModAdapter()).setPrettyPrinting().create();

   @NoJexl
   public Mod(String jarName) {
      this(jarName, null, null, null, null, null, new HashSet<>(), new ArrayList<>(), null, null, null);
   }

   @NoJexl
   public Mod(
      String jarName,
      String modId,
      String name,
      String version,
      Boolean isMCreator,
      Boolean isLoadedByConnector,
      HashSet<String> mixinConfigs,
      List<Mod> jarJarMods,
      String pathFromJarJar,
      Long curseForgeHash,
      String modrinthHash
   ) {
      this.jarName = jarName;
      this.modId = modId;
      this.name = name;
      this.version = version;
      this.isMCreator = isMCreator;
      this.isLoadedByConnector = isLoadedByConnector;
      this.mixinConfigs = mixinConfigs;
      this.jarJarMods = jarJarMods;
      this.pathFromJarJar = pathFromJarJar;
      this.curseForgeHash = curseForgeHash;
      this.modrinthHash = modrinthHash;
   }

   public String getJarName() {
      return this.jarName;
   }

   public String getModId() {
      return this.modId;
   }

   public String getName() {
      return this.name;
   }

   public String getVersion() {
      return this.version;
   }

   public Boolean IsMCreator() {
      return this.isMCreator;
   }

   public Boolean getIsLoadedByConnector() {
      return this.isLoadedByConnector;
   }

   public HashSet<String> getMixinConfigs() {
      return this.mixinConfigs;
   }

   public List<Mod> getJarJarMods() {
      return this.jarJarMods;
   }

   public String getPathFromJarJar() {
      return this.pathFromJarJar;
   }

   public Long getCurseForgeHash() {
      return this.curseForgeHash;
   }

   public String getModrinthHash() {
      return this.modrinthHash;
   }

   @NoJexl
   public static void writeModlistTxt(Path modListTxtPath, Collection<Mod> mods) throws IOException {
      Path absoluteTarget = modListTxtPath.toAbsolutePath();
      Path parent = absoluteTarget.getParent();
      if (parent == null) {
         throw new IOException("modlist.txt has no parent directory: " + modListTxtPath);
      }

      Files.createDirectories(parent);
      Path temporary = Files.createTempFile(parent, ".modlist-", ".tmp");

      try {
         writeModlistTxtDirect(temporary, mods);

         try {
            Files.move(temporary, absoluteTarget, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, absoluteTarget, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(temporary);
      }
   }

   private static void writeModlistTxtDirect(Path modListTxtPath, final Collection<Mod> mods) throws IOException {
      try (BufferedWriter writer = Files.newBufferedWriter(modListTxtPath, StandardCharsets.UTF_8)) {
         writer.write("Mods count: " + mods.size() + "\n \n");
         final Mod tableColumnNames = new Mod("jar name", "mod id", "mod name", "mod version", null, null, new HashSet<String>() {
            {
               this.add("mixin configs");
            }
         }, new ArrayList<>(), "", null, "modrinth hash");
         List<Mod> finalMods = new ArrayList<Mod>() {
            {
               this.add(tableColumnNames);
               this.addAll(mods);
            }
         };
         int[] maxLens = computeMaxLengths(finalMods, 0);

         for (int i = 0; i < finalMods.size(); i++) {
            writeModWithFormatting(writer, finalMods.get(i), 0, maxLens);
            if (i == 0) {
               writeSeparator(writer, maxLens);
            }
         }
      }
   }

   private static void writeSeparator(BufferedWriter writer, int[] maxLens) throws IOException {
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < maxLens.length; i++) {
         for (int j = 0; j < maxLens[i]; j++) {
            sb.append('-');
         }

         if (i < maxLens.length - 1) {
            sb.append("-+-");
         }
      }

      writer.write(sb.toString());
      writer.newLine();
   }

   private static int[] computeMaxLengths(Collection<Mod> mods, int indentLevel) {
      int maxJarLen = 0;
      int maxNotesLen = 0;
      int maxModIdLen = 0;
      int maxNameLen = 0;
      int maxVersionLen = 0;
      int maxMixinConfigsLen = 0;
      int maxModrinthHashLen = 0;
      int maxCurseForgeHashLen = 0;

      for (Mod mod : mods) {
         String jarName = mod.getJarName() != null ? mod.getJarName() : "";
         String pathFromJarJar = mod.getPathFromJarJar() != null ? mod.getPathFromJarJar() : "";
         String modId = mod.getModId() != null ? mod.getModId() : "";
         String name = mod.getName() != null ? mod.getName() : "";
         String version = mod.getVersion() != null ? mod.getVersion() : "";
         String mixinConfigs = String.join(", ", mod.getMixinConfigs() == null ? new HashSet<>() : mod.getMixinConfigs());
         String modrinthHash = mod.getModrinthHash() != null ? mod.getModrinthHash() : "";
         String curseForgeHash = mod.getCurseForgeHash() != null ? String.valueOf(mod.getCurseForgeHash()) : "";
         if (jarName.equals("jar name")) {
            curseForgeHash = "curseforge hash";
         }

         String notes = "";
         if (jarName.equals("jar name")) {
            notes = "notes";
         } else {
            List<String> notesList = new ArrayList<>();
            if (Boolean.TRUE.equals(mod.IsMCreator())) {
               notesList.add("MCreator mod");
            }

            if (Boolean.TRUE.equals(mod.getIsLoadedByConnector())) {
               notesList.add("via Connector");
            }

            notes = String.join(", ", notesList);
         }

         int jarLen = indentLevel * 4 + jarName.length() + pathFromJarJar.length();
         maxJarLen = Math.max(maxJarLen, jarLen);
         maxNotesLen = Math.max(maxNotesLen, notes.length());
         maxModIdLen = Math.max(maxModIdLen, modId.length());
         maxNameLen = Math.max(maxNameLen, name.length());
         maxVersionLen = Math.max(maxVersionLen, version.length());
         maxMixinConfigsLen = Math.max(maxMixinConfigsLen, mixinConfigs.length());
         maxModrinthHashLen = Math.max(maxModrinthHashLen, modrinthHash.length());
         maxCurseForgeHashLen = Math.max(maxCurseForgeHashLen, curseForgeHash.length());
         if (mod.getJarJarMods() != null && !mod.getJarJarMods().isEmpty()) {
            int[] childLens = computeMaxLengths(mod.getJarJarMods(), indentLevel + 1);
            maxJarLen = Math.max(maxJarLen, childLens[0]);
            maxNotesLen = Math.max(maxNotesLen, childLens[1]);
            maxModIdLen = Math.max(maxModIdLen, childLens[2]);
            maxNameLen = Math.max(maxNameLen, childLens[3]);
            maxVersionLen = Math.max(maxVersionLen, childLens[4]);
            maxMixinConfigsLen = Math.max(maxMixinConfigsLen, childLens[5]);
            maxModrinthHashLen = Math.max(maxModrinthHashLen, childLens[6]);
            maxCurseForgeHashLen = Math.max(maxCurseForgeHashLen, childLens[7]);
         }
      }

      return new int[]{maxJarLen, maxNotesLen, maxModIdLen, maxNameLen, maxVersionLen, maxMixinConfigsLen, maxModrinthHashLen, maxCurseForgeHashLen};
   }

   private static void writeModWithFormatting(BufferedWriter writer, Mod mod, int indentLevel, int[] maxLens) throws IOException {
      StringBuilder indentBuilder = new StringBuilder();

      for (int i = 0; i < indentLevel; i++) {
         indentBuilder.append("    ");
      }

      String indent = indentBuilder.toString();
      int maxJarNameLength = maxLens[0];
      int maxNotesLength = maxLens[1];
      int maxModIdLength = maxLens[2];
      int maxNameLength = maxLens[3];
      int maxVersionLength = maxLens[4];
      int maxMixinConfigsLength = maxLens[5];
      int maxModrinthHashLength = maxLens[6];
      int maxCurseForgeHashLength = maxLens[7];
      StringBuilder line = new StringBuilder();
      String jarName = mod.getJarName() != null ? mod.getJarName() : "";
      String curseForgeHash = mod.getCurseForgeHash() != null ? String.valueOf(mod.getCurseForgeHash()) : "";
      if (jarName.equals("jar name")) {
         curseForgeHash = "curseforge hash";
      }

      String notes = "";
      boolean isHeader = jarName.equals("jar name");
      if (isHeader) {
         notes = "notes";
      } else {
         List<String> notesList = new ArrayList<>();
         if (Boolean.TRUE.equals(mod.IsMCreator())) {
            notesList.add("MCreator mod");
         }

         if (Boolean.TRUE.equals(mod.getIsLoadedByConnector())) {
            notesList.add("via Connector");
         }

         notes = String.join(", ", notesList);
      }

      line.append(formatCell(indent + (mod.getPathFromJarJar() != null ? mod.getPathFromJarJar() : "") + jarName, maxJarNameLength, isHeader));
      line.append(" | ").append(formatCell(notes, maxNotesLength, isHeader));
      line.append(" | ").append(formatCell(mod.getModId() == null ? "" : mod.getModId(), maxModIdLength, isHeader));
      line.append(" | ").append(formatCell(mod.getName() == null ? "" : mod.getName(), maxNameLength, isHeader));
      line.append(" | ").append(formatCell(mod.getVersion() == null ? "" : mod.getVersion(), maxVersionLength, isHeader));
      line.append(" | ")
         .append(formatCell(String.join(", ", mod.getMixinConfigs() == null ? new HashSet<>() : mod.getMixinConfigs()), maxMixinConfigsLength, isHeader));
      line.append(" | ").append(formatCell(mod.getModrinthHash() == null ? "" : mod.getModrinthHash(), maxModrinthHashLength, isHeader));
      line.append(" | ").append(formatCell(curseForgeHash, maxCurseForgeHashLength, isHeader));
      writer.write(line.toString());
      writer.newLine();
      if (mod.getJarJarMods() != null && !mod.getJarJarMods().isEmpty()) {
         for (Mod jarJarMod : mod.getJarJarMods()) {
            writeModWithFormatting(writer, jarJarMod, indentLevel + 1, maxLens);
         }
      }
   }

   private static String formatCell(String text, int width, boolean center) {
      if (text == null) {
         text = "";
      }

      if (!center) {
         return String.format("%-" + width + "s", text);
      }

      int textLength = text.length();
      if (textLength >= width) {
         return text;
      }

      int leftPadding = (width - textLength) / 2;
      int rightPadding = width - textLength - leftPadding;
      StringBuilder sb = new StringBuilder(width);

      for (int i = 0; i < leftPadding; i++) {
         sb.append(' ');
      }

      sb.append(text);

      for (int i = 0; i < rightPadding; i++) {
         sb.append(' ');
      }

      return sb.toString();
   }

   public boolean isModMessedUpWithVersion() {
      if (this.version != null && this.modId != null) {
         String normVersion = this.version
            .toLowerCase()
            .replaceAll("mc\\d+(\\.\\d+)*", "")
            .replaceAll("fabric|neo|forge", "")
            .replaceAll("[+._\\-]", "")
            .trim();
         String normJarName = this.jarName
            .toLowerCase()
            .replaceAll("mc\\d+(\\.\\d+)*", "")
            .replaceAll("fabric|neo|forge", "")
            .replaceAll("[+._\\-]", "")
            .trim();
         return !normJarName.contains(normVersion);
      } else {
         return true;
      }
   }

   @Override
   public String toString() {
      return "Mod{fileName='"
         + this.jarName
         + '\''
         + ", modId='"
         + this.modId
         + '\''
         + ", name='"
         + this.name
         + '\''
         + ", version='"
         + this.version
         + '\''
         + ", curseForgeHash='"
         + this.curseForgeHash
         + '\''
         + ", modrinthHash='"
         + this.modrinthHash
         + '\''
         + ", isMCreator='"
         + this.isMCreator
         + '\''
         + ", isLoadedByConnector='"
         + this.isLoadedByConnector
         + '\''
         + ", mixinConfigs='"
         + this.mixinConfigs
         + '\''
         + ", jarJarMods='"
         + this.jarJarMods
         + '\''
         + ", pathFromJarJar='"
         + this.pathFromJarJar
         + '\''
         + '}';
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Mod mod = (Mod)o;
         return Objects.equals(this.jarName, mod.jarName);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.jarName);
   }

   @NoJexl
   public static class ModAdapter implements JsonDeserializer<LinkedHashSet<Mod>>, JsonSerializer<LinkedHashSet<Mod>> {
      public LinkedHashSet<Mod> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         LinkedHashSet<Mod> mods = new LinkedHashSet<>();
         if (json.isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray()) {
               mods.add(new Mod(element.getAsString()));
            }
         } else if (json.isJsonObject()) {
            for (Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
               String jarName = entry.getKey();
               JsonObject modObj = entry.getValue().getAsJsonObject();
               Mod mod = this.deserializeModObject(modObj, jarName);
               mods.add(mod);
            }
         }

         return mods;
      }

      private Mod deserializeMod(JsonElement element) {
         if (element.isJsonPrimitive()) {
            return new Mod(element.getAsString());
         } else if (element.isJsonObject()) {
            JsonObject modObj = element.getAsJsonObject();
            String jarName = modObj.has("jarName") ? modObj.get("jarName").getAsString() : null;
            return this.deserializeModObject(modObj, jarName);
         } else {
            return new Mod("unknown");
         }
      }

      private Mod deserializeModObject(JsonObject modObj, String jarName) {
         String modId = modObj.has("modId") ? modObj.get("modId").getAsString() : null;
         String version = modObj.has("version") ? modObj.get("version").getAsString() : null;
         String name = modObj.has("name") ? modObj.get("name").getAsString() : null;
         Long curseForgeHash = null;
         if (modObj.has("curseForgeHash") && !modObj.get("curseForgeHash").isJsonNull()) {
            curseForgeHash = modObj.get("curseForgeHash").getAsLong();
         }

         String modrinthHash = modObj.has("modrinthHash") && !modObj.get("modrinthHash").isJsonNull() ? modObj.get("modrinthHash").getAsString() : null;
         return new Mod(jarName, modId, name, version, null, null, new HashSet<>(), new ArrayList<>(), null, curseForgeHash, modrinthHash);
      }

      public JsonElement serialize(LinkedHashSet<Mod> src, Type typeOfSrc, JsonSerializationContext context) {
         JsonObject root = new JsonObject();

         for (Mod mod : src) {
            JsonObject modDetails = this.createModJsonObject(mod);
            root.add(mod.getJarName(), modDetails);
         }

         return root;
      }

      private JsonObject createModJsonObject(Mod mod) {
         JsonObject modObj = new JsonObject();
         if (mod.getJarName() != null) {
            modObj.addProperty("jarName", mod.getJarName());
         }

         if (mod.getModId() != null) {
            modObj.addProperty("modId", mod.getModId());
         }

         if (mod.getName() != null) {
            modObj.addProperty("name", mod.getName());
         }

         if (mod.getVersion() != null) {
            modObj.addProperty("version", mod.getVersion());
         }

         if (mod.getCurseForgeHash() != null) {
            modObj.addProperty("curseForgeHash", mod.getCurseForgeHash());
         }

         if (mod.getModrinthHash() != null) {
            modObj.addProperty("modrinthHash", mod.getModrinthHash());
         }

         return modObj;
      }
   }
}
