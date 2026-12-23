package com.railwayteam.railways.registry.neoforge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlockEntity;
import com.railwayteam.railways.content.fuel.tank.FuelTankBlockEntity;
import com.railwayteam.railways.content.fuel.tank.FuelTankRenderer;
import com.simibubi.create.content.contraptions.actors.psi.PSIVisual;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceRenderer;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

public class CRBlockEntitiesImpl {
   private static final CreateRegistrate REGISTRATE = Railways.registrate();
   public static final BlockEntityEntry<FuelTankBlockEntity> FUEL_TANK = REGISTRATE.blockEntity("fuel_tank", FuelTankBlockEntity::new)
      .validBlocks(new NonNullSupplier[]{CRBlocksImpl.FUEL_TANK})
      .renderer(() -> FuelTankRenderer::new)
      .register();
   public static final BlockEntityEntry<PortableFuelInterfaceBlockEntity> PORTABLE_FUEL_INTERFACE = REGISTRATE.blockEntity(
         "portable_fuel_interface", PortableFuelInterfaceBlockEntity::new
      )
      .visual(() -> PSIVisual::new)
      .validBlocks(new NonNullSupplier[]{CRBlocksImpl.PORTABLE_FUEL_INTERFACE})
      .renderer(() -> PortableStorageInterfaceRenderer::new)
      .register();

   public static void init() {
   }
}
