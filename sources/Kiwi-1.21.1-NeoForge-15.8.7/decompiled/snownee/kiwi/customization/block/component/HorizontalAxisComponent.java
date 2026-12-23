package snownee.kiwi.customization.block.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.customization.block.KBlockSettings;
import snownee.kiwi.customization.block.loader.KBlockComponents;

public record HorizontalAxisComponent(boolean oppose) implements KBlockComponent {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
   private static final HorizontalAxisComponent NORMAL = new HorizontalAxisComponent(false);
   private static final HorizontalAxisComponent OPPOSE = new HorizontalAxisComponent(true);
   public static final MapCodec<HorizontalAxisComponent> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.BOOL.optionalFieldOf("oppose", false).forGetter(HorizontalAxisComponent::oppose))
         .apply(instance, HorizontalAxisComponent::getInstance)
   );

   public static HorizontalAxisComponent getInstance(boolean oppose) {
      return oppose ? OPPOSE : NORMAL;
   }

   @Override
   public KBlockComponent.Type<?> type() {
      return KBlockComponents.HORIZONTAL_AXIS.getOrCreate();
   }

   @Override
   public void injectProperties(Block block, Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS});
   }

   @Override
   public BlockState registerDefaultState(BlockState state) {
      return (BlockState)state.setValue(AXIS, Axis.X);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(KBlockSettings settings, BlockState state, BlockPlaceContext context) {
      if (settings.customPlacement) {
         return state;
      }

      for (Direction direction : context.getNearestLookingDirections()) {
         if (!direction.getAxis().isVertical()) {
            BlockState blockstate = (BlockState)state.setValue(AXIS, (this.oppose ? direction : direction.getClockWise()).getAxis());
            if (blockstate.canSurvive(context.getLevel(), context.getClickedPos())) {
               return blockstate;
            }
         }
      }

      return null;
   }

   @Override
   public BlockState rotate(BlockState pState, Rotation pRot) {
      return switch (pRot) {
         case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> {
            switch ((Axis)pState.getValue(AXIS)) {
               case Z:
                  yield (BlockState)pState.setValue(AXIS, Axis.X);
               case X:
                  yield (BlockState)pState.setValue(AXIS, Axis.Z);
               default:
                  yield pState;
            }
         }
         default -> pState;
      };
   }
}
