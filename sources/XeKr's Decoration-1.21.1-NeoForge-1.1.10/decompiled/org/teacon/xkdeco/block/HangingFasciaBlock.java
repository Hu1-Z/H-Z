package org.teacon.xkdeco.block;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.customization.block.BasicBlock;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class HangingFasciaBlock extends BasicBlock {
   public static final EnumProperty<HangingFasciaBlock.Side> SIDE = EnumProperty.create("side", HangingFasciaBlock.Side.class);
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

   public HangingFasciaBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(SIDE, HangingFasciaBlock.Side.NONE));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder);
      pBuilder.add(new Property[]{SIDE});
   }

   public BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pPos, BlockPos pNeighborPos) {
      Axis axis = (Axis)pState.getValue(AXIS);
      if (pDirection.getAxis() != axis) {
         return pState;
      }

      HangingFasciaBlock.Side side = (HangingFasciaBlock.Side)pState.getValue(SIDE);
      return side != HangingFasciaBlock.Side.NONE
            && pDirection.getAxisDirection() != (side == HangingFasciaBlock.Side.POSITIVE ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE)
         ? pState
         : getSideAt(pState, pLevel, pPos, pDirection);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      Axis axis = pContext.getHorizontalDirection().getCounterClockWise().getAxis();
      BlockState blockState = (BlockState)this.defaultBlockState().setValue(AXIS, axis);
      Direction preferredSide;
      if (axis.test(pContext.getClickedFace())) {
         preferredSide = pContext.getClickedFace();
      } else {
         preferredSide = Direction.get(AxisDirection.POSITIVE, axis);
      }

      return getSideAt(blockState, pContext.getLevel(), pContext.getClickedPos(), preferredSide);
   }

   public static BlockState getSideAt(BlockState state, BlockGetter level, BlockPos pos, Direction preferredSide) {
      for (Direction side : List.of(preferredSide, preferredSide.getOpposite())) {
         BlockPos neighborPos = pos.relative(side.getOpposite());
         BlockState neighbor = level.getBlockState(neighborPos);
         if (neighbor.isFaceSturdy(level, neighborPos, side, SupportType.RIGID)) {
            return (BlockState)state.setValue(
               SIDE, side.getAxisDirection() == AxisDirection.NEGATIVE ? HangingFasciaBlock.Side.POSITIVE : HangingFasciaBlock.Side.NEGATIVE
            );
         }
      }

      return (BlockState)state.setValue(SIDE, HangingFasciaBlock.Side.NONE);
   }

   public enum Side implements StringRepresentable {
      POSITIVE,
      NEGATIVE,
      NONE;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }
}
