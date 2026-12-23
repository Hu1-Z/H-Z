package com.raiiiden.packengine;

import com.raiiiden.packengine.common.init.PackEngineItems;
import com.raiiiden.packengine.compat.legendarysurvivaloverhaul.LegendarySurvivalOverhaulCompat;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.pack.loader.PackEnginePackLoader;
import com.raiiiden.packengine.pack.resource.PackEngineExternalResourcePack;
import com.raiiiden.packengine.pack.resource.PackEngineVirtualPack;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.minecraft.world.flag.FeatureFlagSet;

public final class PackEngine {
   public static final String MODID = "packengine";
   public static final String ICON_MODEL_SUFFIX = "_icon";
   public static final String HELD_MODEL_SUFFIX = "_held";
   public static final String ARMOR_DISPLAY_MODEL = "packengine:item/armor_display";
   private static boolean packsLoaded = false;

   private PackEngine() {
   }

   public static void init() {
      LegendarySurvivalOverhaulCompat.registerActions();
   }

   public static synchronized void ensurePacksLoaded() {
      if (!packsLoaded) {
         packsLoaded = true;
         PackEnginePackLoader.load();
         PackEngineItems.createPackItems();
      }
   }

   public static List<Pack> clientPacks(PackEngine.IconModels icons) {
      ensurePacksLoaded();
      List<Pack> packs = new ArrayList<>(2);
      packs.add(
         clientPack(
            "packengine:builtin_models",
            "PackEngine Model Stubs",
            "PackEngine model stubs",
            location -> new PackEngineVirtualPack(location, PackType.CLIENT_RESOURCES, () -> itemModelStubs(icons))
         )
      );
      Map<String, Path> roots = PackEnginePackLoader.getExternalRoots();
      if (!roots.isEmpty()) {
         packs.add(
            clientPack(
               "packengine:external_packs", "PackEngine Packs", "PackEngine external packs", location -> new PackEngineExternalResourcePack(location, roots)
            )
         );
      }

      return packs;
   }

   public static List<Pack> dataPacks() {
      ensurePacksLoaded();
      Map<String, Path> roots = PackEnginePackLoader.getExternalRoots();
      return roots.isEmpty()
         ? List.of()
         : List.of(
            clientPack(
               "packengine:external_data",
               "PackEngine Packs",
               "PackEngine external packs",
               location -> new PackEngineExternalResourcePack(location, roots, PackType.SERVER_DATA)
            )
         );
   }

   private static Pack clientPack(String id, String title, String description, final Function<PackLocationInfo, PackResources> open) {
      PackLocationInfo location = new PackLocationInfo(id, Component.literal(title), PackSource.DEFAULT, Optional.empty());
      ResourcesSupplier resources = new ResourcesSupplier() {
         public PackResources openPrimary(PackLocationInfo info) {
            return open.apply(info);
         }

         public PackResources openFull(PackLocationInfo info, Metadata metadata) {
            return open.apply(info);
         }
      };
      Metadata metadata = new Metadata(Component.literal(description), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of());
      return new Pack(location, resources, metadata, new PackSelectionConfig(true, Position.TOP, true));
   }

   public static List<ResourceLocation> iconModelIds() {
      List<ResourceLocation> ids = new ArrayList<>();

      for (ResourceLocation id : PackEngineItems.getPackItemIds()) {
         ItemDefinition definition = PackEngineItems.definitionFor(id);
         if (definition != null && definition.icon() != null) {
            ids.add(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "item/" + id.getPath() + "_icon"));
         }
      }

