package com.raiiiden.fracturepoint.pack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.packengine.api.PackEngineArmorApi;
import com.raiiiden.packengine.pack.loader.PackJson;
import com.raiiiden.packengine.pack.loader.PackJson.Element;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

public final class FracturePackLoader {
   public static final String KEY = "fracturepoint";
   private static final Map<String, FracturePack> PACKS = new LinkedHashMap<>();
   private static boolean finished;
   private static final List<String> DEFAULT_BLOCKED = List.of(
      "minecraft:poison", "minecraft:nausea", "minecraft:wither", "minecraft:hunger", "minecraft:blindness", "minecraft:darkness"
   );

   private FracturePackLoader() {
   }

   public static void register() {
      PackEngineArmorApi.registerExtension("fracturepoint", FracturePackLoader::parseGear);
      PackEngineArmorApi.registerPackExtension("fracturepoint", (namespace, block) -> {
         FracturePack pack = pack(namespace);
         pack.tabs.addAll(parseTabs(block, namespace));
      });
      PackEngineArmorApi.registerSection("goggles", (namespace, json, root) -> {
         FracturePack pack = pack(namespace, root);
         add(pack.goggles, parseGoggles(json, context(pack)), goggles -> goggles.info().id(), json, "goggles");
      });
      PackEngineArmorApi.registerSection("visions", (namespace, json, root) -> {
         FracturePack pack = pack(namespace, root);
         add(pack.visions, parseVision(json, namespace), vision -> vision.id().getPath(), json, "vision");
      });
      PackEngineArmorApi.registerSection("patches", (namespace, json, root) -> {
         FracturePack pack = pack(namespace, root);
         add(pack.patches, parsePatch(json, context(pack)), patch -> patch.info().id(), json, "patch");
      });
      PackEngineArmorApi.registerSection("accessories", (namespace, json, root) -> {
         FracturePack pack = pack(namespace, root);
         add(pack.accessories, parseAccessory(json, context(pack)), accessory -> accessory.info().id(), json, "accessory");
      });
      PackEngineArmorApi.registerSection("plate_tiers", (namespace, json, root) -> {
         FracturePack pack = pack(namespace, root);
         add(pack.tiers, parseTier(json, namespace), tier -> tier.id().getPath(), json, "plate tier");
      });
      PackEngineArmorApi.registerSection("plate_materials", (namespace, json, root) -> {
         FracturePack pack = pack(namespace, root);
         add(pack.materials, parseMaterial(json, namespace), material -> material.id().getPath(), json, "plate material");
      });
   }

   public static synchronized Collection<FracturePack> packs() {
      if (!finished) {
         finished = true;

         for (FracturePack pack : PACKS.values()) {
            try {
               discoverLoosePatches(pack);
            } catch (IOException e) {
               FracturePoint.LOGGER.error("Could not list the patch textures of pack '{}': {}", pack.namespace(), e.getMessage());
            }
         }
      }

      return Collections.unmodifiableCollection(PACKS.values());
   }

   public static synchronized List<ResourceLocation> tiersSoFar() {
      return PACKS.values().stream().flatMap(pack -> pack.tiers.stream()).map(PlateTier::id).toList();
   }

   public static synchronized List<ResourceLocation> materialsSoFar() {
      return PACKS.values().stream().flatMap(pack -> pack.materials.stream()).map(PlateMaterial::id).toList();
   }

   private static synchronized FracturePack pack(String namespace) {
      return PACKS.computeIfAbsent(namespace, FracturePack::new);
   }

   private static FracturePack pack(String namespace, Path root) {
      FracturePack pack = pack(namespace);
      if (pack.assetsRoot == null) {
         pack.assetsRoot = root;
      }

      return pack;
   }

   private static <T> void add(List<T> into, T value, Function<T, String> idOf, PackJson json, String label) {
      String id = idOf.apply(value);

      for (T existing : into) {
         if (idOf.apply(existing).equals(id)) {
            throw json.error("id", "is used by another " + label + " in this pack: \"" + id + "\"");
         }
      }

      into.add(value);
   }

