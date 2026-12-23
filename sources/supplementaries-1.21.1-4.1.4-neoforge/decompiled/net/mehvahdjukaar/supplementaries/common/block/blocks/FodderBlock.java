package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.Arrays;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FodderBlock extends WaterBlock {
   public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
   private static final int MAX_LAYERS = 8;
   protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[8];

   public FodderBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(LAYERS, 8)).setValue(WATERLOGGED, false));
   }

   protected boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return (Integer)state.getValue(LAYERS) * 2 - 1;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
      return pathType == PathComputationType.LAND ? (Integer)state.getValue(LAYERS) <= 4 : false;
   }

   public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
      return SHAPE_BY_LAYER[state.getValue(LAYERS) - 1];
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos otherPos) {
      if (facingState.is(this)) {
         if (direction == Direction.UP) {
            int layers = (Integer)state.getValue(LAYERS);
            int missing = 8 - layers;
            if (missing > 0) {
               int otherLayers = (Integer)facingState.getValue(LAYERS);
               int newOtherLayers = otherLayers - missing;
               BlockState newOtherState;
               if (newOtherLayers <= 0) {
                  newOtherState = Blocks.AIR.defaultBlockState();
               } else {
                  newOtherState = (BlockState)facingState.setValue(LAYERS, newOtherLayers);
               }

               BlockState newState = (BlockState)state.setValue(LAYERS, layers + otherLayers - Math.max(0, newOtherLayers));
               world.setBlock(currentPos, newState, 0);
               world.setBlock(otherPos, newOtherState, 0);
               return newState;
            }
         } else if (direction == Direction.DOWN) {
            int layers = (Integer)facingState.getValue(LAYERS);
            int missing = 8 - layers;
            if (missing > 0) {
               int myLayers = (Integer)state.getValue(LAYERS);
               int myNewLayers = myLayers - missing;
               BlockState myNewState;
               if (myNewLayers <= 0) {
                  myNewState = Blocks.AIR.defaultBlockState();
               } else {
                  myNewState = (BlockState)state.setValue(LAYERS, myNewLayers);
               }

               world.setBlock(otherPos, (BlockState)state.setValue(LAYERS, layers + myLayers - Math.max(0, myNewLayers)), 0);
               return myNewState;
            }
         }
      }

      return super.updateShape(state, direction, facingState, world, currentPos, otherPos);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         int i = (Integer)blockstate.getValue(LAYERS);
         return (BlockState)blockstate.setValue(LAYERS, Math.min(8, i + 1));
      } else {
         return super.getStateForPlacement(context);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LAYERS});
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.getItem() instanceof HoeItem && Utils.mayPerformBlockAction(player, pos, stack)) {
         level.playSound(player, pos, SoundEvents.HOE_TILL, SoundSource.PLAYERS, 1.0F, 1.0F);
         if (!level.isClientSide) {
            int layers = (Integer)state.getValue(LAYERS);
            if (layers > 1) {
               level.levelEvent(2001, pos, Block.getId(state));
               level.setBlock(pos, (BlockState)state.setValue(LAYERS, layers - 1), 11);
            } else {
               level.destroyBlock(pos, false);
            }

            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   static {
      Arrays.setAll(SHAPE_BY_LAYER, l -> Block.box(0.0, 0.0, 0.0, 16.0, l * 2.0 + 2.0, 16.0));
   }
}
