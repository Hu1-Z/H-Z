package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.block.AircraftCatapultBlock
import com.atsuishio.superbwarfare.block.BarbedWireBlock
import com.atsuishio.superbwarfare.block.BiogasGeneratorBlock
import com.atsuishio.superbwarfare.block.BlueprintResearchTableBlock
import com.atsuishio.superbwarfare.block.CatapultControllerBlock
import com.atsuishio.superbwarfare.block.ChargingStationBlock
import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.block.CreativeChargingStationBlock
import com.atsuishio.superbwarfare.block.CreativeSuperbItemInterfaceBlock
import com.atsuishio.superbwarfare.block.DragonTeethBlock
import com.atsuishio.superbwarfare.block.FuMO25Block
import com.atsuishio.superbwarfare.block.JumpPadBlock
import com.atsuishio.superbwarfare.block.LuckyContainerBlock
import com.atsuishio.superbwarfare.block.ReforgingTableBlock
import com.atsuishio.superbwarfare.block.SmallContainerBlock
import com.atsuishio.superbwarfare.block.SuperbItemInterfaceBlock
import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock
import com.atsuishio.superbwarfare.block.VehicleDeployerBlock
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.material.MapColor
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModBlocks {
   public final val REGISTRY: DeferredRegister<Block>

   @JvmField
   @NotNull
   public final val SANDBAG: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("sandbag", { 
      Block(Properties.of().instrument(NoteBlockInstrument.SNARE).sound(SoundType.SAND).strength(10.0F, 20.0F))
   })

   @JvmField
   @NotNull
   public final val BARBED_WIRE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("barbed_wire", { 
      BarbedWireBlock() as Block
   })

   @JvmField
   @NotNull
   public final val JUMP_PAD: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("jump_pad", { 
      JumpPadBlock() as Block
   })

   @JvmField
   @NotNull
   public final val GALENA_ORE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("galena_ore", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(3.0F, 5.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val DEEPSLATE_GALENA_ORE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("deepslate_galena_ore", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(3.0F, 8.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val SCHEELITE_ORE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("scheelite_ore", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(3.0F, 5.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val DEEPSLATE_SCHEELITE_ORE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("deepslate_scheelite_ore", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(3.0F, 8.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val SILVER_ORE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("silver_ore", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(3.0F, 5.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val DEEPSLATE_SILVER_ORE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("deepslate_silver_ore", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(3.0F, 8.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val RAW_GALENA_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("raw_galena_block", { 
      Block(Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F))
   })

   @JvmField
   @NotNull
   public final val RAW_SCHEELITE_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("raw_scheelite_block", { 
      Block(Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F))
   })

   @JvmField
   @NotNull
   public final val RAW_SILVER_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("raw_silver_block", { 
      Block(Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F))
   })

   @JvmField
   @NotNull
   public final val DRAGON_TEETH: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("dragon_teeth", { 
      DragonTeethBlock() as Block
   })

   @JvmField
   @NotNull
   public final val REFORGING_TABLE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("reforging_table", { 
      ReforgingTableBlock() as Block
   })

   @JvmField
   @NotNull
   public final val LEAD_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("lead_block", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val STEEL_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("steel_block", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val TUNGSTEN_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("tungsten_block", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val SILVER_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("silver_block", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_BLOCK: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("cemented_carbide_block", { 
      Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops())
   })

   @JvmField
   @NotNull
   public final val CONTAINER: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("container", { 
      ContainerBlock() as Block
   })

   @JvmField
   @NotNull
   public final val BIOGAS_GENERATOR: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("biogas_generator", { 
      BiogasGeneratorBlock() as Block
   })

   @JvmField
   @NotNull
   public final val CHARGING_STATION: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("charging_station", { 
      ChargingStationBlock() as Block
   })

   @JvmField
   @NotNull
   public final val CREATIVE_CHARGING_STATION: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("creative_charging_station", { 
      CreativeChargingStationBlock() as Block
   })

   @JvmField
   @NotNull
   public final val FUMO_25: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("fumo_25", { 
      FuMO25Block() as Block
   })

   @JvmField
   @NotNull
   public final val SMALL_CONTAINER: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("small_container", { 
      SmallContainerBlock() as Block
   })

   @JvmField
   @NotNull
   public final val VEHICLE_DEPLOYER: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("vehicle_deployer", { 
      VehicleDeployerBlock() as Block
   })

   @JvmField
   @NotNull
   public final val AIRCRAFT_CATAPULT: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("aircraft_catapult", { 
      AircraftCatapultBlock() as Block
   })

   @JvmField
   @NotNull
   public final val CATAPULT_CONTROLLER: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("catapult_controller", { 
      CatapultControllerBlock() as Block
   })

   @JvmField
   @NotNull
   public final val SUPERB_ITEM_INTERFACE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("superb_item_interface", { 
      SuperbItemInterfaceBlock() as Block
   })

   @JvmField
   @NotNull
   public final val CREATIVE_SUPERB_ITEM_INTERFACE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("creative_superb_item_interface", { 
      CreativeSuperbItemInterfaceBlock() as Block
   })

   @JvmField
   @NotNull
   public final val LUCKY_CONTAINER: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("lucky_container", { 
      LuckyContainerBlock() as Block
   })

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_TABLE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("vehicle_assembling_table", { 
      VehicleAssemblingTableBlock() as Block
   })

   @JvmField
   @NotNull
   public final val BLUEPRINT_RESEARCH_TABLE: DeferredHolder<Block, out Block> = INSTANCE.registerBlock("blueprint_research_table", { 
      BlueprintResearchTableBlock() as Block
   })

   public fun registerBlock(name: String, block: () -> Block): DeferredHolder<Block, out Block> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         `$tmp0`() as Block
      })
      return var10000
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.BLOCK as Registry, "superbwarfare")
      REGISTRY = var10000
   }
}
