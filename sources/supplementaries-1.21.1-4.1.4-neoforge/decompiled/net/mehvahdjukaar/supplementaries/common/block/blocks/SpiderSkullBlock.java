package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.common.block.tiles.SpiderSkullBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SkullBlock.Type;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SpiderSkullBlock extends SkullBlock {
   public static final Type TYPE = () -> "supplementaries_spider_skull";

   public SpiderSkullBlock(Properties properties) {
      super(TYPE, properties);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SpiderSkullBlockTile(pos, state);
   }
}
