package com.raiiiden.doomsday_decoration.init;

import com.raiiiden.doomsday_decoration.DoomsdayDecorationMod;
import com.raiiiden.doomsday_decoration.block.entity.VehicleCollisionBlockEntity;
import com.raiiiden.doomsday_decoration.registry.ModRegistry;
import com.raiiiden.doomsday_decoration.registry.RegistryEntry;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DoomsdayDecorationModBlockEntities {
   public static final ModRegistry<BlockEntityType<?>> REGISTRY = new ModRegistry<>(Registries.BLOCK_ENTITY_TYPE);
   public static final RegistryEntry<BlockEntityType<?>> VEHICLE_COLLISION = register(
      "vehicle_collision", DoomsdayDecorationModBlocks.VEHICLE_COLLISION, VehicleCollisionBlockEntity::new
   );

   private static RegistryEntry<BlockEntityType<?>> register(
      String registryname, RegistryEntry<Block> block, BiFunction<BlockPos, BlockState, ? extends BlockEntity> factory
   ) {
      return REGISTRY.register(registryname, () -> DoomsdayDecorationMod.platform.blockEntityType(factory, block.get()));
   }
}
