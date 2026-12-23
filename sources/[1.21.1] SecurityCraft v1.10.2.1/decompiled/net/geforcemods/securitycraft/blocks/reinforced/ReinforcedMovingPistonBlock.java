package net.geforcemods.securitycraft.blocks.reinforced;

import java.util.Collections;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.ReinforcedPistonMovingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ReinforcedMovingPistonBlock extends MovingPistonBlock {
   public ReinforcedMovingPistonBlock(Properties properties) {
      super(properties);
   }

   public static BlockEntity newMovingBlockEntity(
      BlockPos pos, BlockState state, BlockState movedState, CompoundTag tag, Direction direction, boolean extending, boolean shouldHeadBeRendered
   ) {
      return new ReinforcedPistonMovingBlockEntity(pos, state, movedState, tag, direction, extending, shouldHeadBeRendered);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, (BlockEntityType)SCContent.REINFORCED_PISTON_BLOCK_ENTITY.get(), ReinforcedPistonMovingBlockEntity::tick);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (state.getBlock() != newState.getBlock() && level.getBlockEntity(pos) instanceof ReinforcedPistonMovingBlockEntity pistonBlockEntity) {
         pistonBlockEntity.finalTick();
      }
   }

   public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
      BlockPos oppositePos = pos.relative(((Direction)state.getValue(FACING)).getOpposite());
      BlockState oppositeState = level.getBlockState(oppositePos);
      if (oppositeState.getBlock() instanceof ReinforcedPistonBaseBlock && (Boolean)oppositeState.getValue(PistonBaseBlock.EXTENDED)) {
         level.removeBlock(oppositePos, false);
      }
   }

   public List<ItemStack> getDrops(BlockState state, Builder builder) {
      return builder.getLevel().getBlockEntity(BlockPos.containing((Position)builder.getParameter(LootContextParams.ORIGIN))) instanceof ReinforcedPistonMovingBlockEntity be
         ? be.getMovedState().getDrops(builder)
         : Collections.emptyList();
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return level.getBlockEntity(pos) instanceof ReinforcedPistonMovingBlockEntity be ? be.getCollisionShape(level, pos) : Shapes.empty();
   }
}
