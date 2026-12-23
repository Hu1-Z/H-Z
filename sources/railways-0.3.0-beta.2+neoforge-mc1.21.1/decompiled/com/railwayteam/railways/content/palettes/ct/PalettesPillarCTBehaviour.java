package com.railwayteam.railways.content.palettes.ct;

import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.Base;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class PalettesPillarCTBehaviour extends Base {
   protected final CTSpriteShiftEntry shift;

   public PalettesPillarCTBehaviour(CTSpriteShiftEntry shift) {
      this.shift = shift;
   }

   protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
      if (state.hasProperty(BlockStateProperties.FACING)) {
         return (Direction)state.getValue(BlockStateProperties.FACING);
      } else if (state.hasProperty(BlockStateProperties.AXIS)) {
         Axis axis = (Axis)state.getValue(BlockStateProperties.AXIS);
         return Direction.fromAxisAndDirection(axis, axis == Axis.Z ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE);
      } else {
         return super.getUpDirection(reader, pos, state, face);
      }
   }

   protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
      Direction facing;
      if (state.hasProperty(BlockStateProperties.FACING)) {
         facing = (Direction)state.getValue(BlockStateProperties.FACING);
      } else {
         if (!state.hasProperty(BlockStateProperties.AXIS)) {
            return super.getRightDirection(reader, pos, state, face);
         }

         Axis axis = (Axis)state.getValue(BlockStateProperties.AXIS);
         facing = Direction.fromAxisAndDirection(axis, axis == Axis.Z ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE);
      }

      return facing.getAxis().isVertical() ? Direction.fromAxisAndDirection(Axis.X, face.getAxisDirection()) : facing.getClockWise();
   }

   public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face) {
      if (state.getBlock() != other.getBlock()) {
         return false;
      }

      if (state.hasProperty(BlockStateProperties.FACING)) {
         if (state.getValue(BlockStateProperties.FACING) != other.getValue(BlockStateProperties.FACING)) {
            return false;
         }
      } else if (state.hasProperty(BlockStateProperties.AXIS) && state.getValue(BlockStateProperties.AXIS) != other.getValue(BlockStateProperties.AXIS)) {
         return false;
      }

      return true;
   }

   protected boolean reverseUVsVertically(BlockState state, Direction face) {
      if (face != Direction.DOWN) {
         return false;
      } else if (state.hasProperty(BlockStateProperties.FACING)) {
         return ((Direction)state.getValue(BlockStateProperties.FACING)).getAxis().isHorizontal();
      } else {
         return state.hasProperty(BlockStateProperties.AXIS) ? ((Axis)state.getValue(BlockStateProperties.AXIS)).isHorizontal() : false;
      }
   }

   public CTSpriteShiftEntry getShift(BlockState state, Direction direction, TextureAtlasSprite sprite) {
      if (state.hasProperty(BlockStateProperties.FACING)) {
         return ((Direction)state.getValue(BlockStateProperties.FACING)).getAxis() != direction.getAxis() ? this.shift : null;
      } else if (state.hasProperty(BlockStateProperties.AXIS)) {
         return state.getValue(BlockStateProperties.AXIS) != direction.getAxis() ? this.shift : null;
      } else {
         return null;
      }
   }
}
