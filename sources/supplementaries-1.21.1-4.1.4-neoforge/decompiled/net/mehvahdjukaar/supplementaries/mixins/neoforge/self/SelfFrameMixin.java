package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FrameBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FrameBlock.class)
public abstract class SelfFrameMixin extends Block {
   protected SelfFrameMixin(Properties arg) {
      super(arg);
   }

   public float getEnchantPowerBonus(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockEntity(pos) instanceof FrameBlockTile tile ? tile.getHeldBlock().getEnchantPowerBonus(world, pos) : 0.0F;
   }
}
