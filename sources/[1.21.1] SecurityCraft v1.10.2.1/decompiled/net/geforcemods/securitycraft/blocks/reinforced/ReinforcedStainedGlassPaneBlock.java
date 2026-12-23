package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ReinforcedStainedGlassPaneBlock extends ReinforcedPaneBlock implements BeaconBeamBlock {
   public ReinforcedStainedGlassPaneBlock(Properties properties, Block vB) {
      super(properties, vB);
   }

   public DyeColor getColor() {
      return this.getVanillaBlock() instanceof BeaconBeamBlock beaconBeamBlock ? beaconBeamBlock.getColor() : DyeColor.WHITE;
   }
}
