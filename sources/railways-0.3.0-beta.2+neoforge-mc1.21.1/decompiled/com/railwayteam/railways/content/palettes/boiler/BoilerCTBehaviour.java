package com.railwayteam.railways.content.palettes.boiler;

import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.CTContext;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.ContextRequirement;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class BoilerCTBehaviour extends ConnectedTextureBehaviour {
   private final CTSpriteShiftEntry shift;

   public BoilerCTBehaviour(CTSpriteShiftEntry shift) {
      this.shift = shift;
   }

   @Nullable
   public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
      return this.shift;
   }

   @Nullable
   public CTType getDataType(BlockAndTintGetter world, BlockPos pos, BlockState state, Direction direction) {
      CTSpriteShiftEntry shift = this.getShift(state, direction, null);
      return shift == null ? null : shift.getType();
   }

   private boolean connectsTo(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction offset) {
      BlockPos otherPos = pos.offset(offset.getNormal());
      BlockState other = reader.getBlockState(otherPos);
      return other.getBlock() != state.getBlock() ? false : this.isSameState(other, state, BoilerBlock.HORIZONTAL_AXIS, BoilerBlock.RAISED);
   }

   public CTContext buildContext(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face, ContextRequirement requirement) {
      CTContext context = new CTContext();
      Direction offset1 = Direction.fromAxisAndDirection((Axis)state.getValue(BoilerBlock.HORIZONTAL_AXIS), AxisDirection.POSITIVE);
      Direction offset2 = Direction.fromAxisAndDirection((Axis)state.getValue(BoilerBlock.HORIZONTAL_AXIS), AxisDirection.NEGATIVE);
      context.right = this.connectsTo(reader, pos, state, offset1);
      context.left = this.connectsTo(reader, pos, state, offset2);
      return context;
   }

   private boolean isSameState(BlockState state, BlockState otherState, Property<?>... properties) {
      for (Property<?> property : properties) {
         if (state.getValue(property) != otherState.getValue(property)) {
            return false;
         }
      }

      return true;
   }
}
