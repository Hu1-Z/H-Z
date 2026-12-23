package com.railwayteam.railways.base.data;

import com.railwayteam.railways.base.data.neoforge.CRTagGenImpl;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.decoration.girder.GirderBlock;
import com.simibubi.create.content.decoration.girder.GirderEncasedShaftBlock;
import com.tterrag.registrate.providers.RegistrateTagsProvider;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.data.tags.TagsProvider.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class CRTagGen {
   private static final Map<TagKey<Block>, List<ResourceLocation>> OPTIONAL_TAGS = new ConcurrentHashMap<>();

   @SafeVarargs
   public static void addOptionalTag(ResourceLocation id, TagKey<Block>... tags) {
      for (TagKey<Block> tag : tags) {
         OPTIONAL_TAGS.computeIfAbsent(tag, e -> new CopyOnWriteArrayList<>()).add(id);
      }
   }

   public static void generateBlockTags(RegistrateTagsProvider<Block> prov) {
      prov.addTag(CRTags.AllBlockTags.SEMAPHORE_POLES.tag)
         .add(
            new ResourceKey[]{
               ((GirderBlock)AllBlocks.METAL_GIRDER.get()).builtInRegistryHolder().key(),
               ((GirderEncasedShaftBlock)AllBlocks.METAL_GIRDER_ENCASED_SHAFT.get()).builtInRegistryHolder().key()
            }
         )
         .addTag(BlockTags.FENCES);
      prov.addTag(CRTags.AllBlockTags.TRACK_CASING_BLACKLIST.tag);
      prov.addTag(CRTags.AllBlockTags.TRACK_CASING_WHITELIST.tag)
         .add(new ResourceKey[]{Blocks.SNOW.builtInRegistryHolder().key(), Blocks.MOSS_CARPET.builtInRegistryHolder().key()});

      for (CRTags.AllBlockTags tag : CRTags.AllBlockTags.values()) {
         if (tag.alwaysDatagen) {
            tagAppender(prov, tag);
         }
      }

      for (TagKey<Block> tag : OPTIONAL_TAGS.keySet()) {
         TagAppender<Block> appender = tagAppender(prov, tag);
         List<ResourceLocation> list = OPTIONAL_TAGS.get(tag);
         if (list != null) {
            for (ResourceLocation loc : list) {
               appender.addOptional(loc);
            }
         }
      }
   }

   public static void generateItemTags(RegistrateTagsProvider<Item> prov) {
      CommonTags.DYES.forEach((color, tagx) -> tagAppender(prov, tagx.tag).add(getDyeItem(color).builtInRegistryHolder().key()));
      tagAppender(prov, CommonTags.IRON_NUGGETS.tag).add(Items.IRON_NUGGET.builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.ZINC_NUGGETS.tag).add(((Item)AllItems.ZINC_NUGGET.get()).builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.BRASS_NUGGETS.tag).add(((Item)AllItems.BRASS_NUGGET.get()).builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.COPPER_INGOTS.tag).add(Items.COPPER_INGOT.builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.BRASS_INGOTS.tag).add(((Item)AllItems.BRASS_INGOT.get()).builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.IRON_INGOTS.tag).add(Items.IRON_INGOT.builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.STRING.tag).add(Items.STRING.builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.IRON_PLATES.tag).add(((Item)AllItems.IRON_SHEET.get()).builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.BRASS_PLATES.tag).add(((Item)AllItems.BRASS_SHEET.get()).builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.WORKBENCH.tag).add(Items.CRAFTING_TABLE.builtInRegistryHolder().key());
      tagAppender(prov, CommonTags.COLORLESS_GLASS_I.tag);
      prov.addTag(CRTags.AllItemTags.NOT_TRAIN_FUEL.tag);
      tagAppender(prov, CRTags.AllItemTags.BINDING_AGENTS.tag).add(Items.CLAY_BALL.builtInRegistryHolder().key());

      for (CRTags.AllItemTags tag : CRTags.AllItemTags.values()) {
         if (tag.alwaysDatagen) {
            tagAppender(prov, tag);
         }
      }
   }

   private static Item getDyeItem(DyeColor color) {
      return switch (color) {
         case BLACK -> Items.BLACK_DYE;
         case BLUE -> Items.BLUE_DYE;
         case BROWN -> Items.BROWN_DYE;
         case CYAN -> Items.CYAN_DYE;
         case GRAY -> Items.GRAY_DYE;
         case GREEN -> Items.GREEN_DYE;
         case LIGHT_BLUE -> Items.LIGHT_BLUE_DYE;
         case LIGHT_GRAY -> Items.LIGHT_GRAY_DYE;
         case LIME -> Items.LIME_DYE;
         case MAGENTA -> Items.MAGENTA_DYE;
         case ORANGE -> Items.ORANGE_DYE;
         case PINK -> Items.PINK_DYE;
         case PURPLE -> Items.PURPLE_DYE;
         case RED -> Items.RED_DYE;
         case WHITE -> Items.WHITE_DYE;
         case YELLOW -> Items.YELLOW_DYE;
         default -> throw new MatchException(null, null);
      };
   }

   public static TagAppender<Item> tagAppender(RegistrateTagsProvider<Item> prov, CRTags.AllItemTags tag) {
      return tagAppender(prov, tag.tag);
   }

   public static TagAppender<Block> tagAppender(RegistrateTagsProvider<Block> prov, CRTags.AllBlockTags tag) {
      return tagAppender(prov, tag.tag);
   }

   public static <T> TagAppender<T> tagAppender(RegistrateTagsProvider<T> prov, TagKey<T> tag) {
      return CRTagGenImpl.tagAppender(prov, tag);
   }
}
