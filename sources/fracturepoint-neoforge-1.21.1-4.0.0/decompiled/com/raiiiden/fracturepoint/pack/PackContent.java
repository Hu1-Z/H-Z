package com.raiiiden.fracturepoint.pack;

import com.raiiiden.packengine.PackEngine;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.init.PackEngineItems;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PackContent {
   private static Map<ResourceLocation, ArmorDefinition> armor;
   private static Map<ResourceLocation, GoggleDefinition> goggles;
   private static Map<ResourceLocation, PatchDefinition> patches;
   private static Map<ResourceLocation, AccessoryDefinition> accessories;
   private static Map<ResourceLocation, VisionDefinition> visions;
   private static Map<ResourceLocation, PlateTier> tiers;
   private static Map<ResourceLocation, PlateMaterial> materials;

   private PackContent() {
   }

   private static synchronized void index() {
      if (armor == null) {
         Map<ResourceLocation, ArmorDefinition> armorMap = new LinkedHashMap<>();
         Map<ResourceLocation, GoggleDefinition> goggleMap = new LinkedHashMap<>();
         Map<ResourceLocation, PatchDefinition> patchMap = new LinkedHashMap<>();
         Map<ResourceLocation, AccessoryDefinition> accessoryMap = new LinkedHashMap<>();
         Map<ResourceLocation, VisionDefinition> visionMap = new LinkedHashMap<>();
         Map<ResourceLocation, PlateTier> tierMap = new LinkedHashMap<>();
         Map<ResourceLocation, PlateMaterial> materialMap = new LinkedHashMap<>();
         PackEngine.ensurePacksLoaded();

         for (PackEngineArmorItem item : PackEngineItems.getArmorItems()) {
            ArmorDefinition gear = Gear.of(item);
            if (gear != null) {
               armorMap.put(gear.registryName(), gear);
            }
         }

         for (FracturePack pack : FracturePackLoader.packs()) {
            pack.goggles().forEach(definition -> goggleMap.put(definition.info().registryName(), definition));
            pack.patches().forEach(definition -> patchMap.put(definition.info().registryName(), definition));
            pack.accessories().forEach(definition -> accessoryMap.put(definition.info().registryName(), definition));
            pack.visions().forEach(definition -> visionMap.put(definition.id(), definition));
            pack.tiers().forEach(tier -> tierMap.put(tier.id(), tier));
            pack.materials().forEach(material -> materialMap.put(material.id(), material));
         }

         goggles = goggleMap;
         patches = patchMap;
         accessories = accessoryMap;
         visions = visionMap;
         tiers = tierMap;
         materials = materialMap;
         armor = armorMap;
      }
   }

   public static Collection<ArmorDefinition> armor() {
      index();
      return armor.values();
   }

   public static Collection<GoggleDefinition> goggles() {
      index();
      return goggles.values();
   }

   public static Collection<PatchDefinition> patches() {
      index();
      return patches.values();
   }

   public static Collection<AccessoryDefinition> accessories() {
      index();
      return accessories.values();
   }

   public static Collection<PlateTier> tiers() {
      index();
      return tiers.values();
   }

   public static Collection<PlateMaterial> materials() {
      index();
      return materials.values();
   }

   public static VisionDefinition vision(ResourceLocation id) {
      index();
      return id == null ? null : visions.get(id);
   }

   public static PlateTier tier(ResourceLocation id) {
      index();
      return tiers.get(id);
   }

   public static PlateMaterial material(ResourceLocation id) {
      index();
      return materials.get(id);
   }

   public static GoggleDefinition goggles(ResourceLocation registryName) {
      index();
      return goggles.get(registryName);
   }

   public static GoggleDefinition goggles(ItemStack stack) {
      return stack.isEmpty() ? null : goggles(BuiltInRegistries.ITEM.getKey(stack.getItem()));
   }

   public static ArmorDefinition armor(Item item) {
      return Gear.of(item);
   }

   public static PatchDefinition patch(Item item) {
      index();
      return patches.get(BuiltInRegistries.ITEM.getKey(item));
   }
}
