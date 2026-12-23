package com.raiiiden.doomsday_decoration.block;

import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockSetType.PressurePlateSensitivity;

public class DecoPressurePlateBlock extends PressurePlateBlock {
   private static final BlockSetType IRON_MOBS_ONLY = new BlockSetType(
      "doomsday_decoration:iron_mobs_only",
      BlockSetType.IRON.canOpenByHand(),
      BlockSetType.IRON.canOpenByWindCharge(),
      BlockSetType.IRON.canButtonBeActivatedByArrows(),
      PressurePlateSensitivity.MOBS,
      BlockSetType.IRON.soundType(),
      BlockSetType.IRON.doorClose(),
      BlockSetType.IRON.doorOpen(),
      BlockSetType.IRON.trapdoorClose(),
      BlockSetType.IRON.trapdoorOpen(),
      BlockSetType.IRON.pressurePlateClickOff(),
      BlockSetType.IRON.pressurePlateClickOn(),
      BlockSetType.IRON.buttonClickOff(),
      BlockSetType.IRON.buttonClickOn()
   );

   public DecoPressurePlateBlock(Properties props) {
      super(IRON_MOBS_ONLY, props);
   }
}