   private static FracturePackLoader.Context context(FracturePack pack) {
      return new FracturePackLoader.Context(pack.namespace(), pack.assetsRoot, pack.defaultTab());
   }

   private static List<TabDefinition> parseTabs(Element block, String namespace) {
      List<TabDefinition> tabs = new ArrayList<>();
      Set<String> ids = new HashSet<>();

      for (Element entry : block.optObjectArray("creative_tabs")) {
         String id = entry.requireString("id").toLowerCase(Locale.ROOT);
         if (!ResourceLocation.isValidPath(id)) {
            throw entry.error("id", "is not a valid id: \"" + id + "\"");
         }

         if (!ids.add(id)) {
            throw entry.error("id", "is declared more than once: \"" + id + "\"");
         }

         ResourceLocation icon = entry.has("icon") ? itemReference(entry.requireString("icon"), namespace) : null;
         List<ResourceLocation> extras = new ArrayList<>();

         for (String raw : entry.optStringArray("extra_items", List.of())) {
            extras.add(itemReference(raw, namespace));
         }

         tabs.add(
            new TabDefinition(
               namespace,
               id,
               ResourceLocation.fromNamespaceAndPath(namespace, id),
               entry.optString("title", PackIds.prettify(namespace)),
               entry.optString("translation_key", ""),
               icon,
               List.copyOf(extras)
            )
         );
      }

      return List.copyOf(tabs);
   }

   private static ResourceLocation itemReference(String raw, String namespace) {
      return raw.indexOf(58) >= 0 ? ResourceLocation.parse(raw) : ResourceLocation.fromNamespaceAndPath("fracturepoint", PackIds.registryPath(namespace, raw));
   }

   private static GearSpec parseGear(String namespace, String id, Element block) {
      GearCategory category = (GearCategory)block.optEnum("category", GearCategory.class, GearCategory.CHESTPLATE);
      List<String> curios = new ArrayList<>();

      for (String raw : block.optStringArray("curios", category.curios)) {
         String slotId = raw.toLowerCase(Locale.ROOT);
         if (!slotId.matches("[a-z0-9_\\-.]+")) {
            throw block.error("curios", "contains invalid slot id \"" + raw + "\"");
         }

         curios.add(slotId);
      }

      List<ResourceLocation> tags = new ArrayList<>();

      for (String raw : block.optStringArray("tags", List.of())) {
         String tag = raw.startsWith("#") ? raw.substring(1) : raw;

         try {
            tags.add(ResourceLocation.parse(tag));
         } catch (ResourceLocationException e) {
            throw block.error("tags", "contains invalid tag \"" + raw + "\"");
         }
      }

      JsonElement recipe = block.get("recipe");
      if (recipe != null && !recipe.isJsonObject()) {
         throw block.error("recipe", "must be a recipe object");
      } else {
         return new GearSpec(
            category,
            List.copyOf(curios),
            parseToggle(block.optElement("toggle")),
            parseGoggleMount(block.optElement("goggles")),
            parsePlates(block),
            parseStorage(block.optElement("storage"), category),
            parseOverlay(block.optElement("overlay")),
            parsePatchSlots(block),
            parseRespirator(block.optElement("respirator")),
            parseAccessorySlots(block),
            List.copyOf(tags),
            recipe == null ? null : recipe.getAsJsonObject().deepCopy()
         );
      }
   }

   private static ArmorDefinition.Toggle parseToggle(Element toggle) {
      if (toggle == null) {
         return null;
      }

      int tick = toggle.optInt("toggle_tick", 20);
      if (tick < 0) {
         throw toggle.error("toggle_tick", "must be 0 or greater");
      }

      ResourceLocation hand = toggle.optBoolean("hand_animation", true)
         ? toggle.optResourceLocation("hand_item", ResourceLocation.fromNamespaceAndPath("packengine", "fracturepoint_nvg_hand"))
         : null;
      return new ArmorDefinition.Toggle(
         toggle.optString("open_animation", ""),
         toggle.optString("closed_animation", ""),
         tick,
         toggle.optResourceLocation("open_sound", ResourceLocation.fromNamespaceAndPath("minecraft", "block.iron_trapdoor.open")),
         toggle.optResourceLocation("close_sound", ResourceLocation.fromNamespaceAndPath("minecraft", "block.iron_trapdoor.close")),
         toggle.optBoolean("disables_vision_when_open", true),
         hand,
         toggle.optString("hand_open_animation", "flip_up"),
         toggle.optString("hand_close_animation", "flip_down")
      );
   }

