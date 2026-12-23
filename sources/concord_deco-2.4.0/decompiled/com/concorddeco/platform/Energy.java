package com.concorddeco.platform;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class Energy {
   private Energy() {
   }

   @Nullable
   public static IEnergyStorage find(Level level, BlockPos pos, Direction side) {
      return (IEnergyStorage)level.getCapability(EnergyStorage.BLOCK, pos, side);
   }

   @SafeVarargs
   public static void register(IEventBus modEventBus, Supplier<? extends BlockEntityType<? extends Energy.Holder>>... types) {
      modEventBus.addListener(RegisterCapabilitiesEvent.class, event -> {
         for (Supplier<? extends BlockEntityType<? extends Energy.Holder>> type : types) {
            event.registerBlockEntity(EnergyStorage.BLOCK, type.get(), (entity, side) -> ((Energy.Holder)entity).energyStorage());
         }
      });
   }

   public interface Holder {
      IEnergyStorage energyStorage();
   }
}
