package com.raiiiden.packengine.pack.loader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.raiiiden.packengine.api.PackEngineArmorApi;
import com.raiiiden.packengine.common.item.ItemType;
import com.raiiiden.packengine.common.item.UseMode;
import com.raiiiden.packengine.common.item.UseOrder;
import com.raiiiden.packengine.common.item.UseRequirements;
import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.anim.AnimationLoader;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoModelLoader;
import com.raiiiden.packengine.event.AbsorptionEvent;
import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.ClearEffectsEvent;
import com.raiiiden.packengine.event.CommandEvent;
import com.raiiiden.packengine.event.DamageEvent;
import com.raiiiden.packengine.event.EventTarget;
import com.raiiiden.packengine.event.EventTiming;
import com.raiiiden.packengine.event.ExtinguishEvent;
import com.raiiiden.packengine.event.FoodEvent;
import com.raiiiden.packengine.event.HealEvent;
import com.raiiiden.packengine.event.HitboxEvent;
import com.raiiiden.packengine.event.MobEffectEvent;
import com.raiiiden.packengine.event.PlaySoundEvent;
import com.raiiiden.packengine.event.RemoveEffectEvent;
import com.raiiiden.packengine.event.UseActionRegistry;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.AutoThirdPerson;
import com.raiiiden.packengine.pack.definition.BakedIcon;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.pack.definition.MeleeDefinition;
import com.raiiiden.packengine.platform.Platform;
import com.raiiiden.packengine.runtime.BoneFollow;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import org.joml.Vector3f;

public final class PackEnginePackLoader {
   private static final Gson GSON = new GsonBuilder().create();
   private static final List<PackEnginePack> LOADED_PACKS = new ArrayList<>();
   private static final Map<String, Path> EXTERNAL_ROOTS = new LinkedHashMap<>();
   private static final List<FileSystem> OPEN_ZIP_FS = new ArrayList<>();
   private static final int DEFAULT_DURATION = 32;
   private static final int DEFAULT_EQUIP_DURATION = 0;
   private static final int DEFAULT_UNEQUIP_DURATION = 20;
   private static final int DEFAULT_EFFECT_DURATION = 200;
   private static final List<String> SOUND_FAMILIES = List.of("use", "equip", "unequip");
   private static final List<String> RESERVED_ANIMATION_NAMES = List.of("use", "idle", "equip", "unequip", "attack");
   private static final Set<String> NON_WEAPON_BONES = Set.of("left_hand", "right_hand", "camera");
   private static Path parseAssetsRoot;
   private static String parseNamespace;
   private static ResourceLocation parseModel;
   private static ResourceLocation parseAnimation;
   private static String parseCameraBone;
   private static float[] parseFirstPersonOffset;
   private static GeoModel parseGeo;
   private static Map<String, AnimationClip> parseClips;
   private static int errorCount = 0;
   private static boolean loaded = false;
   private static final List<Path> EXTRA_PACK_DIRECTORIES = new ArrayList<>();
   public static final List<String> THIRD_PERSON_BONES = List.of("head", "body", "right_arm", "left_arm", "right_leg", "left_leg");
   private static final Set<String> ARMOR_FIELDS = Set.of(
      "id",
      "display_name",
      "translation_key",
      "lore",
      "lore_translation_keys",
      "icon",
      "creative_tab",
      "slot",
      "render_as",
      "model",
      "texture",
      "animation",
      "idle_animation",
      "hidden_bones",
      "hide_skin_layer",
      "armor",
      "toughness",
      "knockback_resistance",
      "durability",
      "enchantability",
      "repair_ingredient",
      "equip_sound",
      "fire_resistant",
      "stack_size",
      "attributes",
      "baked_icon"
   );
   private static final Set<String> BAKED_ICON_FIELDS = Set.of("yaw", "pitch", "hide_arms", "hidden_bones");
   private static final Set<String> AUTO_THIRD_PERSON_FIELDS = Set.of(
      "mode", "hand", "max_offset", "follow_pitch", "item_scale", "max_item_length", "two_handed", "hidden_bones", "item_scale_factor", "item_offset"
   );

   private PackEnginePackLoader() {
   }

   public static synchronized void load() {
      if (!loaded) {
         loaded = true;

         for (Path assetsRoot : Platform.get().modAssetRoots()) {
            try {
               scanModAssets(assetsRoot);
            } catch (Exception e) {
               System.err.println("[PackEngine] Error scanning mod assets " + assetsRoot + ": " + e.getMessage());
            }
         }

         scanExternalPacks();
         String summary = "[PackEngine] Loaded "
            + LOADED_PACKS.size()
            + " pack(s), "
            + LOADED_PACKS.stream().mapToInt(p -> p.getItems().size()).sum()
            + " item(s), "
            + LOADED_PACKS.stream().mapToInt(p -> p.getArmor().size()).sum()
            + " armor piece(s)";
         if (errorCount > 0) {
            System.out.println(summary + " — " + errorCount + " entr(ies) skipped due to errors (see [PackEngine] messages above).");
         } else {
            System.out.println(summary + ".");
         }
      }
   }

   private static void reportError(String header, Throwable e) {
      errorCount++;
      System.err.println("[PackEngine] " + header);
      String detail = e.getMessage() != null ? e.getMessage() : e.toString();

      for (String line : detail.split("\n", -1)) {
         System.err.println("    " + line);
      }
   }

   public static List<PackEnginePack> getLoadedPacks() {
      return Collections.unmodifiableList(LOADED_PACKS);
   }

   public static Map<String, Path> getExternalRoots() {
      return Collections.unmodifiableMap(EXTERNAL_ROOTS);
   }

   private static void scanModAssets(Path assetsRoot) throws IOException {
      if (Files.exists(assetsRoot) && Files.isDirectory(assetsRoot)) {
         try (Stream<Path> nsDirs = Files.list(assetsRoot)) {
            nsDirs.filter(x$0 -> Files.isDirectory(x$0))
               .forEach(
                  nsDir -> {
                     String namespace = nsDir.getFileName().toString();
                     Path packEngineDir = nsDir.resolve("packengine");
                     Path packJson = packEngineDir.resolve("pack.json");
                     if (Files.exists(packJson)) {
                        try {
                           PackEnginePack pack = loadPack(namespace, packEngineDir, nsDir, packJson);
                           LOADED_PACKS.add(pack);
                           System.out
                              .println(
                                 "[PackEngine] JAR pack '"
                                    + pack.getName()
                                    + "' ("
                                    + namespace
                                    + ") — "
                                    + pack.getItems().size()
                                    + " item(s), "
                                    + pack.getArmor().size()
                                    + " armor piece(s)."
                              );
                        } catch (Exception e) {
                           reportError("Failed to load JAR pack '" + namespace + "':", e);
                        }
                     }
                  }
               );
         }
      }
   }

   public static synchronized void registerPackDirectory(Path directory) {
      if (loaded) {
         throw new IllegalStateException("PackEngine packs are already loaded");
      }

      if (!EXTRA_PACK_DIRECTORIES.contains(directory)) {
         EXTRA_PACK_DIRECTORIES.add(directory);
      }
   }

   private static void scanExternalPacks() {
      Path packEngineDir = Platform.get().gameDir().resolve("packengine");
      if (!Files.exists(packEngineDir)) {
         try {
            Files.createDirectories(packEngineDir);
            System.out.println("[PackEngine] Created drop-in pack folder: " + packEngineDir);
         } catch (IOException e) {
            System.err.println("[PackEngine] Could not create packengine folder: " + e.getMessage());
         }
      } else {
         scanPackDirectory(packEngineDir);
      }

      for (Path extra : EXTRA_PACK_DIRECTORIES) {
         if (Files.isDirectory(extra)) {
            scanPackDirectory(extra);
         }
      }
   }

   private static void scanPackDirectory(Path packEngineDir) {
      try (Stream<Path> entries = Files.list(packEngineDir)) {
         entries.forEach(entry -> {
            String name = entry.getFileName().toString();
            if (Files.isDirectory(entry)) {
               Path packJson = entry.resolve("pack.json");
               if (!Files.exists(packJson)) {
                  return;
               }

               tryRegisterExternal(name, entry, packJson, "folder");
            } else if (name.endsWith(".zip") && Files.isRegularFile(entry)) {
               String namespace = name.substring(0, name.length() - 4);

               try {
                  FileSystem zipFs = FileSystems.newFileSystem(entry, (ClassLoader)null);
                  OPEN_ZIP_FS.add(zipFs);
                  Path zipRoot = zipFs.getPath("/");
                  Path packJson = zipRoot.resolve("pack.json");
                  if (!Files.exists(packJson)) {
                     System.err.println("[PackEngine] Zip '" + name + "' has no pack.json — skipped.");
                     return;
                  }

                  tryRegisterExternal(namespace, zipRoot, packJson, "zip");
               } catch (IOException e) {
                  System.err.println("[PackEngine] Failed to open zip '" + name + "': " + ex.getMessage());
               }
            }
         });
      } catch (IOException e) {
         System.err.println("[PackEngine] Error scanning pack folder " + packEngineDir + ": " + e.getMessage());
      }
   }

