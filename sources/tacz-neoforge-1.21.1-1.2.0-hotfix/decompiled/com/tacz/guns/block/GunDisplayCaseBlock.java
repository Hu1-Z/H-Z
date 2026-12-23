package com.tacz.guns.block;

import com.mojang.serialization.MapCodec;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.block.entity.GunDisplayCaseBlockEntity;
import com.tacz.guns.config.util.GunPegboardItemConfigRead;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GunDisplayCaseBlock extends BaseEntityBlock {
   public static final MapCodec<GunDisplayCaseBlock> CODEC = simpleCodec(GunDisplayCaseBlock::new);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty LOCKED = BooleanProperty.create("locked");
   public static final BooleanProperty LEFT = BooleanProperty.create("left");
   public static final BooleanProperty RIGHT = BooleanProperty.create("right");
   public static final BooleanProperty UP = BooleanProperty.create("up");
   public static final BooleanProperty DOWN = BooleanProperty.create("down");
   private static final int MAX_GROUP_TOGGLE = 512;
   private static final int LOCK_UPDATE_FLAGS = 18;
   private static final VoxelShape NORTH_LOCKED_SHAPE = Block.box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0);
   private static final VoxelShape SOUTH_LOCKED_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0);
   private static final VoxelShape WEST_LOCKED_SHAPE = Block.box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape EAST_LOCKED_SHAPE = Block.box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0);
   private static final VoxelShape NORTH_BACK_PANEL_SHAPE = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
   private static final VoxelShape SOUTH_BACK_PANEL_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
   private static final VoxelShape WEST_BACK_PANEL_SHAPE = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape EAST_BACK_PANEL_SHAPE = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
   private static final VoxelShape NORTH_OPEN_SHAPE = Shapes.or(
      NORTH_BACK_PANEL_SHAPE,
      new VoxelShape[]{
         Block.box(0.0, 0.0, 4.0, 1.0, 16.0, 16.0),
         Block.box(15.0, 0.0, 4.0, 16.0, 16.0, 16.0),
         Block.box(0.0, 0.0, 4.0, 16.0, 1.0, 16.0),
         Block.box(0.0, 15.0, 4.0, 16.0, 16.0, 16.0)
      }
   );
   private static final VoxelShape SOUTH_OPEN_SHAPE = Shapes.or(
      SOUTH_BACK_PANEL_SHAPE,
      new VoxelShape[]{
         Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 12.0),
         Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 12.0),
         Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 12.0),
         Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 12.0)
      }
   );
   private static final VoxelShape WEST_OPEN_SHAPE = Shapes.or(
      WEST_BACK_PANEL_SHAPE,
      new VoxelShape[]{
         Block.box(4.0, 0.0, 0.0, 16.0, 16.0, 1.0),
         Block.box(4.0, 0.0, 15.0, 16.0, 16.0, 16.0),
         Block.box(4.0, 0.0, 0.0, 16.0, 1.0, 16.0),
         Block.box(4.0, 15.0, 0.0, 16.0, 16.0, 16.0)
      }
   );
   private static final VoxelShape EAST_OPEN_SHAPE = Shapes.or(
      EAST_BACK_PANEL_SHAPE,
      new VoxelShape[]{
         Block.box(0.0, 0.0, 0.0, 12.0, 16.0, 1.0),
         Block.box(0.0, 0.0, 15.0, 12.0, 16.0, 16.0),
         Block.box(0.0, 0.0, 0.0, 12.0, 1.0, 16.0),
         Block.box(0.0, 15.0, 0.0, 12.0, 16.0, 16.0)
      }
   );

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public GunDisplayCaseBlock() {
      this(Properties.of().mapColor(MapColor.METAL).sound(SoundType.GLASS).strength(0.5F, 1200.0F).noOcclusion());
   }

   public GunDisplayCaseBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any())
                           .setValue(FACING, Direction.NORTH))
                        .setValue(LOCKED, true))
                     .setValue(LEFT, false))
                  .setValue(RIGHT, false))
               .setValue(UP, false))
            .setValue(DOWN, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, LOCKED, LEFT, RIGHT, UP, DOWN});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new GunDisplayCaseBlockEntity(pos, state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Direction clickedFace = context.getClickedFace();
      BlockPos clickedPos = pos.relative(clickedFace.getOpposite());
      BlockState clickedState = level.getBlockState(clickedPos);
      boolean clickedDisplayCase = clickedState.getBlock() instanceof GunDisplayCaseBlock;
      Direction facing = getPlacementFacing(context, clickedState, clickedDisplayCase);
      BlockState state = (BlockState)this.defaultBlockState().setValue(FACING, facing);
      if (context.isSecondaryUseActive()) {
         return state;
      }

      Set<BlockPos> forceConnectedPositions = clickedDisplayCase ? collectConnectedCases(level, clickedPos, facing) : null;
      return this.updateConnections(level, pos, state, forceConnectedPositions);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      BooleanProperty property = propertyForDirection((Direction)state.getValue(FACING), direction);
      return property != null && state.getValue(property) && !connectsTo(state, facingState) ? (BlockState)state.setValue(property, false) : state;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      if (!level.isClientSide() && !oldState.is(state.getBlock())) {
         syncConnectedNeighbors(level, pos, state);
      }
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      InteractionResult result = this.interact(state, level, pos, player, hand, hit);

      return switch (result) {
         case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
         case CONSUME -> ItemInteractionResult.CONSUME;
         case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
         case FAIL -> ItemInteractionResult.FAIL;
         default -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      };
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return this.interact(state, level, pos, player, InteractionHand.MAIN_HAND, hit);
   }

   private InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      ItemStack held = player.getItemInHand(hand);
      boolean holdingGun = held.getItem() instanceof IGun;
      if (player.isShiftKeyDown()) {
         if (player.getMainHandItem().getItem() instanceof IGun) {
            return InteractionResult.PASS;
         }

         this.toggleLockFromInteraction(level, pos, state);
         return InteractionResult.sidedSuccess(level.isClientSide());
      } else if (!(Boolean)state.getValue(LOCKED)) {
         int slot = GunDisplayCaseSlotHelper.getSlot(state, pos, hit.getLocation());
         if (slot < 0) {
            return InteractionResult.PASS;
         }

         if (level.getBlockEntity(pos) instanceof GunDisplayCaseBlockEntity displayCase) {
            if (level.isClientSide()) {
               return InteractionResult.SUCCESS;
            }

            ItemStack stored = displayCase.getItem(slot);
            if (stored.isEmpty()) {
               if (!held.isEmpty() && GunPegboardItemConfigRead.canPlace(held) && displayCase.setItem(slot, held)) {
                  if (!player.getAbilities().instabuild) {
                     held.shrink(1);
                  }

                  level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                  return InteractionResult.CONSUME;
               } else {
                  return held.isEmpty() ? InteractionResult.CONSUME : InteractionResult.PASS;
               }
            } else if (displayCase.rotateItem(slot)) {
               level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
               return InteractionResult.CONSUME;
            } else {
               return InteractionResult.PASS;
            }
         } else {
            return InteractionResult.PASS;
         }
      } else {
         return !held.isEmpty() && !holdingGun ? InteractionResult.PASS : InteractionResult.sidedSuccess(level.isClientSide());
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if ((Boolean)state.getValue(LOCKED)) {
         return switch ((Direction)state.getValue(FACING)) {
            case SOUTH -> SOUTH_LOCKED_SHAPE;
            case WEST -> WEST_LOCKED_SHAPE;
            case EAST -> EAST_LOCKED_SHAPE;
            case NORTH -> NORTH_LOCKED_SHAPE;
            default -> Shapes.block();
         };
      } else {
         return switch ((Direction)state.getValue(FACING)) {
            case SOUTH -> SOUTH_BACK_PANEL_SHAPE;
            case WEST -> WEST_BACK_PANEL_SHAPE;
            case EAST -> EAST_BACK_PANEL_SHAPE;
            case NORTH -> NORTH_BACK_PANEL_SHAPE;
            default -> Shapes.block();
         };
      }
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if ((Boolean)state.getValue(LOCKED)) {
         return this.getShape(state, level, pos, context);
      }

      return switch ((Direction)state.getValue(FACING)) {
         case SOUTH -> SOUTH_OPEN_SHAPE;
         case WEST -> WEST_OPEN_SHAPE;
         case EAST -> EAST_OPEN_SHAPE;
         case NORTH -> NORTH_OPEN_SHAPE;
         default -> Shapes.block();
      };
   }

   public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!oldState.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GunDisplayCaseBlockEntity displayCase) {
         displayCase.dropAllItems();
      }

      super.onRemove(oldState, level, pos, newState, movedByPiston);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.DESTROY;
   }

   private BlockState updateConnections(LevelAccessor level, BlockPos pos, BlockState state, @Nullable Set<BlockPos> forceConnectedPositions) {
      Direction facing = (Direction)state.getValue(FACING);
      return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(
                  LEFT, shouldAutoConnectTo(level, pos, state, leftOf(facing), forceConnectedPositions)
               ))
               .setValue(RIGHT, shouldAutoConnectTo(level, pos, state, rightOf(facing), forceConnectedPositions)))
            .setValue(UP, shouldAutoConnectTo(level, pos, state, Direction.UP, forceConnectedPositions)))
         .setValue(DOWN, shouldAutoConnectTo(level, pos, state, Direction.DOWN, forceConnectedPositions));
   }

   private static Direction getPlacementFacing(BlockPlaceContext context, BlockState clickedState, boolean clickedDisplayCase) {
      if (clickedDisplayCase) {
         return (Direction)clickedState.getValue(FACING);
      }

      Direction clickedFace = context.getClickedFace();
      return clickedFace.getAxis() == Axis.Y ? context.getHorizontalDirection().getOpposite() : clickedFace;
   }

   private static boolean shouldAutoConnectTo(
      LevelAccessor level, BlockPos pos, BlockState state, Direction direction, @Nullable Set<BlockPos> forceConnectedPositions
   ) {
      BlockPos neighborPos = pos.relative(direction);
      BlockState neighborState = level.getBlockState(neighborPos);
      if (!connectsTo(state, neighborState)) {
         return false;
      }

      if (forceConnectedPositions != null && forceConnectedPositions.contains(neighborPos)) {
         return true;
      }

      BooleanProperty neighborProperty = propertyForDirection((Direction)neighborState.getValue(FACING), direction.getOpposite());
      return neighborProperty != null && (Boolean)neighborState.getValue(neighborProperty);
   }

   private static Set<BlockPos> collectConnectedCases(LevelAccessor level, BlockPos start, Direction facing) {
      ArrayDeque<BlockPos> queue = new ArrayDeque<>();
      Set<BlockPos> checked = new HashSet<>();
      Set<BlockPos> connected = new HashSet<>();
      queue.add(start);

      while (!queue.isEmpty() && checked.size() < 512) {
         BlockPos pos = queue.removeFirst();
         if (checked.add(pos)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof GunDisplayCaseBlock && state.getValue(FACING) == facing) {
               connected.add(pos);
               addConnectedCases(queue, pos, state);
            }
         }
      }

      return connected;
   }

   private static void syncConnectedNeighbors(Level level, BlockPos pos, BlockState state) {
      Direction facing = (Direction)state.getValue(FACING);
      syncConnectedNeighbor(level, pos, state, leftOf(facing), LEFT);
      syncConnectedNeighbor(level, pos, state, rightOf(facing), RIGHT);
      syncConnectedNeighbor(level, pos, state, Direction.UP, UP);
      syncConnectedNeighbor(level, pos, state, Direction.DOWN, DOWN);
   }

   private static void syncConnectedNeighbor(Level level, BlockPos pos, BlockState state, Direction direction, BooleanProperty property) {
      if ((Boolean)state.getValue(property)) {
         BlockPos neighborPos = pos.relative(direction);
         BlockState neighborState = level.getBlockState(neighborPos);
         if (connectsTo(state, neighborState)) {
            BooleanProperty neighborProperty = propertyForDirection((Direction)neighborState.getValue(FACING), direction.getOpposite());
            if (neighborProperty != null && !(Boolean)neighborState.getValue(neighborProperty)) {
               level.setBlock(neighborPos, (BlockState)neighborState.setValue(neighborProperty, true), 18);
            }
         }
      }
   }

   private static boolean connectsTo(BlockState state, BlockState neighbor) {
      return neighbor.getBlock() instanceof GunDisplayCaseBlock && neighbor.getValue(FACING) == state.getValue(FACING);
   }

   private static BooleanProperty propertyForDirection(Direction facing, Direction direction) {
      if (direction == Direction.UP) {
         return UP;
      } else if (direction == Direction.DOWN) {
         return DOWN;
      } else if (direction == leftOf(facing)) {
         return LEFT;
      } else {
         return direction == rightOf(facing) ? RIGHT : null;
      }
   }

   private static Direction leftOf(Direction facing) {
      return facing.getCounterClockWise();
   }

   private static Direction rightOf(Direction facing) {
      return facing.getClockWise();
   }

   public void toggleLockFromInteraction(Level level, BlockPos pos, BlockState state) {
      if (!level.isClientSide()) {
         this.toggleLinkedCases(level, pos, !(Boolean)state.getValue(LOCKED));
         level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.8F, state.getValue(LOCKED) ? 1.1F : 0.9F);
      }
   }

   private void toggleLinkedCases(Level level, BlockPos start, boolean locked) {
      BlockState startState = level.getBlockState(start);
      if (startState.getBlock() instanceof GunDisplayCaseBlock) {
         Direction facing = (Direction)startState.getValue(FACING);
         ArrayDeque<BlockPos> queue = new ArrayDeque<>();
         Set<BlockPos> visited = new HashSet<>();
         queue.add(start);

         while (!queue.isEmpty() && visited.size() < 512) {
            BlockPos pos = queue.removeFirst();
            if (visited.add(pos)) {
               BlockState state = level.getBlockState(pos);
               if (state.getBlock() instanceof GunDisplayCaseBlock && state.getValue(FACING) == facing) {
                  if ((Boolean)state.getValue(LOCKED) != locked) {
                     level.setBlock(pos, (BlockState)state.setValue(LOCKED, locked), 18);
                  }

                  addConnectedCases(queue, pos, state);
               }
            }
         }
      }
   }

   public List<BlockPos> getConnectedNeighbors(BlockGetter level, BlockPos pos, BlockState state) {
      List<BlockPos> neighbors = new ArrayList<>(4);
      addConnectedCases(neighbors, pos, state);
      neighbors.removeIf(neighbor -> !connectsTo(state, level.getBlockState(neighbor)));
      return neighbors;
   }

   private static void addConnectedCases(Collection<BlockPos> positions, BlockPos pos, BlockState state) {
      Direction facing = (Direction)state.getValue(FACING);
      if ((Boolean)state.getValue(LEFT)) {
         positions.add(pos.relative(leftOf(facing)));
      }

      if ((Boolean)state.getValue(RIGHT)) {
         positions.add(pos.relative(rightOf(facing)));
      }

      if ((Boolean)state.getValue(UP)) {
         positions.add(pos.above());
      }

      if ((Boolean)state.getValue(DOWN)) {
         positions.add(pos.below());
      }
   }
}
