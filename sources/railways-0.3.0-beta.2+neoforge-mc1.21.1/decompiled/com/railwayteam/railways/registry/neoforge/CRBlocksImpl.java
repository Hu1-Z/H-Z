package com.railwayteam.railways.registry.neoforge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlock;
import com.railwayteam.railways.content.fuel.tank.FuelTankBlock;
import com.railwayteam.railways.content.fuel.tank.FuelTankGenerator;
import com.railwayteam.railways.content.fuel.tank.FuelTankItem;
import com.railwayteam.railways.content.fuel.tank.FuelTankModel;
import com.railwayteam.railways.content.fuel.tank.FuelTankMovementBehavior;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceMovement;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.ModelGen;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class CRBlocksImpl {
   private static final CreateRegistrate REGISTRATE = Railways.registrate();
   public static final BlockEntry<FuelTankBlock> FUEL_TANK = ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                        "fuel_tank", FuelTankBlock::new
                     )
                     .initialProperties(SharedProperties::copperMetal)
                     .properties(Properties::noOcclusion)
                     .properties(p -> p.isRedstoneConductor((p1, p2, p3) -> true))
                     .transform(TagGen.pickaxeOnly()))
                  .blockstate(new FuelTankGenerator()::generate)
                  .onRegister(CreateRegistrate.blockModel(() -> FuelTankModel::standard)))
               .transform(MountedFluidStorageType.mountedFluidStorage(CRMountedStorageTypesImpl.FUEL_TANK)))
            .onRegister(MovementBehaviour.movementBehaviour(new FuelTankMovementBehavior())))
         .addLayer(() -> RenderType::cutoutMipped)
         .item(FuelTankItem::new)
         .model(AssetLookup.customBlockItemModel(new String[]{"_", "block_single_window"}))
         .build())
      .register();
   public static final BlockEntry<PortableFuelInterfaceBlock> PORTABLE_FUEL_INTERFACE = ((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(
                  "portable_fuel_interface", PortableFuelInterfaceBlock::new
               )
               .initialProperties(SharedProperties::copperMetal)
               .properties(p -> p.mapColor(MapColor.TERRACOTTA_LIGHT_GRAY))
               .transform(TagGen.axeOrPickaxe()))
            .blockstate((c, p) -> p.directionalBlock((Block)c.get(), AssetLookup.partialBaseModel(c, p, new String[0])))
            .onRegister(MovementBehaviour.movementBehaviour(new PortableStorageInterfaceMovement())))
         .item()
         .tag(new TagKey[]{AllItemTags.CONTRAPTION_CONTROLLED.tag})
         .transform(ModelGen.customItemModel()))
      .register();

   public static void init() {
   }
}
