package net.geforcemods.securitycraft.blocks.reinforced;

import java.util.function.Supplier;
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

public class ReinforcedRotatedPillarBlock extends BaseReinforcedBlock {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;

   public ReinforcedRotatedPillarBlock(Properties properties, Block vB) {
      this(properties, () -> vB);
   }

   public ReinforcedRotatedPillarBlock(Properties properties, Supplier<? extends Block> vB) {
      super(properties, vB);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(AXIS, Axis.Y));
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return switch (rot) {
         case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> {
            switch ((Axis)state.getValue(AXIS)) {
               case X:
                  yield (BlockState)state.setValue(AXIS, Axis.Z);
               case Z:
                  yield (BlockState)state.setValue(AXIS, Axis.X);
               default:
                  yield state;
            }
         }
         default -> state;
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
   }
}
