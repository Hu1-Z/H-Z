package dev.lopyluna.dndesires.content.blocks.kinetics.cog_crank;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import java.util.function.Predicate;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class CogCrankItem extends BlockItem {
   boolean large;
   private final int placementHelperId;
   private final int integratedCogHelperId;

   public CogCrankItem(CogCrankBlock block, Properties properties) {
      super(block, properties);
      this.large = block.isLarge;
      this.placementHelperId = PlacementHelpers.register(this.large ? new CogCrankItem.LargeCogHelper() : new CogCrankItem.SmallCogHelper());
      this.integratedCogHelperId = PlacementHelpers.register(
         (IPlacementHelper)(this.large ? new CogCrankItem.IntegratedLargeCogHelper() : new CogCrankItem.IntegratedSmallCogHelper())
      );
   }

   @NotNull
   public InteractionResult onItemUseFirst(@NotNull ItemStack stack, UseOnContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = level.getBlockState(pos);
      IPlacementHelper helper = PlacementHelpers.get(this.placementHelperId);
      Player player = context.getPlayer();
      BlockHitResult ray = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, true);
      if (player != null) {
         getPlayerPOVHitResult(level, player, Fluid.NONE);
      }

      if (helper.matchesState(state) && player != null && !player.isShiftKeyDown()) {
         return helper.getOffset(player, level, state, pos, ray).placeInWorld(level, this, player, context.getHand(), ray).result();
      }

      if (this.integratedCogHelperId != -1) {
         helper = PlacementHelpers.get(this.integratedCogHelperId);
         if (helper.matchesState(state) && player != null && !player.isShiftKeyDown()) {
            return helper.getOffset(player, level, state, pos, ray).placeInWorld(level, this, player, context.getHand(), ray).result();
         }
      }

      return super.onItemUseFirst(stack, context);
   }

   @MethodsReturnNonnullByDefault
   public abstract static class DiagonalCogHelper implements IPlacementHelper {
      public Predicate<BlockState> getStatePredicate() {
         return s -> ICogWheel.isSmallCog(s) || ICogWheel.isLargeCog(s);
      }

      public PlacementOffset getOffset(@NotNull Player player, @NotNull Level level, BlockState state, @NotNull BlockPos pos, @NotNull BlockHitResult ray) {
         if (state.getBlock() instanceof IRotate rot) {
            Axis axis = rot.getRotationAxis(state);
            Direction closest = (Direction)IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), axis).getFirst();

            for (Direction dir : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), axis, d -> d.getAxis() != closest.getAxis())) {
               BlockPos newPos = pos.relative(dir).relative(closest);
               if (level.getBlockState(newPos).canBeReplaced() && CogWheelBlock.isValidCogwheelPosition(ICogWheel.isLargeCog(state), level, newPos, axis)) {
                  EnumProperty<Axis> axisProp = BlockStateProperties.AXIS;
                  DirectionProperty facingProp = BlockStateProperties.FACING;
                  return PlacementOffset.success(
                     newPos,
                     s -> s.hasProperty(axisProp)
                        ? (BlockState)s.setValue(axisProp, axis)
                        : (s.hasProperty(facingProp) ? (BlockState)s.setValue(facingProp, Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE)) : s)
                  );
               }
            }
         }

         return PlacementOffset.fail();
      }

      protected boolean hitOnShaft(BlockState state, BlockHitResult ray) {
         return state.getBlock() instanceof IRotate rot
            && AllShapes.SIX_VOXEL_POLE
               .get(rot.getRotationAxis(state))
               .bounds()
               .inflate(0.001)
               .contains(ray.getLocation().subtract(ray.getLocation().align(Iterate.axisSet)));
      }
   }

   @MethodsReturnNonnullByDefault
   public static class IntegratedLargeCogHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return (ICogWheel::isLargeCogItem).and(ICogWheel::isDedicatedCogItem);
      }

      public Predicate<BlockState> getStatePredicate() {
         return s -> !ICogWheel.isDedicatedCogWheel(s.getBlock()) && ICogWheel.isSmallCog(s);
      }

      public PlacementOffset getOffset(@NotNull Player player, @NotNull Level level, BlockState state, @NotNull BlockPos pos, BlockHitResult ray) {
         Direction face = ray.getDirection();
         Axis newAxis;
         if (state.hasProperty(HorizontalKineticBlock.HORIZONTAL_FACING)) {
            newAxis = ((Direction)state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)).getAxis();
         } else if (state.hasProperty(DirectionalKineticBlock.FACING)) {
            newAxis = ((Direction)state.getValue(DirectionalKineticBlock.FACING)).getAxis();
         } else if (state.hasProperty(RotatedPillarKineticBlock.AXIS)) {
            newAxis = (Axis)state.getValue(RotatedPillarKineticBlock.AXIS);
         } else {
            newAxis = Axis.Y;
         }

         if (face.getAxis() == newAxis) {
            return PlacementOffset.fail();
         }

         for (Direction dir : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), face.getAxis(), newAxis)) {
            BlockPos newPos = pos.relative(face).relative(dir);
            if (level.getBlockState(newPos).canBeReplaced()) {
               if (!CogWheelBlock.isValidCogwheelPosition(false, level, newPos, newAxis)) {
                  return PlacementOffset.fail();
               }

               EnumProperty<Axis> axisProp = BlockStateProperties.AXIS;
               DirectionProperty facingProp = BlockStateProperties.FACING;
               return PlacementOffset.success(
                  newPos,
                  s -> s.hasProperty(axisProp)
                     ? (BlockState)s.setValue(axisProp, newAxis)
                     : (s.hasProperty(facingProp) ? (BlockState)s.setValue(facingProp, Direction.fromAxisAndDirection(newAxis, AxisDirection.POSITIVE)) : s)
               );
            }
         }

         return PlacementOffset.fail();
      }
   }

   @MethodsReturnNonnullByDefault
   public static class IntegratedSmallCogHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return (ICogWheel::isSmallCogItem).and(ICogWheel::isDedicatedCogItem);
      }

      public Predicate<BlockState> getStatePredicate() {
         return s -> !ICogWheel.isDedicatedCogWheel(s.getBlock()) && ICogWheel.isSmallCog(s);
      }

      public PlacementOffset getOffset(@NotNull Player player, @NotNull Level level, BlockState state, @NotNull BlockPos pos, BlockHitResult ray) {
         Direction face = ray.getDirection();
         Axis newAxis;
         if (state.hasProperty(HorizontalKineticBlock.HORIZONTAL_FACING)) {
            newAxis = ((Direction)state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)).getAxis();
         } else if (state.hasProperty(DirectionalKineticBlock.FACING)) {
            newAxis = ((Direction)state.getValue(DirectionalKineticBlock.FACING)).getAxis();
         } else if (state.hasProperty(RotatedPillarKineticBlock.AXIS)) {
            newAxis = (Axis)state.getValue(RotatedPillarKineticBlock.AXIS);
         } else {
            newAxis = Axis.Y;
         }

         if (face.getAxis() == newAxis) {
            return PlacementOffset.fail();
         }

         for (Direction d : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), newAxis)) {
            BlockPos newPos = pos.relative(d);
            if (level.getBlockState(newPos).canBeReplaced()) {
               if (!CogWheelBlock.isValidCogwheelPosition(false, level, newPos, newAxis)) {
                  return PlacementOffset.fail();
               }

               EnumProperty<Axis> axisProp = BlockStateProperties.AXIS;
               DirectionProperty facingProp = BlockStateProperties.FACING;
               return PlacementOffset.success()
                  .at(newPos)
                  .withTransform(
                     s -> s.hasProperty(axisProp)
                        ? (BlockState)s.setValue(axisProp, newAxis)
                        : (s.hasProperty(facingProp) ? (BlockState)s.setValue(facingProp, Direction.fromAxisAndDirection(newAxis, AxisDirection.POSITIVE)) : s)
                  );
            }
         }

         return PlacementOffset.fail();
      }
   }

   @MethodsReturnNonnullByDefault
   private static class LargeCogHelper extends CogCrankItem.DiagonalCogHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return (ICogWheel::isLargeCogItem).and(ICogWheel::isDedicatedCogItem);
      }

      @Override
      public PlacementOffset getOffset(@NotNull Player player, @NotNull Level level, BlockState state, @NotNull BlockPos pos, @NotNull BlockHitResult ray) {
         if (this.hitOnShaft(state, ray)) {
            return PlacementOffset.fail();
         }

         if (ICogWheel.isLargeCog(state) && state.getBlock() instanceof IRotate rot) {
            Axis axis = rot.getRotationAxis(state);
            Direction side = (Direction)IPlacementHelper.orderedByDistanceOnlyAxis(pos, ray.getLocation(), axis).getFirst();

            for (Direction dir : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), axis)) {
               BlockPos newPos = pos.relative(dir).relative(side);
               if (CogWheelBlock.isValidCogwheelPosition(true, level, newPos, dir.getAxis()) && level.getBlockState(newPos).canBeReplaced()) {
                  EnumProperty<Axis> axisProp = BlockStateProperties.AXIS;
                  DirectionProperty facingProp = BlockStateProperties.FACING;
                  return PlacementOffset.success(
                     newPos,
                     s -> s.hasProperty(axisProp)
                        ? (BlockState)s.setValue(axisProp, dir.getAxis())
                        : (
                           s.hasProperty(facingProp)
                              ? (BlockState)s.setValue(facingProp, Direction.fromAxisAndDirection(dir.getAxis(), AxisDirection.POSITIVE))
                              : s
                        )
                  );
               }
            }

            return PlacementOffset.fail();
         } else {
            return super.getOffset(player, level, state, pos, ray);
         }
      }
   }

   @MethodsReturnNonnullByDefault
   private static class SmallCogHelper extends CogCrankItem.DiagonalCogHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return (ICogWheel::isSmallCogItem).and(ICogWheel::isDedicatedCogItem);
      }

      @Override
      public PlacementOffset getOffset(@NotNull Player player, @NotNull Level level, BlockState state, @NotNull BlockPos pos, @NotNull BlockHitResult ray) {
         if (this.hitOnShaft(state, ray)) {
            return PlacementOffset.fail();
         }

         if (!ICogWheel.isLargeCog(state) && state.getBlock() instanceof IRotate rot) {
            Axis axis = rot.getRotationAxis(state);

            for (Direction dir : IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), axis)) {
               BlockPos newPos = pos.relative(dir);
               if (CogWheelBlock.isValidCogwheelPosition(false, level, newPos, axis) && level.getBlockState(newPos).canBeReplaced()) {
                  EnumProperty<Axis> axisProp = BlockStateProperties.AXIS;
                  DirectionProperty facingProp = BlockStateProperties.FACING;
                  return PlacementOffset.success(
                     newPos,
                     s -> s.hasProperty(axisProp)
                        ? (BlockState)s.setValue(axisProp, axis)
                        : (s.hasProperty(facingProp) ? (BlockState)s.setValue(facingProp, Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE)) : s)
                  );
               }
            }

            return PlacementOffset.fail();
         } else {
            return super.getOffset(player, level, state, pos, ray);
         }
      }
   }
}
