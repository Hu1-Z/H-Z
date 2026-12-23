package net.geforcemods.securitycraft.blocks;

import java.util.List;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.blockentities.ProjectorBlockEntity;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ProjectorBlock extends DisguisableBlock {
   private static final MutableComponent TOOLTIP = Component.translatable("tooltip.securitycraft:projector").setStyle(Utils.GRAY_STYLE);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
   private static final VoxelShape FLOOR_NORTH = Shapes.or(
      Block.box(12.0, 0.0, 12.0, 15.0, 2.0, 15.0),
      new VoxelShape[]{
         Block.box(1.0, 2.0, 1.0, 15.0, 7.0, 15.0),
         Block.box(9.0, 2.0, 15.0, 14.0, 7.0, 16.0),
         Block.box(12.0, 0.0, 1.0, 15.0, 2.0, 4.0),
         Block.box(1.0, 0.0, 1.0, 4.0, 2.0, 4.0),
         Block.box(1.0, 0.0, 12.0, 4.0, 2.0, 15.0)
      }
   );
   private static final VoxelShape FLOOR_SOUTH = Shapes.or(
      Block.box(1.0, 0.0, 1.0, 4.0, 2.0, 4.0),
      new VoxelShape[]{
         Block.box(1.0, 2.0, 1.0, 15.0, 7.0, 15.0),
         Block.box(2.0, 2.0, 0.0, 7.0, 7.0, 1.0),
         Block.box(1.0, 0.0, 12.0, 4.0, 2.0, 15.0),
         Block.box(12.0, 0.0, 12.0, 15.0, 2.0, 15.0),
         Block.box(12.0, 0.0, 1.0, 15.0, 2.0, 4.0)
      }
   );
   private static final VoxelShape FLOOR_WEST = Shapes.or(
      Block.box(12.0, 0.0, 1.0, 15.0, 2.0, 4.0),
      new VoxelShape[]{
         Block.box(1.0, 2.0, 1.0, 15.0, 7.0, 15.0),
         Block.box(15.0, 2.0, 2.0, 16.0, 7.0, 7.0),
         Block.box(1.0, 0.0, 1.0, 4.0, 2.0, 4.0),
         Block.box(1.0, 0.0, 12.0, 4.0, 2.0, 15.0),
         Block.box(12.0, 0.0, 12.0, 15.0, 2.0, 15.0)
      }
   );
   private static final VoxelShape FLOOR_EAST = Shapes.or(
      Block.box(1.0, 0.0, 12.0, 4.0, 2.0, 15.0),
      new VoxelShape[]{
         Block.box(1.0, 2.0, 1.0, 15.0, 7.0, 15.0),
         Block.box(0.0, 2.0, 9.0, 1.0, 7.0, 14.0),
         Block.box(12.0, 0.0, 12.0, 15.0, 2.0, 15.0),
         Block.box(12.0, 0.0, 1.0, 15.0, 2.0, 4.0),
         Block.box(1.0, 0.0, 1.0, 4.0, 2.0, 4.0)
      }
   );
   private static final VoxelShape CEILING_NORTH = Shapes.or(
      Block.box(1.0, 6.0, 1.0, 15.0, 11.0, 15.0), new VoxelShape[]{Block.box(9.0, 6.0, 15.0, 14.0, 11.0, 16.0), Block.box(7.0, 11.0, 4.0, 9.0, 16.0, 6.0)}
   );
   private static final VoxelShape CEILING_SOUTH = Shapes.or(
      Block.box(1.0, 6.0, 1.0, 15.0, 11.0, 15.0), new VoxelShape[]{Block.box(2.0, 6.0, 0.0, 7.0, 11.0, 1.0), Block.box(7.0, 11.0, 10.0, 9.0, 16.0, 12.0)}
   );
   private static final VoxelShape CEILING_WEST = Shapes.or(
      Block.box(1.0, 6.0, 1.0, 15.0, 11.0, 15.0), new VoxelShape[]{Block.box(15.0, 6.0, 2.0, 16.0, 11.0, 7.0), Block.box(4.0, 11.0, 7.0, 6.0, 16.0, 9.0)}
   );
   private static final VoxelShape CEILING_EAST = Shapes.or(
      Block.box(1.0, 6.0, 1.0, 15.0, 11.0, 15.0), new VoxelShape[]{Block.box(0.0, 6.0, 9.0, 1.0, 11.0, 14.0), Block.box(10.0, 11.0, 7.0, 12.0, 16.0, 9.0)}
   );

   public ProjectorBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(HANGING, false))
            .setValue(WATERLOGGED, false)
      );
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      if (disguisedState.getBlock() != this) {
         return disguisedState.getShape(level, pos, ctx);
      }

      if (!(Boolean)disguisedState.getValue(HANGING)) {
         return switch ((Direction)disguisedState.getValue(FACING)) {
            case NORTH -> FLOOR_NORTH;
            case EAST -> FLOOR_EAST;
            case SOUTH -> FLOOR_SOUTH;
            case WEST -> FLOOR_WEST;
            default -> Shapes.block();
         };
      } else {
         return switch ((Direction)disguisedState.getValue(FACING)) {
            case NORTH -> CEILING_NORTH;
            case EAST -> CEILING_EAST;
            case SOUTH -> CEILING_SOUTH;
            case WEST -> CEILING_WEST;
            default -> Shapes.block();
         };
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof ProjectorBlockEntity be) {
         boolean var8 = be.isOwnedBy(player);
         if (!level.isClientSide && var8) {
            player.openMenu(be);
         }

         return var8 ? InteractionResult.SUCCESS : InteractionResult.FAIL;
      } else {
         return InteractionResult.FAIL;
      }
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return direction != null && direction.getAxis() != Axis.Y;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ProjectorBlockEntity be) {
         LevelUtils.addScheduledTask(level, () -> level.addFreshEntity(new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), be.getStackInSlot(36))));
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof ProjectorBlockEntity be && be.isActivatedByRedstone()) {
         be.setActive(level.hasNeighborSignal(pos));
         level.sendBlockUpdated(pos, state, state, 3);
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      if (!level.hasNeighborSignal(pos) && level.getBlockEntity(pos) instanceof ProjectorBlockEntity be && be.isActivatedByRedstone()) {
         be.setActive(false);
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)((BlockState)super.getStateForPlacement(ctx).setValue(FACING, ctx.getHorizontalDirection().getOpposite()))
         .setValue(HANGING, ctx.getClickedFace() == Direction.DOWN);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, HANGING, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ProjectorBlockEntity(pos, state);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(TOOLTIP);
   }
}
