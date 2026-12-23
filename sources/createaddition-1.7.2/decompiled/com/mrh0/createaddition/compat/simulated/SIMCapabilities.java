package com.mrh0.createaddition.compat.simulated;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;

public class SIMCapabilities {
   public static void registerBECapabilities(RegisterCapabilitiesEvent event) {
      BlockEntityType<?> dockType = (BlockEntityType<?>)BuiltInRegistries.BLOCK_ENTITY_TYPE
         .get(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("simulated", "docking_connector")));
      if (dockType != null) {
         event.registerBlockEntity(EnergyStorage.BLOCK, dockType, (be, side) -> ((DockingConnectorBEAccess)be).getEnergyStorage());
      }
   }
}
