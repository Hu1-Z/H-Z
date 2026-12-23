package com.tryken.trydeas_meleez.block;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class PriedIronTrapDoorBlock extends TrapDoorBlock {
   public PriedIronTrapDoorBlock() {
      super(
         PriedIronDoorBlock.PRIED_IRON_SET_TYPE,
         Properties.ofFullCopy(Blocks.IRON_TRAPDOOR).mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F).noOcclusion()
      );
   }
}
