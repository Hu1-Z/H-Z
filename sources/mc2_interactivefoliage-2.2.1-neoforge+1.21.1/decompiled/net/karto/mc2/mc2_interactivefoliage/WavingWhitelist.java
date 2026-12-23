package net.karto.mc2.mc2_interactivefoliage;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public final class WavingWhitelist {
   private static final Map<Block, WavingWhitelist.Group> BLOCKS = new IdentityHashMap<>();
   private static final Set<Block> FOLLOWERS = Collections.newSetFromMap(new IdentityHashMap<>());
   private static volatile boolean cutoutLeaves = true;
   private static volatile boolean opaqueLeavesDrawn;
   private static final Set<Block> RESTING = Collections.newSetFromMap(new IdentityHashMap<>());
   private static volatile boolean resolved;
   private static boolean sodiumSought;
   private static Method sodiumOptions;
   private static Field sodiumQuality;
   private static Field sodiumLeaves;
   private static Method sodiumIsFancy;

   private WavingWhitelist() {
   }

   public static boolean contains(Block block) {
      return !listed(block) ? false : BLOCKS.get(block).enabled();
   }

   public static boolean listed(Block block) {
      if (!resolved) {
         resolve();
      }

      return BLOCKS.containsKey(block);
   }

   private static synchronized void resolve() {
      if (!resolved) {
         general();
         leaves();
         followLeaves();
         restOnLeaves();
         tags();
         Map<WavingWhitelist.Group, Integer> counts = new EnumMap<>(WavingWhitelist.Group.class);

         for (WavingWhitelist.Group group : BLOCKS.values()) {
            counts.merge(group, 1, Integer::sum);
         }

         ModTemplate.LOGGER.info("Waving whitelist: {}, following the leaves: {}, resting on them: {}", new Object[]{counts, FOLLOWERS.size(), RESTING.size()});
         resolved = true;
      }
   }

   public static float intensityOf(Block block) {
      if (restsOnLeaves(block)) {
         return WavingWhitelist.Group.LEAVES.intensity;
      }

      WavingWhitelist.Group group = contains(block) ? BLOCKS.get(block) : null;
      return group == null ? 1.0F : group.intensity;
   }

   public static boolean wavesAsField(Block block) {
      if (restsOnLeaves(block)) {
         return true;
      }

      WavingWhitelist.Group group = contains(block) ? BLOCKS.get(block) : null;
      return group != null && group.field;
   }

   public static boolean followsLeaves(Block block) {
      if (!resolved) {
         resolve();
      }

      return FOLLOWERS.contains(block);
   }

   public static boolean restsOnLeaves(Block block) {
      if (!resolved) {
         resolve();
      }

      return RESTING.contains(block);
   }

   public static boolean leavesWave() {
      return FoliageSettings.wavingLeaves() && (cutoutLeaves || opaqueLeavesDrawn);
   }

   public static boolean opaqueLeaves() {
      return !cutoutLeaves && opaqueLeavesDrawn;
   }

   public static boolean leavesCanWave() {
      return gameCutoutLeaves() || opaqueLeavesDrawn;
   }

   public static boolean gameCutoutLeaves() {
      Boolean sodium = sodiumFancyLeaves();
      return sodium != null ? sodium : Minecraft.useFancyGraphics();
   }

   private static Boolean sodiumFancyLeaves() {
      if (!sodiumSought) {
         sodiumSought = true;

         for (String name : new String[]{"net.caffeinemc.mods.sodium.client.SodiumClientMod", "me.jellysquid.mods.sodium.client.SodiumClientMod"}) {
            try {
               Class<?> mod = Class.forName(name, false, WavingWhitelist.class.getClassLoader());
               Method options = mod.getMethod("options");
               Field quality = options.getReturnType().getField("quality");
               Field leaves = quality.getType().getField("leavesQuality");
               Method isFancy = leaves.getType().getMethod("isFancy", GraphicsStatus.class);
               sodiumOptions = options;
               sodiumQuality = quality;
               sodiumLeaves = leaves;
               sodiumIsFancy = isFancy;
               break;
            } catch (ReflectiveOperationException | LinkageError var10) {
            }
         }
      }

      if (sodiumIsFancy == null) {
         return null;
      }

      try {
         Object leaves = sodiumLeaves.get(sodiumQuality.get(sodiumOptions.invoke(null)));
         return (Boolean)sodiumIsFancy.invoke(leaves, Minecraft.getInstance().options.graphicsMode().get());
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }

   public static boolean followGameLeaves(boolean canDrawOpaque) {
      boolean cutout = gameCutoutLeaves();
      if (cutout == cutoutLeaves && canDrawOpaque == opaqueLeavesDrawn) {
         return false;
      }

      cutoutLeaves = cutout;
      opaqueLeavesDrawn = canDrawOpaque;
      return true;
   }

   public static boolean isLeaves(Block block) {
      return listed(block) && BLOCKS.get(block) == WavingWhitelist.Group.LEAVES;
   }

   private static void general() {
      add(WavingWhitelist.Group.GENERAL, "minecraft:wildflowers", "minecraft:pink_petals");
      add(
         WavingWhitelist.Group.GENERAL,
         "biomesoplenty:white_petals",
         "biomesoplenty:purple_wildflowers",
         "biomesoplenty:wildflower",
         "biomesoplenty:clover",
         "biomesoplenty:huge_clover_petal"
      );
      add(WavingWhitelist.Group.GENERAL, "nomansland:clover_patch");
   }

   private static void leaves() {
      add(WavingWhitelist.Group.LEAVES);
   }

   private static void followLeaves() {
      follow("minecraft:vine");
      follow("biomesoplenty:willow_vine");
   }

   private static void restOnLeaves() {
      rest("minecraft:snow", "minecraft:moss_carpet", "minecraft:pale_moss_carpet", "biomesoplenty:glowing_moss_carpet");
      restTag("minecraft:wool_carpets");
   }

   private static void tags() {
      tag(WavingWhitelist.Group.LEAVES, "minecraft:leaves");
   }

   private static void add(WavingWhitelist.Group group, String... ids) {
      for (String id : ids) {
         ResourceLocation key = ResourceLocation.tryParse(id);
         if (key != null) {
            BuiltInRegistries.BLOCK.getOptional(key).ifPresent(block -> BLOCKS.putIfAbsent(block, group));
         }
      }
   }

   private static void rest(String... ids) {
      for (String id : ids) {
         ResourceLocation key = ResourceLocation.tryParse(id);
         if (key != null) {
            BuiltInRegistries.BLOCK.getOptional(key).ifPresent(RESTING::add);
         }
      }
   }

   private static void follow(String... ids) {
      for (String id : ids) {
         ResourceLocation key = ResourceLocation.tryParse(id);
         if (key != null) {
            BuiltInRegistries.BLOCK.getOptional(key).ifPresent(FOLLOWERS::add);
         }
      }
   }

   private static void tag(WavingWhitelist.Group group, String... tags) {
      for (String tag : tags) {
         List<String> ids = new ArrayList<>();
         readTag(tag, ids, new HashSet<>());
         add(group, ids.toArray(String[]::new));
      }
   }

   private static void restTag(String... tags) {
      for (String tag : tags) {
         List<String> ids = new ArrayList<>();
         readTag(tag, ids, new HashSet<>());
         rest(ids.toArray(String[]::new));
      }
   }

   private static void readTag(String tag, List<String> ids, Set<String> seen) {
      if (seen.add(tag)) {
         int colon = tag.indexOf(58);
         String namespace = colon < 0 ? "minecraft" : tag.substring(0, colon);
         String path = colon < 0 ? tag : tag.substring(colon + 1);
         String file = "data/" + namespace + "/tags/block/" + path + ".json";

         try {
            for (byte[] source : ModTemplate.xplat().readAll(file)) {
               try (Reader reader = new InputStreamReader(new ByteArrayInputStream(source), StandardCharsets.UTF_8)) {
                  JsonElement values = JsonParser.parseReader(reader).getAsJsonObject().get("values");
                  if (values != null) {
                     for (JsonElement value : values.getAsJsonArray()) {
                        String entry = value.isJsonObject() ? ((JsonObject)value).get("id").getAsString() : value.getAsString();
                        if (entry.startsWith("#")) {
                           readTag(entry.substring(1), ids, seen);
                        } else {
                           ids.add(entry);
                        }
                     }
                  }
               }
            }
         } catch (Exception e) {
            ModTemplate.LOGGER.warn("Could not read the block tag {} for the waving whitelist", tag, e);
         }
      }
   }

   public enum Group {
      GENERAL(2.0F, false),
      LEAVES(0.2F, true);

      private final float intensity;
      private final boolean field;

      Group(float intensity, boolean field) {
         this.intensity = intensity;
         this.field = field;
      }

      boolean enabled() {
         return this != LEAVES || WavingWhitelist.leavesWave();
      }
   }
}
