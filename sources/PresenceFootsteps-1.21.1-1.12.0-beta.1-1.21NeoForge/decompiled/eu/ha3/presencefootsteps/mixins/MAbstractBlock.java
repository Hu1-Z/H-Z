package eu.ha3.presencefootsteps.mixins;

import eu.ha3.presencefootsteps.PresenceFootsteps;
import eu.ha3.presencefootsteps.api.DerivedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Block.class)
abstract class MAbstractBlock extends BlockBehaviour implements DerivedBlock {
   MAbstractBlock() {
      super(null);
   }

   @Override
   public BlockState getBaseBlockState() {
      Block baseBlock = ((DerivedBlock.Settings)this.properties).getBaseBlock();
      if (baseBlock == null) {
         baseBlock = PresenceFootsteps.getInstance().engine.getIsolator().heuristics().getMostSimilar((Block)this);
      }

      return (baseBlock == null ? Blocks.AIR : baseBlock).defaultBlockState();
   }
}
