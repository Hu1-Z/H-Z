package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.mehvahdjukaar.moonlight.api.block.MimicBlock;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FrameBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FrameBlock extends MimicBlock implements EntityBlock, IFrameBlock {
   public static final List<Block> FRAMED_BLOCKS = new ArrayList<>();
   public static final BooleanProperty HAS_BLOCK = ModBlockProperties.HAS_BLOCK;
   public static final IntegerProperty LIGHT_LEVEL = ModBlockProperties.LIGHT_LEVEL_0_15;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape OCCLUSION_SHAPE = Block.box(0.01, 0.01, 0.01, 15.99, 15.99, 15.99);
   private final Map<Block, Block> filledBlocks = new HashMap<>();

   public FrameBlock(Properties properties) {
      super(properties.lightLevel(state -> (Integer)state.getValue(LIGHT_LEVEL)));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(LIGHT_LEVEL, 0))
            .setValue(HAS_BLOCK, false)
      );
      FRAMED_BLOCKS.add(this);
   }

   public void registerFilledBlock(Block inserted, Block filled) {
      this.filledBlocks.put(inserted, filled);
   }

   @Nullable
   @Override
   public Block getFilledBlock(Block inserted) {
      return this.filledBlocks.get(inserted);
   }

   public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
      if (!(adjacentBlockState.getBlock() instanceof FrameBlock)) {
         return super.skipRendering(state, adjacentBlockState, side);
      }

      boolean hasBlock = (Boolean)state.getValue(HAS_BLOCK);
      boolean neighborHasBlock = (Boolean)adjacentBlockState.getValue(HAS_BLOCK);
      return hasBlock == neighborHasBlock || super.skipRendering(state, adjacentBlockState, side);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new FrameBlockTile(pPos, pState);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIGHT_LEVEL, HAS_BLOCK, WATERLOGGED});
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return level.getBlockEntity(pos) instanceof FrameBlockTile tile
         ? tile.interactWithPlayer(level, pos, player, hand, hitResult, stack, true)
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter reader, BlockPos pos) {
      return state.getValue(HAS_BLOCK) && BlockUtil.getBlockEntitySafely(reader, pos) instanceof FrameBlockTile tile && !tile.getHeldBlock().isAir()
         ? Shapes.block()
         : OCCLUSION_SHAPE;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext collisionContext) {
      return Shapes.block();
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
      return state.getValue(HAS_BLOCK) ? Shapes.block() : super.getCollisionShape(state, reader, pos, context);
   }

   public float getShadeBrightness(BlockState state, BlockGetter reader, BlockPos pos) {
      return state.getValue(HAS_BLOCK) ? 0.2F : 1.0F;
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return !(Boolean)state.getValue(HAS_BLOCK) || super.propagatesSkylightDown(state, reader, pos);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
      if (world.getBlockEntity(pos) instanceof FrameBlockTile tile) {
         tile.getHeldBlock().getAnalogOutputSignal(world, pos);
      }

      return 0;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      return stateIn;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, fluidstate.is(FluidTags.WATER) && fluidstate.getAmount() == 8);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      if ((Boolean)state.getValue(HAS_BLOCK)) {
         return false;
      }

      return switch (type) {
         case LAND, AIR -> true;
         case WATER -> state.getFluidState().is(FluidTags.WATER);
         default -> throw new MatchException(null, null);
      };
   }

   public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getValue(HAS_BLOCK) ? level.getMaxLightLevel() : super.getLightBlock(state, level, pos);
   }
}
