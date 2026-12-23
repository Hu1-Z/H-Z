package dev.lopyluna.dndesires.content.blocks.kinetics.creative_gear_motor;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class CreativeGearMotorBlock extends DirectionalKineticBlock implements SimpleWaterloggedBlock, ICogWheel, IBE<CreativeGearMotorBE> {
   public CreativeGearMotorBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)super.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
   }

   public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
      return (BlockState)originalState.setValue(FACING, ((Direction)originalState.getValue(FACING)).getOpposite());
   }

   public Axis getRotationAxis(BlockState state) {
      return ((Direction)state.getValue(FACING)).getAxis();
   }

   @NotNull
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return AllShapes.PUMP.get((Direction)state.getValue(FACING));
   }

   @NotNull
   public FluidState getFluidState(BlockState state) {
      return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
   }

   @NotNull
   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor world, BlockPos pos, BlockPos neighbourPos) {
      if ((Boolean)state.getValue(BlockStateProperties.WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return state;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState toPlace = super.getStateForPlacement(context);
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Player player = context.getPlayer();
      toPlace = ProperWaterloggedBlock.withWater(level, toPlace, pos);
      Direction nearestLookingDirection = context.getNearestLookingDirection();
      Direction targetDirection = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
         ? nearestLookingDirection
         : nearestLookingDirection.getOpposite();
      Direction bestConnectedDirection = null;
      double bestDistance = Double.MAX_VALUE;

      for (Direction d : Iterate.directions) {
         BlockPos adjPos = pos.relative(d);
         BlockState adjState = level.getBlockState(adjPos);
         if (FluidPipeBlock.canConnectTo(level, adjPos, adjState, d)) {
            double distance = Vec3.atLowerCornerOf(d.getNormal()).distanceTo(Vec3.atLowerCornerOf(targetDirection.getNormal()));
            if (!(distance > bestDistance)) {
               bestDistance = distance;
               bestConnectedDirection = d;
            }
         }
      }

      if (bestConnectedDirection == null) {
         return toPlace;
      } else if (bestConnectedDirection.getAxis() == targetDirection.getAxis()) {
         return toPlace;
      } else if (player != null && player.isShiftKeyDown()) {
         return toPlace;
      } else {
         return toPlace != null ? (BlockState)toPlace.setValue(FACING, bestConnectedDirection) : null;
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{BlockStateProperties.WATERLOGGED});
      super.createBlockStateDefinition(builder);
   }

   public boolean hideStressImpact() {
      return true;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public Class<CreativeGearMotorBE> getBlockEntityClass() {
      return CreativeGearMotorBE.class;
   }

   public BlockEntityType<? extends CreativeGearMotorBE> getBlockEntityType() {
      return (BlockEntityType<? extends CreativeGearMotorBE>)DesiresBETypes.MOTOR.get();
   }
}
