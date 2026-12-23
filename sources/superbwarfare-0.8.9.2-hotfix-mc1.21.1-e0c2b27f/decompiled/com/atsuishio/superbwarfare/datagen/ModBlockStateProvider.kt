package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModBlocks
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder
import net.neoforged.neoforge.client.model.generators.BlockStateProvider
import net.neoforged.neoforge.client.model.generators.ModelFile
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.registries.DeferredHolder

public class ModBlockStateProvider(output: PackOutput, exFileHelper: ExistingFileHelper) : BlockStateProvider(output, "superbwarfare", exFileHelper) {
   protected open fun registerStatesAndModels() {
      this.horizontalBlock(ModBlocks.BARBED_WIRE.get() as Block, UncheckedModelFile(this.modLoc("block/barbed_wire")) as ModelFile)
      this.horizontalBlock(ModBlocks.JUMP_PAD.get() as Block, UncheckedModelFile(this.modLoc("block/jump_pad")) as ModelFile)
      this.horizontalBlock(ModBlocks.REFORGING_TABLE.get() as Block, UncheckedModelFile(this.modLoc("block/reforging_table")) as ModelFile)
      this.horizontalBlock(ModBlocks.CONTAINER.get() as Block, UncheckedModelFile(this.modLoc("block/container")) as ModelFile)
      this.horizontalBlock(ModBlocks.SMALL_CONTAINER.get() as Block, UncheckedModelFile(this.modLoc("block/small_container")) as ModelFile)
      this.horizontalBlock(ModBlocks.LUCKY_CONTAINER.get() as Block, UncheckedModelFile(this.modLoc("block/container")) as ModelFile)
      this.horizontalBlock(
         ModBlocks.CHARGING_STATION.get() as Block,
         (this.models()
               .cube(
                  "charging_station",
                  this.modLoc("block/charging_station_bottom"),
                  this.modLoc("block/charging_station_top"),
                  this.modLoc("block/charging_station_front"),
                  this.modLoc("block/charging_station_side"),
                  this.modLoc("block/charging_station_side"),
                  this.modLoc("block/charging_station_side")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/charging_station_front")) as ModelFile
      )
      this.horizontalBlock(
         ModBlocks.CREATIVE_CHARGING_STATION.get() as Block,
         (this.models()
               .cube(
                  "creative_charging_station",
                  this.modLoc("block/creative_charging_station_bottom"),
                  this.modLoc("block/creative_charging_station_top"),
                  this.modLoc("block/creative_charging_station_front"),
                  this.modLoc("block/creative_charging_station_side"),
                  this.modLoc("block/creative_charging_station_side"),
                  this.modLoc("block/creative_charging_station_side")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/creative_charging_station_front")) as ModelFile
      )
      this.horizontalBlock(
         ModBlocks.VEHICLE_DEPLOYER.get() as Block,
         (this.models()
               .cubeBottomTop(
                  "vehicle_deployer",
                  this.modLoc("block/vehicle_deployer_side"),
                  this.modLoc("block/vehicle_deployer_bottom"),
                  this.modLoc("block/vehicle_deployer_top")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/vehicle_deployer_bottom")) as ModelFile
      )
      this.horizontalBlock(ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as Block, UncheckedModelFile(this.modLoc("block/vehicle_assembling_table")) as ModelFile)
      this.horizontalBlock(ModBlocks.BLUEPRINT_RESEARCH_TABLE.get() as Block, UncheckedModelFile(this.modLoc("block/blueprint_research_table")) as ModelFile)
      this.simpleBlock(
         ModBlocks.BIOGAS_GENERATOR.get() as Block,
         (this.models()
               .cubeBottomTop(
                  "biogas_generator",
                  this.modLoc("block/biogas_generator_side"),
                  this.modLoc("block/biogas_generator_bottom"),
                  this.modLoc("block/biogas_generator_top")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/biogas_generator_side")) as ModelFile
      )
      this.horizontalBlock(
         ModBlocks.CATAPULT_CONTROLLER.get() as Block,
         (this.models()
               .cube(
                  "catapult_controller",
                  this.modLoc("block/vehicle_deployer_bottom"),
                  this.modLoc("block/aircraft_catapult_controller_top"),
                  this.modLoc("block/aircraft_catapult_controller_side"),
                  this.modLoc("block/aircraft_catapult_controller_side"),
                  this.modLoc("block/aircraft_catapult_side2"),
                  this.modLoc("block/aircraft_catapult_side2")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/aircraft_catapult_top")) as ModelFile
      )
      this.horizontalBlock(
         ModBlocks.AIRCRAFT_CATAPULT.get() as Block,
         (this.models()
               .cube(
                  "aircraft_catapult",
                  this.modLoc("block/vehicle_deployer_bottom"),
                  this.modLoc("block/aircraft_catapult_top"),
                  this.modLoc("block/aircraft_catapult_side"),
                  this.modLoc("block/aircraft_catapult_side"),
                  this.modLoc("block/aircraft_catapult_side2"),
                  this.modLoc("block/aircraft_catapult_side2")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/aircraft_catapult_top")) as ModelFile
      )
      this.directionalBlock(
         ModBlocks.SUPERB_ITEM_INTERFACE.get() as Block,
         (this.models()
               .cubeBottomTop(
                  "superb_item_interface",
                  this.modLoc("block/superb_item_interface_side"),
                  this.modLoc("block/superb_item_interface_bottom"),
                  this.modLoc("block/superb_item_interface_top")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/superb_item_interface_bottom")) as ModelFile
      )
      this.directionalBlock(
         ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE.get() as Block,
         (this.models()
               .cubeBottomTop(
                  "creative_superb_item_interface",
                  this.modLoc("block/creative_superb_item_interface_side"),
                  this.modLoc("block/creative_superb_item_interface_bottom"),
                  this.modLoc("block/creative_superb_item_interface_top")
               ) as BlockModelBuilder)
            .texture("particle", this.modLoc("block/creative_superb_item_interface_bottom")) as ModelFile
      )
      this.blockWithItem(ModBlocks.GALENA_ORE)
      this.blockWithItem(ModBlocks.DEEPSLATE_GALENA_ORE)
      this.blockWithItem(ModBlocks.SCHEELITE_ORE)
      this.blockWithItem(ModBlocks.DEEPSLATE_SCHEELITE_ORE)
      this.blockWithItem(ModBlocks.LEAD_BLOCK)
      this.blockWithItem(ModBlocks.STEEL_BLOCK)
      this.blockWithItem(ModBlocks.TUNGSTEN_BLOCK)
      this.blockWithItem(ModBlocks.CEMENTED_CARBIDE_BLOCK)
      this.blockWithItem(ModBlocks.SILVER_ORE)
      this.blockWithItem(ModBlocks.DEEPSLATE_SILVER_ORE)
      this.blockWithItem(ModBlocks.SILVER_BLOCK)
      this.blockWithItem(ModBlocks.RAW_GALENA_BLOCK)
      this.blockWithItem(ModBlocks.RAW_SCHEELITE_BLOCK)
      this.blockWithItem(ModBlocks.RAW_SILVER_BLOCK)
      this.simpleBlock(ModBlocks.FUMO_25.get() as Block, UncheckedModelFile(this.modLoc("block/fumo_25")) as ModelFile)
   }

   private fun name(block: Block): String {
      val var10000: java.lang.String = this.key(block).getPath()
      return var10000
   }

   private fun key(block: Block): ResourceLocation {
      val var10000: ResourceLocation = BuiltInRegistries.BLOCK.getKey(block)
      return var10000
   }

   private fun blockItem(blockRegistryObject: DeferredHolder<Block, out Block>) {
      this.simpleBlockItem(
         blockRegistryObject.get() as Block,
         UncheckedModelFile("superbwarfare:block/${BuiltInRegistries.BLOCK.getKey(blockRegistryObject.get()).getPath()}") as ModelFile
      )
   }

   private fun blockWithItem(blockRegistryObject: DeferredHolder<Block, out Block>) {
      this.simpleBlockWithItem(blockRegistryObject.get() as Block, this.cubeAll(blockRegistryObject.get() as Block))
   }
}
