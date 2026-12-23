package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingSlidyBlockEntity;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSetSlidingBlockEntityPacket;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;

public class MovingSlidyBlock extends MovingPistonBlock {
   public MovingSlidyBlock(Properties properties) {
      super(properties);
   }

   public static MovingSlidyBlockEntity newMovingBlockEntity(BlockPos pos, BlockState blockState, BlockState movedState, Direction direction) {
      return new MovingSlidyBlockEntity(pos, blockState, movedState, direction, true, false);
   }

   public static boolean maybeMove(BlockState state, Level level, BlockPos pos, Direction direction) {
      BlockPos neighborPos = pos.relative(direction);
      BlockState neighbor = level.getBlockState(neighborPos);
      if (!neighbor.isAir() && neighbor.getPistonPushReaction() != PushReaction.DESTROY) {
         return false;
      }

      level.destroyBlock(neighborPos, true);
      move(state, level, pos, direction, neighborPos);
      if (!level.isClientSide) {
         level.playSound(null, pos, ModSounds.SLIDY_BLOCK_SLIDE.get(), SoundSource.BLOCKS, 1.0F, 1.1F + level.random.nextFloat() * 0.15F);
      }

      return true;
   }

   private static void move(BlockState state, Level level, BlockPos pos, Direction direction, BlockPos neighborPos) {
      BlockState newState = (BlockState)ModRegistry.MOVING_SLIDY_BLOCK.get().defaultBlockState().setValue(FACING, direction);
      level.setBlock(neighborPos, newState, 3);
      MovingSlidyBlockEntity be = newMovingBlockEntity(neighborPos, newState, state, direction);
      level.setBlockEntity(be);
      if (!level.isClientSide) {
         NetworkHelper.sendToAllClientPlayersInDefaultRange((ServerLevel)level, neighborPos, new ClientBoundSetSlidingBlockEntityPacket(be));
      }

      level.removeBlock(pos, true);
      level.setBlock(pos, (BlockState)ModRegistry.MOVING_SLIDY_BLOCK_SOURCE.get().defaultBlockState().setValue(BlockStateProperties.FACING, direction), 3);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
      return createTickerHelper(blockEntityType, ModRegistry.MOVING_SLIDY_BLOCK_TILE.get(), MovingSlidyBlockEntity::tick);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return null;
   }
}
