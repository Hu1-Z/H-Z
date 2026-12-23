package snownee.kiwi.customization.block.component;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.customization.block.KBlockSettings;
import snownee.kiwi.customization.block.loader.KBlockComponents;

public record MouldingComponent(Optional<TagKey<Block>> connectTo) implements KBlockComponent {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
   private static final MouldingComponent DEFAULT = new MouldingComponent(Optional.empty());
   public static final MapCodec<MouldingComponent> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("connect_to").forGetter(MouldingComponent::connectTo))
         .apply(instance, MouldingComponent::create)
   );

   public static MouldingComponent create(Optional<TagKey<Block>> connectTo) {
      return connectTo.isEmpty() ? DEFAULT : new MouldingComponent(connectTo);
   }

   @Override
   public KBlockComponent.Type<?> type() {
      return KBlockComponents.MOULDING.getOrCreate();
   }

   @Override
   public void injectProperties(Block block, Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, SHAPE});
   }

   @Override
   public BlockState registerDefaultState(BlockState state) {
      return (BlockState)((BlockState)state.setValue(FACING, Direction.NORTH)).setValue(SHAPE, StairsShape.STRAIGHT);
   }

   @Override
   public boolean useShapeForLightOcclusion(BlockState pState) {
      return true;
   }

   private StairsShape getShapeAt(BlockState ourState, BlockGetter pLevel, BlockPos pPos) {
      Direction ourFacing = (Direction)ourState.getValue(FACING);
      BlockState theirState = pLevel.getBlockState(pPos.relative(ourFacing));
      if (this.canBeConnected(ourState, theirState)) {
         Direction theirFacing = (Direction)theirState.getValue(FACING);
         if (theirFacing.getAxis() != ourFacing.getAxis() && this.canTakeShape(ourState, pLevel, pPos, theirFacing.getOpposite())) {
            if (theirFacing == ourFacing.getCounterClockWise()) {
               return StairsShape.OUTER_LEFT;
            }

            return StairsShape.OUTER_RIGHT;
         }
      }

      theirState = pLevel.getBlockState(pPos.relative(ourFacing.getOpposite()));
      if (this.canBeConnected(ourState, theirState)) {
         Direction theirFacing = (Direction)theirState.getValue(FACING);
         if (theirFacing.getAxis() != ourFacing.getAxis() && this.canTakeShape(ourState, pLevel, pPos, theirFacing)) {
            if (theirFacing == ourFacing.getCounterClockWise()) {
               return StairsShape.INNER_LEFT;
            }

            return StairsShape.INNER_RIGHT;
         }
      }

      return StairsShape.STRAIGHT;
   }

   private boolean canTakeShape(BlockState ourState, BlockGetter pLevel, BlockPos pPos, Direction pFace) {
      BlockState blockState = pLevel.getBlockState(pPos.relative(pFace));
      return !this.canBeConnected(ourState, blockState) || blockState.getValue(FACING) != ourState.getValue(FACING);
   }

   private boolean canBeConnected(BlockState ourState, BlockState theirState) {
      return this.connectTo.isEmpty() ? ourState.is(theirState.getBlock()) : theirState.is(this.connectTo.get());
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(KBlockSettings settings, BlockState state, BlockPlaceContext context) {
      if (settings.customPlacement) {
         return state;
      }

      BlockPos blockpos = context.getClickedPos();
      BlockState blockstate = (BlockState)state.setValue(FACING, context.getHorizontalDirection());
      blockstate = (BlockState)blockstate.setValue(SHAPE, this.getShapeAt(blockstate, context.getLevel(), blockpos));
      return blockstate.canSurvive(context.getLevel(), context.getClickedPos()) ? blockstate : null;
   }

   @Override
   public BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pPos, BlockPos pNeighborPos) {
      if (pDirection.getAxis().isHorizontal()) {
         pState = (BlockState)pState.setValue(SHAPE, this.getShapeAt(pState, pLevel, pPos));
      }

      return pState;
   }

   @Nullable
   @Override
   public Direction getHorizontalFacing(BlockState blockState) {
      return blockState.getValue(SHAPE) == StairsShape.STRAIGHT ? ((Direction)blockState.getValue(FACING)).getOpposite() : null;
   }

   @Override
   public BlockState rotate(BlockState pState, Rotation pRotation) {
      return (BlockState)pState.setValue(FACING, pRotation.rotate((Direction)pState.getValue(FACING)));
   }

   @Override
   public BlockState mirror(BlockState pState, Mirror pMirror) {
      Direction direction = (Direction)pState.getValue(FACING);
      StairsShape stairsshape = (StairsShape)pState.getValue(SHAPE);
      switch (pMirror) {
         case LEFT_RIGHT:
            if (direction.getAxis() == Axis.Z) {
               return switch (stairsshape) {
                  case INNER_LEFT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                  case INNER_RIGHT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                  case OUTER_LEFT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                  case OUTER_RIGHT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                  case STRAIGHT -> pState.rotate(Rotation.CLOCKWISE_180);
                  default -> throw new MatchException(null, null);
               };
            }
            break;
         case FRONT_BACK:
            if (direction.getAxis() == Axis.X) {
               return switch (stairsshape) {
                  case INNER_LEFT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                  case INNER_RIGHT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                  case OUTER_LEFT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                  case OUTER_RIGHT -> (BlockState)pState.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                  case STRAIGHT -> pState.rotate(Rotation.CLOCKWISE_180);
                  default -> throw new MatchException(null, null);
               };
            }
      }

      return pState;
   }
}