   private static void tryRegisterExternal(String namespace, Path root, Path packJson, String kind) {
      if (EXTERNAL_ROOTS.containsKey(namespace)) {
         System.err.println("[PackEngine] Duplicate namespace '" + namespace + "' — skipping " + kind + " pack.");
      } else {
         try {
            PackEnginePack pack = loadPack(namespace, root, root, packJson);
            LOADED_PACKS.add(pack);
            EXTERNAL_ROOTS.put(namespace, root);
            System.out
               .println(
                  "[PackEngine] External "
                     + kind
                     + " pack '"
                     + pack.getName()
                     + "' ("
                     + namespace
                     + ") — "
                     + pack.getItems().size()
                     + " item(s), "
                     + pack.getArmor().size()
                     + " armor piece(s)."
               );
         } catch (Exception e) {
            reportError("Failed to load " + kind + " pack '" + namespace + "':", e);
         }
      }
   }

   private static PackEnginePack loadPack(String namespace, Path itemsRoot, Path assetsRoot, Path packJsonPath) throws IOException {
      PackJson packJson = PackJson.read(packJsonPath);
      String packName = packJson.optString("name", namespace);
      String packDescription = packJson.optString("description", "");
      String packVersion = packJson.optString("version", "1.0");
      int formatVersion = packJson.optInt("format_version", 1);
      if (formatVersion != 1) {
         throw packJson.error(
            "format_version", formatVersion < 1 ? "must be 1 or greater" : "uses a newer format than this PackEngine build supports (latest: 1)"
         );
      }

      List<String> requiredMods = packJson.optStringArray("required_mods", List.of());

      for (String modId : requiredMods) {
         if (!Platform.get().isModLoaded(modId)) {
            throw packJson.error("required_mods", "requires missing mod '" + modId + "'");
         }
      }

      for (Entry<String, PackEngineArmorApi.SectionReader> section : PackEngineArmorApi.sections().entrySet()) {
         Path dir = itemsRoot.resolve(section.getKey());
         if (Files.isDirectory(dir)) {
            for (Path file : jsonFiles(dir)) {
               String label = section.getKey() + "/" + file.getFileName();

               try {
                  section.getValue().read(namespace, PackJson.read(file), assetsRoot);
               } catch (PackLoadException e) {
                  reportError("Skipped " + label + " in pack '" + namespace + "' — fix the JSON below and reload:", e);
               } catch (Exception e) {
                  reportError("Skipped " + label + " in pack '" + namespace + "' (unexpected error):", e);
               }
            }
         }
      }

      List<ItemDefinition> items = new ArrayList<>();
      Set<String> itemIds = new HashSet<>();
      Path itemsDir = itemsRoot.resolve("items");
      if (Files.exists(itemsDir) && Files.isDirectory(itemsDir)) {
         try (Stream<Path> itemFiles = Files.list(itemsDir)) {
            itemFiles.filter(p -> p.getFileName().toString().endsWith(".json")).forEach(itemFile -> {
               try {
                  ItemDefinition definition = parseItemDefinition(namespace, itemFile, assetsRoot);
                  if (!itemIds.add(definition.id())) {
                     throw new PackLoadException(itemFile.getFileName() + " — duplicate item id '" + definition.id() + "' in pack '" + namespace + "'");
                  }

                  items.add(definition);
               } catch (PackLoadException e) {
                  reportError("Skipped item in pack '" + namespace + "' — fix the JSON below and reload:", e);
               } catch (Exception e) {
                  reportError("Skipped item '" + itemFile.getFileName() + "' in pack '" + namespace + "' (unexpected error):", e);
               }
            });
         }
      }

      List<ArmorDefinition> armor = new ArrayList<>();
      Path armorDir = itemsRoot.resolve("armor");
      if (Files.isDirectory(armorDir)) {
         for (Path armorFile : jsonFiles(armorDir)) {
            try {
               ArmorDefinition definition = parseArmorDefinition(namespace, armorFile, assetsRoot);
               if (!itemIds.add(definition.id())) {
                  throw new PackLoadException(
                     armorFile.getFileName() + " — duplicate item id '" + definition.id() + "' in pack '" + namespace + "' (items/ and armor/ share ids)"
                  );
               }

               armor.add(definition);
            } catch (PackLoadException e) {
               reportError("Skipped armor in pack '" + namespace + "' — fix the JSON below and reload:", e);
            } catch (Exception e) {
               reportError("Skipped armor '" + armorFile.getFileName() + "' in pack '" + namespace + "' (unexpected error):", e);
            }
         }
      }

      for (Entry<String, PackEngineArmorApi.PackExtensionReader> extension : PackEngineArmorApi.packExtensions().entrySet()) {
         PackJson.Element block = packJson.optElement(extension.getKey());
         if (block != null) {
            try {
               extension.getValue().read(namespace, block);
            } catch (Exception e) {
               reportError("Skipped '" + extension.getKey() + "' block of pack.json in pack '" + namespace + "':", e);
            }
         }
      }

      return new PackEnginePack(namespace, packName, packDescription, packVersion, formatVersion, requiredMods, items, armor);
   }

   private static List<Path> jsonFiles(Path dir) throws IOException {
      try (Stream<Path> files = Files.list(dir)) {
         return files.filter(p -> p.getFileName().toString().endsWith(".json") && Files.isRegularFile(p))
            .sorted(Comparator.comparing(p -> p.getFileName().toString()))
            .toList();
      }
   }

   private static BakedIcon parseBakedIcon(PackJson json) {
      JsonElement raw = json.get("baked_icon");
      if (raw == null) {
         return null;
      }

      if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isBoolean()) {
         return raw.getAsBoolean() ? BakedIcon.DEFAULT : null;
      }

      if (!raw.isJsonObject()) {
         throw json.error("baked_icon", "must be true, false or an object { \"yaw\", \"pitch\", \"hide_arms\", \"hidden_bones\" }");
      }

      PackJson.Element element = json.optElement("baked_icon");

      for (String key : raw.getAsJsonObject().keySet()) {
         if (!BAKED_ICON_FIELDS.contains(key)) {
            System.err
               .println(
                  "[PackEngine] WARNING — " + json.fileName() + ": unknown field 'baked_icon." + key + "' (ignored; expected one of " + BAKED_ICON_FIELDS + ")"
               );
         }
      }

