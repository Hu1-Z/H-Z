package com.railwayteam.railways.content.palettes;

import com.simibubi.create.content.decoration.palettes.ConnectedGlassBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class RotatedPillarWindowBlock extends WindowBlock {
   public static final EnumProperty<Axis> AXIS = RotatedPillarBlock.AXIS;

   public static RotatedPillarWindowBlock translucent(Properties properties) {
      return new RotatedPillarWindowBlock(properties, true);
   }

   public static RotatedPillarWindowBlock transparent(Properties properties) {
      return new RotatedPillarWindowBlock(properties, false);
   }

   public RotatedPillarWindowBlock(Properties properties, boolean translucent) {
      super(properties, translucent);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(AXIS, Axis.Y));
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return RotatedPillarBlock.rotatePillar(state, rotation);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
   }

   public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
      boolean axisDisagreement = false;
      Axis myAxis = (Axis)state.getOptionalValue(AXIS).orElse(null);
      Axis otherAxis = (Axis)adjacentBlockState.getOptionalValue(AXIS).orElse(null);
      if (state.getBlock() instanceof RotatedPillarWindowBlock
         && adjacentBlockState.getBlock() instanceof RotatedPillarWindowBlock
         && state.getValue(AXIS) != adjacentBlockState.getValue(AXIS)) {
         axisDisagreement = true;
      }

      if (!axisDisagreement && state.getBlock() == adjacentBlockState.getBlock()) {
         return true;
      } else {
         return state.getBlock() instanceof WindowBlock windowBlock && adjacentBlockState.getBlock() instanceof ConnectedGlassBlock
            ? !windowBlock.isTranslucent() && side.getAxis() != myAxis && side.getAxis() != otherAxis
            : super.skipRendering(state, adjacentBlockState, side);
      }
   }
}
