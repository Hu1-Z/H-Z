package com.ordana.immersive_weathering.blocks;

import com.mojang.serialization.MapCodec;
import com.ordana.immersive_weathering.entities.FallingLayerEntity;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LayerBlock extends FallingBlock {
   public static final MapCodec<LayerBlock> CODEC = simpleCodec(LayerBlock::new);
   public static final IntegerProperty LAYERS_8 = BlockStateProperties.LAYERS;
   private static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[9];
   private final int min;
   private final int max;

   protected MapCodec<? extends FallingBlock> codec() {
      return CODEC;
   }

   public LayerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(this.layerProperty(), 1));
      this.min = Collections.<Integer>min(this.layerProperty().getPossibleValues());
      this.max = Collections.<Integer>max(this.layerProperty().getPossibleValues());
   }

   public final int getMaxLayers() {
      return this.max;
   }

   public final int getMinLayers() {
      return this.min;
   }

   public IntegerProperty layerProperty() {
      return LAYERS_8;
   }

   public int getLayers(BlockState state) {
      return (Integer)state.getValue(this.layerProperty());
   }

   public void onPlace(BlockState state, Level levelIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (state.getBlock() != oldState.getBlock()) {
         levelIn.scheduleTick(pos, this, this.getDelayAfterPlace());
      }
   }

   public VoxelShape getDefaultShape(BlockState state) {
      return SHAPE_BY_LAYER[state.getValue(LAYERS_8)];
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return this.getDefaultShape(pState);
   }

   public VoxelShape getBlockSupportShape(BlockState pState, BlockGetter pReader, BlockPos pPos) {
      return this.getDefaultShape(pState);
   }

   public VoxelShape getVisualShape(BlockState pState, BlockGetter pReader, BlockPos pPos, CollisionContext pContext) {
      return this.getDefaultShape(pState);
   }

   public boolean isPathfindable(BlockState state, PathComputationType type) {
      return switch (type) {
         case LAND -> this.getLayers(state) < 5;
         case WATER -> this.getLayers(state) == 0;
         case AIR -> false;
         default -> throw new MatchException(null, null);
      };
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos otherPos) {
      if (level instanceof ServerLevel serverLevel) {
         BlockPos pos = currentPos.above();

         for (BlockState state1 = level.getBlockState(pos); state1.is(this); state1 = serverLevel.getBlockState(pos)) {
            serverLevel.scheduleTick(pos, this, this.getDelayAfterPlace());
            pos = pos.above();
         }
      }

      return super.updateShape(state, direction, facingState, level, currentPos, otherPos);
   }

   public boolean shouldFall(BlockState state, BlockState belowState) {
      return (belowState.isAir() || belowState.canBeReplaced()) && !belowState.is(this);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource pRand) {
      BlockState below = level.getBlockState(pos.below());
      if ((this.shouldFall(state, below) || this.hasIncompletePileBelow(below)) && pos.getY() >= level.getMinBuildHeight()) {
         while (state.is(this)) {
            FallingBlockEntity fallingblockentity = FallingLayerEntity.fall(level, pos, state);
            this.falling(fallingblockentity);
            pos = pos.above();
            state = level.getBlockState(pos);
         }
      }
   }

   private boolean hasIncompletePileBelow(BlockState state) {
      return state.is(this) && this.getLayers(state) != this.getMaxLayers();
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         int i = this.getLayers(blockstate);
         return (BlockState)blockstate.setValue(this.layerProperty(), Math.min(this.getMaxLayers(), i + 1));
      } else {
         return super.getStateForPlacement(context);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{this.layerProperty()});
   }

   protected void removeOneLayer(BlockState state, BlockPos pos, Level level) {
      int levels = this.getLayers(state);
      if (levels > 1) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(this.layerProperty(), levels - 1));
      } else {
         level.removeBlock(pos, false);
      }
   }

   public boolean canBeReplaced(BlockState pState, BlockPlaceContext pUseContext) {
      int i = this.getLayers(pState);
      return pUseContext.getItemInHand().is(this.asItem()) && i < this.getMaxLayers() ? true : i == 1;
   }

   static {
      Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(0.0, 0.0, 0.0, 16.0, l * 2, 16.0));
      SHAPE_BY_LAYER[0] = Block.box(0.0, 0.0, 0.0, 16.0, 0.1F, 16.0);
   }
}
