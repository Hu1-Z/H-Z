package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.block.entity.BiogasGeneratorBlockEntity
import com.atsuishio.superbwarfare.block.entity.BlueprintResearchTableBlockEntity
import com.atsuishio.superbwarfare.block.entity.ChargingStationBlockEntity
import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity
import com.atsuishio.superbwarfare.block.entity.CreativeChargingStationBlockEntity
import com.atsuishio.superbwarfare.block.entity.CreativeSuperbItemInterfaceBlockEntity
import com.atsuishio.superbwarfare.block.entity.FuMO25BlockEntity
import com.atsuishio.superbwarfare.block.entity.LuckyContainerBlockEntity
import com.atsuishio.superbwarfare.block.entity.SmallContainerBlockEntity
import com.atsuishio.superbwarfare.block.entity.SuperbItemInterfaceBlockEntity
import com.atsuishio.superbwarfare.block.entity.VehicleAssemblingTableBlockEntity
import com.atsuishio.superbwarfare.block.entity.VehicleDeployerBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.entity.BlockEntityType.Builder
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModBlockEntities {
   @JvmField
   @NotNull
   public final val REGISTRY: DeferredRegister<BlockEntityType<*>>

   @JvmField
   @NotNull
   public final val CONTAINER: DeferredHolder<BlockEntityType<*>, BlockEntityType<ContainerBlockEntity>> = INSTANCE.registerBlockEntity("container", { 
      Builder.of({ pos: BlockPos, state: BlockState ->
         ContainerBlockEntity(pos, state)
      }, arrayOf(ModBlocks.CONTAINER.get())).build(null)
   })

   @JvmField
   @NotNull
   public final val CHARGING_STATION: DeferredHolder<BlockEntityType<*>, BlockEntityType<ChargingStationBlockEntity>> =
      INSTANCE.registerBlockEntity("charging_station", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            ChargingStationBlockEntity(pos, state)
         }, arrayOf(ModBlocks.CHARGING_STATION.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val CREATIVE_CHARGING_STATION: DeferredHolder<BlockEntityType<*>, BlockEntityType<CreativeChargingStationBlockEntity>> =
      INSTANCE.registerBlockEntity("creative_charging_station", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            CreativeChargingStationBlockEntity(pos, state)
         }, arrayOf(ModBlocks.CREATIVE_CHARGING_STATION.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val FUMO_25: DeferredHolder<BlockEntityType<*>, BlockEntityType<FuMO25BlockEntity>> = INSTANCE.registerBlockEntity("fumo_25", { 
      Builder.of({ pos: BlockPos, state: BlockState ->
         FuMO25BlockEntity(pos, state)
      }, arrayOf(ModBlocks.FUMO_25.get())).build(null)
   })

   @JvmField
   @NotNull
   public final val SMALL_CONTAINER: DeferredHolder<BlockEntityType<*>, BlockEntityType<SmallContainerBlockEntity>> =
      INSTANCE.registerBlockEntity("small_container", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            SmallContainerBlockEntity(pos, state)
         }, arrayOf(ModBlocks.SMALL_CONTAINER.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val VEHICLE_DEPLOYER: DeferredHolder<BlockEntityType<*>, BlockEntityType<VehicleDeployerBlockEntity>> =
      INSTANCE.registerBlockEntity("vehicle_deployer", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            VehicleDeployerBlockEntity(pos, state)
         }, arrayOf(ModBlocks.VEHICLE_DEPLOYER.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val SUPERB_ITEM_INTERFACE: DeferredHolder<BlockEntityType<*>, BlockEntityType<SuperbItemInterfaceBlockEntity>> =
      INSTANCE.registerBlockEntity("superb_item_interface", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            SuperbItemInterfaceBlockEntity(pos, state)
         }, arrayOf(ModBlocks.SUPERB_ITEM_INTERFACE.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val CREATIVE_SUPERB_ITEM_INTERFACE: DeferredHolder<BlockEntityType<*>, BlockEntityType<CreativeSuperbItemInterfaceBlockEntity>> =
      INSTANCE.registerBlockEntity("creative_superb_item_interface", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            CreativeSuperbItemInterfaceBlockEntity(pos, state)
         }, arrayOf(ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val LUCKY_CONTAINER: DeferredHolder<BlockEntityType<*>, BlockEntityType<LuckyContainerBlockEntity>> =
      INSTANCE.registerBlockEntity("lucky_container", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            LuckyContainerBlockEntity(pos, state)
         }, arrayOf(ModBlocks.LUCKY_CONTAINER.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_TABLE: DeferredHolder<BlockEntityType<*>, BlockEntityType<VehicleAssemblingTableBlockEntity>> =
      INSTANCE.registerBlockEntity("vehicle_assembling_table", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            VehicleAssemblingTableBlockEntity(pos, state)
         }, arrayOf(ModBlocks.VEHICLE_ASSEMBLING_TABLE.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val BLUEPRINT_RESEARCH_TABLE: DeferredHolder<BlockEntityType<*>, BlockEntityType<BlueprintResearchTableBlockEntity>> =
      INSTANCE.registerBlockEntity("blueprint_research_table", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            BlueprintResearchTableBlockEntity(pos, state)
         }, arrayOf(ModBlocks.BLUEPRINT_RESEARCH_TABLE.get())).build(null)
      })

   @JvmField
   @NotNull
   public final val BIOGAS_GENERATOR: DeferredHolder<BlockEntityType<*>, BlockEntityType<BiogasGeneratorBlockEntity>> =
      INSTANCE.registerBlockEntity("biogas_generator", { 
         Builder.of({ pos: BlockPos, state: BlockState ->
            BiogasGeneratorBlockEntity(pos, state)
         }, arrayOf(ModBlocks.BIOGAS_GENERATOR.get())).build(null)
      })

   private fun <T : BlockEntityType<*>> registerBlockEntity(id: String, blockEntity: () -> T): DeferredHolder<BlockEntityType<*>, T> {
      val var10000: DeferredHolder = REGISTRY.register(id, { 
         `$tmp0`() as BlockEntityType
      })
      return var10000
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, "superbwarfare")
      REGISTRY = var10000
   }
}
