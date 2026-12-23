package com.moulberry.axiom.datagen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_2202;
import net.minecraft.class_2231;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2323;
import net.minecraft.class_2362;
import net.minecraft.class_2366;
import net.minecraft.class_2397;
import net.minecraft.class_2473;
import net.minecraft.class_2482;
import net.minecraft.class_2510;
import net.minecraft.class_2533;
import net.minecraft.class_2544;
import net.minecraft.class_2960;
import net.minecraft.class_3713;
import net.minecraft.class_3718;
import net.minecraft.class_4719;
import net.minecraft.class_4771;
import net.minecraft.class_4774;
import net.minecraft.class_4849;
import net.minecraft.class_5321;
import net.minecraft.class_6862;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_8177;
import net.minecraft.class_7225.class_7874;

public class MaterialBlockTagGenerator {
   public static final Map<class_2248, String> blockToMaterialMap = new LinkedHashMap<>();
   public static final Map<class_8177, String> setTypeToMaterialMap = Map.ofEntries(
      Map.entry(class_8177.field_42819, "iron"),
      Map.entry(class_8177.field_47100, "copper"),
      Map.entry(class_8177.field_42820, "gold"),
      Map.entry(class_8177.field_42821, "stone"),
      Map.entry(class_8177.field_42822, "blackstone"),
      Map.entry(class_8177.field_42823, "oak"),
      Map.entry(class_8177.field_42824, "spruce"),
      Map.entry(class_8177.field_42825, "birch"),
      Map.entry(class_8177.field_42826, "acacia"),
      Map.entry(class_8177.field_42827, "cherry"),
      Map.entry(class_8177.field_42828, "jungle"),
      Map.entry(class_8177.field_42829, "dark_oak"),
      Map.entry(class_8177.field_42830, "crimson"),
      Map.entry(class_8177.field_42831, "warped"),
      Map.entry(class_8177.field_42832, "mangrove"),
      Map.entry(class_8177.field_42833, "bamboo")
   );
   public static final Map<class_4719, String> woodTypeToMaterialMap = Map.ofEntries(
      Map.entry(class_4719.field_21676, "oak"),
      Map.entry(class_4719.field_21677, "spruce"),
      Map.entry(class_4719.field_21678, "birch"),
      Map.entry(class_4719.field_21679, "acacia"),
      Map.entry(class_4719.field_42837, "cherry"),
      Map.entry(class_4719.field_21680, "jungle"),
      Map.entry(class_4719.field_21681, "dark_oak"),
      Map.entry(class_4719.field_22183, "crimson"),
      Map.entry(class_4719.field_22184, "warped"),
      Map.entry(class_4719.field_37657, "mangrove"),
      Map.entry(class_4719.field_40350, "bamboo")
   );
   private static final Map<String, LinkedHashSet<class_2248>> materialMap = new HashMap<>();

