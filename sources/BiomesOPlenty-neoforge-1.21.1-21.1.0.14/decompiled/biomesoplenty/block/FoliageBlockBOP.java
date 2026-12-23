package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FoliageBlockBOP extends BushBlock {
   public static final MapCodec<FoliageBlockBOP> CODEC = simpleCodec(FoliageBlockBOP::new);
   protected static final VoxelShape NORMAL = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);
   protected static final VoxelShape SHORT = Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);

   public FoliageBlockBOP(Properties properties) {
      super(properties);
   }

   public MapCodec<FoliageBlockBOP> codec() {
      return CODEC;
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext selectionContext) {
      Block block = state.getBlock();
      return block == BOPBlocks.DESERT_GRASS ? SHORT : NORMAL;
   }

   public void playerDestroy(Level worldIn, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity te, ItemStack stack) {
      if (!worldIn.isClientSide && stack.getItem() == Items.SHEARS) {
         player.awardStat(Stats.BLOCK_MINED.get(this));
         player.causeFoodExhaustion(0.005F);
         popResource(worldIn, pos, new ItemStack(this));
      } else {
         super.playerDestroy(worldIn, player, pos, state, te, stack);
      }
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      BlockState groundState = worldIn.getBlockState(pos.below());
      Block ground = groundState.getBlock();
      if (this == BOPBlocks.SPROUT) {
         return groundState.isFaceSturdy(worldIn, pos.below(), Direction.UP) || super.canSurvive(state, worldIn, pos);
      } else if (this == BOPBlocks.DUNE_GRASS) {
         return ground == Blocks.SAND
            || ground == Blocks.RED_SAND
            || ground == BOPBlocks.WHITE_SAND
            || ground == BOPBlocks.ORANGE_SAND
            || ground == BOPBlocks.BLACK_SAND;
      } else if (this != BOPBlocks.DESERT_GRASS && this != BOPBlocks.DEAD_GRASS) {
         return this != BOPBlocks.ENDERPHYTE
            ? super.canSurvive(state, worldIn, pos)
            : ground == BOPBlocks.ALGAL_END_STONE || ground == BOPBlocks.UNMAPPED_END_STONE || ground == BOPBlocks.NULL_END_STONE || ground == Blocks.END_STONE;
      } else {
         return ground == BOPBlocks.DRIED_SALT
            || ground == Blocks.GRAVEL
            || ground == Blocks.SAND
            || ground == Blocks.RED_SAND
            || ground == BOPBlocks.WHITE_SAND
            || ground == BOPBlocks.ORANGE_SAND
            || ground == BOPBlocks.BLACK_SAND
            || ground == Blocks.NETHERRACK
            || super.canSurvive(state, worldIn, pos);
      }
   }
}
