package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModTags
import java.util.concurrent.CompletableFuture
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper

public class ModBlockTagProvider(output: PackOutput, lookupProvider: CompletableFuture<Provider>, existingFileHelper: ExistingFileHelper) : BlockTagsProvider(
      output, lookupProvider, "superbwarfare", existingFileHelper
   ) {
   protected open fun addTags(pProvider: Provider) {
      this.tag(BlockTags.NEEDS_IRON_TOOL)
         .add(
            arrayOf(
               ModBlocks.GALENA_ORE.get(),
               ModBlocks.SCHEELITE_ORE.get(),
               ModBlocks.DEEPSLATE_GALENA_ORE.get(),
               ModBlocks.DEEPSLATE_SCHEELITE_ORE.get(),
               ModBlocks.SILVER_ORE.get(),
               ModBlocks.DEEPSLATE_SILVER_ORE.get(),
               ModBlocks.RAW_GALENA_BLOCK.get(),
               ModBlocks.RAW_SCHEELITE_BLOCK.get(),
               ModBlocks.RAW_SILVER_BLOCK.get(),
               ModBlocks.DRAGON_TEETH.get()
            )
         )
         this.tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.BARBED_WIRE.get())
      this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
         .add(
            arrayOf(
               ModBlocks.GALENA_ORE.get(),
               ModBlocks.SCHEELITE_ORE.get(),
               ModBlocks.DEEPSLATE_GALENA_ORE.get(),
               ModBlocks.DEEPSLATE_SCHEELITE_ORE.get(),
               ModBlocks.DRAGON_TEETH.get(),
               ModBlocks.REFORGING_TABLE.get(),
               ModBlocks.LEAD_BLOCK.get(),
               ModBlocks.STEEL_BLOCK.get(),
               ModBlocks.TUNGSTEN_BLOCK.get(),
               ModBlocks.CEMENTED_CARBIDE_BLOCK.get(),
               ModBlocks.SILVER_ORE.get(),
               ModBlocks.DEEPSLATE_SILVER_ORE.get(),
               ModBlocks.SILVER_BLOCK.get(),
               ModBlocks.JUMP_PAD.get(),
               ModBlocks.CONTAINER.get(),
               ModBlocks.CHARGING_STATION.get(),
               ModBlocks.FUMO_25.get(),
               ModBlocks.SMALL_CONTAINER.get(),
               ModBlocks.VEHICLE_DEPLOYER.get(),
               ModBlocks.AIRCRAFT_CATAPULT.get(),
               ModBlocks.CATAPULT_CONTROLLER.get(),
               ModBlocks.SUPERB_ITEM_INTERFACE.get(),
               ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE.get(),
               ModBlocks.LUCKY_CONTAINER.get(),
               ModBlocks.VEHICLE_ASSEMBLING_TABLE.get(),
               ModBlocks.BIOGAS_GENERATOR.get(),
               ModBlocks.BLUEPRINT_RESEARCH_TABLE.get(),
               ModBlocks.RAW_GALENA_BLOCK.get(),
               ModBlocks.RAW_SCHEELITE_BLOCK.get(),
               ModBlocks.RAW_SILVER_BLOCK.get()
            )
         )
         this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModBlocks.SANDBAG.get())
      this.tag(ModTags.Blocks.MINEABLE_WITH_MILITARY_SHOVEL)
         .add(Blocks.COBWEB)
         .addTag(BlockTags.MINEABLE_WITH_SHOVEL)
         .addTag(BlockTags.MINEABLE_WITH_AXE)
         .addTag(BlockTags.MINEABLE_WITH_HOE)
         .addTag(BlockTags.SWORD_EFFICIENT)
         this.tag(ModTags.Blocks.SOFT_COLLISION).addTag(BlockTags.LEAVES).add(arrayOf(Blocks.LILY_PAD, Blocks.COBWEB, Blocks.CACTUS, Blocks.MANGROVE_ROOTS))
      (this.tag(ModTags.Blocks.NORMAL_COLLISION)
            .addTags(
               arrayOf(
                  BlockTags.FENCES,
                  BlockTags.FENCE_GATES,
                  BlockTags.DOORS,
                  BlockTags.TRAPDOORS,
                  BlockTags.WALLS,
                  BlockTags.WOOL,
                  BlockTags.STAIRS,
                  BlockTags.SLABS,
                  net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES
               )
            ) as IntrinsicTagAppender)
         .add(
            arrayOf(
               Blocks.BAMBOO,
               Blocks.MELON,
               Blocks.PUMPKIN,
               Blocks.HAY_BLOCK,
               Blocks.BELL,
               Blocks.CHAIN,
               Blocks.SNOW_BLOCK,
               Blocks.MUSHROOM_STEM,
               Blocks.BROWN_MUSHROOM_BLOCK,
               Blocks.RED_MUSHROOM_BLOCK
            )
         )
         (this.tag(ModTags.Blocks.HARD_COLLISION).addTags(arrayOf(BlockTags.LOGS, BlockTags.PLANKS, net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS)) as IntrinsicTagAppender)
         .add(arrayOf(Blocks.ICE, Blocks.FROSTED_ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE))
         (this.tag(ModTags.Blocks.BULLET_IGNORE)
            .addTags(
               arrayOf(
                  BlockTags.FENCES,
                  BlockTags.FENCE_GATES,
                  BlockTags.DOORS,
                  BlockTags.TRAPDOORS,
                  BlockTags.WALLS,
                  BlockTags.LEAVES,
                  net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES
               )
            ) as IntrinsicTagAppender)
         .add(arrayOf(Blocks.IRON_BARS, ModBlocks.BARBED_WIRE.get()))
         this.tag(ModTags.Blocks.BULLET_CAN_DESTROY)
         .addTags(arrayOf(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES, net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS))
         (this.tag(ModTags.Blocks.CANNON_SHOT_CAN_DESTROY)
            .addTags(
               arrayOf(
                  ModTags.Blocks.BULLET_CAN_DESTROY,
                  BlockTags.LEAVES,
                  BlockTags.BAMBOO_BLOCKS,
                  BlockTags.WOOL,
                  BlockTags.SIGNS,
                  BlockTags.LOGS,
                  BlockTags.PLANKS,
                  BlockTags.SAPLINGS
               )
            ) as IntrinsicTagAppender)
         .add(arrayOf(Blocks.LANTERN, Blocks.SOUL_LANTERN, Blocks.CHAIN))
         this.tag(ModTags.Blocks.AUTO_LANDING).add(arrayOf(ModBlocks.CHARGING_STATION.get(), ModBlocks.CREATIVE_CHARGING_STATION.get()))
      this.tag(ModTags.Blocks.VEHICLE_PASS_THROUGH).addTag(BlockTags.SWORD_EFFICIENT)
      this.tag(net.neoforged.neoforge.common.Tags.Blocks.ORES)
         .addTags(arrayOf(ModTags.commonBlockTag("ores/lead"), ModTags.commonBlockTag("ores/tungsten"), ModTags.commonBlockTag("ores/silver")))
         this.tag(ModTags.commonBlockTag("ores/lead")).add(arrayOf(ModBlocks.GALENA_ORE.get(), ModBlocks.DEEPSLATE_GALENA_ORE.get()))
      this.tag(ModTags.commonBlockTag("ores/tungsten")).add(arrayOf(ModBlocks.SCHEELITE_ORE.get(), ModBlocks.DEEPSLATE_SCHEELITE_ORE.get()))
      this.tag(ModTags.commonBlockTag("ores/silver")).add(arrayOf(ModBlocks.SILVER_ORE.get(), ModBlocks.DEEPSLATE_SILVER_ORE.get()))
      this.tag(ModTags.commonBlockTag("ores/scheelite")).add(arrayOf(ModBlocks.SCHEELITE_ORE.get(), ModBlocks.DEEPSLATE_SCHEELITE_ORE.get()))
      this.tag(ModTags.commonBlockTag("storage_blocks/raw_lead")).add(ModBlocks.RAW_GALENA_BLOCK.get())
      this.tag(ModTags.commonBlockTag("storage_blocks/raw_tungsten")).add(ModBlocks.RAW_SCHEELITE_BLOCK.get())
      this.tag(ModTags.commonBlockTag("storage_blocks/raw_silver")).add(ModBlocks.RAW_SILVER_BLOCK.get())
      this.tag(ModTags.commonBlockTag("storage_blocks/raw_scheelite")).add(ModBlocks.RAW_SCHEELITE_BLOCK.get())
      this.tag(net.neoforged.neoforge.common.Tags.Blocks.ORES_IN_GROUND_STONE)
         .add(arrayOf(ModBlocks.GALENA_ORE.get(), ModBlocks.SCHEELITE_ORE.get(), ModBlocks.SILVER_ORE.get()))
         this.tag(net.neoforged.neoforge.common.Tags.Blocks.ORES_IN_GROUND_DEEPSLATE)
         .add(arrayOf(ModBlocks.DEEPSLATE_GALENA_ORE.get(), ModBlocks.DEEPSLATE_SCHEELITE_ORE.get(), ModBlocks.DEEPSLATE_SILVER_ORE.get()))
      }
}
