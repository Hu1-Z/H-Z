package com.railwayteam.railways.content.smokestack.block;

import com.railwayteam.railways.util.ShapeWrapper;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class AbstractSmokeStackBlock<T extends SmartBlockEntity> extends Block implements ProperWaterloggedBlock, IWrenchable, IBE<T> {
   public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected final ShapeWrapper shape;

   public AbstractSmokeStackBlock(Properties properties, ShapeWrapper shape) {
      super(properties);
      this.registerDefaultState(this.makeDefaultState());
      this.shape = shape;
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return this.shape.get();
   }

   protected BlockState makeDefaultState() {
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(ENABLED, true)).setValue(POWERED, false)).setValue(WATERLOGGED, false);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{ENABLED, POWERED, WATERLOGGED}));
   }

   @NotNull
   public FluidState getFluidState(BlockState state) {
      return this.fluidState(state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = this.defaultBlockState();
      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      if (context.getLevel().hasNeighborSignal(context.getClickedPos())) {
         blockstate = (BlockState)((BlockState)blockstate.setValue(ENABLED, false)).setValue(POWERED, true);
      }

      return (BlockState)blockstate.setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER);
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      this.updateWater(level, state, currentPos);
      return state;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (stack.is((Item)AllItems.WRENCH.get())) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      pState = (BlockState)pState.cycle(ENABLED);
      pLevel.setBlock(pPos, pState, 2);
      if ((Boolean)pState.getValue(WATERLOGGED)) {
         pLevel.scheduleTick(pPos, Fluids.WATER, Fluids.WATER.getTickDelay(pLevel));
      }

      return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      super.neighborChanged(state, level, pos, block, fromPos, isMoving);
      if (!level.isClientSide) {
         boolean powered = level.hasNeighborSignal(pos);
         boolean shouldBeEnabled = !powered;
         if (powered != (Boolean)state.getValue(POWERED)) {
            if ((Boolean)state.getValue(ENABLED) != shouldBeEnabled) {
               state = (BlockState)state.setValue(ENABLED, shouldBeEnabled);
            }

            level.setBlock(pos, (BlockState)state.setValue(POWERED, powered), 2);
            if ((Boolean)state.getValue(WATERLOGGED)) {
               level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
         }
      }
   }

   public Item asItem() {
      return super.asItem();
   }
}
