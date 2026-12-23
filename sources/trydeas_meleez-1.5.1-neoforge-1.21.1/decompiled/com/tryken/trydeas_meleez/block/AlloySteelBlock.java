package com.tryken.trydeas_meleez.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class AlloySteelBlock extends Block {
   public AlloySteelBlock() {
      super(
         Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .strength(5.0F, 6.0F)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> 0)
            .pushReaction(PushReaction.NORMAL)
      );
   }
}
