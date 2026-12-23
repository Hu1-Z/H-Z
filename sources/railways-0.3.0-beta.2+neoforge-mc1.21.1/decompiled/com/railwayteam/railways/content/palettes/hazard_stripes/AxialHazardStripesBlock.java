package com.railwayteam.railways.content.palettes.hazard_stripes;

import com.railwayteam.railways.content.palettes.PalettesColor;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class AxialHazardStripesBlock extends HazardStripesBlock {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

   public AxialHazardStripesBlock(Properties properties, PalettesColor highlightColor, PalettesColor baseColor) {
      super(properties, highlightColor, baseColor);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(AXIS, Axis.Z));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{AXIS}));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state == null ? null : (BlockState)state.setValue(AXIS, context.getHorizontalDirection().getAxis());
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return switch (rotation) {
         case CLOCKWISE_90, COUNTERCLOCKWISE_90 -> (BlockState)state.cycle(AXIS);
         default -> state;
      };
   }

   @Override
   public int getYRot(BlockState state) {
      return switch ((Axis)state.getValue(AXIS)) {
         case X -> 90;
         case Y, Z -> 0;
         default -> throw new MatchException(null, null);
      };
   }
}
