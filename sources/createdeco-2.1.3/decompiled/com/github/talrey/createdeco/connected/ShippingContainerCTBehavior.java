package com.github.talrey.createdeco.connected;

import com.github.talrey.createdeco.blocks.ShippingContainerBlock;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.Base;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ShippingContainerCTBehavior extends Base {
   public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
      Axis vaultBlockAxis = ShippingContainerBlock.getVaultBlockAxis(state);
      boolean small = !ShippingContainerBlock.isLarge(state);
      DyeColor color = ShippingContainerBlock.getColor(state);
      if (vaultBlockAxis == null) {
         return null;
      } else if (direction.getAxis() == vaultBlockAxis) {
         return (CTSpriteShiftEntry)SpriteShifts.VAULT_FRONT.get(color).get(small);
      } else if (direction == Direction.UP) {
         return (CTSpriteShiftEntry)SpriteShifts.VAULT_TOP.get(color).get(small);
      } else {
         return direction == Direction.DOWN
            ? (CTSpriteShiftEntry)SpriteShifts.VAULT_BOTTOM.get(color).get(small)
            : (CTSpriteShiftEntry)SpriteShifts.VAULT_SIDE.get(color).get(small);
      }
   }

   protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
      Axis vaultBlockAxis = ShippingContainerBlock.getVaultBlockAxis(state);
      boolean alongX = vaultBlockAxis == Axis.X;
      if (face.getAxis().isVertical() && alongX) {
         return super.getUpDirection(reader, pos, state, face).getClockWise();
      } else {
         return face.getAxis() != vaultBlockAxis && !face.getAxis().isVertical()
            ? Direction.fromAxisAndDirection(vaultBlockAxis, alongX ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE)
            : super.getUpDirection(reader, pos, state, face);
      }
   }

   protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
      Axis vaultBlockAxis = ShippingContainerBlock.getVaultBlockAxis(state);
      if (face.getAxis().isVertical() && vaultBlockAxis == Axis.X) {
         return super.getRightDirection(reader, pos, state, face).getClockWise();
      } else {
         return face.getAxis() != vaultBlockAxis && !face.getAxis().isVertical()
            ? Direction.fromAxisAndDirection(Axis.Y, face.getAxisDirection())
            : super.getRightDirection(reader, pos, state, face);
      }
   }

   public boolean buildContextForOccludedDirections() {
      return super.buildContextForOccludedDirections();
   }

   public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face) {
      return state == other && ConnectivityHandler.isConnected(reader, pos, otherPos);
   }
}
