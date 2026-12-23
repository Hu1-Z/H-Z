package eu.ha3.presencefootsteps.mixins;

import eu.ha3.presencefootsteps.api.DerivedBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StairBlock.class)
abstract class MStairsBlock implements DerivedBlock {
   @Accessor("baseState")
   @Override
   public abstract BlockState getBaseBlockState();
}