   private static ArmorDefinition.GoggleMount parseGoggleMount(Element goggles) {
      return goggles == null
         ? null
         : new ArmorDefinition.GoggleMount(
            goggles.optString("mount_bone", ""),
            goggles.optFloatArray("offset", 3, new float[3]),
            goggles.optFloatArray("rotation", 3, new float[3]),
            List.copyOf(goggles.optStringArray("show_bones", List.of())),
            List.copyOf(goggles.optStringArray("hide_bones", List.of())),
            goggles.optFloatArray("flip_rotation", 3, null),
            List.copyOf(goggles.optStringArray("accepts", List.of())),
            parseTubeGlow(
               goggles.optElement("tube_glow"),
               goggles.optStringArray("show_bones", List.of()).stream().findFirst().orElse(goggles.optString("mount_bone", ""))
            )
         );
   }

   private static TubeGlow parseTubeGlow(Element glow, String defaultBone) {
      if (glow == null) {
         return null;
      }

      JsonElement raw = glow.get("lenses");
      if (raw != null && raw.isJsonArray() && !raw.getAsJsonArray().isEmpty()) {
         List<float[]> lenses = new ArrayList<>();

         for (JsonElement entry : raw.getAsJsonArray()) {
            if (!entry.isJsonArray() || entry.getAsJsonArray().size() != 3) {
               throw glow.error("lenses", "every entry must be an [x, y, z] array");
            }

            float[] point = new float[3];

            for (int i = 0; i < 3; i++) {
               JsonElement value = entry.getAsJsonArray().get(i);
               if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
                  throw glow.error("lenses", "every entry must be an [x, y, z] array of numbers");
               }

               point[i] = value.getAsFloat();
            }

            lenses.add(point);
         }

         float size = glow.optFloat("size", 1.25F);
         if (!(size <= 0.0F) && !(size > 16.0F)) {
            float intensity = glow.optFloat("intensity", 0.6F);
            if (!(intensity < 0.0F) && !(intensity > 1.0F)) {
               int color = -1;
               if (glow.has("color")) {
                  String hex = glow.requireString("color").trim();
                  if (hex.startsWith("#")) {
                     hex = hex.substring(1);
                  }

                  try {
                     if (hex.length() != 6) {
                        throw new NumberFormatException();
                     }

                     color = Integer.parseInt(hex, 16);
                  } catch (NumberFormatException e) {
                     throw glow.error("color", "must be a hex colour like \"#55FF55\"");
                  }
               }

               return new TubeGlow(glow.optString("bone", defaultBone), List.copyOf(lenses), size, color, intensity);
            } else {
               throw glow.error("intensity", "must be from 0 to 1");
            }
         } else {
            throw glow.error("size", "must be above 0 and at most 16");
         }
      } else {
         throw glow.error("lenses", "must be a list of [x, y, z] lens centres");
      }
   }

   private static ArmorDefinition.Plates parsePlates(Element block) {
      JsonElement raw = block.get("plates");
      if (raw == null) {
         return null;
      }

      if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isBoolean()) {
         return raw.getAsBoolean() ? new ArmorDefinition.Plates(true, true, List.of()) : null;
      }

      Element plates = block.optElement("plates");
      if (plates == null) {
         throw block.error("plates", "must be true, false or an object");
      }

      List<ResourceLocation> tiers = new ArrayList<>();

      for (String tier : plates.optStringArray("tiers", List.of())) {
         tiers.add(PackIds.reference(tier));
      }

      boolean front = plates.optBoolean("front", true);
      boolean back = plates.optBoolean("back", true);
      if (!front && !back) {
         throw plates.error("front", "and 'back' are both false, so no plate could ever fit");
      } else {
         return new ArmorDefinition.Plates(front, back, List.copyOf(tiers));
      }
   }

   private static ArmorDefinition.Storage parseStorage(Element storage, GearCategory category) {
      if (storage == null) {
         return null;
      }

      ArmorDefinition.StorageStyle style = (ArmorDefinition.StorageStyle)storage.optEnum(
         "style",
         ArmorDefinition.StorageStyle.class,
         category == GearCategory.BACKPACK ? ArmorDefinition.StorageStyle.BACKPACK : ArmorDefinition.StorageStyle.POUCH
      );
      JsonElement raw = storage.get("slots");
      int[] slots;
      if (raw == null) {
         slots = style == ArmorDefinition.StorageStyle.BACKPACK ? new int[]{9, 27, 54} : new int[]{4};
      } else if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isNumber()) {
         slots = new int[]{raw.getAsInt()};
      } else {
         if (!raw.isJsonArray() || raw.getAsJsonArray().isEmpty()) {
            throw storage.error("slots", "must be a number or an array of numbers, one per upgrade tier");
         }

         slots = new int[raw.getAsJsonArray().size()];

         for (int i = 0; i < slots.length; i++) {
            slots[i] = raw.getAsJsonArray().get(i).getAsInt();
         }
      }

      for (int i = 0; i < slots.length; i++) {
         if (slots[i] < 1 || slots[i] > 54) {
            throw storage.error("slots", "every entry must be from 1 to 54");
         }

         if (i > 0 && slots[i] < slots[i - 1]) {
            throw storage.error("slots", "tiers may not shrink");
         }
      }

      int maxStack = storage.optInt("max_stack", style == ArmorDefinition.StorageStyle.POUCH ? 100 : 64);
      if (maxStack >= 1 && maxStack <= 127) {
         return new ArmorDefinition.Storage(style, slots, maxStack, storage.optBoolean("ammo_source", style == ArmorDefinition.StorageStyle.POUCH));
      } else {
         throw storage.error("max_stack", "must be from 1 to 127");
      }
   }

   private static ArmorDefinition.Overlay parseOverlay(Element overlay) {
      if (overlay == null) {
         return null;
      }

      float opacity = overlay.optFloat("opacity", 1.0F);
      if (!(opacity < 0.0F) && !(opacity > 1.0F)) {
         float tintStrength = overlay.optFloat("tint_strength", overlay.has("tint") ? 0.25F : 0.0F);
         if (!(tintStrength < 0.0F) && !(tintStrength > 1.0F)) {
            int tint = 16777215;
            if (overlay.has("tint")) {
               String raw = overlay.requireString("tint").trim();
               String hex = raw.startsWith("#") ? raw.substring(1) : raw;

               try {
                  if (hex.length() != 6) {
                     throw new NumberFormatException();
                  }

                  tint = Integer.parseInt(hex, 16);
               } catch (NumberFormatException e) {
                  throw overlay.error("tint", "must be a hex colour like \"#C8DCC8\"");
               }
            }

            boolean glass = overlay.optBoolean("glass", false);
            ResourceLocation texture = !overlay.has("texture") && glass ? null : overlay.requireResourceLocation("texture");
            return new ArmorDefinition.Overlay(texture, overlay.optBoolean("hide_when_open", true), opacity, glass, tint, tintStrength);
         } else {
            throw overlay.error("tint_strength", "must be from 0 to 1");
         }
      } else {
         throw overlay.error("opacity", "must be from 0 to 1");
      }
   }

   private static ArmorDefinition.Respirator parseRespirator(Element respirator) {
      if (respirator == null) {
         return null;
      }

      List<ResourceLocation> effects = new ArrayList<>();

      for (String raw : respirator.optStringArray("blocks_effects", DEFAULT_BLOCKED)) {
         ResourceLocation id = ResourceLocation.tryParse(raw.trim());
         if (id == null) {
            throw respirator.error("blocks_effects", "contains invalid effect id \"" + raw + "\"");
         }

         effects.add(id);
      }

      int capacity = respirator.optInt("capacity", -1);
      if (capacity != 0 && capacity >= -1) {
         return new ArmorDefinition.Respirator(List.copyOf(effects), List.copyOf(respirator.optStringArray("filter_bones", List.of())), capacity);
      } else {
         throw respirator.error("capacity", "must be 1 or greater (or left out for the config value)");
      }
   }

   private static List<ArmorDefinition.AccessorySlot> parseAccessorySlots(Element block) {
      List<ArmorDefinition.AccessorySlot> slots = new ArrayList<>();
      Set<String> ids = new HashSet<>();

      for (Element entry : block.optObjectArray("accessories")) {
         String id = entry.requireString("id").toLowerCase(Locale.ROOT);
         if (!ids.add(id)) {
            throw entry.error("id", "is declared more than once: \"" + id + "\"");
         }

         Element accepts = entry.optElement("accepts");
         if (accepts != null && !accepts.keys().isEmpty()) {
            Map<String, List<String>> kinds = new LinkedHashMap<>();

            for (String kind : accepts.keys()) {
               kinds.put(kind.toLowerCase(Locale.ROOT), List.copyOf(accepts.optStringArray(kind, List.of())));
            }

            String mount = entry.optString("mount_bone", "");
            if (mount.isBlank() && kinds.values().stream().anyMatch(List::isEmpty)) {
               throw entry.error("mount_bone", "is required when a kind has no bones of its own to show");
            }

            String requires = entry.optString("requires", "").toLowerCase(Locale.ROOT);
            if (requires.isEmpty() || !requires.equals(id) && ids.contains(requires)) {
               slots.add(new ArmorDefinition.AccessorySlot(id, mount, Collections.unmodifiableMap(kinds), requires));
               continue;
            }

            throw entry.error("requires", "must name a fitting slot declared before this one");
         }

         throw entry.error("accepts", "must name at least one accessory kind");
      }

      return List.copyOf(slots);
   }

   private static List<ArmorDefinition.PatchSlot> parsePatchSlots(Element block) {
      List<ArmorDefinition.PatchSlot> slots = new ArrayList<>();
      Set<String> ids = new HashSet<>();

      for (Element entry : block.optObjectArray("patch_slots")) {
         String id = entry.requireString("id").toLowerCase(Locale.ROOT);
         if (!ids.add(id)) {
            throw entry.error("id", "is declared more than once: \"" + id + "\"");
         }

         float[] size = entry.optFloatArray("size", 2, new float[]{4.0F, 4.0F});
         if (size[0] <= 0.0F || size[1] <= 0.0F) {
            throw entry.error("size", "must be positive");
         }

         slots.add(
            new ArmorDefinition.PatchSlot(
               id,
               entry.requireString("bone"),
               entry.optFloatArray("offset", 3, new float[3]),
               entry.optFloatArray("rotation", 3, new float[3]),
               size[0],
               size[1]
            )
         );
      }

      return List.copyOf(slots);
   }

   private static ItemInfo parseInfo(PackJson json, FracturePackLoader.Context context) {
      String id = json.requireString("id");
      if (ResourceLocation.isValidPath(id) && !id.contains("/")) {
         int stackSize = json.optInt("stack_size", 1);
         if (stackSize >= 1 && stackSize <= 64) {
            List<ResourceLocation> tags = new ArrayList<>();

            for (String raw : json.optStringArray("tags", List.of())) {
               String tag = raw.startsWith("#") ? raw.substring(1) : raw;

               try {
                  tags.add(ResourceLocation.parse(tag));
               } catch (ResourceLocationException e) {
                  throw json.error("tags", "contains invalid tag \"" + raw + "\"");
               }
            }

            JsonObject recipe = json.optObject("recipe");
            return new ItemInfo(
               context.namespace(),
               id,
               ResourceLocation.fromNamespaceAndPath("fracturepoint", PackIds.registryPath(context.namespace(), id)),
               json.optString("display_name", PackIds.prettify(id)),
               json.optString("translation_key", ""),
               List.copyOf(json.optStringArray("lore", List.of())),
               List.copyOf(json.optStringArray("lore_translation_keys", List.of())),
               json.optResourceLocation("icon", null),
               json.optString("creative_tab", context.defaultTab()).toLowerCase(Locale.ROOT),
               stackSize,
               recipe == null ? null : recipe.deepCopy(),
               List.copyOf(tags)
            );
         } else {
            throw json.error("stack_size", "must be from 1 to 64");
         }
      } else {
         throw json.error("id", "may only contain lowercase letters, digits, '_', '-' and '.': \"" + id + "\"");
      }
   }

   private static GoggleDefinition parseGoggles(PackJson json, FracturePackLoader.Context context) {
      ItemInfo info = parseInfo(json, context);
      ResourceLocation model = json.optResourceLocation("model", null);
      ResourceLocation texture = json.optResourceLocation("texture", null);
      if (model != null && texture == null) {
         throw json.error("texture", "is required when a model is given");
      }

      if (model != null) {
         warnMissing(context, model, "model", json.fileName());
      }

      if (texture != null) {
         warnMissing(context, texture, "texture", json.fileName());
      }

      int drain = json.optInt("battery_drain", 2);
      if (drain < 0) {
         throw json.error("battery_drain", "must be 0 or greater");
      } else {
         return new GoggleDefinition(
            info,
            PackIds.reference(json.requireString("vision"), context.namespace()),
            model,
            texture,
            json.optString("mount_bone", ""),
            drain,
            json.optBoolean("requires_battery", true),
            json.optBoolean("prefer_builtin", true),
            parseTubeGlow(json.optElement("tube_glow"), json.optString("mount_bone", "")),
            parseLowered(json.optElement("lowered")),
            json.optResourceLocation("hand_item", null),
            parseWornRig(json.optElement("worn_rig"))
         );
      }
   }

   private static GoggleDefinition.WornRig parseWornRig(Element rig) {
      if (rig == null) {
         return null;
      } else {
         float scale = rig.optFloat("scale", 0.6666667F);
         if (scale <= 0.0F) {
            throw rig.error("scale", "must be greater than 0");
         } else {
            return new GoggleDefinition.WornRig(
               rig.optFloatArray("eye", 3, new float[]{0.0F, 27.25F, -2.9F}), scale, parseTubeGlow(rig.optElement("tube_glow"), "")
            );
         }
      }
   }

   private static GoggleDefinition.Lowered parseLowered(Element lowered) {
      if (lowered == null) {
         return null;
      } else {
         float seconds = lowered.optFloat("seconds", 0.35F);
         if (seconds <= 0.0F) {
            throw lowered.error("seconds", "must be greater than 0");
         } else {
            return new GoggleDefinition.Lowered(
               lowered.optFloatArray("pivot", 3, new float[3]),
               lowered.optFloatArray("rotation", 3, new float[3]),
               lowered.optFloatArray("offset", 3, new float[3]),
               lowered.optFloatArray("arc", 3, new float[3]),
               seconds
            );
         }
      }
   }

   private static AccessoryDefinition parseAccessory(PackJson json, FracturePackLoader.Context context) {
      ItemInfo info = parseInfo(json, context);
      String kind = json.requireString("kind").toLowerCase(Locale.ROOT);
      ResourceLocation model = json.requireResourceLocation("model");
      ResourceLocation texture = json.requireResourceLocation("texture");
      warnMissing(context, model, "model", json.fileName());
      warnMissing(context, texture, "texture", json.fileName());
      String tiltBone = "";
      float tiltLimit = 0.0F;
      Element tilt = json.optElement("tilt");
      if (tilt != null) {
         tiltBone = tilt.optString("bone", "");
         tiltLimit = tiltBone.isBlank() ? 0.0F : Math.max(0.0F, Math.min(90.0F, tilt.optFloat("limit", 15.0F)));
      }

      AccessoryDefinition.Lamp lamp = null;
      Element beam = json.optElement("beam");
      if (beam != null) {
         lamp = new AccessoryDefinition.Lamp(
            beam.optString("bone", ""), beam.optFloatArray("at", 3, new float[3]), beam.optFloatArray("dir", 3, new float[]{0.0F, 0.0F, -1.0F})
         );
      }

      return new AccessoryDefinition(
         info, kind, model, texture, json.optString("mount_bone", ""), json.optFloatArray("item_offset", 3, new float[3]), tiltBone, tiltLimit, lamp
      );
   }

   private static VisionDefinition parseVision(PackJson json, String namespace) {
      String id = json.requireString("id");
      if (!ResourceLocation.isValidPath(id)) {
         throw json.error("id", "is not a valid id: \"" + id + "\"");
      }

      VisionDefinition.Kind kind = (VisionDefinition.Kind)json.optEnum("type", VisionDefinition.Kind.class, VisionDefinition.Kind.NIGHT_VISION);
      Map<String, float[]> uniforms = new LinkedHashMap<>();
      JsonObject uniformObject = json.optObject("uniforms");
      if (uniformObject != null) {
         for (Entry<String, JsonElement> entry : uniformObject.entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
               uniforms.put(entry.getKey(), new float[]{value.getAsFloat()});
            } else {
               if (!value.isJsonArray() || value.getAsJsonArray().size() < 1 || value.getAsJsonArray().size() > 4) {
                  throw json.error("uniforms", "value of '" + entry.getKey() + "' must be a number or an array of 1 to 4 numbers");
               }

               float[] values = new float[value.getAsJsonArray().size()];

               for (int i = 0; i < values.length; i++) {
                  values[i] = value.getAsJsonArray().get(i).getAsFloat();
               }

               uniforms.put(entry.getKey(), values);
            }
         }
      }
      VisionDefinition.EntityRendering defaultEntities = switch (kind) {
         case THERMAL -> VisionDefinition.EntityRendering.THERMAL;
         case DIGITAL -> VisionDefinition.EntityRendering.FULLBRIGHT;
         default -> VisionDefinition.EntityRendering.NONE;
      };
      boolean amplifies = kind == VisionDefinition.Kind.NIGHT_VISION || kind == VisionDefinition.Kind.DIGITAL;
      return new VisionDefinition(
         ResourceLocation.fromNamespaceAndPath(namespace, id),
         json.optString("display_name", PackIds.prettify(id)),
         json.optString("translation_key", ""),
         kind,
         json.requireResourceLocation("post_effect"),
         Map.copyOf(uniforms),
         json.optBoolean("amplify_light", amplifies),
         (VisionDefinition.EntityRendering)json.optEnum("entity_rendering", VisionDefinition.EntityRendering.class, defaultEntities),
         parseColor(json, "color", 5635925),
         json.optResourceLocation("toggle_sound", FracturePoint.id("item.armor.warborn_nvg_toggle"))
      );
   }

   private static PatchDefinition parsePatch(PackJson json, FracturePackLoader.Context context) {
      ItemInfo info = parseInfo(json, context);
      boolean custom = json.optBoolean("custom", false);
      ResourceLocation texture = custom
         ? json.optResourceLocation("texture", null)
         : json.optResourceLocation("texture", ResourceLocation.fromNamespaceAndPath(context.namespace(), "textures/patch/" + info.id() + ".png"));
      if (texture != null) {
         warnMissing(context, texture, "texture", json.fileName());
      }

      return new PatchDefinition(info, texture, json.optBoolean("glow", false), json.optBoolean("infrared", false), custom);
   }

   private static void discoverLoosePatches(FracturePack pack) throws IOException {
      if (pack.assetsRoot != null) {
         Path folder = PackIds.resolve(pack.assetsRoot, "textures/patch");
         if (Files.isDirectory(folder)) {
            Set<ResourceLocation> claimed = new HashSet<>();
            Set<String> ids = new HashSet<>();

            for (PatchDefinition patch : pack.patches) {
               if (patch.texture() != null) {
                  claimed.add(patch.texture());
               }

               ids.add(patch.info().id());
            }

            try (Stream<Path> files = Files.list(folder)) {
               for (Path png : files.filter(p -> p.getFileName().toString().endsWith(".png")).sorted().toList()) {
                  String fileName = png.getFileName().toString();
                  String id = fileName.substring(0, fileName.length() - 4).toLowerCase(Locale.ROOT);
                  ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(pack.namespace(), "textures/patch/" + fileName);
                  if (!claimed.contains(texture) && !ids.contains(id)) {
                     if (!ResourceLocation.isValidPath(id)) {
                        FracturePoint.LOGGER
                           .warn("Patch texture '{}' in pack '{}' skipped: rename it to lowercase letters, digits and '_'", fileName, pack.namespace());
                     } else {
                        ItemInfo info = new ItemInfo(
                           pack.namespace(),
                           id,
                           ResourceLocation.fromNamespaceAndPath("fracturepoint", PackIds.registryPath(pack.namespace(), id)),
                           PackIds.prettify(id) + " Patch",
                           "",
                           List.of(),
                           List.of(),
                           null,
                           pack.defaultTab(),
                           16,
                           null,
                           List.of()
                        );
                        pack.patches.add(new PatchDefinition(info, texture, false, false, false));
                     }
                  }
               }
            }
         }
      }
   }

   private static PlateTier parseTier(PackJson json, String namespace) {
      String id = json.requireString("id");
      float lower = json.optFloat("lower_threshold", 7.0F);
      float upper = json.optFloat("upper_threshold", 10.0F);
      if (upper < lower) {
         throw json.error("upper_threshold", "must be at or above lower_threshold");
      }

      float full = fraction(json, "full_protection", 0.9F);
      float partial = fraction(json, "partial_protection", 0.6F);
      float minimal = fraction(json, "minimal_protection", 0.3F);
      return new PlateTier(
         ResourceLocation.fromNamespaceAndPath(namespace, id),
         json.optString("display_name", PackIds.prettify(id)),
         json.optString("translation_key", ""),
         parseColor(json, "color", 16777215),
         lower,
         upper,
         full,
         partial,
         minimal
      );
   }

   private static PlateMaterial parseMaterial(PackJson json, String namespace) {
      String id = json.requireString("id");
      float durability = json.optFloat("durability", 60.0F);
      if (durability <= 0.0F) {
         throw json.error("durability", "must be positive");
      } else {
         float wear = json.optFloat("wear", 1.0F);
         if (wear < 0.0F) {
            throw json.error("wear", "must be 0 or greater");
         } else {
            float weight = json.optFloat("weight", 0.0F);
            if (weight < 0.0F) {
               throw json.error("weight", "must be 0 or greater");
            } else {
               float speed = json.optFloat("speed_modifier", Float.NaN);
               if (Float.isNaN(speed) || !(speed <= -1.0F) && !(speed > 1.0F)) {
                  return new PlateMaterial(
                     ResourceLocation.fromNamespaceAndPath(namespace, id),
                     json.optString("display_name", PackIds.prettify(id)),
                     json.optString("translation_key", ""),
                     parseColor(json, "color", 11184810),
                     durability,
                     weight,
                     speed,
                     wear
                  );
               } else {
                  throw json.error("speed_modifier", "must be above -1 and at most 1");
               }
            }
         }
      }
   }

   private static float fraction(PackJson json, String key, float fallback) {
      float value = json.optFloat(key, fallback);
      if (!(value < 0.0F) && !(value > 1.0F)) {
         return value;
      } else {
         throw json.error(key, "must be from 0 to 1");
      }
   }

   private static int parseColor(PackJson json, String key, int fallback) {
      if (!json.has(key)) {
         return fallback;
      }

      String raw = json.requireString(key).trim();
      ChatFormatting named = ChatFormatting.getByName(raw.toLowerCase(Locale.ROOT));
      if (named != null && named.getColor() != null) {
         return named.getColor();
      }

      String hex = raw.startsWith("#") ? raw.substring(1) : raw;

      try {
         if (hex.length() != 6) {
            throw new NumberFormatException();
         } else {
            return Integer.parseInt(hex, 16);
         }
      } catch (NumberFormatException e) {
         throw json.error(key, "must be a hex colour like \"#55FF55\" or a colour name like \"green\"");
      }
   }

   private static void warnMissing(FracturePackLoader.Context context, ResourceLocation reference, String label, String fileName) {
      if (context.assets() != null && reference.getNamespace().equals(context.namespace())) {
         Path file = PackIds.resolve(context.assets(), reference.getPath());
         if (!Files.isRegularFile(file)) {
            FracturePoint.LOGGER.warn("{}: {} file not found for '{}'\n    expected at: {}", fileName, label, reference, file);
         }
      }
   }

   private record Context(String namespace, Path assets, String defaultTab) {
   }
}
