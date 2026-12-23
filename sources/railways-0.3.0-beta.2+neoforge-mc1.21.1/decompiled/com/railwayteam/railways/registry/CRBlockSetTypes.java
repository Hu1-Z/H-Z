package com.railwayteam.railways.registry;

import com.railwayteam.railways.mixin.AccessorBlockSetType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockSetType.PressurePlateSensitivity;

public class CRBlockSetTypes {
   public static final BlockSetType LOCOMETAL = register(
      new BlockSetType(
         "railways:locometal",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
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

   private static BlockSetType register(BlockSetType value) {
      return AccessorBlockSetType.invokeRegister(value);
   }

   public static void register() {
   }
}
