package com.railwayteam.railways.multiloader;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class CommonTags {
   public static final List<CommonTag<Item>> ALL_ITEMS = new ArrayList<>();
   public static final List<CommonTag<Block>> ALL_BLOCKS = new ArrayList<>();
   public static final CommonTag<Item> STRING = item("string");
   public static final CommonTag<Item> IRON_NUGGETS = item("nuggets/iron_nuggets", "iron_nuggets", "nuggets/iron");
   public static final CommonTag<Item> ZINC_NUGGETS = item("nuggets/zinc_nuggets", "zinc_nuggets", "nuggets/zinc");
   public static final CommonTag<Item> BRASS_NUGGETS = item("nuggets/brass_nuggets", "brass_nuggets", "nuggets/brass");
   public static final CommonTag<Item> IRON_PLATES = item("plates/iron_plates", "iron_plates", "plates/iron");
   public static final CommonTag<Item> BRASS_PLATES = item("plates/brass_plates", "brass_plates", "plates/brass");
   public static final CommonTag<Item> COPPER_INGOTS = item("ingots/copper_ingots", "copper_ingots", "ingots/copper");
   public static final CommonTag<Item> BRASS_INGOTS = item("ingots/brass_ingots", "brass_ingots", "ingots/brass");
   public static final CommonTag<Item> IRON_INGOTS = item("ingots/iron_ingots", "iron_ingots", "ingots/iron");
   public static final CommonTag<Item> COLORLESS_GLASS_I = item("glass_blocks/colorless");
   public static final CommonTag<Item> WORKBENCH = item("workbench");
   public static final Map<DyeColor, CommonTag<Item>> DYES = (Map<DyeColor, CommonTag<Item>>)Util.make(new EnumMap(DyeColor.class), dyes -> {
      for (DyeColor color : DyeColor.values()) {
         String name = color.getName();
         String common = "dyes/" + name + "_dyes";
         String fabric = name + "_dyes";
         String forge = "dyes/" + name;
         dyes.put(color, item(common, fabric, forge));
      }
   });
   public static final CommonTag<Block> RELOCATION_NOT_SUPPORTED = block("relocation_not_supported");

   public static CommonTag<Block> block(String common, String fabric, String forge) {
      CommonTag<Block> tag = CommonTag.conventional(Registries.BLOCK, common, fabric, forge);
      ALL_BLOCKS.add(tag);
      return tag;
   }

   public static CommonTag<Block> block(String path) {
      return block(path, path, path);
   }

   public static CommonTag<Item> item(String common, String fabric, String forge) {
      CommonTag<Item> tag = CommonTag.conventional(Registries.ITEM, common, fabric, forge);
      ALL_ITEMS.add(tag);
      return tag;
   }

   public static CommonTag<Item> item(String path) {
      return item(path, path, path);
   }
}
