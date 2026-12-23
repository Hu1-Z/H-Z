package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.block.IRotatable;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlagBlockTile;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FarmersDelightCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class StickBlock extends WaterBlock implements IRotatable {
   public static final BooleanProperty AXIS_X = ModBlockProperties.AXIS_X;
   public static final BooleanProperty AXIS_Y = ModBlockProperties.AXIS_Y;
   public static final BooleanProperty AXIS_Z = ModBlockProperties.AXIS_Z;
   public static final Map<Axis, BooleanProperty> AXIS2PROPERTY = Map.of(Axis.X, AXIS_X, Axis.Y, AXIS_Y, Axis.Z, AXIS_Z);
   protected static final VoxelShape Y_AXIS_AABB = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0);
   protected static final VoxelShape Z_AXIS_AABB = Block.box(7.0, 7.0, 0.0, 9.0, 9.0, 16.0);
   protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 7.0, 7.0, 16.0, 9.0, 9.0);
   protected static final VoxelShape Y_Z_AXIS_AABB = Shapes.or(Y_AXIS_AABB, Z_AXIS_AABB);
   protected static final VoxelShape Y_X_AXIS_AABB = Shapes.or(Y_AXIS_AABB, X_AXIS_AABB);
   protected static final VoxelShape X_Z_AXIS_AABB = Shapes.or(X_AXIS_AABB, Z_AXIS_AABB);
   protected static final VoxelShape X_Y_Z_AXIS_AABB = Shapes.or(X_AXIS_AABB, new VoxelShape[]{Y_AXIS_AABB, Z_AXIS_AABB});

   public StickBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, Boolean.FALSE))
                  .setValue(AXIS_Y, true))
               .setValue(AXIS_X, false))
            .setValue(AXIS_Z, false)
      );
   }

   public static VoxelShape getStickShape(boolean x, boolean y, boolean z) {
      if (x) {
         if (y) {
            return z ? X_Y_Z_AXIS_AABB : Y_X_AXIS_AABB;
         } else {
            return z ? X_Z_AXIS_AABB : X_AXIS_AABB;
         }
      } else if (z) {
         return y ? Y_Z_AXIS_AABB : Z_AXIS_AABB;
      } else {
         return Y_AXIS_AABB;
      }
   }

   private static boolean isVertical(BlockState state) {
      return (Boolean)state.getValue(AXIS_Y) && !(Boolean)state.getValue(AXIS_X) && !(Boolean)state.getValue(AXIS_Z);
   }

   public static boolean findConnectedFlag(Level level, BlockPos pos, Direction searchDir, Direction moveDir, int it) {
      if (it > CommonConfigs.Building.FLAG_POLE_LENGTH.get()) {
         return false;
      }

      BlockState state = level.getBlockState(pos);
      Block b = state.getBlock();
      if (b == ModRegistry.STICK_BLOCK.get() && isVertical(state)) {
         return findConnectedFlag(level, pos.relative(searchDir), searchDir, moveDir, it + 1);
      }

      if (b instanceof FlagBlock && it != 0) {
         BlockPos toPos = pos.relative(moveDir);
         BlockState stick = level.getBlockState(toPos);
         if (level.getBlockEntity(pos) instanceof FlagBlockTile tile && stick.getBlock() == ModRegistry.STICK_BLOCK.get() && isVertical(stick)) {
            level.setBlockAndUpdate(pos, stick);
            level.setBlockAndUpdate(toPos, state);
            CompoundTag tag = tile.saveWithoutMetadata(level.registryAccess());
            BlockEntity te = level.getBlockEntity(toPos);
            if (te != null) {
               te.loadWithComponents(tag, level.registryAccess());
            }

            level.playSound(null, toPos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.4F);
            return true;
         }
      }

      return false;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{AXIS_X, AXIS_Y, AXIS_Z});
   }

   public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
      boolean x = (Boolean)state.getValue(AXIS_X);
      boolean y = (Boolean)state.getValue(AXIS_Y);
      boolean z = (Boolean)state.getValue(AXIS_Z);
      return getStickShape(x, y, z);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      BooleanProperty axis = AXIS2PROPERTY.get(context.getClickedFace().getAxis());
      return !blockstate.is(this) && (!CompatHandler.FARMERS_DELIGHT || !FarmersDelightCompat.canAddStickToTomato(blockstate, axis))
         ? (BlockState)((BlockState)super.getStateForPlacement(context).setValue(AXIS_Y, false)).setValue(axis, true)
         : (BlockState)blockstate.setValue(axis, true);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      if (!context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem())) {
         BooleanProperty axis = AXIS2PROPERTY.get(context.getClickedFace().getAxis());
         if (!(Boolean)state.getValue(axis)) {
            return true;
         }
      }

      return super.canBeReplaced(state, context);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (!stack.isEmpty() || hand != InteractionHand.MAIN_HAND || !CommonConfigs.Building.FLAG_POLE.get()) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      if (this != ModRegistry.STICK_BLOCK.get()) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      if (level.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      }

      Direction moveDir = player.isShiftKeyDown() ? Direction.DOWN : Direction.UP;
      findConnectedFlag(level, pos, Direction.UP, moveDir, 0);
      findConnectedFlag(level, pos, Direction.DOWN, moveDir, 0);
      return ItemInteractionResult.CONSUME;
   }

   public BlockState applyRotationLock(Level level, BlockPos blockPos, BlockState state, Direction dir, int half) {
      int i = 0;
      if ((Boolean)state.getValue(AXIS_X)) {
         i++;
      }

      if ((Boolean)state.getValue(AXIS_Y)) {
         i++;
      }

      if ((Boolean)state.getValue(AXIS_Z)) {
         i++;
      }

      if (i == 1) {
         ((BlockState)((BlockState)((BlockState)state.setValue(AXIS_Z, false)).setValue(AXIS_X, false)).setValue(AXIS_Y, false))
            .setValue((Property)AXIS2PROPERTY.get(dir.getAxis()), true);
      }

      return state;
   }

   public Optional<BlockState> getRotatedState(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation, Direction axis, @Nullable Vec3 hit) {
      if (rotation == Rotation.CLOCKWISE_180) {
         return Optional.empty();
      }

      boolean x = (Boolean)state.getValue(AXIS_X);
      boolean y = (Boolean)state.getValue(AXIS_Y);
      boolean z = (Boolean)state.getValue(AXIS_Z);

      BlockState newState = switch (axis.getAxis()) {
         case Y -> (BlockState)((BlockState)state.setValue(AXIS_X, z)).setValue(AXIS_Z, x);
         case X -> (BlockState)((BlockState)state.setValue(AXIS_Y, z)).setValue(AXIS_Z, y);
         case Z -> (BlockState)((BlockState)state.setValue(AXIS_X, y)).setValue(AXIS_Y, x);
         default -> throw new MatchException(null, null);
      };
      return newState != state ? Optional.of(newState) : Optional.empty();
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return this.getRotatedState(state, null, null, rotation, Direction.UP, null).orElse(state);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder pBuilder) {
      int i = 0;
      if ((Boolean)state.getValue(AXIS_X)) {
         i++;
      }

      if ((Boolean)state.getValue(AXIS_Y)) {
         i++;
      }

      if ((Boolean)state.getValue(AXIS_Z)) {
         i++;
      }

      return List.of(new ItemStack(this.asItem(), i));
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor levelIn, BlockPos currentPos, BlockPos facingPos) {
      if (this == ModRegistry.STICK_BLOCK.get()) {
      }

      return super.updateShape(stateIn, facing, facingState, levelIn, currentPos, facingPos);
   }
}
