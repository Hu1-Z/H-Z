package net.geforcemods.securitycraft.api;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public interface IReinforcedBlock {
   Map<Block, Block> VANILLA_TO_SECURITYCRAFT = new LinkedHashMap<>();
   Map<Block, Block> SECURITYCRAFT_TO_VANILLA = new LinkedHashMap<>();

   Block getVanillaBlock();

   default BlockState convertToReinforced(Level level, BlockPos pos, BlockState vanillaState) {
      BlockState defaultBlockState = ((Block)this).defaultBlockState();

      for (Property property : vanillaState.getProperties()) {
         if (defaultBlockState.hasProperty(property)) {
            defaultBlockState = (BlockState)defaultBlockState.setValue(property, vanillaState.getValue(property));
         }
      }

      return defaultBlockState;
   }

   default BlockState convertToVanilla(Level level, BlockPos pos, BlockState reinforcedState) {
      BlockState defaultBlockState = this.getVanillaBlock().defaultBlockState();

      for (Property property : reinforcedState.getProperties()) {
         if (defaultBlockState.hasProperty(property)) {
            defaultBlockState = (BlockState)defaultBlockState.setValue(property, reinforcedState.getValue(property));
         }
      }

      return defaultBlockState;
   }
}
