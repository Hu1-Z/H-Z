package dev.lopyluna.dndesires.content.datagen;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.foundation.data.TagGen.CreateTagsProvider;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateTagsProvider;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.DesiresStoneTypes;
import dev.lopyluna.dndesires.register.DesiresTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class DatagenTags {
   public static void addGenerators() {
      DnDesires.REG.addDataGenerator(ProviderType.BLOCK_TAGS, DatagenTags::genBlockTags);
      DnDesires.REG.addDataGenerator(ProviderType.ITEM_TAGS, DatagenTags::genItemTags);
   }

   private static void genItemTags(RegistrateTagsProvider<Item> provIn) {
      CreateTagsProvider<Item> prov = new CreateTagsProvider(provIn, Item::builtInRegistryHolder);
      prov.tag(AllItemTags.UPRIGHT_ON_BELT.tag)
         .add(Items.DRAGON_BREATH)
         .add(Items.POWDER_SNOW_BUCKET)
         .add(Items.OMINOUS_BOTTLE)
         .add(Items.EXPERIENCE_BOTTLE)
         .add(Items.LIGHT)
         .addTag(net.neoforged.neoforge.common.Tags.Items.BUCKETS)
         .addTag(net.neoforged.neoforge.common.Tags.Items.BUDS)
         .addTag(net.neoforged.neoforge.common.Tags.Items.CLUSTERS)
         .addTag(ItemTags.CANDLES);

      for (DesiresTags.ItemTags tag : DesiresTags.ItemTags.values()) {
         if (tag.alwaysDatagen) {
            prov.getOrCreateRawBuilder(tag.tag);
         }
      }
   }

   private static void genBlockTags(RegistrateTagsProvider<Block> provIn) {
      CreateTagsProvider<Block> prov = new CreateTagsProvider(provIn, Block::builtInRegistryHolder);
      prov.tag(DesiresTags.BlockTags.WEAK_FURNACE.tag).add(Blocks.FURNACE);
      prov.tag(DesiresTags.BlockTags.STRONG_FURNACE.tag).add(Blocks.BLAST_FURNACE);
      prov.tag(DesiresTags.BlockTags.ORE_GENERATOR.tag).add(Blocks.BEDROCK);
      prov.tag(DesiresTags.BlockTags.ARTIFICIAL_ORE_GENERATOR.tag)
         .add(new Block[]{Blocks.NETHERITE_BLOCK, Blocks.REINFORCED_DEEPSLATE, Blocks.DRAGON_EGG, Blocks.END_PORTAL, Blocks.BEACON});
      prov.tag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_DRAGON_BREATHING.tag).add(Blocks.DRAGON_WALL_HEAD).add(Blocks.DRAGON_EGG);
      prov.tag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SANDING.tag).addTag(BlockTags.SAND);
      prov.tag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_FREEZING.tag).add(Blocks.POWDER_SNOW);
      prov.tag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SEETHING.tag).add((Block)AllBlocks.BLAZE_BURNER.get());
      prov.tag(DesiresTags.BlockTags.FAN_CATALYSTS_DRAGON_SUPPORT.tag).add((Block)DesiresBlocks.INDUSTRIAL_FAN.get());
      prov.tag(DesiresTags.BlockTags.INDUSTRIAL_FAN_HEATER.tag)
         .add(Blocks.LAVA)
         .add((Block)DesiresBlocks.SEETHING_SAIL.get())
         .add((Block)AllBlocks.BLAZE_BURNER.get());
      prov.tag(DesiresTags.BlockTags.INDUSTRIAL_FAN_TRANSPARENT.tag).addTag(AllBlockTags.FAN_TRANSPARENT.tag);
      prov.tag(AllBlockTags.FAN_TRANSPARENT.tag)
         .addTag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_DRAGON_BREATHING.tag)
         .addTag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SANDING.tag)
         .addTag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_FREEZING.tag)
         .addTag(DesiresTags.BlockTags.FAN_PROCESSING_CATALYSTS_SEETHING.tag);
      prov.tag(DesiresTags.BlockTags.MINEABLE_WITH_DRILL.tag)
         .addTag(BlockTags.MINEABLE_WITH_PICKAXE)
         .addTag(BlockTags.MINEABLE_WITH_AXE)
         .addTag(BlockTags.MINEABLE_WITH_SHOVEL)
         .addTag(BlockTags.MINEABLE_WITH_HOE)
         .addTag(BlockTags.SWORD_EFFICIENT);
      prov.tag(DesiresTags.BlockTags.EXCAVATION_DRILL_VEIN_LARGE.tag).addTag(DesiresTags.commonBlockTag("ores"));
      prov.tag(DesiresTags.BlockTags.EXCAVATION_DRILL_VEIN_VALID.tag)
         .add((Block)AllPaletteStoneTypes.ASURINE.baseBlock.get())
         .add((Block)AllPaletteStoneTypes.CRIMSITE.baseBlock.get())
         .add((Block)AllPaletteStoneTypes.OCHRUM.baseBlock.get())
         .add((Block)AllPaletteStoneTypes.VERIDIUM.baseBlock.get())
         .add((Block)AllPaletteStoneTypes.ASURINE.baseBlock.get())
         .add((Block)DesiresStoneTypes.BRECCIA.baseBlock.get())
         .addTag(DesiresTags.commonBlockTag("ores"));

      for (DesiresTags.BlockTags tag : DesiresTags.BlockTags.values()) {
         if (tag.alwaysDatagen) {
            prov.getOrCreateRawBuilder(tag.tag);
         }
      }
   }
}
