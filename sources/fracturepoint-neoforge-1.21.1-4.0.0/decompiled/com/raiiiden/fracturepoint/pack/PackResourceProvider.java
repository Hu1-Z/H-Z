package com.raiiiden.fracturepoint.pack;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.packengine.pack.resource.PackEngineVirtualPack;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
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
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class PackResourceProvider {
   private PackResourceProvider() {
   }

   public static void addPackFinders(AddPackFindersEvent event) {
      final PackType type = event.getPackType();
      final boolean client = type == PackType.CLIENT_RESOURCES;
      PackLocationInfo location = new PackLocationInfo(
         "fracturepoint:generated_" + (client ? "assets" : "data"), Component.literal("Fracture Point Generated"), PackSource.BUILT_IN, Optional.empty()
      );
      ResourcesSupplier resources = new ResourcesSupplier() {
         public PackResources openPrimary(PackLocationInfo info) {
            return new PackEngineVirtualPack(info, type, client ? PackResourceProvider::clientFiles : PackResourceProvider::dataFiles);
         }

         public PackResources openFull(PackLocationInfo info, Metadata metadata) {
            return this.openPrimary(info);
         }
      };
      Metadata metadata = new Metadata(
         Component.literal("Models, tags and recipes for pack items"), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()
      );
      event.addRepositorySource(consumer -> consumer.accept(new Pack(location, resources, metadata, new PackSelectionConfig(true, Position.TOP, true))));
   }

   private static Map<ResourceLocation, byte[]> clientFiles() {
      Map<ResourceLocation, byte[]> files = new HashMap<>();

      for (GoggleDefinition goggles : PackContent.goggles()) {
         String model = goggles.model() == null
            ? flat(goggles.info().icon() == null ? "fracturepoint:item/goggles" : sprite(goggles.info().icon()))
            : heldAsIcon("fracturepoint:item/gear_display", goggles.info().icon());
         putModel(files, goggles.registryName(), model);
      }

      for (PatchDefinition patch : PackContent.patches()) {
         putModel(files, patch.registryName(), "{\"parent\":\"fracturepoint:item/patch_display\"}");
      }

      for (AccessoryDefinition accessory : PackContent.accessories()) {
         putModel(files, accessory.registryName(), withIcon("fracturepoint:item/gear_display", accessory.info().icon()));
      }

      return files;
   }

   private static Map<ResourceLocation, byte[]> dataFiles() {
      Map<ResourceLocation, TreeSet<String>> tags = new LinkedHashMap<>();
      Map<ResourceLocation, byte[]> files = new HashMap<>();

      for (ArmorDefinition armor : PackContent.armor()) {
         String item = armor.registryName().toString();

         for (String slot : armor.curios()) {
            tag(tags, ResourceLocation.fromNamespaceAndPath("curios", slot), item);
         }

         for (ResourceLocation tag : armor.info().tags()) {
            tag(tags, tag, item);
         }

         if (armor.plates() != null) {
            tag(tags, FracturePoint.id("plate_carriers"), item);
         }

         if (armor.goggles() != null) {
            tag(tags, FracturePoint.id("can_have_goggles"), item);
         }

         recipe(files, armor.info());
      }

      for (GoggleDefinition goggles : PackContent.goggles()) {
         for (ResourceLocation tag : goggles.info().tags()) {
            tag(tags, tag, goggles.registryName().toString());
         }

         tag(tags, FracturePoint.id("goggles"), goggles.registryName().toString());
         recipe(files, goggles.info());
      }

      for (PatchDefinition patch : PackContent.patches()) {
         for (ResourceLocation tag : patch.info().tags()) {
            tag(tags, tag, patch.registryName().toString());
         }

         tag(tags, FracturePoint.id("patches"), patch.registryName().toString());
         recipe(files, patch.info());
      }

      for (AccessoryDefinition accessory : PackContent.accessories()) {
         for (ResourceLocation tag : accessory.info().tags()) {
            tag(tags, tag, accessory.registryName().toString());
         }

         tag(tags, FracturePoint.id("accessories"), accessory.registryName().toString());
         recipe(files, accessory.info());
      }

      tags.forEach((tagx, values) -> {
         JsonObject json = new JsonObject();
         json.addProperty("replace", false);
         JsonArray array = new JsonArray();
         values.forEach(array::add);
         json.add("values", array);
         files.put(ResourceLocation.fromNamespaceAndPath(tagx.getNamespace(), "tags/item/" + tagx.getPath() + ".json"), bytes(json.toString()));
      });
      return files;
   }

   private static void recipe(Map<ResourceLocation, byte[]> files, ItemInfo info) {
      if (info.recipe() != null) {
         JsonObject recipe = info.recipe().deepCopy();
         if (!recipe.has("type")) {
            recipe.addProperty("type", "fracturepoint:ballistics_bench");
         }

         if (!recipe.has("result")) {
            JsonObject result = new JsonObject();
            result.addProperty("id", info.registryName().toString());
            recipe.add("result", result);
         } else if (recipe.get("result") instanceof JsonObject result && result.has("item") && !result.has("id")) {
            result.add("id", result.remove("item"));
         }

         files.put(FracturePoint.id("recipe/pack/" + info.namespace() + "/" + info.id() + ".json"), bytes(recipe.toString()));
      }
   }

   private static void tag(Map<ResourceLocation, TreeSet<String>> tags, ResourceLocation tag, String item) {
      tags.computeIfAbsent(tag, ignored -> new TreeSet<>()).add(item);
   }

   private static void putModel(Map<ResourceLocation, byte[]> files, ResourceLocation item, String json) {
      files.put(ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "models/item/" + item.getPath() + ".json"), bytes(json));
   }

   private static String withIcon(String baseParent, ResourceLocation icon) {
      return icon == null
         ? "{\"parent\":\"" + baseParent + "\"}"
         : "{\"loader\":\"neoforge:separate_transforms\",\"gui_light\":\"front\",\"base\":{\"parent\":\""
            + baseParent
            + "\"},\"perspectives\":{\"gui\":"
            + flat(sprite(icon))
            + "}}";
   }

   private static String heldAsIcon(String baseParent, ResourceLocation icon) {
      if (icon == null) {
         return "{\"parent\":\"" + baseParent + "\"}";
      }

      String sprite = flat(sprite(icon));
      StringBuilder perspectives = new StringBuilder();

      for (String view : new String[]{"gui", "firstperson_righthand", "firstperson_lefthand", "thirdperson_righthand", "thirdperson_lefthand"}) {
         if (perspectives.length() > 0) {
            perspectives.append(',');
         }

         perspectives.append('"').append(view).append("\":").append(sprite);
      }

      return "{\"loader\":\"neoforge:separate_transforms\",\"gui_light\":\"front\",\"base\":{\"parent\":\""
         + baseParent
         + "\"},\"perspectives\":{"
         + perspectives
         + "}}";
   }

   private static String flat(String sprite) {
      return "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + sprite + "\"}}";
   }

   public static String sprite(ResourceLocation icon) {
      String path = icon.getPath();
      if (path.startsWith("textures/")) {
         path = path.substring("textures/".length());
      }

      if (path.endsWith(".png")) {
         path = path.substring(0, path.length() - 4);
      }

      return icon.getNamespace() + ":" + path;
   }

   private static byte[] bytes(String text) {
      return text.getBytes(StandardCharsets.UTF_8);
   }

   public static List<String> describe() {
      return FracturePackLoader.packs()
         .stream()
         .map(
            pack -> pack.namespace()
               + " - "
               + PackContent.armor().stream().filter(armor -> armor.info().namespace().equals(pack.namespace())).count()
               + " armor, "
               + pack.goggles().size()
               + " goggles, "
               + pack.patches().size()
               + " patches, "
               + pack.visions().size()
               + " visions, "
               + pack.tiers().size()
               + " plate tiers"
         )
         .toList();
   }
}
