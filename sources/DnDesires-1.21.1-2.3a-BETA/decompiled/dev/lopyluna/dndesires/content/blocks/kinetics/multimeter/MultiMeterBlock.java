package dev.lopyluna.dndesires.content.blocks.kinetics.multimeter;

import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.gauge.GaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.GaugeShaper;
import com.simibubi.create.foundation.block.IBE;
import dev.lopyluna.dndesires.mixins.GaugeShaperAccessor;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class MultiMeterBlock extends DirectionalAxisKineticBlock implements IBE<MultiMeterBE> {
   public static final GaugeShaper GAUGE = GaugeShaperAccessor.make();

   public MultiMeterBlock(Properties properties) {
      super(properties);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      Direction face = context.getClickedFace();
      BlockPos placedOnPos = context.getClickedPos().relative(context.getClickedFace().getOpposite());
      BlockState placedOnState = level.getBlockState(placedOnPos);
      if (placedOnState.getBlock() instanceof IRotate rotate && rotate.hasShaftTowards(level, placedOnPos, placedOnState, face)) {
         BlockState toPlace = this.defaultBlockState();
         Direction horizontalFacing = context.getHorizontalDirection();
         Direction nearestLookingDirection = context.getNearestLookingDirection();
         boolean lookPositive = nearestLookingDirection.getAxisDirection() == AxisDirection.POSITIVE;

         return switch (face.getAxis()) {
            case X -> (BlockState)((BlockState)toPlace.setValue(FACING, lookPositive ? Direction.NORTH : Direction.SOUTH))
               .setValue(AXIS_ALONG_FIRST_COORDINATE, true);
            case Y -> (BlockState)((BlockState)toPlace.setValue(FACING, horizontalFacing.getOpposite()))
               .setValue(AXIS_ALONG_FIRST_COORDINATE, horizontalFacing.getAxis() == Axis.X);
            default -> (BlockState)((BlockState)toPlace.setValue(FACING, lookPositive ? Direction.WEST : Direction.EAST))
               .setValue(AXIS_ALONG_FIRST_COORDINATE, false);
         };
      } else {
         return super.getStateForPlacement(context);
      }
   }

   protected Direction getFacingForPlacement(BlockPlaceContext context) {
      return context.getClickedFace();
   }

   protected boolean getAxisAlignmentForPlacement(BlockPlaceContext context) {
      return context.getHorizontalDirection().getAxis() != Axis.X;
   }

   public boolean shouldntRenderHeadOnFace(Level level, BlockPos pos, BlockState state, Direction face) {
      if (face.getAxis().isVertical() || face == ((Direction)state.getValue(FACING)).getOpposite() || face.getAxis() == this.getRotationAxis(state)) {
         return true;
      } else {
         return this.getRotationAxis(state) == Axis.Y && face != state.getValue(FACING)
            ? true
            : !Block.shouldRenderFace(state, level, pos, face, pos.relative(face)) && !(level instanceof WrappedLevel);
      }
   }

   public void animateTick(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
      if (level.getBlockEntity(pos) instanceof GaugeBlockEntity be) {
         if (be.dialTarget != 0.0F) {
            int color = be.color;

            for (Direction face : Iterate.directions) {
               if (!this.shouldntRenderHeadOnFace(level, pos, state, face)) {
                  Vector3f rgb = new Color(color).asVectorF();
                  Vec3 faceVec = Vec3.atLowerCornerOf(face.getNormal());
                  Direction pFacing = Direction.get(AxisDirection.POSITIVE, face.getAxis());
                  Vec3 pFaceVec = Vec3.atLowerCornerOf(pFacing.getNormal());
                  int count = be.dialTarget > 1.0F ? 4 : 1;
                  if (count != 1 || !(random.nextFloat() > 0.25F)) {
                     for (int i = 0; i < count; i++) {
                        Vec3 mul = VecHelper.offsetRandomly(Vec3.ZERO, random, 0.25F)
                           .multiply(new Vec3(1.0, 1.0, 1.0).subtract(pFaceVec))
                           .normalize()
                           .scale(0.3F);
                        Vec3 offset = VecHelper.getCenterOf(pos).add(faceVec.scale(0.55)).add(mul);
                        level.addParticle(new DustParticleOptions(rgb, 1.0F), offset.x, offset.y, offset.z, mul.x, mul.y, mul.z);
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      return GAUGE.get((Direction)state.getValue(FACING), (Boolean)state.getValue(AXIS_ALONG_FIRST_COORDINATE));
   }

   public boolean hasAnalogOutputSignal(@NotNull BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(@NotNull BlockState state, Level level, @NotNull BlockPos pos) {
      return level.getBlockEntity(pos) instanceof GaugeBlockEntity be ? Mth.ceil(Mth.clamp(be.dialTarget * 14.0F, 0.0F, 15.0F)) : 0;
   }

   protected boolean isPathfindable(@NotNull BlockState state, @NotNull PathComputationType type) {
      return false;
   }

   public Class<MultiMeterBE> getBlockEntityClass() {
      return MultiMeterBE.class;
   }

   public BlockEntityType<? extends MultiMeterBE> getBlockEntityType() {
      return (BlockEntityType<? extends MultiMeterBE>)DesiresBETypes.MULTIMETER.get();
   }
}