      for (ResourceLocation id : PackEngineItems.getArmorIds()) {
         ArmorDefinition definition = PackEngineItems.armorDefinitionFor(id);
         if (definition != null && definition.icon() != null) {
            ids.add(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "item/" + id.getPath() + "_icon"));
         }
      }

      return ids;
   }

   public static List<ResourceLocation> heldModelIds() {
      List<ResourceLocation> ids = new ArrayList<>();

      for (ResourceLocation id : PackEngineItems.getPackItemIds()) {
         ItemDefinition definition = PackEngineItems.definitionFor(id);
         if (definition != null && definition.heldIcon() != null) {
            ids.add(heldModelId(id));
         }
      }

      return ids;
   }

   public static ResourceLocation heldModelId(ResourceLocation item) {
      return ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + item.getPath() + "_held");
   }

   private static Map<ResourceLocation, byte[]> itemModelStubs(PackEngine.IconModels icons) {
      Map<ResourceLocation, byte[]> stubs = new HashMap<>();

      for (ResourceLocation id : PackEngineItems.getPackItemIds()) {
         ItemDefinition definition = PackEngineItems.definitionFor(id);
         ResourceLocation icon = definition == null ? null : definition.icon();
         ResourceLocation held = definition == null ? null : definition.heldIcon();
         String base = "{\"parent\":\"builtin/entity\"}";
         String json = base;
         if (icons == PackEngine.IconModels.SEPARATE_TRANSFORMS) {
            if (icon != null || held != null) {
               json = separateTransforms(base, icon, held);
            }
         } else {
            if (icon != null) {
               put(stubs, id.getNamespace(), id.getPath() + "_icon", flatIconModel(icon));
            }

            if (held != null) {
               put(stubs, id.getNamespace(), id.getPath() + "_held", flatHeldModel(held));
            }
         }

         put(stubs, id.getNamespace(), id.getPath(), json);
      }

      String armorBase = "{\"parent\":\"packengine:item/armor_display\"}";

      for (ResourceLocation id : PackEngineItems.getArmorIds()) {
         ArmorDefinition definition = PackEngineItems.armorDefinitionFor(id);
         ResourceLocation icon = definition == null ? null : definition.icon();
         String json;
         if (icon == null) {
            json = armorBase;
         } else if (icons == PackEngine.IconModels.SEPARATE_TRANSFORMS) {
            json = iconModel(icon, armorBase);
         } else {
            json = armorBase;
            put(stubs, id.getNamespace(), id.getPath() + "_icon", flatIconModel(icon));
         }

         put(stubs, id.getNamespace(), id.getPath(), json);
      }

      return stubs;
   }

   private static void put(Map<ResourceLocation, byte[]> stubs, String namespace, String item, String json) {
      stubs.put(ResourceLocation.fromNamespaceAndPath(namespace, "models/item/" + item + ".json"), json.getBytes(StandardCharsets.UTF_8));
   }

   private static String sprite(ResourceLocation icon) {
      String path = icon.getPath();
      if (path.startsWith("textures/")) {
         path = path.substring("textures/".length());
      }

      if (path.endsWith(".png")) {
         path = path.substring(0, path.length() - ".png".length());
      }

      return icon.getNamespace() + ":" + path;
   }

   public static String iconModel(ResourceLocation icon) {
      return iconModel(icon, "{\"parent\":\"builtin/entity\"}");
   }

   public static String iconModel(ResourceLocation icon, String base) {
      return "{\"loader\":\"neoforge:separate_transforms\",\"gui_light\":\"front\",\"base\":"
         + base
         + ",\"perspectives\":{\"gui\":"
         + flatIconModel(icon)
         + "}}";
   }

   public static String separateTransforms(String base, ResourceLocation icon, ResourceLocation held) {
      StringBuilder perspectives = new StringBuilder();
      if (icon != null) {
         perspectives.append("\"gui\":").append(flatIconModel(icon));
      }

      if (held != null) {
         String flat = flatHeldModel(held);

         for (String context : new String[]{"thirdperson_righthand", "thirdperson_lefthand", "ground"}) {
            if (perspectives.length() > 0) {
               perspectives.append(',');
            }

            perspectives.append('"').append(context).append("\":").append(flat);
         }
      }

      return "{\"loader\":\"neoforge:separate_transforms\""
         + (icon != null ? ",\"gui_light\":\"front\"" : "")
         + ",\"base\":"
         + base
         + ",\"perspectives\":{"
         + perspectives
         + "}}";
   }

   public static String flatHeldModel(ResourceLocation sprite) {
      return "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + sprite(sprite) + "\"}}";
   }

   public static String flatIconModel(ResourceLocation icon) {
      return "{\"parent\":\"minecraft:item/generated\",\"gui_light\":\"front\",\"textures\":{\"layer0\":\"" + sprite(icon) + "\"}}";
   }

   public enum IconModels {
      SEPARATE_TRANSFORMS,
      SEPARATE_MODEL;
   }
}
