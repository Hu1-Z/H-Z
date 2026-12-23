package dev.rilith.swinginglanterns.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.util.LanternStateFacts;
import dev.rilith.swinginglanterns.util.StateFacts;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class LanternOverrideConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_PATH = LanternConfig.CONFIG_DIR.resolve("lantern_overrides.json");
   private static final int CURRENT_VERSION = 2;
   private static final List<String> DEFAULT_FORCE_ENABLE = List.of(
      "textiles_and_trinkets:ferrymans_lantern_blue",
      "textiles_and_trinkets:ferrymans_lantern_green",
      "textiles_and_trinkets:ferrymans_lantern_orange",
      "textiles_and_trinkets:ferrymans_lantern_purple",
      "textiles_and_trinkets:ferrymans_lantern_red",
      "textiles_and_trinkets:hanging_blue_essence_lantern",
      "textiles_and_trinkets:hanging_green_essence_lantern",
      "textiles_and_trinkets:hanging_orange_essence_lantern",
      "textiles_and_trinkets:hanging_purple_essence_lantern",
      "textiles_and_trinkets:hanging_red_essence_lantern"
   );
   private static final List<String> DEFAULT_FORCE_DISABLE = List.of();
   private static final List<String> DEFAULT_CHAIN_FORCE_ENABLE = List.of("textiles_and_trinkets:ferrymans_chain");
   private static final List<String> DEFAULT_CHAIN_FORCE_DISABLE = List.of();
   public int schemaVersion = 2;
   public List<String> forceEnable = new ArrayList<>(DEFAULT_FORCE_ENABLE);
   public List<String> forceDisable = new ArrayList<>(DEFAULT_FORCE_DISABLE);
   public List<String> chainForceEnable = new ArrayList<>(DEFAULT_CHAIN_FORCE_ENABLE);
   public List<String> chainForceDisable = new ArrayList<>(DEFAULT_CHAIN_FORCE_DISABLE);
   public List<String> defaultsAlreadyOffered = new ArrayList<>();
   public LanternOverrideConfig.AttachMode attachMode = LanternOverrideConfig.AttachMode.AUTO;
   public LanternOverrideConfig.StaticLanternMode staticLanternMode = LanternOverrideConfig.StaticLanternMode.MICRO_MODEL;
   private final transient LanternOverrideConfig.Rules lanterns = new LanternOverrideConfig.Rules();
   private final transient LanternOverrideConfig.Rules chains = new LanternOverrideConfig.Rules();
   private static final Set<String> SHIPPED_DEFAULT_IDS = Stream.of(
         DEFAULT_FORCE_ENABLE, DEFAULT_FORCE_DISABLE, DEFAULT_CHAIN_FORCE_ENABLE, DEFAULT_CHAIN_FORCE_DISABLE
      )
      .flatMap(Collection::stream)
      .collect(Collectors.toUnmodifiableSet());

   public static LanternOverrideConfig load() {
      JsonObject rawJson = null;
      boolean changed = false;
      LanternOverrideConfig cfg = null;
      if (Files.exists(CONFIG_PATH)) {
         try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            rawJson = JsonParser.parseReader(reader).getAsJsonObject();
            cfg = (LanternOverrideConfig)GSON.fromJson(rawJson, LanternOverrideConfig.class);
            if (cfg != null) {
               changed = applyMissingDefaults(cfg, rawJson);
               cfg.compileRules();
               if (changed) {
                  cfg.save();
               }

               return cfg;
            }
         } catch (IOException | JsonSyntaxException e) {
            SwingingLanterns.LOGGER.warn("Unable to read lantern override config, using defaults", e);
         }
      }

      cfg = new LanternOverrideConfig();
      seedNewDefaults(cfg);
      cfg.compileRules();
      cfg.save();
      return cfg;
   }

   public void save() {
      try {
         Files.createDirectories(LanternConfig.CONFIG_DIR);

         try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(this, writer);
         }
      } catch (IOException e) {
         SwingingLanterns.LOGGER.warn("Unable to save lantern override config", e);
      }
   }

   public LanternOverrideConfig.Decision getDecision(BlockState state) {
      return this.decide(this.lanterns, state, "forceEnable", "forceDisable", 64, 128);
   }

   public LanternOverrideConfig.Decision getChainDecision(BlockState state) {
      return this.decide(this.chains, state, "chainForceEnable", "chainForceDisable", 16, 32);
   }

   public int ruleFacts(BlockState state, Block block, boolean registered) {
      return ruleFacts(this.chains, state, block, registered, "chainForceEnable", "chainForceDisable", 16, 32)
         | ruleFacts(this.lanterns, state, block, registered, "forceEnable", "forceDisable", 64, 128);
   }

   private static int ruleFacts(
      LanternOverrideConfig.Rules rules,
      BlockState state,
      Block block,
      boolean registered,
      String enableLabel,
      String disableLabel,
      int enableBit,
      int disableBit
   ) {
      if (!rules.any) {
         return 0;
      }

      if (!rules.unknownReported) {
         reportUnknownOnce(rules, enableLabel, disableLabel);
      }

      LanternOverrideConfig.Decision byId = registered ? resolve(rules, block) : LanternOverrideConfig.Decision.NONE;
      int byIdBit = byId == LanternOverrideConfig.Decision.FORCE_DISABLE ? disableBit : (byId == LanternOverrideConfig.Decision.FORCE_ENABLE ? enableBit : 0);
      return StateFacts.ruleVerdict(byIdBit, matchesAnyTag(state, rules.disableTags), matchesAnyTag(state, rules.enableTags), enableBit, disableBit);
   }

   public boolean acceptsAsHanging(BlockState state) {
      if (state == null) {
         return false;
      } else if (this.attachMode == LanternOverrideConfig.AttachMode.ALWAYS) {
         return true;
      } else {
         return !state.hasProperty(BlockStateProperties.HANGING)
            ? this.attachMode == LanternOverrideConfig.AttachMode.AUTO
            : (Boolean)state.getValue(BlockStateProperties.HANGING);
      }
   }

   private LanternOverrideConfig.Decision decide(
      LanternOverrideConfig.Rules rules, BlockState state, String enableLabel, String disableLabel, int enableBit, int disableBit
   ) {
      if (state != null && rules.any) {
         if (!rules.unknownReported) {
            reportUnknownOnce(rules, enableLabel, disableLabel);
         }

         if (this == SwingingLanterns.LANTERN_OVERRIDE_CONFIG) {
            int facts = LanternStateFacts.of(state);
            return (facts & disableBit) != 0
               ? LanternOverrideConfig.Decision.FORCE_DISABLE
               : ((facts & enableBit) != 0 ? LanternOverrideConfig.Decision.FORCE_ENABLE : LanternOverrideConfig.Decision.NONE);
         } else {
            Block block = state.getBlock();
            LanternOverrideConfig.Decision byId = BuiltInRegistries.BLOCK.getResourceKey(block).isPresent()
               ? rules.byBlock.computeIfAbsent(block, b -> resolve(rules, b))
               : LanternOverrideConfig.Decision.NONE;
            if (byId == LanternOverrideConfig.Decision.FORCE_DISABLE) {
               return byId;
            } else if (matchesAnyTag(state, rules.disableTags)) {
               return LanternOverrideConfig.Decision.FORCE_DISABLE;
            } else if (byId == LanternOverrideConfig.Decision.FORCE_ENABLE) {
               return byId;
            } else {
               return matchesAnyTag(state, rules.enableTags) ? LanternOverrideConfig.Decision.FORCE_ENABLE : LanternOverrideConfig.Decision.NONE;
            }
         }
      } else {
         return LanternOverrideConfig.Decision.NONE;
      }
   }

   public static boolean isInTag(BlockState state, TagKey<Block> tag) {
      try {
         return state.is(tag);
      } catch (IllegalStateException tagsNotBoundYet) {
         return false;
      }
   }

   private static boolean matchesAnyTag(BlockState state, Set<TagKey<Block>> tags) {
      if (tags.isEmpty()) {
         return false;
      }

      for (TagKey<Block> tag : tags) {
         if (isInTag(state, tag)) {
            return true;
         }
      }

      return false;
   }

   private static LanternOverrideConfig.Decision resolve(LanternOverrideConfig.Rules rules, Block block) {
      ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
      String blockId = id == null ? null : id.toString();
      String namespace = id == null ? null : id.getNamespace();
      if (blockId != null && rules.disableIds.contains(blockId)) {
         return LanternOverrideConfig.Decision.FORCE_DISABLE;
      } else if (namespace != null && rules.disableNamespaces.contains(namespace)) {
         return LanternOverrideConfig.Decision.FORCE_DISABLE;
      } else if (blockId != null && rules.enableIds.contains(blockId)) {
         return LanternOverrideConfig.Decision.FORCE_ENABLE;
      } else {
         return namespace != null && rules.enableNamespaces.contains(namespace)
            ? LanternOverrideConfig.Decision.FORCE_ENABLE
            : LanternOverrideConfig.Decision.NONE;
      }
   }

   private static synchronized void reportUnknownOnce(LanternOverrideConfig.Rules rules, String enableLabel, String disableLabel) {
      if (!rules.unknownReported) {
         rules.unknownReported = true;
         reportUnknown(rules.enableIds, enableLabel);
         reportUnknown(rules.disableIds, disableLabel);
      }
   }

   private static void reportUnknown(Set<String> ids, String label) {
      for (String entryId : ids) {
         if (!SHIPPED_DEFAULT_IDS.contains(entryId)) {
            ResourceLocation id = ResourceLocation.tryParse(entryId);
            if (id != null && !BuiltInRegistries.BLOCK.containsKey(id)) {
               SwingingLanterns.LOGGER.warn("Unknown block in lantern override {}: {}", label, entryId);
            }
         }
      }
   }

   private static boolean seedNewDefaults(LanternOverrideConfig cfg) {
      boolean changed = false;
      changed |= seedOne(cfg, "forceEnable", cfg.forceEnable, DEFAULT_FORCE_ENABLE);
      changed |= seedOne(cfg, "forceDisable", cfg.forceDisable, DEFAULT_FORCE_DISABLE);
      changed |= seedOne(cfg, "chainForceEnable", cfg.chainForceEnable, DEFAULT_CHAIN_FORCE_ENABLE);
      return changed | seedOne(cfg, "chainForceDisable", cfg.chainForceDisable, DEFAULT_CHAIN_FORCE_DISABLE);
   }

   private static boolean seedOne(LanternOverrideConfig cfg, String listName, List<String> list, List<String> shipped) {
      if (list == null) {
         return false;
      }

      LanternDefaultSeeding.Seeding seeding = LanternDefaultSeeding.seed(listName, list, shipped, cfg.defaultsAlreadyOffered);
      if (seeding.isEmpty()) {
         return false;
      }

      list.addAll(seeding.toAdd());
      cfg.defaultsAlreadyOffered.addAll(seeding.toRecord());
      return true;
   }

   private static boolean applyMissingDefaults(LanternOverrideConfig cfg, JsonObject rawJson) {
      boolean changed = false;
      int rawVersion = rawJson != null && rawJson.has("schemaVersion") ? rawJson.get("schemaVersion").getAsInt() : 0;
      if (rawJson != null && rawJson.has("comment")) {
         changed = true;
      }

      if (rawJson == null || !rawJson.has("forceEnable") || cfg.forceEnable == null) {
         cfg.forceEnable = new ArrayList<>();
         changed = true;
      }

      if (rawJson == null || !rawJson.has("forceDisable") || cfg.forceDisable == null) {
         cfg.forceDisable = new ArrayList<>(DEFAULT_FORCE_DISABLE);
         changed = true;
      }

      if (rawJson == null || !rawJson.has("chainForceEnable") || cfg.chainForceEnable == null) {
         cfg.chainForceEnable = new ArrayList<>();
         changed = true;
      }

      if (rawJson == null || !rawJson.has("chainForceDisable") || cfg.chainForceDisable == null) {
         cfg.chainForceDisable = new ArrayList<>(DEFAULT_FORCE_DISABLE);
         changed = true;
      }

      if (rawJson == null || !rawJson.has("attachMode") || cfg.attachMode == null) {
         cfg.attachMode = LanternOverrideConfig.AttachMode.AUTO;
         changed = true;
      }

      if (rawJson == null || !rawJson.has("staticLanternMode") || cfg.staticLanternMode == null) {
         cfg.staticLanternMode = LanternOverrideConfig.StaticLanternMode.MICRO_MODEL;
         changed = true;
      }

      if (rawJson == null || !rawJson.has("defaultsAlreadyOffered") || cfg.defaultsAlreadyOffered == null) {
         cfg.defaultsAlreadyOffered = new ArrayList<>();
         changed = true;
      }

      changed |= seedNewDefaults(cfg);
      if (rawVersion != 2) {
         cfg.schemaVersion = 2;
         changed = true;
      }

      return changed;
   }

   private void compileRules() {
      this.lanterns.clear();
      this.chains.clear();
      compileList(this.forceEnable, this.lanterns.enableIds, this.lanterns.enableNamespaces, this.lanterns.enableTags, "forceEnable");
      compileList(this.forceDisable, this.lanterns.disableIds, this.lanterns.disableNamespaces, this.lanterns.disableTags, "forceDisable");
      compileList(this.chainForceEnable, this.chains.enableIds, this.chains.enableNamespaces, this.chains.enableTags, "chainForceEnable");
      compileList(this.chainForceDisable, this.chains.disableIds, this.chains.disableNamespaces, this.chains.disableTags, "chainForceDisable");
      this.lanterns.recompute();
      this.chains.recompute();
      StateFacts.invalidate();
   }

   private static void compileList(List<String> entries, Set<String> ids, Set<String> namespaces, Set<TagKey<Block>> tags, String label) {
      if (entries != null) {
         for (String raw : entries) {
            if (raw != null) {
               String entry = raw.trim().toLowerCase(Locale.ROOT);
               if (!entry.isEmpty()) {
                  boolean isTag = entry.charAt(0) == '#';
                  String idText = isTag ? entry.substring(1) : entry;
                  if (!isTag && idText.indexOf(58) < 0) {
                     namespaces.add(idText);
                  } else {
                     ResourceLocation id = ResourceLocation.tryParse(idText);
                     if (id == null) {
                        SwingingLanterns.LOGGER.warn("Invalid lantern override entry in {}: {}", label, entry);
                     } else if (isTag) {
                        tags.add(TagKey.create(Registries.BLOCK, id));
                     } else {
                        ids.add(id.toString());
                     }
                  }
               }
            }
         }
      }
   }

   public enum AttachMode {
      AUTO,
      REQUIRE_HANGING,
      ALWAYS;
   }

   public enum Decision {
      FORCE_ENABLE,
      FORCE_DISABLE,
      NONE;
   }

   private static final class Rules {
      final Set<String> enableIds = new HashSet<>();
      final Set<String> disableIds = new HashSet<>();
      final Set<String> enableNamespaces = new HashSet<>();
      final Set<String> disableNamespaces = new HashSet<>();
      final Set<TagKey<Block>> enableTags = new HashSet<>();
      final Set<TagKey<Block>> disableTags = new HashSet<>();
      final Map<Block, LanternOverrideConfig.Decision> byBlock = new ConcurrentHashMap<>();
      volatile boolean any;
      volatile boolean unknownReported;

      void clear() {
         this.enableIds.clear();
         this.disableIds.clear();
         this.enableNamespaces.clear();
         this.disableNamespaces.clear();
         this.enableTags.clear();
         this.disableTags.clear();
         this.byBlock.clear();
         this.any = false;
         this.unknownReported = false;
      }

      void recompute() {
         this.any = !this.enableIds.isEmpty()
            || !this.disableIds.isEmpty()
            || !this.enableNamespaces.isEmpty()
            || !this.disableNamespaces.isEmpty()
            || !this.enableTags.isEmpty()
            || !this.disableTags.isEmpty();
      }
   }

   public enum StaticLanternMode {
      MICRO_MODEL,
      INVISIBLE;
   }
}
