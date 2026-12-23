package dev.lopyluna.dndesires.content.blocks.logistics.fluid_gauge;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import dev.lopyluna.dndesires.register.DesiresShapes;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class FluidGaugeBlock extends HorizontalDirectionalBlock implements IBE<FluidGaugeBE>, IWrenchable, ProperWaterloggedBlock {
   public static final MapCodec<FluidGaugeBlock> CODEC = simpleCodec(FluidGaugeBlock::new);

   public FluidGaugeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{FACING, WATERLOGGED}));
   }

   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      BlockState state = super.getStateForPlacement(pContext);
      if (state == null) {
         return null;
      } else {
         return pContext.getClickedFace().getAxis().isVertical()
            ? null
            : this.withWater((BlockState)state.setValue(FACING, pContext.getClickedFace().getOpposite()), pContext);
      }
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return DesiresShapes.shape(1.0, 1.0, 0.0, 15.0, 15.0, 3.0).forHorizontal(Direction.SOUTH).get(((Direction)pState.getValue(FACING)).getOpposite());
   }

   @NotNull
   public FluidState getFluidState(BlockState pState) {
      return this.fluidState(pState);
   }

   @NotNull
   public BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pPos, BlockPos pNeighborPos) {
      this.updateWater(pLevel, pState, pPos);
      return pState;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      IBE.onRemove(state, level, pos, newState);
   }

   public Class<FluidGaugeBE> getBlockEntityClass() {
      return FluidGaugeBE.class;
   }

   public BlockEntityType<? extends FluidGaugeBE> getBlockEntityType() {
      return (BlockEntityType<? extends FluidGaugeBE>)DesiresBETypes.FLUID_GAUGE.get();
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @NotNull
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
}
