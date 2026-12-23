package com.tryken.trydeas_meleez.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockSetType.PressurePlateSensitivity;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;

public class PriedIronDoorBlock extends DoorBlock {
   public static final BlockSetType PRIED_IRON_SET_TYPE = BlockSetType.register(
      new BlockSetType(
         "trydeas_meleez:pried_iron",
         true,
         true,
         false,
         PressurePlateSensitivity.MOBS,
         SoundType.METAL,
         SoundEvents.IRON_DOOR_CLOSE,
         SoundEvents.IRON_DOOR_OPEN,
         SoundEvents.IRON_TRAPDOOR_CLOSE,
         SoundEvents.IRON_TRAPDOOR_OPEN,
         SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.STONE_BUTTON_CLICK_OFF,
         SoundEvents.STONE_BUTTON_CLICK_ON
      )
   );

   public PriedIronDoorBlock() {
      super(PRIED_IRON_SET_TYPE, Properties.ofFullCopy(Blocks.IRON_DOOR).mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F).noOcclusion());
   }

   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, Mob mob) {
      return state.getValue(OPEN) ? PathType.DOOR_OPEN : PathType.DOOR_WOOD_CLOSED;
   }

   public boolean isPathfindable(BlockState state, PathComputationType type) {
      return switch (type) {
         case LAND, AIR -> state.getValue(OPEN);
         case WATER -> false;
         default -> throw new MatchException(null, null);
      };
   }
}
