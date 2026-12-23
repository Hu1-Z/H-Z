package dev.rilith.swinginglanterns.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import dev.rilith.swinginglanterns.SwingingLanterns;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class RaycastIgnoreConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_PATH = LanternConfig.CONFIG_DIR.resolve("raycast_ignored_blocks.json");
   private static final int CURRENT_VERSION = 1;
   private static final List<String> DEFAULT_IGNORED = List.of(
      "#minecraft:fences",
      "#minecraft:fence_gates",
      "#minecraft:walls",
      "#minecraft:leaves",
      "#minecraft:saplings",
      "#minecraft:bamboo_blocks",
      "#minecraft:flowers",
      "#minecraft:crops",
      "#minecraft:cave_vines",
      "#minecraft:coral_plants",
      "#minecraft:replaceable",
      "#minecraft:dirt",
      "#minecraft:snow",
      "#minecraft:tall_flowers",
      "#minecraft:wool_carpets",
      "#minecraft:lanterns",
      "minecraft:sand",
      "minecraft:farmland",
      "minecraft:tall_grass"
   );
   private static final RaycastIgnoreConfig DEFAULT_CONFIG = createDefault();
   public int schemaVersion = 1;
   public List<String> ignored = new ArrayList<>(DEFAULT_IGNORED);
   private final transient Set<TagKey<Block>> ignoredTags = new HashSet<>();
   private final transient Set<String> ignoredBlockIds = new HashSet<>();

   private static RaycastIgnoreConfig createDefault() {
      RaycastIgnoreConfig cfg = new RaycastIgnoreConfig();
      cfg.compileRules();
      return cfg;
   }

   public static RaycastIgnoreConfig load() {
      JsonObject rawJson = null;
      boolean changed = false;
      RaycastIgnoreConfig cfg = null;
      if (Files.exists(CONFIG_PATH)) {
         try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            rawJson = JsonParser.parseReader(reader).getAsJsonObject();
            cfg = (RaycastIgnoreConfig)GSON.fromJson(rawJson, RaycastIgnoreConfig.class);
            if (cfg != null) {
               changed = applyMissingDefaults(cfg, rawJson);
               cfg.compileRules();
               if (changed) {
                  cfg.save();
               }

               return cfg;
            }
         } catch (IOException | JsonSyntaxException e) {
            SwingingLanterns.LOGGER.warn("Unable to read raycast ignore config, using defaults", e);
         }
      }

      cfg = new RaycastIgnoreConfig();
      cfg.compileRules();
      cfg.save();
      return cfg;
   }

   public static void removeIfPresent() {
      try {
         Files.deleteIfExists(CONFIG_PATH);
      } catch (IOException e) {
         SwingingLanterns.LOGGER.warn("Unable to delete server-unused raycast ignore config", e);
      }
   }

   public void save() {
      try {
         Files.createDirectories(LanternConfig.CONFIG_DIR);

         try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(this, writer);
         }
      } catch (IOException e) {
         SwingingLanterns.LOGGER.warn("Unable to save raycast ignore config", e);
      }
   }

   public boolean isIgnored(BlockState state) {
      for (TagKey<Block> tag : this.ignoredTags) {
         if (LanternOverrideConfig.isInTag(state, tag)) {
            return true;
         }
      }

      if (this.ignoredBlockIds.isEmpty()) {
         return false;
      }

      ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      return id != null && this.ignoredBlockIds.contains(id.toString());
   }

   public static boolean isDefaultIgnored(BlockState state) {
      return DEFAULT_CONFIG.isIgnored(state);
   }

   private static boolean applyMissingDefaults(RaycastIgnoreConfig cfg, JsonObject rawJson) {
      boolean changed = false;
      int rawVersion = rawJson != null && rawJson.has("schemaVersion") ? rawJson.get("schemaVersion").getAsInt() : 0;
      boolean missingIgnored = rawJson == null || !rawJson.has("ignored");
      if (rawJson != null && rawJson.has("comment")) {
         changed = true;
      }

      if (missingIgnored || cfg.ignored == null) {
         cfg.ignored = new ArrayList<>(DEFAULT_IGNORED);
         changed = true;
      }

      if (rawVersion != 1) {
         cfg.schemaVersion = 1;
         changed = true;
      }

      return changed;
   }

   private void compileRules() {
      this.ignoredTags.clear();
      this.ignoredBlockIds.clear();
      if (this.ignored != null) {
         for (String raw : this.ignored) {
            if (raw != null) {
               String entry = raw.trim();
               if (!entry.isEmpty()) {
                  boolean isTag = entry.charAt(0) == '#';
                  String idText = isTag ? entry.substring(1) : entry;
                  ResourceLocation id = ResourceLocation.tryParse(idText);
                  if (id == null) {
                     SwingingLanterns.LOGGER.warn("Invalid raycast ignore entry: {}", entry);
                  } else if (isTag) {
                     this.ignoredTags.add(TagKey.create(Registries.BLOCK, id));
                  } else {
                     this.ignoredBlockIds.add(id.toString());
                  }
               }
            }
         }
      }
   }
}
