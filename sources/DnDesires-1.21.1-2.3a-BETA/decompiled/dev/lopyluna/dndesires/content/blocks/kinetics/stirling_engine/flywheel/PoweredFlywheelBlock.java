package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.flywheel;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.flywheel.FlywheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.AbstractShaftBlock;
import dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.StirlingEngineBlock;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class PoweredFlywheelBlock extends AbstractShaftBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

   public PoweredFlywheelBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{FACING}));
   }

   @NotNull
   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)super.rotate(state, rot).setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
      return face == ((Direction)state.getValue(FACING)).getOpposite();
   }

   @NotNull
   protected BlockState mirror(BlockState state, Mirror mirror) {
      return super.mirror(state, mirror).rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @NotNull
   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return AllBlocks.FLYWHEEL.asStack();
   }

   public void simpleTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, Direction pDirection, Axis pAxis) {
      if (pAxis != pDirection.getAxis()) {
         pState.setValue(AXIS, pDirection.getAxis());
      }

      if (!stillValid(pState, pLevel, pPos)) {
         pLevel.setBlock(pPos, (BlockState)AllBlocks.FLYWHEEL.getDefaultState().setValue(FlywheelBlock.AXIS, pAxis), 3);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction direction = this.getPreferredHorizontalFacing(context);
      BlockState state = this.defaultBlockState();
      if (direction != null) {
         ((BlockState)state.setValue(FACING, direction)).setValue(AXIS, direction.getAxis());
      }

      return this.withWater(state, context);
   }

   public Direction getPreferredHorizontalFacing(BlockPlaceContext context) {
      Direction preferSide = null;

      for (Direction side : Iterate.horizontalDirections) {
         BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(side));
         if (blockState.getBlock() instanceof IRotate
            && ((IRotate)blockState.getBlock()).hasShaftTowards(context.getLevel(), context.getClickedPos().relative(side), blockState, side.getOpposite())) {
            if (preferSide != null && preferSide.getAxis() != side.getAxis()) {
               preferSide = null;
               break;
            }

            preferSide = side;
         }
      }

      return preferSide;
   }

   public boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos) {
      return stillValid(pState, pLevel, pPos);
   }

   public static boolean stillValid(BlockState pState, LevelReader pLevel, BlockPos pPos) {
      for (Direction d : Iterate.directions) {
         if (d.getAxis() != pState.getValue(AXIS)) {
            BlockPos enginePos = pPos.relative(d, 2);
            BlockState engineState = pLevel.getBlockState(enginePos);
            if (engineState.getBlock() instanceof StirlingEngineBlock
               && StirlingEngineBlock.getFlywheelPos(engineState, enginePos).equals(pPos)
               && StirlingEngineBlock.isFlywheelValid(engineState, pState)) {
               return true;
            }
         }
      }

      return false;
   }

   public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends KineticBlockEntity>)DesiresBETypes.POWERED_FLYWHEEL.get();
   }
}
