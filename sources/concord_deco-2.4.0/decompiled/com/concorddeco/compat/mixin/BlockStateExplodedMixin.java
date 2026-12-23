package com.concorddeco.compat.mixin;

import com.concorddeco.block.Blastproof;
import com.concorddeco.compat.SuperbWarfare;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockState.class)
public abstract class BlockStateExplodedMixin implements IBlockStateExtension {
   public void onBlockExploded(Level level, BlockPos pos, Explosion explosion) {
      BlockState state = (BlockState)this;
      if (!SuperbWarfare.isFrom(explosion) || !Blastproof.is(state)) {
         state.getBlock().onBlockExploded(state, level, pos, explosion);
      }
   }
}