      return new BakedIcon(
         element.optFloat("yaw", 30.0F),
         element.optFloat("pitch", 12.0F),
         element.optBoolean("hide_arms", false),
         List.copyOf(element.optStringArray("hidden_bones", List.of()))
      );
   }

   private static AutoThirdPerson parseAutoThirdPerson(PackJson json) {
      JsonElement raw = json.get("third_person");
      if (raw == null || raw.isJsonNull()) {
         return null;
      }

      if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isString()) {
         String mode = raw.getAsString();
         if (mode.equals("auto")) {
            return AutoThirdPerson.DEFAULT;
         } else if (mode.equals("none")) {
            return null;
         } else {
            throw json.error("third_person", "has unknown mode \"" + mode + "\"; expected \"auto\" or \"none\"");
         }
      } else {
         if (!raw.isJsonObject()) {
            throw json.error("third_person", "must be \"auto\" or an object { \"mode\": \"auto\", ... }");
         }

         PackJson.Element element = json.optElement("third_person");

         for (String key : raw.getAsJsonObject().keySet()) {
            if (!AUTO_THIRD_PERSON_FIELDS.contains(key)) {
               System.err
                  .println(
                     "[PackEngine] WARNING — "
                        + json.fileName()
                        + ": unknown field 'third_person."
                        + key
                        + "' (ignored; expected one of "
                        + AUTO_THIRD_PERSON_FIELDS
                        + ")"
                  );
            }
         }

         String mode = element.optString("mode", "auto");
         if (mode.equals("none")) {
            return null;
         }

         if (!mode.equals("auto")) {
            throw element.error("mode", "has unknown value \"" + mode + "\"; expected \"auto\" or \"none\"");
         }

         String hand = element.optString("hand", "right");
         if (!hand.equals("right") && !hand.equals("left")) {
            throw element.error("hand", "must be \"right\" or \"left\"");
         }

         float maxOffset = element.optFloat("max_offset", 1.5F);
         if (maxOffset < 0.0F) {
            throw element.error("max_offset", "must not be negative");
         }

         float followPitch = element.optFloat("follow_pitch", 1.0F);
         if (!(followPitch < 0.0F) && !(followPitch > 1.0F)) {
            float itemScale = Float.NaN;
            JsonElement scale = element.get("item_scale");
            if (scale != null && !isString(scale, "auto")) {
               if (!element.hasNumber("item_scale")) {
                  throw element.error("item_scale", "must be a number or \"auto\"");
               }

               itemScale = element.optFloat("item_scale", 1.0F);
               if (itemScale <= 0.0F) {
                  throw element.error("item_scale", "must be positive");
               }
            }

            float maxItemLength = element.optFloat("max_item_length", 36.0F);
            if (maxItemLength <= 0.0F) {
               throw element.error("max_item_length", "must be positive");
            }

            Boolean twoHanded = null;
            JsonElement two = element.get("two_handed");
            if (two != null && two.isJsonPrimitive() && two.getAsJsonPrimitive().isBoolean()) {
               twoHanded = two.getAsBoolean();
            } else if (two != null && !isString(two, "auto")) {
               throw element.error("two_handed", "must be true, false or \"auto\"");
            }

            float itemScaleFactor = element.optFloat("item_scale_factor", 1.0F);
            if (itemScaleFactor <= 0.0F) {
               throw element.error("item_scale_factor", "must be positive");
            }

            float[] itemOffset = element.optFloatArray("item_offset", 3, new float[3]);
            return new AutoThirdPerson(
               hand.equals("left"),
               maxOffset,
               followPitch,
               itemScale,
               maxItemLength,
               twoHanded,
               List.copyOf(element.optStringArray("hidden_bones", List.of())),
               itemScaleFactor,
               itemOffset
            );
         } else {
            throw element.error("follow_pitch", "must be between 0 and 1");
         }
      }
   }

   private static boolean isString(JsonElement element, String value) {
      return element.isJsonPrimitive() && element.getAsJsonPrimitive().isString() && element.getAsString().equals(value);
   }

   private static void warnIconOverridesBake(PackJson json, ResourceLocation icon, BakedIcon bakedIcon) {
      if (icon != null && bakedIcon != null) {
         System.err.println("[PackEngine] WARNING — " + json.fileName() + ": 'baked_icon' is ignored while 'icon' is set (the flat sprite is shown)");
      }
   }

   private static ArmorDefinition parseArmorDefinition(String namespace, Path path, Path assetsRoot) throws IOException {
      PackJson json = PackJson.read(path);
      String id = json.requireString("id");
      if (ResourceLocation.tryBuild(namespace, id) != null && !id.contains("/")) {
         String displayName = json.optString("display_name", prettifyId(id));
         String translationKey = json.optString("translation_key", "");
         List<String> lore = json.optStringArray("lore", List.of());
         List<String> loreTranslationKeys = json.optStringArray("lore_translation_keys", List.of());
         ResourceLocation icon = json.optResourceLocation("icon", null);
         ResourceLocation creativeTab = null;
         if (json.has("creative_tab")) {
            String raw = json.requireString("creative_tab").toLowerCase(Locale.ROOT);

            try {
               creativeTab = raw.contains(":") ? ResourceLocation.parse(raw) : ResourceLocation.fromNamespaceAndPath(namespace, raw);
            } catch (ResourceLocationException e) {
               throw json.error("creative_tab", "is not a valid tab id: \"" + raw + "\"");
            }
         }

         ArmorDefinition.Slot slot = json.optEnum("slot", ArmorDefinition.Slot.class, null);
         if (slot == null) {
            throw json.error("slot", "is required: head, chest, legs, feet or none");
         }

         ArmorDefinition.Part renderAs = json.optEnum(
            "render_as", ArmorDefinition.Part.class, slot == ArmorDefinition.Slot.NONE ? ArmorDefinition.Part.CHEST : ArmorDefinition.Part.valueOf(slot.name())
         );
         ResourceLocation model = json.requireResourceLocation("model");
         ResourceLocation texture = json.requireResourceLocation("texture");
         ResourceLocation animation = json.optResourceLocation("animation", null);
         String idleAnimation = json.optString("idle_animation", "");
         if (!idleAnimation.isEmpty() && animation == null) {
            throw json.error("idle_animation", "needs an 'animation' file to play from");
         }

         List<String> hiddenBones = json.optStringArray("hidden_bones", List.of());
         Set<ArmorDefinition.SkinRegion> hideSkinLayer = EnumSet.noneOf(ArmorDefinition.SkinRegion.class);
         JsonElement hideRaw = json.get("hide_skin_layer");
         if (hideRaw != null) {
            if (hideRaw.isJsonPrimitive() && hideRaw.getAsJsonPrimitive().isBoolean()) {
               if (hideRaw.getAsBoolean()) {
                  hideSkinLayer.addAll(EnumSet.allOf(ArmorDefinition.SkinRegion.class));
               }
            } else {
               for (String raw : json.optStringArray("hide_skin_layer", List.of())) {
                  try {
                     hideSkinLayer.add(ArmorDefinition.SkinRegion.valueOf(raw.toUpperCase(Locale.ROOT)));
                  } catch (IllegalArgumentException e) {
                     throw json.error("hide_skin_layer", "has unknown region \"" + raw + "\"\n    valid values: true, false, or a list of head, chest, legs");
                  }
               }
            }
         }

         int armor = json.optInt("armor", 0);
         if (armor >= 0 && armor <= 100) {
            float toughness = json.optFloat("toughness", 0.0F);
            if (toughness < 0.0F) {
               throw json.error("toughness", "must be 0 or greater");
            }

            float knockback = json.optFloat("knockback_resistance", 0.0F);
            if (!(knockback < 0.0F) && !(knockback > 1.0F)) {
               int durability = json.optInt("durability", 0);
               if (durability < 0) {
                  throw json.error("durability", "must be 0 (unbreakable) or greater");
               }

               int enchantability = json.optInt("enchantability", 15);
               if (enchantability < 0) {
                  throw json.error("enchantability", "must be 0 or greater");
               }

               String repairIngredient = json.optString("repair_ingredient", "");
               if (!repairIngredient.isEmpty()) {
                  try {
                     ResourceLocation.parse(repairIngredient.startsWith("#") ? repairIngredient.substring(1) : repairIngredient);
                  } catch (ResourceLocationException e) {
                     throw json.error("repair_ingredient", "is not an item id or #tag: \"" + repairIngredient + "\"");
                  }
               }

               ResourceLocation equipSound = json.optResourceLocation("equip_sound", null);
               boolean fireResistant = json.optBoolean("fire_resistant", false);
               int stackSize = json.optInt("stack_size", 1);
               if (stackSize >= 1 && stackSize <= 64) {
                  List<ArmorDefinition.Attribute> attributes = new ArrayList<>();

                  for (PackJson.Element entry : json.optObjectArray("attributes")) {
                     String operation = entry.optString("operation", "add").toLowerCase(Locale.ROOT);

                     ArmorDefinition.Operation op = switch (operation) {
                        case "add", "addition", "add_value" -> ArmorDefinition.Operation.ADD;
                        case "multiply_base", "add_multiplied_base" -> ArmorDefinition.Operation.MULTIPLY_BASE;
                        case "multiply_total", "add_multiplied_total" -> ArmorDefinition.Operation.MULTIPLY_TOTAL;
                        default -> throw entry.error(
                           "operation", "has unknown value \"" + operation + "\"\n    valid values: add, multiply_base, multiply_total"
                        );
                     };
                     if (!entry.hasNumber("amount")) {
                        throw entry.error("amount", "is required and must be a number");
                     }

                     attributes.add(new ArmorDefinition.Attribute(entry.requireResourceLocation("attribute"), entry.optFloat("amount", 0.0F), op));
                  }

                  Map<String, Object> extensions = new LinkedHashMap<>();

                  for (Entry<String, PackEngineArmorApi.ExtensionReader> extension : PackEngineArmorApi.extensions().entrySet()) {
                     PackJson.Element block = json.optElement(extension.getKey());
                     if (block != null) {
                        Object value = extension.getValue().read(namespace, id, block);
                        if (value != null) {
                           extensions.put(extension.getKey(), value);
                        }
                     }
                  }

                  for (String key : json.keys()) {
                     if (!ARMOR_FIELDS.contains(key) && !PackEngineArmorApi.extensions().containsKey(key)) {
                        System.err
                           .println(
                              "[PackEngine] WARNING — " + json.fileName() + ": unknown field '" + key + "' (ignored; is the mod that reads it installed?)"
                           );
                     }
                  }

                  BakedIcon bakedIcon = parseBakedIcon(json);
                  warnIconOverridesBake(json, icon, bakedIcon);
                  warnMissingAsset(assetsRoot, namespace, model, "model", json.fileName());
                  warnMissingAsset(assetsRoot, namespace, texture, "texture", json.fileName());
                  if (animation != null) {
                     warnMissingAsset(assetsRoot, namespace, animation, "animation", json.fileName());
                  }

                  return new ArmorDefinition(
                     namespace,
                     id,
                     displayName,
                     translationKey,
                     List.copyOf(lore),
                     List.copyOf(loreTranslationKeys),
                     icon,
                     creativeTab,
                     slot,
                     renderAs,
                     model,
                     texture,
                     animation,
                     idleAnimation,
                     List.copyOf(hiddenBones),
                     Collections.unmodifiableSet(hideSkinLayer),
                     armor,
                     toughness,
                     knockback,
                     durability,
                     enchantability,
                     repairIngredient,
                     equipSound,
                     fireResistant,
                     stackSize,
                     List.copyOf(attributes),
                     Collections.unmodifiableMap(extensions),
                     bakedIcon != null ? bakedIcon : BakedIcon.DEFAULT
                  );
               } else {
                  throw json.error("stack_size", "must be from 1 to 64");
               }
            } else {
               throw json.error("knockback_resistance", "must be from 0 to 1");
            }
         } else {
            throw json.error("armor", "must be from 0 to 100");
         }
      } else {
         throw json.error("id", "may only contain lowercase letters, digits, '_', '-' and '.': \"" + id + "\"");
      }
   }

   private static ItemDefinition parseItemDefinition(String namespace, Path path, Path assetsRoot) throws IOException {
      PackJson json = PackJson.read(path);
      String id = json.requireString("id");
      String displayName = json.optString("display_name", prettifyId(id));
      String translationKey = json.optString("translation_key", "");
      List<String> lore = json.optStringArray("lore", List.of());
      List<String> loreTranslationKeys = json.optStringArray("lore_translation_keys", List.of());
      ItemType type = json.optEnum("type", ItemType.class, ItemType.DEVICE);
      int stackSize = json.optInt("stack_size", 1);
      if (stackSize >= 1 && stackSize <= 64) {
         try {
            ResourceLocation.fromNamespaceAndPath(namespace, id);
         } catch (ResourceLocationException e) {
            throw json.error("id", "is not a valid registry path inside namespace '" + namespace + "': \"" + id + "\"");
         }

         ResourceLocation model = json.requireResourceLocation("model");
         ResourceLocation texture = json.requireResourceLocation("texture");
         ResourceLocation animation = json.requireResourceLocation("animation");
         float[] firstPersonOffset = json.optFloatArray("first_person_offset", 3, null);
         String cameraBone = json.optString("camera_bone", "");
         boolean hideSecondSkinLayer = json.optBoolean("hide_second_skin_layer", false);
         boolean flipArms = json.optBoolean("flip_arms", true);
         boolean viewBobbing = json.optBoolean("view_bobbing", true);
         boolean useReturnsToEquip = json.optBoolean("use_returns_to_equip", false);
         List<String> useAnimations = animationList(json, "use_animations", "use_animation");
         List<String> idleAnimations = animationList(json, "idle_animations", "idle_animation");
         List<String> equipAnimations = animationList(json, "equip_animations", "equip_animation");
         List<String> unequipAnimations = animationList(json, "unequip_animations", "unequip_animation");
         String useAnimation = first(useAnimations);
         String idleAnimation = first(idleAnimations);
         String equipAnimation = first(equipAnimations);
         String unequipAnimation = first(unequipAnimations);
         List<Integer> useDurations = detectDurations(assetsRoot, animation, namespace, useAnimations, 32);
         List<Integer> equipDurations = detectDurations(assetsRoot, animation, namespace, equipAnimations, 0);
         List<Integer> unequipDurations = detectDurations(assetsRoot, animation, namespace, unequipAnimations, 20);
         int duration = primaryDuration(json, "duration", useDurations, 32);
         int equipDuration = primaryDuration(json, "equip_duration", equipDurations, 0);
         int unequipDuration = primaryDuration(json, "unequip_duration", unequipDurations, 20);
         if (duration <= 0) {
            throw json.error("duration", "must be positive");
         }

         if (equipDuration < 0) {
            throw json.error("equip_duration", "must be 0 or greater");
         }

         if (unequipDuration < 0) {
            throw json.error("unequip_duration", "must be 0 or greater");
         }

         UseMode useMode = json.optEnum("use_mode", UseMode.class, type == ItemType.CONSUMABLE ? UseMode.SINGLE_USE : UseMode.INFINITE);
         UseOrder useOrder = json.optEnum("use_order", UseOrder.class, UseOrder.SEQUENTIAL);
         int uses = json.optInt("uses", Math.max(1, useAnimations.size()));
         if (uses <= 0) {
            throw json.error("uses", "must be positive");
         }

         if (useMode == UseMode.MULTIPLE && uses <= 1) {
            useMode = UseMode.SINGLE_USE;
         }

         if (useOrder == UseOrder.SEQUENTIAL && useAnimations.size() > 1 && useMode != UseMode.MULTIPLE) {
            System.err
               .println(
                  "[PackEngine] WARNING — "
                     + json.fileName()
                     + ": use_order 'sequential' with multiple use animations requires use_mode 'multiple' (durability). Only the first use animation will play; use use_order 'random' instead, or set use_mode 'multiple' with a 'uses' count."
               );
         }

         if (useMode != UseMode.MULTIPLE) {
            warnStagesNeedCharges(json, "idle_animations", idleAnimations);
            warnStagesNeedCharges(json, "equip_animations", equipAnimations);
            warnStagesNeedCharges(json, "unequip_animations", unequipAnimations);
         }

         parseAssetsRoot = assetsRoot;
         parseNamespace = namespace;
         parseModel = model;
         parseAnimation = animation;
         parseCameraBone = cameraBone;
         parseFirstPersonOffset = firstPersonOffset;
         parseGeo = null;
         parseClips = null;
         Map<String, ExtraAnimation> extraAnimations = parseExtraAnimations(json, namespace, assetsRoot, animation);
         PackEnginePackLoader.ParsedAttack attack = parseAttack(json, namespace, assetsRoot, animation, useMode);
         MeleeDefinition melee = null;
         if (attack != null) {
            melee = attack.melee();
            Map<String, ExtraAnimation> withAttack = new LinkedHashMap<>(extraAnimations);

            for (ExtraAnimation clip : attack.clips()) {
               withAttack.put(clip.name(), clip);
            }

            extraAnimations = Collections.unmodifiableMap(withAttack);
         }

         parseGeo = null;
         parseClips = null;
         Map<String, ResourceLocation> sounds = parseSounds(json, namespace, extraAnimations.keySet());
         List<AnimationEvent> useEvents = parseAnimationEvents(json, namespace, "use_effects", "use_events");
         List<AnimationEvent> equipEvents = parseAnimationEvents(json, namespace, "equip_events");
         List<AnimationEvent> unequipEvents = parseAnimationEvents(json, namespace, "unequip_events");
         int consumeTick = parseTimelineTick(json, "consume_tick", -1);
         int cooldown = nonNegative(json, "cooldown", 0);
         String cooldownGroup = json.optString("cooldown_group", "");
         ResourceLocation resultItem = json.optResourceLocation("result_item", null);
         int resultCount = json.optInt("result_count", 1);
         if (resultCount <= 0) {
            throw json.error("result_count", "must be positive");
         }

         boolean consumeInCreative = json.optBoolean("consume_in_creative", false);
         boolean alwaysUse = json.optBoolean("always_use", false);
         UseRequirements requirements = parseRequirements(json);
         ResourceLocation icon = json.optResourceLocation("icon", null);
         ResourceLocation heldIcon = json.optResourceLocation("held_icon", null);
         ResourceLocation thirdPersonAnimation = json.optResourceLocation("third_person_animation", null);
         List<String> followHead = json.optStringArray("follow_head", List.of());
         BakedIcon bakedIcon = parseBakedIcon(json);
         warnIconOverridesBake(json, icon, bakedIcon);
         AutoThirdPerson autoThirdPerson = parseAutoThirdPerson(json);
         if (autoThirdPerson != null && heldIcon != null) {
            throw json.error("third_person", "can't be \"auto\" together with held_icon, which replaces the held model");
         }

         for (String bone : followHead) {
            if (!THIRD_PERSON_BONES.contains(bone)) {
               throw json.error("follow_head", "has unknown bone \"" + bone + "\"; expected one of " + THIRD_PERSON_BONES);
            }
         }

         warnMissingAsset(assetsRoot, namespace, model, "model", json.fileName());
         warnMissingAsset(assetsRoot, namespace, texture, "texture", json.fileName());
         warnMissingAsset(assetsRoot, namespace, animation, "animation", json.fileName());
         if (thirdPersonAnimation != null) {
            warnMissingAsset(assetsRoot, namespace, thirdPersonAnimation, "third_person_animation", json.fileName());
         }

         return new ItemDefinition(
            id,
            displayName,
            translationKey,
            List.copyOf(lore),
            List.copyOf(loreTranslationKeys),
            type,
            stackSize,
            model,
            texture,
            animation,
            firstPersonOffset,
            cameraBone,
            hideSecondSkinLayer,
            flipArms,
            idleAnimation,
            useAnimation,
            equipAnimation,
            unequipAnimation,
            useReturnsToEquip,
            useMode,
            uses,
            List.copyOf(useAnimations),
            List.copyOf(useDurations),
            useOrder,
            List.copyOf(idleAnimations),
            List.copyOf(equipAnimations),
            List.copyOf(equipDurations),
            List.copyOf(unequipAnimations),
            List.copyOf(unequipDurations),
            useEvents,
            equipEvents,
            unequipEvents,
            consumeTick,
            cooldown,
            cooldownGroup,
            resultItem,
            resultCount,
            consumeInCreative,
            alwaysUse,
            requirements,
            duration,
            equipDuration,
            unequipDuration,
            sounds,
            extraAnimations,
            icon,
            heldIcon,
            thirdPersonAnimation,
            List.copyOf(followHead),
            bakedIcon,
            autoThirdPerson,
            melee,
            viewBobbing
         );
      } else {
         throw json.error("stack_size", "must be from 1 to 64");
      }
   }

   private static Map<String, ExtraAnimation> parseExtraAnimations(PackJson json, String namespace, Path assetsRoot, ResourceLocation animationFile) {
      List<PackJson.Element> entries = json.optObjectArray("extra_animations");
      if (entries.isEmpty()) {
         return Map.of();
      }

      Map<String, ExtraAnimation> out = new LinkedHashMap<>();

      for (PackJson.Element entry : entries) {
         String name = entry.requireString("name").toLowerCase(Locale.ROOT);
         if (RESERVED_ANIMATION_NAMES.contains(name) || MeleeDefinition.isReservedName(name)) {
            throw entry.error(
               "name",
               "is a built-in animation family and cannot be reused: \""
                  + name
                  + "\"\n    reserved names: "
                  + String.join(", ", RESERVED_ANIMATION_NAMES)
                  + ", attack_2, attack_3, ..., attack_charge, attack_heavy"
            );
         }

         if (!name.matches("[a-z0-9_]+")) {
            throw entry.error("name", "may only contain lowercase letters, digits and underscores: \"" + name + "\"");
         }

         if (out.containsKey(name)) {
            throw entry.error("name", "is declared more than once: \"" + name + "\"");
         }

         String clip = entry.optString("animation", name);
         if (clip.isBlank()) {
            throw entry.error("animation", "must not be empty");
         }

         int duration = entry.has("duration") ? entry.optInt("duration", 32) : orDefault(detectAnimationTicks(assetsRoot, animationFile, namespace, clip), 32);
         if (duration <= 0) {
            throw entry.error("duration", "must be positive");
         }

         List<AnimationEvent> events = parseAnimationEvents(entry.optObjectArray("events"), namespace);
         out.put(name, new ExtraAnimation(name, clip, duration, events));
      }

      return Collections.unmodifiableMap(out);
   }

   private static PackEnginePackLoader.ParsedAttack parseAttack(
      PackJson json, String namespace, Path assetsRoot, ResourceLocation animationFile, UseMode useMode
   ) {
      PackJson.Element entry = json.optElement("attack");
      if (entry == null) {
         return null;
      }

      List<ExtraAnimation> clips = new ArrayList<>();
      List<String> combo = new ArrayList<>();
      if (entry.has("combo")) {
         for (String single : List.of("animation", "duration", "events")) {
            if (entry.has(single)) {
               throw entry.error(single, "can't be used together with combo; give each combo step its own");
            }
         }

         List<PackJson.Element> steps = entry.optObjectArray("combo");
         if (steps.isEmpty()) {
            throw entry.error("combo", "needs at least one step");
         }

         for (int i = 0; i < steps.size(); i++) {
            String name = MeleeDefinition.stepName(i);
            clips.add(attackClip(json, steps.get(i), name, name, namespace, assetsRoot, animationFile, true));
            combo.add(name);
         }
      } else {
         clips.add(attackClip(json, entry, "attack", "attack", namespace, assetsRoot, animationFile, true));
         combo.add("attack");
      }

      int comboWindow = entry.optInt("combo_window", 10);
      if (comboWindow < 0) {
         throw entry.error("combo_window", "must be 0 or greater");
      }

      int maxTargets = entry.optInt("max_targets", 0);
      if (maxTargets < 0) {
         throw entry.error("max_targets", "must be 0 (no limit) or greater");
      }

      int durability = entry.optInt("durability", 0);
      if (durability < 0) {
         throw entry.error("durability", "must be 0 (no durability) or greater");
      }

      if (durability > 0 && useMode == UseMode.MULTIPLE) {
         throw entry.error("durability", "can't be set on a use_mode multiple item, which already uses durability for its charges");
      }

      int perHit = entry.optInt("durability_per_hit", durability > 0 ? 1 : 0);
      if (perHit < 0) {
         throw entry.error("durability_per_hit", "must be 0 or greater");
      }

      if (perHit > 0 && durability == 0 && useMode != UseMode.MULTIPLE) {
         System.err.println("[PackEngine] WARNING - " + json.fileName() + ": attack.durability_per_hit does nothing without attack.durability.");
      }

      MeleeDefinition.Charge charge = null;
      PackJson.Element chargeJson = entry.optElement("charge");
      if (chargeJson != null) {
         int minTicks = chargeJson.optInt("min_ticks", 10);
         if (minTicks < 0) {
            throw chargeJson.error("min_ticks", "must be 0 or greater");
         }

         int maxTicks = chargeJson.optInt("max_ticks", Math.max(minTicks, 30));
         if (maxTicks < minTicks) {
            throw chargeJson.error("max_ticks", "must be at least min_ticks");
         }

         float maxMultiplier = chargeJson.optFloat("max_multiplier", 2.0F);
         if (maxMultiplier <= 0.0F) {
            throw chargeJson.error("max_multiplier", "must be positive");
         }

         if (chargeJson.has("animation")) {
            String clip = chargeJson.optString("animation", "");
            if (clip.isBlank()) {
               throw chargeJson.error("animation", "must not be empty");
            }

            int duration = chargeJson.has("duration")
               ? chargeJson.optInt("duration", 32)
               : orDefault(detectAnimationTicks(assetsRoot, animationFile, namespace, clip), Math.max(1, maxTicks));
            if (duration <= 0) {
               throw chargeJson.error("duration", "must be positive");
            }

            List<AnimationEvent> events = parseAnimationEvents(chargeJson.optObjectArray("events"), namespace);
            clips.add(new ExtraAnimation("attack_charge", clip, duration, events));
         }

         PackJson.Element heavy = chargeJson.optElement("attack");
         if (heavy != null) {
            clips.add(attackClip(json, heavy, "attack_heavy", "attack_heavy", namespace, assetsRoot, animationFile, true));
         }

         charge = new MeleeDefinition.Charge(minTicks, maxTicks, maxMultiplier);
      }

      return new PackEnginePackLoader.ParsedAttack(
         new MeleeDefinition(List.copyOf(combo), comboWindow, maxTargets, durability, perHit, charge), List.copyOf(clips)
      );
   }

   private static ExtraAnimation attackClip(
      PackJson json,
      PackJson.Element entry,
      String name,
      String defaultClip,
      String namespace,
      Path assetsRoot,
      ResourceLocation animationFile,
      boolean wantsHitbox
   ) {
      String clip = entry.optString("animation", defaultClip);
      if (clip.isBlank()) {
         throw entry.error("animation", "must not be empty");
      }

      int duration = entry.has("duration") ? entry.optInt("duration", 32) : orDefault(detectAnimationTicks(assetsRoot, animationFile, namespace, clip), 32);
      if (duration <= 0) {
         throw entry.error("duration", "must be positive");
      }

      List<AnimationEvent> events = parseAnimationEvents(entry.optObjectArray("events"), namespace);
      if (wantsHitbox && events.stream().noneMatch(e -> e.action() instanceof HitboxEvent)) {
         System.err.println("[PackEngine] WARNING - " + json.fileName() + ": attack clip '" + name + "' has no hitbox event, so it never hits anything.");
      }

      return new ExtraAnimation(name, clip, duration, events);
   }

   private static HitboxEvent parseHitbox(PackJson.Element entry, String namespace) {
      float damage = entry.optFloat("damage", 0.0F);
      if (damage < 0.0F) {
         throw entry.error("damage", "must be 0 or greater");
      }

      float scale = entry.optFloat("scale", 1.0F);
      if (scale <= 0.0F) {
         throw entry.error("scale", "must be positive");
      }

      float[] size = entry.optFloatArray("size", 3, null);
      double length;
      double width;
      double height;
      if (size != null) {
         for (float v : size) {
            if (v < 0.0F) {
               throw entry.error("size", "values must be 0 or greater");
            }
         }

         width = size[0];
         height = size[1];
         length = size[2];
      } else {
         double[] extents = modelExtents(entry.optString("bone", ""), entry);
         length = extents[0] / 16.0;
         width = extents[1] / 16.0;
         height = extents[2] / 16.0;
      }

      length *= scale;
      width *= scale;
      height *= scale;
      if (length <= 0.0) {
         throw entry.error("size", "gives the hitbox no length");
      }

      float offset = entry.optFloat("offset", 1.0F);
      if (offset < 0.0F) {
         throw entry.error("offset", "must be 0 or greater");
      }

      float sweep = entry.optFloat("sweep", 0.0F);
      if (!(sweep < 0.0F) && !(sweep > 360.0F)) {
         int maxTargets = entry.optInt("max_targets", 1);
         if (maxTargets < 0) {
            throw entry.error("max_targets", "must be 0 (no limit) or greater");
         }

         float knockback = entry.optFloat("knockback", 0.4F);
         if (knockback < 0.0F) {
            throw entry.error("knockback", "must be 0 or greater");
         }

         List<AnimationEvent> onHit = new ArrayList<>();

         for (PackJson.Element hit : entry.optObjectArray("on_hit")) {
            AnimationEvent parsed = parseAnimationEvents(List.of(hit), namespace).get(0);
            if (parsed.action() instanceof HitboxEvent) {
               throw hit.error("type", "cannot be hitbox inside on_hit");
            }

            EventTarget target = hit.has("target") ? parsed.target() : EventTarget.INTERACTED;
            onHit.add(new AnimationEvent(parsed.timing(), parsed.action(), parsed.animations(), target));
         }

         List<AnimationEvent> onMiss = new ArrayList<>();

         for (PackJson.Element miss : entry.optObjectArray("on_miss")) {
            AnimationEvent parsed = parseAnimationEvents(List.of(miss), namespace).get(0);
            if (parsed.action() instanceof HitboxEvent) {
               throw miss.error("type", "cannot be hitbox inside on_miss");
            }

            onMiss.add(parsed);
         }

         int duration = entry.optInt("duration", 1);
         if (duration < 1) {
            throw entry.error("duration", "must be 1 or more ticks");
         }

         BoneFollow follow = null;
         if (entry.optBoolean("follow_bone", false)) {
            String bone = entry.optString("bone", "");
            if (bone.isEmpty()) {
               throw entry.error("follow_bone", "needs a bone to follow; set bone");
            }

            follow = boneFollow(entry, bone);
         }

         boolean vanillaDamage = entry.optBoolean("vanilla_damage", false);
         ResourceLocation damageType = entry.optResourceLocation("damage_type", null);
         HitboxEvent.TargetFilter targets = new HitboxEvent.TargetFilter(
            entityIds(entry, "targets"), entityTags(entry, "targets"), entityIds(entry, "exclude"), entityTags(entry, "exclude")
         );
         boolean hitPlayers = entry.optBoolean("hit_players", true);
         ResourceLocation particle = entry.optResourceLocation("particle", null);
         int particleCount = entry.optInt("particle_count", 5);
         if (particleCount < 1) {
            throw entry.error("particle_count", "must be 1 or more");
         }

         float[] cameraKick = entry.optFloatArray("camera_kick", 2, new float[]{0.0F, 0.0F});
         return new HitboxEvent(
            damage,
            length,
            width,
            height,
            offset,
            sweep,
            maxTargets,
            knockback,
            List.copyOf(onHit),
            List.copyOf(onMiss),
            duration,
            follow,
            vanillaDamage,
            damageType,
            targets,
            hitPlayers,
            particle,
            particleCount,
            cameraKick
         );
      } else {
         throw entry.error("sweep", "must be from 0 to 360 degrees");
      }
   }

   private static List<ResourceLocation> entityIds(PackJson.Element entry, String field) {
      List<ResourceLocation> out = new ArrayList<>();

      for (String value : entry.optStringArray(field, List.of())) {
         if (!value.startsWith("#")) {
            out.add(entityId(entry, field, value));
         }
      }

      return List.copyOf(out);
   }

   private static List<TagKey<EntityType<?>>> entityTags(PackJson.Element entry, String field) {
      List<TagKey<EntityType<?>>> out = new ArrayList<>();

      for (String value : entry.optStringArray(field, List.of())) {
         if (value.startsWith("#")) {
            out.add(TagKey.create(Registries.ENTITY_TYPE, entityId(entry, field, value.substring(1))));
         }
      }

      return List.copyOf(out);
   }

   private static ResourceLocation entityId(PackJson.Element entry, String field, String value) {
      try {
         return ResourceLocation.parse(value);
      } catch (ResourceLocationException e) {
         throw entry.error(field, "has something that is not an entity id or #tag: \"" + value + "\"");
      }
   }

   private static BoneFollow boneFollow(PackJson.Element entry, String bone) {
      if (parseModel != null && parseAnimation != null && parseAssetsRoot != null) {
         if (!parseModel.getNamespace().equals(parseNamespace) || !parseAnimation.getNamespace().equals(parseNamespace)) {
            throw entry.error("follow_bone", "needs the model and animation file to be in this pack's namespace");
         }

         if (parseGeo == null) {
            try (InputStreamReader r = new InputStreamReader(Files.newInputStream(resolveAssetPath(parseAssetsRoot, parseModel.getPath())))) {
               parseGeo = GeoModelLoader.load((JsonObject)GSON.fromJson(r, JsonObject.class));
            } catch (Exception e) {
               throw entry.error("follow_bone", "could not read the model: " + e.getMessage());
            }

            try (InputStreamReader r = new InputStreamReader(Files.newInputStream(resolveAssetPath(parseAssetsRoot, parseAnimation.getPath())))) {
               parseClips = AnimationLoader.load((JsonObject)GSON.fromJson(r, JsonObject.class), warning -> {});
            } catch (Exception e) {
               throw entry.error("follow_bone", "could not read the animation file: " + e.getMessage());
            }
         }

         int index = parseGeo.boneIndex(bone);
         if (index < 0) {
            throw entry.error("bone", "names a bone the model doesn't have: \"" + bone + "\"");
         }

         Vector3f cameraPivot = null;
         if (parseCameraBone != null && !parseCameraBone.isBlank()) {
            int camera = parseGeo.boneIndex(parseCameraBone);
            if (camera >= 0) {
               GeoBone c = parseGeo.bone(camera);
               cameraPivot = new Vector3f(c.pivotX / 16.0F, c.pivotY / 16.0F, c.pivotZ / 16.0F);
            }
         }

         return new BoneFollow(parseGeo, parseClips, index, cameraPivot, parseFirstPersonOffset);
      } else {
         throw entry.error("follow_bone", "needs the item to have a model and an animation file");
      }
   }

   private static double[] modelExtents(String bone, PackJson.Element entry) {
      if (parseModel != null && parseAssetsRoot != null) {
         if (!parseModel.getNamespace().equals(parseNamespace)) {
            throw entry.error("size", "is required when the model is in another namespace (" + parseModel + ")");
         }

         Path file = resolveAssetPath(parseAssetsRoot, parseModel.getPath());

         JsonArray bones;
         try (InputStreamReader r = new InputStreamReader(Files.newInputStream(file))) {
            JsonObject root = (JsonObject)GSON.fromJson(r, JsonObject.class);
            bones = root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
         } catch (Exception e) {
            throw entry.error("size", "is required, as the model could not be read: " + e.getMessage());
         }

         Map<String, String> parents = new HashMap<>();

         for (JsonElement b : bones) {
            JsonObject o = b.getAsJsonObject();
            parents.put(o.get("name").getAsString(), o.has("parent") ? o.get("parent").getAsString() : null);
         }

         if (!bone.isEmpty() && !parents.containsKey(bone)) {
            throw entry.error("bone", "names a bone the model doesn't have: \"" + bone + "\"");
         }

         double[] min = new double[]{Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
         double[] max = new double[]{-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};

         for (JsonElement b : bones) {
            JsonObject o = b.getAsJsonObject();
            if (o.has("cubes") && inWeapon(o.get("name").getAsString(), bone, parents)) {
               for (JsonElement c : o.getAsJsonArray("cubes")) {
                  JsonObject cube = c.getAsJsonObject();
                  if (cube.has("origin") && cube.has("size")) {
                     double inflate = cube.has("inflate") ? cube.get("inflate").getAsDouble() : 0.0;

                     for (int axis = 0; axis < 3; axis++) {
                        double origin = cube.getAsJsonArray("origin").get(axis).getAsDouble();
                        double extent = cube.getAsJsonArray("size").get(axis).getAsDouble();
                        min[axis] = Math.min(min[axis], origin - inflate);
                        max[axis] = Math.max(max[axis], origin + extent + inflate);
                     }
                  }
               }
            }
         }

         if (min[0] > max[0]) {
            throw entry.error(bone.isEmpty() ? "size" : "bone", "has no cubes to measure; set size instead");
         }

         double[] sides = new double[]{max[0] - min[0], max[1] - min[1], max[2] - min[2]};
         Arrays.sort(sides);
         return new double[]{sides[2], sides[1], sides[0]};
      } else {
         throw entry.error("size", "is required here, as there is no item model to measure");
      }
   }

   private static boolean inWeapon(String name, String bone, Map<String, String> parents) {
      String at = name;

      while (at != null) {
         if (!bone.isEmpty() && at.equals(bone)) {
            return true;
         }

         if (bone.isEmpty() && NON_WEAPON_BONES.contains(at.toLowerCase(Locale.ROOT))) {
            return false;
         }

         at = parents.get(at);
      }

      return bone.isEmpty();
   }

   private static List<String> animationList(PackJson json, String arrayKey, String singleKey) {
      return json.optStringArray(arrayKey, json.optStringArray(singleKey, List.of()));
   }

   private static String first(List<String> animations) {
      return animations.isEmpty() ? "" : animations.get(0);
   }

   private static List<Integer> detectDurations(Path assetsRoot, ResourceLocation animationFile, String namespace, List<String> animations, int fallback) {
      List<Integer> durations = new ArrayList<>(animations.size());

      for (String anim : animations) {
         durations.add(orDefault(detectAnimationTicks(assetsRoot, animationFile, namespace, anim), fallback));
      }

      return durations;
   }

   private static int primaryDuration(PackJson json, String key, List<Integer> durations, int fallback) {
      if (json.has(key)) {
         int explicit = json.optInt(key, fallback);
         if (!durations.isEmpty()) {
            durations.set(0, explicit);
         }

         return explicit;
      } else {
         return durations.isEmpty() ? fallback : durations.get(0);
      }
   }

   private static void warnStagesNeedCharges(PackJson json, String key, List<String> animations) {
      if (animations.size() > 1) {
         System.err
            .println(
               "[PackEngine] WARNING — "
                  + json.fileName()
                  + ": '"
                  + key
                  + "' lists "
                  + animations.size()
                  + " animations, but the item has no charges to advance through them. Only the first will ever play — set use_mode 'multiple' with a 'uses' count to stage them."
            );
      }
   }

   private static List<AnimationEvent> parseAnimationEvents(PackJson json, String namespace, String... fields) {
      List<PackJson.Element> entries = new ArrayList<>();

      for (String field : fields) {
         entries.addAll(json.optObjectArray(field));
      }

      return parseAnimationEvents(entries, namespace);
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static List<AnimationEvent> parseAnimationEvents(List<PackJson.Element> entries, String namespace) {
      if (entries.isEmpty()) {
         return List.of();
      }

      List<AnimationEvent> effects = new ArrayList<>(entries.size());

      for (PackJson.Element entry : entries) {
         String type = entry.requireString("type").toLowerCase(Locale.ROOT);
         EventTiming timing = parseEventTiming(entry);
         Set<String> animations = Set.copyOf(entry.optStringArray("animations", entry.optStringArray("animation", List.of())));
         EventTarget target = entry.optEnum("target", EventTarget.class, EventTarget.SELF);

         effects.add(
            new AnimationEvent(
               timing,
               switch (type) {
                  case "heal" -> {
                     float amount = entry.optFloat("amount", 0.0F);
                     if (amount <= 0.0F) {
                        throw entry.error("amount", "must be a positive number of half-hearts (2 = one heart)");
                     }

                     yield new HealEvent(amount);
                  }
                  case "effect" -> {
                     ResourceLocation effect = entry.requireResourceLocation("effect");
                     int effectTicks = entry.optInt("duration", 200);
                     if (effectTicks <= 0) {
                        throw entry.error("duration", "must be a positive number of ticks (20 = one second)");
                     }

                     int amplifier = entry.optInt("amplifier", 0);
                     if (amplifier < 0) {
                        throw entry.error("amplifier", "must be 0 or greater (0 = level I)");
                     }

                     boolean visible = entry.optBoolean("visible", true);
                     yield new MobEffectEvent(
                        effect,
                        effectTicks,
                        amplifier,
                        entry.optBoolean("ambient", false),
                        entry.optBoolean("show_particles", visible),
                        entry.optBoolean("show_icon", visible),
                        entry.optEnum("mode", MobEffectEvent.Mode.class, MobEffectEvent.Mode.VANILLA)
                     );
                  }
                  case "remove_effect" -> new RemoveEffectEvent(entry.requireResourceLocation("effect"));
                  case "clear_effects" -> new ClearEffectsEvent(entry.optEnum("category", ClearEffectsEvent.Category.class, ClearEffectsEvent.Category.ALL));
                  case "food" -> {
                     int nutrition = entry.optInt("nutrition", 0);
                     float saturation = entry.optFloat("saturation", 0.0F);
                     if (nutrition < 0) {
                        throw entry.error("nutrition", "must be 0 or greater");
                     }

                     if (saturation < 0.0F) {
                        throw entry.error("saturation", "must be 0 or greater");
                     }

                     yield new FoodEvent(nutrition, saturation);
                  }
                  case "damage" -> {
                     float amount = entry.optFloat("amount", 0.0F);
                     if (amount <= 0.0F) {
                        throw entry.error("amount", "must be positive");
                     }

                     yield new DamageEvent(amount, entry.optEnum("source", DamageEvent.Source.class, DamageEvent.Source.GENERIC));
                  }
                  case "extinguish" -> new ExtinguishEvent();
                  case "hitbox" -> parseHitbox(entry, namespace);
                  case "absorption" -> {
                     float amount = entry.optFloat("amount", 0.0F);
                     if (amount < 0.0F) {
                        throw entry.error("amount", "must be 0 or greater");
                     }

                     yield new AbsorptionEvent(amount, entry.optEnum("mode", AbsorptionEvent.Mode.class, AbsorptionEvent.Mode.ADD));
                  }
                  case "command" -> {
                     int permission = entry.optInt("permission", 2);
                     if (permission < 0 || permission > 4) {
                        throw entry.error("permission", "must be from 0 to 4");
                     }

                     yield new CommandEvent(entry.requireString("command"), permission);
                  }
                  case "sound" -> {
                     String raw = entry.requireString("sound");

                     ResourceLocation sound;
                     try {
                        sound = raw.indexOf(58) >= 0 ? ResourceLocation.parse(raw) : ResourceLocation.fromNamespaceAndPath(namespace, raw);
                     } catch (ResourceLocationException e) {
                        throw entry.error("sound", "is not a valid sound resource location: \"" + raw + "\"");
                     }

                     float volume = entry.optFloat("volume", 1.0F);
                     float pitch = entry.optFloat("pitch", 1.0F);
                     if (volume < 0.0F) {
                        throw entry.error("volume", "must be 0 or greater");
                     }

                     if (pitch <= 0.0F) {
                        throw entry.error("pitch", "must be positive");
                     }

                     yield new PlaySoundEvent(sound, volume, pitch);
                  }
                  default -> {
                     try {
                        yield UseActionRegistry.create(type, entry.rawObject());
                     } catch (Exception e) {
                        throw entry.error("type", "custom action \"" + type + "\" failed to parse: " + e.getMessage());
                     }

                     <unknown> var9;
                     if (var9_1 == null) {
                        String custom = UseActionRegistry.registeredIds().isEmpty()
                           ? ""
                           : "\n    registered addon values: " + String.join(", ", UseActionRegistry.registeredIds());
                        throw entry.error(
                           "type",
                           "has unknown value \""
                              + type
                              + "\"\n    built-in values: heal, effect, remove_effect, clear_effects, food, damage, extinguish, absorption, command, sound, hitbox"
                              + custom
                        );
                     }
                  }
               },
               animations,
               target
            )
         );
      }

      return List.copyOf(effects);
   }

   private static EventTiming parseEventTiming(PackJson.Element entry) {
      if (entry.has("timing")) {
         String mode = entry.requireString("timing").toLowerCase(Locale.ROOT);
         switch (mode) {
            case "end":
               if (!entry.has("tick") && !entry.has("from") && !entry.has("to") && !entry.has("interval")) {
                  return EventTiming.once(-1);
               }

               throw entry.error("timing", "value \"end\" cannot be combined with tick/from/to/interval");
            case "ticks":
            case "tick":
               if (entry.has("tick")) {
                  throw entry.error("tick", "cannot be combined with timing \"ticks\"; use from/to instead");
               }

               return parseTickWindow(entry);
            default:
               throw entry.error("timing", "has unknown value \"" + mode + "\"\n    valid values: end, ticks");
         }
      } else if (!entry.has("from") && !entry.has("to") && !entry.has("interval")) {
         return EventTiming.once(parseTimelineTick(entry, "tick", -1));
      } else if (entry.has("tick")) {
         throw entry.error("tick", "cannot be combined with from/to/interval timing");
      } else {
         return parseTickWindow(entry);
      }
   }

   private static EventTiming parseTickWindow(PackJson.Element entry) {
      int from = parseTimelineTick(entry, "from", 0);
      int to = parseTimelineTick(entry, "to", -1);
      int interval = entry.optInt("interval", 1);
      if (interval <= 0) {
         throw entry.error("interval", "must be positive");
      } else if (to != -1 && from != -1 && to < from) {
         throw entry.error("to", "must be at or after from");
      } else {
         return new EventTiming(from, to, interval);
      }
   }

   private static int parseTimelineTick(PackJson.Element entry, String field, int fallback) {
      if (!entry.has(field)) {
         return fallback;
      } else if (entry.hasStringValue(field, "end")) {
         return -1;
      } else if (!entry.hasNumber(field)) {
         throw entry.error(field, "must be a non-negative whole number or \"end\"");
      } else {
         int value = entry.optInt(field, fallback);
         if (value < 0) {
            throw entry.error(field, "must be 0 or greater");
         } else {
            return value;
         }
      }
   }

   private static int parseTimelineTick(PackJson json, String field, int fallback) {
      if (!json.has(field)) {
         return fallback;
      } else if (json.hasStringValue(field, "end")) {
         return -1;
      } else if (!json.hasNumber(field)) {
         throw json.error(field, "must be a non-negative whole number or \"end\"");
      } else {
         int tick = json.optInt(field, fallback);
         if (tick < 0) {
            throw json.error(field, "must be 0 or greater");
         } else {
            return tick;
         }
      }
   }

   private static int nonNegative(PackJson json, String field, int fallback) {
      int value = json.optInt(field, fallback);
      if (value < 0) {
         throw json.error(field, "must be 0 or greater");
      } else {
         return value;
      }
   }

   private static UseRequirements parseRequirements(PackJson json) {
      JsonObject object = json.optObject("requirements");
      if (object == null) {
         return UseRequirements.NONE;
      } else {
         float minMissingHealth = nestedFloat(json, object, "min_missing_health", 0.0F);
         int minMissingFood = nestedInt(json, object, "min_missing_food", 0);
         if (minMissingHealth < 0.0F) {
            throw json.error("requirements", "'min_missing_health' must be 0 or greater");
         } else if (minMissingFood >= 0 && minMissingFood <= 20) {
            Set<ResourceLocation> required = nestedResourceSet(json, object, "required_effects");
            Set<ResourceLocation> forbidden = nestedResourceSet(json, object, "forbidden_effects");
            Boolean onFire = nestedBoolean(json, object, "on_fire", null);
            String failureMessage = nestedString(json, object, "failure_message", "");
            String failureTranslationKey = nestedString(json, object, "failure_translation_key", "");
            return new UseRequirements(minMissingHealth, minMissingFood, required, forbidden, onFire, failureMessage, failureTranslationKey);
         } else {
            throw json.error("requirements", "'min_missing_food' must be from 0 to 20");
         }
      }
   }

   private static float nestedFloat(PackJson owner, JsonObject object, String key, float fallback) {
      JsonElement value = object.get(key);
      if (value == null || value.isJsonNull()) {
         return fallback;
      } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
         return value.getAsFloat();
      } else {
         throw owner.error("requirements", "'" + key + "' must be a number");
      }
   }

   private static int nestedInt(PackJson owner, JsonObject object, String key, int fallback) {
      JsonElement value = object.get(key);
      if (value == null || value.isJsonNull()) {
         return fallback;
      }

      if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
         try {
            return value.getAsBigDecimal().intValueExact();
         } catch (ArithmeticException | NumberFormatException e) {
            throw owner.error("requirements", "'" + key + "' must be a whole number in the 32-bit integer range");
         }
      } else {
         throw owner.error("requirements", "'" + key + "' must be a whole number");
      }
   }

   private static Boolean nestedBoolean(PackJson owner, JsonObject object, String key, Boolean fallback) {
      JsonElement value = object.get(key);
      if (value == null || value.isJsonNull()) {
         return fallback;
      } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
         return value.getAsBoolean();
      } else {
         throw owner.error("requirements", "'" + key + "' must be true or false");
      }
   }

   private static String nestedString(PackJson owner, JsonObject object, String key, String fallback) {
      JsonElement value = object.get(key);
      if (value == null || value.isJsonNull()) {
         return fallback;
      } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
         return value.getAsString();
      } else {
         throw owner.error("requirements", "'" + key + "' must be a string");
      }
   }

   private static Set<ResourceLocation> nestedResourceSet(PackJson owner, JsonObject object, String key) {
      JsonElement value = object.get(key);
      if (value != null && !value.isJsonNull()) {
         List<String> values = new ArrayList<>();
         if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            values.add(value.getAsString());
         } else {
            if (!value.isJsonArray()) {
               throw owner.error("requirements", "'" + key + "' must be a string or array of strings");
            }

            for (JsonElement element : value.getAsJsonArray()) {
               if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                  throw owner.error("requirements", "'" + key + "' must contain only strings");
               }

               values.add(element.getAsString());
            }
         }

         Set<ResourceLocation> out = new LinkedHashSet<>();

         for (String raw : values) {
            try {
               out.add(ResourceLocation.parse(raw));
            } catch (ResourceLocationException e) {
               throw owner.error("requirements", "'" + key + "' contains invalid resource location \"" + raw + "\"");
            }
         }

         return Set.copyOf(out);
      } else {
         return Set.of();
      }
   }

   private static Map<String, ResourceLocation> parseSounds(PackJson json, String namespace, Set<String> extraAnimationNames) {
      JsonObject sounds = json.optObject("sounds");
      if (sounds == null) {
         return Map.of();
      }

      Map<String, ResourceLocation> out = new LinkedHashMap<>();

      for (Entry<String, JsonElement> entry : sounds.entrySet()) {
         String key = entry.getKey();
         if (!SOUND_FAMILIES.contains(key) && !extraAnimationNames.contains(key)) {
            String valid = String.join(", ", SOUND_FAMILIES);
            if (!extraAnimationNames.isEmpty()) {
               valid = valid + ", " + String.join(", ", extraAnimationNames);
            }

            throw json.error("sounds", "contains unknown animation family '" + key + "' (valid values: " + valid + ")");
         }

         JsonElement value = entry.getValue();
         if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw json.error(key, "(inside 'sounds') must be the name of an .ogg in the pack's sounds/ folder");
         }

         String name = value.getAsString();
         if (!name.isBlank()) {
            try {
               out.put(key, name.indexOf(58) >= 0 ? ResourceLocation.parse(name) : ResourceLocation.fromNamespaceAndPath(namespace, name));
            } catch (ResourceLocationException e) {
               throw json.error(
                  key, "(inside 'sounds') is not a valid sound name: \"" + name + "\"\n    (use a plain .ogg base name like \"item_use\", or namespace:name)"
               );
            }
         }
      }

      return out;
   }

   private static void warnMissingAsset(Path assetsRoot, String namespace, ResourceLocation ref, String label, String fileName) {
      if (ref.getNamespace().equals(namespace)) {
         Path file = resolveAssetPath(assetsRoot, ref.getPath());
         if (!Files.isRegularFile(file)) {
            System.err.println("[PackEngine] WARNING — " + fileName + ": " + label + " file not found for '" + ref + "'");
            System.err.println("    expected at: " + file);
         }
      }
   }

   private static Integer detectAnimationTicks(Path assetsRoot, ResourceLocation animationFile, String namespace, String animationName) {
      if (animationName != null && !animationName.isBlank()) {
         if (!animationFile.getNamespace().equals(namespace)) {
            return null;
         }

         Path file = resolveAssetPath(assetsRoot, animationFile.getPath());
         if (!Files.isRegularFile(file)) {
            return null;
         }

         try (InputStreamReader r = new InputStreamReader(Files.newInputStream(file))) {
            JsonObject root = (JsonObject)GSON.fromJson(r, JsonObject.class);
            JsonObject anims = root.getAsJsonObject("animations");
            if (anims == null) {
               return null;
            }

            for (Entry<String, JsonElement> entry : anims.entrySet()) {
               String key = entry.getKey();
               if (key.equals(animationName) || key.endsWith("." + animationName)) {
                  JsonObject anim = entry.getValue().getAsJsonObject();
                  if (!anim.has("animation_length")) {
                     return null;
                  }

                  double seconds = anim.get("animation_length").getAsDouble();
                  return (int)Math.round(seconds * 20.0);
               }
            }
         } catch (Exception e) {
            System.err.println("[PackEngine] Could not auto-detect animation length from '" + file.getFileName() + "': " + e.getMessage());
         }

         return null;
      } else {
         return null;
      }
   }

   private static Path resolveAssetPath(Path assetsRoot, String resourcePath) {
      Path result = assetsRoot;

      for (String segment : resourcePath.split("/")) {
         if (!segment.isEmpty()) {
            result = result.resolve(segment);
         }
      }

      return result;
   }

   private static int orDefault(Integer value, int fallback) {
      return value != null ? value : fallback;
   }

   private static String prettifyId(String id) {
      String[] words = id.replace('-', '_').split("_");
      StringBuilder sb = new StringBuilder();

      for (String word : words) {
         if (!word.isEmpty()) {
            if (sb.length() > 0) {
               sb.append(' ');
            }

            sb.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
               sb.append(word.substring(1));
            }
         }
      }

      return sb.length() > 0 ? sb.toString() : id;
   }

   private record ParsedAttack(MeleeDefinition melee, List<ExtraAnimation> clips) {
   }
}