   public static void addTags(class_7874 arg, AxiomTagCreator<class_2248> builderFunction) {
      for (class_2248 block : class_7923.field_41175) {
         class_2960 location = ((class_5321)block.method_40142().method_40230().get()).method_29177();
         if (block instanceof class_2323 doorBlock) {
            String material = setTypeToMaterialMap.get(doorBlock.field_42757);
            forMaterial(material).add(block);
         } else if (block instanceof class_2533 trapDoorBlock) {
            String material = setTypeToMaterialMap.get(trapDoorBlock.field_42779);
            forMaterial(material).add(block);
         } else if (block instanceof class_2231 pressurePlateBlock) {
            String material = setTypeToMaterialMap.get(pressurePlateBlock.field_42726);
            forMaterial(material).add(block);
         } else if (block instanceof class_2510 stairBlock) {
            String material = blockToMaterialMap.get(stairBlock.field_11579);
            if (material == null) {
               throw new RuntimeException("Missing material for: " + stairBlock.field_11579);
            }

            Set<class_2248> set = forMaterial(material);
            set.add(block);
            String ns = location.method_12836();
            String path = location.method_12832();
            class_7923.field_41175.method_17966(class_2960.method_60655(ns, path.replace("_stairs", "_slab"))).ifPresent(set::add);
            class_7923.field_41175.method_17966(class_2960.method_60655(ns, path.replace("_stairs", "_wall"))).ifPresent(set::add);
            class_7923.field_41175.method_17966(class_2960.method_60655(ns, path.replace("_stairs", "_fence"))).ifPresent(set::add);
         } else if (blockToMaterialMap.containsKey(block)) {
            forMaterial(blockToMaterialMap.get(block)).add(block);
         } else if (block instanceof class_2366 || location.method_12832().endsWith("_terracotta")) {
            forMaterial("terracotta").add(block);
         }
      }

      for (Entry<class_2248, String> entry : blockToMaterialMap.entrySet()) {
         class_2960 location = ((class_5321)entry.getKey().method_40142().method_40230().get()).method_29177();
         String ns = location.method_12836();
         String path = location.method_12832();
         class_7923.field_41175.method_17966(class_2960.method_60655(ns, path + "_slab")).ifPresent(blockx -> forMaterial(entry.getValue()).add(blockx));
         class_7923.field_41175.method_17966(class_2960.method_60655(ns, path + "_wall")).ifPresent(blockx -> forMaterial(entry.getValue()).add(blockx));
      }

      class_8177.method_49232().forEach(type -> {
         String materialx = setTypeToMaterialMap.get(type);
         String name = type.comp_1289();
         List<Optional<class_2248>> blocks = new ArrayList<>();
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_stairs")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_slab")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_fence")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_fence_gate")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_door")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_trapdoor")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_pressure_plate")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_button")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_sign")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_wall_sign")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_hanging_sign")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_wall_hanging_sign")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_shelf")));
         LinkedHashSet<class_2248> builder = forMaterial(materialx);
         blocks.forEach(optional -> optional.ifPresent(builder::add));
      });
      class_4719.method_24026().forEach(type -> {
         String materialx = woodTypeToMaterialMap.get(type);
         String name = type.comp_1299();
         List<Optional<class_2248>> blocks = new ArrayList<>();
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_log")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_wood")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", "stripped_" + name + "_log")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", "stripped_" + name + "_wood")));
         blocks.add(class_7923.field_41175.method_17966(class_2960.method_60655("minecraft", name + "_planks")));
         LinkedHashSet<class_2248> builder = forMaterial(materialx);
         blocks.forEach(optional -> optional.ifPresent(builder::add));
      });

      for (Entry<String, LinkedHashSet<class_2248>> entry : materialMap.entrySet()) {
         boolean containsStairVariant = false;
         boolean containsSlabVariant = false;

         for (class_2248 block : entry.getValue()) {
            containsStairVariant |= block instanceof class_2510;
            containsSlabVariant |= block instanceof class_2482;
         }

         if ((containsStairVariant || containsSlabVariant) && (!containsStairVariant || !containsSlabVariant)) {
            throw new RuntimeException(
               entry.getKey()
                  + " contained one variant, but not the other\ncontainsStairVariant = "
                  + containsStairVariant
                  + "\ncontainsSlabVariant = "
                  + containsSlabVariant
                  + "\n"
            );
         }

         AxiomTagAppender<class_2248> builder = builderFunction.create(
            class_6862.method_40092(class_7924.field_41254, class_2960.method_60655("material", entry.getKey()))
         );

         for (class_2248 block : entry.getValue()) {
            builder.add(block);
         }
      }

      AxiomTagAppender<class_2248> builder = builderFunction.create(
         class_6862.method_40092(class_7924.field_41254, class_2960.method_60655("material", "wood"))
      );
      class_4719.method_24026().forEach(type -> {
         String materialx = woodTypeToMaterialMap.get(type);
         builder.addTag(class_6862.method_40092(class_7924.field_41254, class_2960.method_60655("material", materialx)));
      });

      for (class_2248 block : class_7923.field_41175) {
         boolean inMaterial = false;

         for (LinkedHashSet<class_2248> set : materialMap.values()) {
            if (set.contains(block)) {
               if (inMaterial) {
                  throw new RuntimeException(block + " is in two materials at once!");
               }

               inMaterial = true;
            }
         }

         if (!inMaterial) {
            if (block instanceof class_2510 || block instanceof class_2482 || block instanceof class_2544) {
               throw new RuntimeException(block + " is missing a material!");
            }

            if (!(block instanceof class_2473)
               && !(block instanceof class_2202)
               && !(block instanceof class_2362)
               && !(block instanceof class_2397)
               && !(block instanceof class_3713)
               && !(block instanceof class_3718)
               && !(block instanceof class_4849)
               && !(block instanceof class_4771)
               && !(block instanceof class_4774)) {
               String path = ((class_5321)block.method_40142().method_40230().get()).method_29177().method_12832();
               if (!path.endsWith("_ore") && !path.equals("warped_wart_block") && !path.equals("crimson_wart_block") && !path.equals("lodestone")) {
                  for (String material : blockToMaterialMap.values()) {
                     if ((!material.equals("stone") || !path.contains("redstone"))
                        && (!material.equals("stone") || !path.contains("glowstone"))
                        && (!material.equals("stone") || !path.contains("sandstone"))
                        && (!material.equals("stone") || !path.contains("dripstone"))
                        && (!material.equals("copper") || !path.equals("copper_torch") && !path.equals("copper_wall_torch"))
                        && (!material.equals("gold") || !path.contains("dandelion"))
                        && path.contains(material)) {
                        throw new RuntimeException(block + " contains '" + material + "'. Should it be part of the '" + material + "' material?");
                     }
                  }
               }
            }
         }
      }
   }

   private static LinkedHashSet<class_2248> forMaterial(String material) {
      if (!blockToMaterialMap.values().contains(material)) {
         throw new RuntimeException("Unknown material: " + material);
      } else {
         return materialMap.computeIfAbsent(material, type -> new LinkedHashSet<>());
      }
   }

   static {
      blockToMaterialMap.put(class_2246.field_10340, "stone");
      blockToMaterialMap.put(class_2246.field_10277, "stone");
      blockToMaterialMap.put(class_2246.field_10360, "stone");
      blockToMaterialMap.put(class_2246.field_10445, "cobblestone");
      blockToMaterialMap.put(class_2246.field_9989, "cobblestone");
      blockToMaterialMap.put(class_2246.field_10492, "cobblestone");
      blockToMaterialMap.put(class_2246.field_28888, "deepslate");
      blockToMaterialMap.put(class_2246.field_29224, "deepslate");
      blockToMaterialMap.put(class_2246.field_28904, "deepslate");
      blockToMaterialMap.put(class_2246.field_38420, "deepslate");
      blockToMaterialMap.put(class_2246.field_29031, "deepslate");
      blockToMaterialMap.put(class_2246.field_28892, "deepslate");
      blockToMaterialMap.put(class_2246.field_28896, "deepslate");
      blockToMaterialMap.put(class_2246.field_29223, "deepslate");
      blockToMaterialMap.put(class_2246.field_28900, "deepslate");
      blockToMaterialMap.put(class_2246.field_29222, "deepslate");
      blockToMaterialMap.put(class_2246.field_10104, "bricks");
      blockToMaterialMap.put(class_2246.field_10056, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10065, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10416, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10552, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10387, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10480, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10100, "stone_brick");
      blockToMaterialMap.put(class_2246.field_10176, "stone_brick");
      blockToMaterialMap.put(class_2246.field_37557, "mud_brick");
      blockToMaterialMap.put(class_2246.field_10266, "nether_brick");
      blockToMaterialMap.put(class_2246.field_23866, "nether_brick");
      blockToMaterialMap.put(class_2246.field_23867, "nether_brick");
      blockToMaterialMap.put(class_2246.field_9986, "nether_brick");
      blockToMaterialMap.put(class_2246.field_9979, "sandstone");
      blockToMaterialMap.put(class_2246.field_10467, "sandstone");
      blockToMaterialMap.put(class_2246.field_10292, "sandstone");
      blockToMaterialMap.put(class_2246.field_10361, "sandstone");
      blockToMaterialMap.put(class_2246.field_10344, "sandstone");
      blockToMaterialMap.put(class_2246.field_10483, "sandstone");
      blockToMaterialMap.put(class_2246.field_10117, "sandstone");
      blockToMaterialMap.put(class_2246.field_10518, "sandstone");
      blockToMaterialMap.put(class_2246.field_10161, "oak");
      blockToMaterialMap.put(class_2246.field_10298, "oak");
      blockToMaterialMap.put(class_2246.field_9975, "spruce");
      blockToMaterialMap.put(class_2246.field_10148, "birch");
      blockToMaterialMap.put(class_2246.field_10218, "acacia");
      blockToMaterialMap.put(class_2246.field_10211, "bamboo");
      blockToMaterialMap.put(class_2246.field_40294, "bamboo");
      blockToMaterialMap.put(class_2246.field_41072, "bamboo");
      blockToMaterialMap.put(class_2246.field_40295, "bamboo");
      blockToMaterialMap.put(class_2246.field_41073, "bamboo");
      blockToMaterialMap.put(class_2246.field_42751, "cherry");
      blockToMaterialMap.put(class_2246.field_22126, "crimson");
      blockToMaterialMap.put(class_2246.field_22118, "crimson");
      blockToMaterialMap.put(class_2246.field_22119, "crimson");
      blockToMaterialMap.put(class_2246.field_22505, "crimson");
      blockToMaterialMap.put(class_2246.field_22506, "crimson");
      blockToMaterialMap.put(class_2246.field_22127, "warped");
      blockToMaterialMap.put(class_2246.field_22111, "warped");
      blockToMaterialMap.put(class_2246.field_22112, "warped");
      blockToMaterialMap.put(class_2246.field_22503, "warped");
      blockToMaterialMap.put(class_2246.field_22504, "warped");
      blockToMaterialMap.put(class_2246.field_10075, "dark_oak");
      blockToMaterialMap.put(class_2246.field_10334, "jungle");
      blockToMaterialMap.put(class_2246.field_37577, "mangrove");
      blockToMaterialMap.put(class_2246.field_37546, "mangrove");
      blockToMaterialMap.put(class_2246.field_37547, "mangrove");
      blockToMaterialMap.put(class_2246.field_10153, "quartz");
      blockToMaterialMap.put(class_2246.field_9978, "quartz");
      blockToMaterialMap.put(class_2246.field_10044, "quartz");
      blockToMaterialMap.put(class_2246.field_10437, "quartz");
      blockToMaterialMap.put(class_2246.field_23868, "quartz");
      blockToMaterialMap.put(class_2246.field_10135, "prismarine");
      blockToMaterialMap.put(class_2246.field_10006, "prismarine");
      blockToMaterialMap.put(class_2246.field_10297, "prismarine");
      blockToMaterialMap.put(class_2246.field_10286, "purpur");
      blockToMaterialMap.put(class_2246.field_10505, "purpur");
      blockToMaterialMap.put(class_2246.field_10474, "granite");
      blockToMaterialMap.put(class_2246.field_10289, "granite");
      blockToMaterialMap.put(class_2246.field_10508, "diorite");
      blockToMaterialMap.put(class_2246.field_10346, "diorite");
      blockToMaterialMap.put(class_2246.field_10115, "andesite");
      blockToMaterialMap.put(class_2246.field_10093, "andesite");
      blockToMaterialMap.put(class_2246.field_23869, "blackstone");
      blockToMaterialMap.put(class_2246.field_23880, "blackstone");
      blockToMaterialMap.put(class_2246.field_23873, "blackstone");
      blockToMaterialMap.put(class_2246.field_23876, "blackstone");
      blockToMaterialMap.put(class_2246.field_23874, "blackstone");
      blockToMaterialMap.put(class_2246.field_23875, "blackstone");
      blockToMaterialMap.put(class_2246.field_10471, "end_stone");
      blockToMaterialMap.put(class_2246.field_10462, "end_stone");
      blockToMaterialMap.put(class_2246.field_33509, "copper");
      blockToMaterialMap.put(class_2246.field_27119, "copper");
      blockToMaterialMap.put(class_2246.field_27124, "copper");
      blockToMaterialMap.put(class_2246.field_27116, "copper");
      blockToMaterialMap.put(class_2246.field_27121, "copper");
      blockToMaterialMap.put(class_2246.field_27117, "copper");
      blockToMaterialMap.put(class_2246.field_27122, "copper");
      blockToMaterialMap.put(class_2246.field_27118, "copper");
      blockToMaterialMap.put(class_2246.field_27123, "copper");
      blockToMaterialMap.put(class_2246.field_27133, "copper");
      blockToMaterialMap.put(class_2246.field_27134, "copper");
      blockToMaterialMap.put(class_2246.field_27135, "copper");
      blockToMaterialMap.put(class_2246.field_33407, "copper");
      blockToMaterialMap.put(class_2246.field_27138, "copper");
      blockToMaterialMap.put(class_2246.field_33408, "copper");
      blockToMaterialMap.put(class_2246.field_27136, "copper");
      blockToMaterialMap.put(class_2246.field_27137, "copper");
      blockToMaterialMap.put(class_2246.field_47054, "copper");
      blockToMaterialMap.put(class_2246.field_47055, "copper");
      blockToMaterialMap.put(class_2246.field_47056, "copper");
      blockToMaterialMap.put(class_2246.field_47057, "copper");
      blockToMaterialMap.put(class_2246.field_47058, "copper");
      blockToMaterialMap.put(class_2246.field_47059, "copper");
      blockToMaterialMap.put(class_2246.field_47060, "copper");
      blockToMaterialMap.put(class_2246.field_47061, "copper");
      blockToMaterialMap.put(class_2246.field_47072, "copper");
      blockToMaterialMap.put(class_2246.field_47073, "copper");
      blockToMaterialMap.put(class_2246.field_47074, "copper");
      blockToMaterialMap.put(class_2246.field_47075, "copper");
      blockToMaterialMap.put(class_2246.field_47076, "copper");
      blockToMaterialMap.put(class_2246.field_47077, "copper");
      blockToMaterialMap.put(class_2246.field_47078, "copper");
      blockToMaterialMap.put(class_2246.field_47079, "copper");
      blockToMaterialMap.put(class_2246.field_47064, "copper");
      blockToMaterialMap.put(class_2246.field_47065, "copper");
      blockToMaterialMap.put(class_2246.field_47066, "copper");
      blockToMaterialMap.put(class_2246.field_47067, "copper");
      blockToMaterialMap.put(class_2246.field_47068, "copper");
      blockToMaterialMap.put(class_2246.field_47069, "copper");
      blockToMaterialMap.put(class_2246.field_47070, "copper");
      blockToMaterialMap.put(class_2246.field_47071, "copper");
      blockToMaterialMap.put(class_2246.field_10085, "iron");
      blockToMaterialMap.put(class_2246.field_33508, "iron");
      blockToMaterialMap.put(class_2246.field_10576, "iron");
      blockToMaterialMap.put(class_2246.field_10205, "gold");
      blockToMaterialMap.put(class_2246.field_33510, "gold");
      blockToMaterialMap.put(class_2246.field_10415, "terracotta");
      blockToMaterialMap.put(class_2246.field_27165, "tuff");
      blockToMaterialMap.put(class_2246.field_47034, "tuff");
      blockToMaterialMap.put(class_2246.field_47030, "tuff");
      blockToMaterialMap.put(class_2246.field_47035, "tuff");
      blockToMaterialMap.put(class_2246.field_47039, "tuff");
      blockToMaterialMap.put(class_2246.field_23985, "iron");
   }
}
