package snownee.kiwi.customization.block.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.customization.block.KBlockSettings;
import snownee.kiwi.customization.block.loader.KBlockComponents;

public record DirectionalComponent(boolean oppose) implements KBlockComponent {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   private static final DirectionalComponent NORMAL = new DirectionalComponent(false);
   private static final DirectionalComponent OPPOSE = new DirectionalComponent(true);
   public static final MapCodec<DirectionalComponent> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.BOOL.optionalFieldOf("oppose", false).forGetter(DirectionalComponent::oppose))
         .apply(instance, DirectionalComponent::getInstance)
   );

   public static DirectionalComponent getInstance(boolean oppose) {
      return oppose ? OPPOSE : NORMAL;
   }

   @Override
   public KBlockComponent.Type<?> type() {
      return KBlockComponents.DIRECTIONAL.getOrCreate();
   }

   @Override
   public void injectProperties(Block block, Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   @Override
   public BlockState registerDefaultState(BlockState state) {
      return (BlockState)state.setValue(FACING, Direction.DOWN);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(KBlockSettings settings, BlockState state, BlockPlaceContext context) {
      if (settings.customPlacement) {
         return state;
      }

      for (Direction direction : context.getNearestLookingDirections()) {
         BlockState blockstate = (BlockState)state.setValue(FACING, this.oppose ? direction : direction.getOpposite());
         if (blockstate.canSurvive(context.getLevel(), context.getClickedPos())) {
            return blockstate;
         }
      }

      return null;
   }

   @Nullable
   @Override
   public Direction getHorizontalFacing(BlockState blockState) {
      Direction direction = (Direction)blockState.getValue(FACING);
      if (direction.getAxis().isHorizontal()) {
         return this.oppose ? direction.getOpposite() : direction;
      } else {
         return null;
      }
   }

   @Override
   public BlockState rotate(BlockState pState, Rotation pRotation) {
      return (BlockState)pState.setValue(FACING, pRotation.rotate((Direction)pState.getValue(FACING)));
   }

   @Override
   public BlockState mirror(BlockState pState, Mirror pMirror) {
      return pState.rotate(pMirror.getRotation((Direction)pState.getValue(FACING)));
   }
}
