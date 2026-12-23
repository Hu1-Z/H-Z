package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.blockentities.PanicButtonBlockEntity;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;

public class PanicButtonBlock extends ButtonBlock implements EntityBlock, SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape FLOOR_NS_POWERED = Block.box(3.0, 0.0, 5.0, 13.0, 1.0, 11.0);
   private static final VoxelShape FLOOR_NS_UNPOWERED = Block.box(3.0, 0.0, 5.0, 13.0, 2.0, 11.0);
   private static final VoxelShape FLOOR_EW_POWERED = Block.box(5.0, 0.0, 3.0, 11.0, 1.0, 13.0);
   private static final VoxelShape FLOOR_EW_UNPOWERED = Block.box(5.0, 0.0, 3.0, 11.0, 2.0, 13.0);
   private static final VoxelShape WALL_N_POWERED = Block.box(3.0, 5.0, 15.0, 13.0, 11.0, 16.0);
   private static final VoxelShape WALL_N_UNPOWERED = Block.box(3.0, 5.0, 14.0, 13.0, 11.0, 16.0);
   private static final VoxelShape WALL_S_POWERED = Block.box(3.0, 5.0, 0.0, 13.0, 11.0, 1.0);
   private static final VoxelShape WALL_S_UNPOWERED = Block.box(3.0, 5.0, 0.0, 13.0, 11.0, 2.0);
   private static final VoxelShape WALL_E_POWERED = Block.box(0.0, 5.0, 3.0, 1.0, 11.0, 13.0);
   private static final VoxelShape WALL_E_UNPOWERED = Block.box(0.0, 5.0, 3.0, 2.0, 11.0, 13.0);
   private static final VoxelShape WALL_W_POWERED = Block.box(15.0, 5.0, 3.0, 16.0, 11.0, 13.0);
   private static final VoxelShape WALL_W_UNPOWERED = Block.box(14.0, 5.0, 3.0, 16.0, 11.0, 13.0);
   private static final VoxelShape CEILING_NS_POWERED = Block.box(3.0, 15.0, 5.0, 13.0, 16.0, 11.0);
   private static final VoxelShape CEILING_NS_UNPOWERED = Block.box(3.0, 14.0, 5.0, 13.0, 16.0, 11.0);
   private static final VoxelShape CEILING_EW_POWERED = Block.box(5.0, 15.0, 3.0, 11.0, 16.0, 13.0);
   private static final VoxelShape CEILING_EW_UNPOWERED = Block.box(5.0, 14.0, 3.0, 11.0, 16.0, 13.0);
   private final float destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();

   public PanicButtonBlock(Properties properties, BlockSetType blockSetType, int ticksToStayPressed) {
      super(blockSetType, ticksToStayPressed, OwnableBlock.withReinforcedDestroyTime(properties));
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockState superState = super.getStateForPlacement(ctx);
      return superState != null
         ? (BlockState)superState.setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER)
         : null;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof PanicButtonBlockEntity be && (be.isOwnedBy(player) || be.isAllowed(player))) {
         boolean newPowered = !(Boolean)state.getValue(POWERED);
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, newPowered));
         this.playSound(player, level, pos, newPowered);

         this.notifyNeighbors(level, pos, switch ((AttachFace)state.getValue(FACE)) {
            case WALL -> (Direction)state.getValue(FACING);
            case CEILING -> Direction.DOWN;
            case FLOOR -> Direction.UP;
            default -> throw new MatchException(null, null);
         });
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.FAIL;
      }
   }

   private void notifyNeighbors(Level level, BlockPos pos, Direction facing) {
      level.updateNeighborsAt(pos, this);
      level.updateNeighborsAt(pos.relative(facing.getOpposite()), this);
   }

   public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
      BlockEntity be = level.getBlockEntity(pos);
      return be != null && be.triggerEvent(id, param);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((AttachFace)state.getValue(FACE)) {
         case WALL -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
                  yield state.getValue(POWERED) ? WALL_N_POWERED : WALL_N_UNPOWERED;
               case SOUTH:
                  yield state.getValue(POWERED) ? WALL_S_POWERED : WALL_S_UNPOWERED;
               case EAST:
                  yield state.getValue(POWERED) ? WALL_E_POWERED : WALL_E_UNPOWERED;
               case WEST:
                  yield state.getValue(POWERED) ? WALL_W_POWERED : WALL_W_UNPOWERED;
               default:
                  yield Shapes.block();
            }
         }
         case CEILING -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
               case SOUTH:
                  yield state.getValue(POWERED) ? CEILING_NS_POWERED : CEILING_NS_UNPOWERED;
               case EAST:
               case WEST:
                  yield state.getValue(POWERED) ? CEILING_EW_POWERED : CEILING_EW_UNPOWERED;
               default:
                  yield Shapes.block();
            }
         }
         case FLOOR -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
               case SOUTH:
                  yield state.getValue(POWERED) ? FLOOR_NS_POWERED : FLOOR_NS_UNPOWERED;
               case EAST:
               case WEST:
                  yield state.getValue(POWERED) ? FLOOR_EW_POWERED : FLOOR_EW_UNPOWERED;
               default:
                  yield Shapes.block();
            }
         }
         default -> Shapes.block();
      };
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return Shapes.empty();
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PanicButtonBlockEntity(pos, state);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{WATERLOGGED});
   }
}
