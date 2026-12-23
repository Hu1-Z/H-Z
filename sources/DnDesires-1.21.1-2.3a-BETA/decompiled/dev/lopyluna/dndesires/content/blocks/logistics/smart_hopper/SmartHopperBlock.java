package dev.lopyluna.dndesires.content.blocks.logistics.smart_hopper;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class SmartHopperBlock extends Block implements IWrenchable, IBE<SmartHopperBE> {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final DirectionProperty FACING = BlockStateProperties.FACING_HOPPER;
   public static AABB SUCK_AABB = (AABB)Block.box(0.0, 11.0, 0.0, 16.0, 32.0, 16.0).toAabbs().getFirst();
   private static final VoxelShape TOP = Block.box(0.0, 10.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape FUNNEL = Block.box(2.0, 4.0, 2.0, 14.0, 10.0, 14.0);
   private static final VoxelShape CONVEX_BASE = Shapes.or(FUNNEL, TOP);
   private static final VoxelShape INSIDE = box(3.0, 12.0, 3.0, 13.0, 16.0, 13.0);
   private static final VoxelShape BASE = Shapes.join(CONVEX_BASE, INSIDE, BooleanOp.ONLY_FIRST);
   private static final VoxelShape DOWN_SHAPE = Shapes.or(BASE, Block.box(5.0, 0.0, 5.0, 11.0, 4.0, 11.0));
   private static final VoxelShape EAST_SHAPE = Shapes.or(BASE, Block.box(13.0, 4.0, 5.0, 18.0, 10.0, 11.0));
   private static final VoxelShape NORTH_SHAPE = Shapes.or(BASE, Block.box(5.0, 4.0, -2.0, 11.0, 10.0, 2.0));
   private static final VoxelShape SOUTH_SHAPE = Shapes.or(BASE, Block.box(5.0, 4.0, 14.0, 11.0, 10.0, 18.0));
   private static final VoxelShape WEST_SHAPE = Shapes.or(BASE, Block.box(-2.0, 4.0, 5.0, 2.0, 10.0, 11.0));
   private static final VoxelShape DOWN_INTERACTION_SHAPE = INSIDE;
   private static final VoxelShape EAST_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(12.0, 8.0, 6.0, 16.0, 10.0, 10.0));
   private static final VoxelShape NORTH_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(6.0, 8.0, 0.0, 10.0, 10.0, 4.0));
   private static final VoxelShape SOUTH_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(6.0, 8.0, 12.0, 10.0, 10.0, 16.0));
   private static final VoxelShape WEST_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(0.0, 8.0, 6.0, 4.0, 10.0, 10.0));

   public SmartHopperBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.DOWN)).setValue(POWERED, false));
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      Direction face = context.getClickedFace();
      if (face.getAxis() != Axis.Y) {
         return InteractionResult.PASS;
      }

      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState rotated = this.getRotatedBlockState(state, face);
      if (!rotated.canSurvive(level, pos)) {
         return InteractionResult.PASS;
      }

      KineticBlockEntity.switchToBlockState(level, pos, this.updateAfterWrenched(rotated, context));
      if (level.getBlockState(pos) != state) {
         AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos, 1.0F, level.random.nextFloat() + 0.5F);
      }

      return InteractionResult.SUCCESS;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction direction = context.getClickedFace().getOpposite();
      return (BlockState)this.defaultBlockState().setValue(FACING, direction.getAxis() == Axis.Y ? Direction.DOWN : direction);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWERED, FACING});
   }

   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (!oldState.is(state.getBlock())) {
         this.checkPoweredState(level, pos, state);
      }
   }

   @NotNull
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (!level.isClientSide) {
         if (level.getBlockEntity(pos) instanceof SmartHopperBE be) {
            player.openMenu(be);
         }

         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      this.checkPoweredState(level, pos, state);
   }

   private void checkPoweredState(Level level, BlockPos pos, BlockState state) {
      boolean flag = level.hasNeighborSignal(pos);
      if (flag != (Boolean)state.getValue(POWERED)) {
         level.setBlock(pos, (BlockState)state.setValue(POWERED, flag), 2);
         if (level.getBlockEntity(pos) instanceof SmartHopperBE be) {
            be.invVersionTracker.reset();
            be.notifyUpdate();
         }
      }
   }

   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (entity instanceof ItemEntity itemEntity && level.getBlockEntity(pos) instanceof SmartHopperBE be) {
         if (be.inv == null) {
            return;
         }

         ItemStack stack = itemEntity.getItem();
         if (!stack.isEmpty() && entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()).intersects(SUCK_AABB)) {
            if (be.cantAcceptItem(stack, state)) {
               return;
            }

            itemEntity.setItem(be.handleExtracting(stack, state));
         }
      }
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      IBE.onRemove(state, level, pos, newState);
      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   public Class<SmartHopperBE> getBlockEntityClass() {
      return SmartHopperBE.class;
   }

   public BlockEntityType<? extends SmartHopperBE> getBlockEntityType() {
      return (BlockEntityType<? extends SmartHopperBE>)DesiresBETypes.SMART_HOPPER.get();
   }

   protected boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   protected int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof SmartHopperBE be ? AbstractContainerMenu.getRedstoneSignalFromContainer(be.inv) : 0;
   }

   @NotNull
   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   @NotNull
   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @NotNull
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case DOWN -> DOWN_SHAPE;
         case NORTH -> NORTH_SHAPE;
         case SOUTH -> SOUTH_SHAPE;
         case WEST -> WEST_SHAPE;
         case EAST -> EAST_SHAPE;
         default -> BASE;
      };
   }

   @NotNull
   protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return switch ((Direction)state.getValue(FACING)) {
         case DOWN -> DOWN_INTERACTION_SHAPE;
         case NORTH -> NORTH_INTERACTION_SHAPE;
         case SOUTH -> SOUTH_INTERACTION_SHAPE;
         case WEST -> WEST_INTERACTION_SHAPE;
         case EAST -> EAST_INTERACTION_SHAPE;
         default -> INSIDE;
      };
   }
}
