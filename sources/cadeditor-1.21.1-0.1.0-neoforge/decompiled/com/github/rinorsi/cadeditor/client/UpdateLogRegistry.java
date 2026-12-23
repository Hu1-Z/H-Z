package com.github.rinorsi.cadeditor.client;

import com.github.rinorsi.cadeditor.common.ModTexts;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.chat.MutableComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class UpdateLogRegistry {
   private static final Logger LOGGER = LogManager.getLogger();
   private static boolean loaded;
   private static List<UpdateLogRegistry.UpdateLogEntry> entries = List.of();
   private static String latestVersion = "";

   private UpdateLogRegistry() {
   }

   public static void load() {
      if (!loaded) {
         List<UpdateLogRegistry.UpdateLogEntry> versions = new ArrayList<>();
         String newest = "";
         JsonObject root = readJsonObject("/versions.json");
         if (root == null) {
            root = readJsonObject("/assets/cadeditor/versions.json");
         }

         if (root != null) {
            boolean first = true;

            for (Entry<String, JsonElement> e : root.entrySet()) {
               String version = e.getKey();
               JsonObject value = e.getValue().getAsJsonObject();
               String type = value.has("type") ? value.get("type").getAsString() : "";
               String date = value.has("date") ? value.get("date").getAsString() : "";
               String changelog = value.has("changelog") ? value.get("changelog").getAsString() : "";
               if (!"CADE".equalsIgnoreCase(version)) {
                  versions.add(parseEntry(version, type, date, changelog));
               }

               if (first) {
                  newest = version;
                  first = false;
               }
            }
         } else {
            LOGGER.warn("No versions.json found on classpath; showing CADE description only");
         }

         try {
            String cade = ModTexts.gui("cade_footer_long").getString();
            if (cade != null && !cade.isBlank() && versions.stream().noneMatch(v -> v.version().equals("CADE"))) {
               versions.add(0, new UpdateLogRegistry.UpdateLogEntry("CADE", "", "", List.of()));
               if (newest.isEmpty()) {
                  newest = "CADE";
               }
            }
         } catch (Throwable var11) {
         }

         entries = List.copyOf(versions);
         latestVersion = newest;
         loaded = true;
      }
   }

   private static JsonObject readJsonObject(String path) {
      try (InputStream stream = UpdateLogRegistry.class.getResourceAsStream(path)) {
         if (stream == null) {
            return null;
         }

         try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
         }
      } catch (Exception e) {
         LOGGER.error("Failed to read {}", path, e);
         return null;
      }
   }

   private static UpdateLogRegistry.UpdateLogEntry parseEntry(String version, String type, String date, String changelog) {
      Map<UpdateLogRegistry.Section, List<MutableComponent>> sectionMap = new EnumMap<>(UpdateLogRegistry.Section.class);

      for (UpdateLogRegistry.Section section : UpdateLogRegistry.Section.values()) {
         sectionMap.put(section, new ArrayList<>());
      }

      for (String line : parseChangelogLines(changelog)) {
         UpdateLogRegistry.ParsedLine parsed = UpdateLogRegistry.ParsedLine.fromRaw(line);
         sectionMap.get(parsed.section()).add(ModTexts.updateBullet(parsed.content()));
      }

      List<UpdateLogRegistry.SectionContent> sections = new ArrayList<>();

      for (UpdateLogRegistry.Section section : UpdateLogRegistry.Section.values()) {
         List<MutableComponent> list = sectionMap.get(section);
         if (!list.isEmpty()) {
            sections.add(new UpdateLogRegistry.SectionContent(section, List.copyOf(list)));
         }
      }

      if (sections.isEmpty()) {
         sections.add(
            new UpdateLogRegistry.SectionContent(UpdateLogRegistry.Section.MISC, List.of(ModTexts.updateBullet(ModTexts.UPDATE_LOG_EMPTY.getString())))
         );
      }

      return new UpdateLogRegistry.UpdateLogEntry(version, type, date, List.copyOf(sections));
   }

   private static List<String> parseChangelogLines(String changelog) {
      if (changelog != null && !changelog.isEmpty()) {
         String[] rawLines = changelog.split("\\r?\\n");
         List<String> lines = new ArrayList<>();

         for (String raw : rawLines) {
            String t = raw.trim();
            if (!t.isEmpty()) {
               if (t.startsWith("-")) {
                  t = t.substring(1).trim();
               }

               if (!t.isEmpty()) {
                  lines.add(t);
               }
            }
         }

         return lines;
      } else {
         return List.of();
      }
   }

   public static List<UpdateLogRegistry.UpdateLogEntry> getEntries() {
      if (!loaded) {
         load();
      }

      return entries;
   }

   public static String getLatestVersion() {
      if (!loaded) {
         load();
      }

      return latestVersion;
   }

   private record ParsedLine(UpdateLogRegistry.Section section, String content) {
      private static UpdateLogRegistry.ParsedLine fromRaw(String line) {
         if (line.startsWith("[")) {
            int end = line.indexOf(93);
            if (end > 0) {
               String keyword = line.substring(1, end);
               String remainder = line.substring(end + 1).trim();
               return new UpdateLogRegistry.ParsedLine(UpdateLogRegistry.Section.fromKeyword(keyword), remainder);
            }
         }

         return new UpdateLogRegistry.ParsedLine(UpdateLogRegistry.Section.MISC, line);
      }
   }

   public enum Section {
      FEATURES("features", "新增"),
      IMPROVEMENTS("improvements", "体验", "优化", "调整"),
      FIXES("fixes", "修复"),
      KNOWN("known", "已知", "计划"),
      MISC("misc");

      private final String translationKey;
      private final String[] keywords;

      Section(String translationKey, String... keywords) {
         this.translationKey = translationKey;
         this.keywords = keywords;
      }

      public String translationKey() {
         return this.translationKey;
      }

      public static UpdateLogRegistry.Section fromKeyword(String keyword) {
         if (keyword != null && !keyword.isEmpty()) {
            String normalized = keyword.trim();

            for (UpdateLogRegistry.Section s : values()) {
               for (String k : s.keywords) {
                  if (k.equalsIgnoreCase(normalized)) {
                     return s;
                  }
               }
            }

            return MISC;
         } else {
            return MISC;
         }
      }
   }

   public record SectionContent(UpdateLogRegistry.Section section, List<MutableComponent> lines) {
   }

   public record UpdateLogEntry(String version, String type, String date, List<UpdateLogRegistry.SectionContent> sections) {
      public MutableComponent displayName() {
         return this.isProjectDescription() ? ModTexts.updateLogAboutTitle() : ModTexts.updateVersion(this.version, this.type);
      }

      public MutableComponent dateLabel() {
         if (this.isProjectDescription()) {
            return ModTexts.updateLogAboutSubtitle();
         } else {
            return this.date != null && !this.date.isBlank() ? ModTexts.updateLogDate(this.date) : ModTexts.updateLogNoDate();
         }
      }

      private boolean isProjectDescription() {
         return "CADE".equalsIgnoreCase(this.version) && (this.type == null || this.type.isBlank()) && (this.date == null || this.date.isBlank());
      }
   }
}
