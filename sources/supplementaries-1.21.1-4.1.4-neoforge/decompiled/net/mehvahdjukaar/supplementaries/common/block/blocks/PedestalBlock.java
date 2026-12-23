package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.IOptionalEntityBlock;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PedestalBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.SackItem;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PedestalBlock extends WaterBlock implements EntityBlock, WorldlyContainerHolder, IOptionalEntityBlock {
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
   public static final EnumProperty<ModBlockProperties.DisplayStatus> ITEM_STATUS = ModBlockProperties.ITEM_STATUS;
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
   protected static final VoxelShape SHAPE = Shapes.or(
      Shapes.box(0.1875, 0.125, 0.1875, 0.815, 0.885, 0.815),
      new VoxelShape[]{Shapes.box(0.0625, 0.8125, 0.0625, 0.9375, 1.0, 0.9375), Shapes.box(0.0625, 0.0, 0.0625, 0.9375, 0.1875, 0.9375)}
   );
   protected static final VoxelShape SHAPE_UP = Shapes.or(
      Shapes.box(0.1875, 0.125, 0.1875, 0.815, 1.0, 0.815), Shapes.box(0.0625, 0.0, 0.0625, 0.9375, 0.1875, 0.9375)
   );
   protected static final VoxelShape SHAPE_DOWN = Shapes.or(
      Shapes.box(0.1875, 0.0, 0.1875, 0.815, 0.885, 0.815), Shapes.box(0.0625, 0.8125, 0.0625, 0.9375, 1.0, 0.9375)
   );
   protected static final VoxelShape SHAPE_UP_DOWN = Shapes.box(0.1875, 0.0, 0.1875, 0.815, 1.0, 0.815);

   public PedestalBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(UP, false)).setValue(AXIS, Axis.X))
                  .setValue(DOWN, false))
               .setValue(WATERLOGGED, false))
            .setValue(ITEM_STATUS, ModBlockProperties.DisplayStatus.EMPTY)
      );
   }

   public static boolean canConnectTo(BlockState state, BlockPos pos, LevelAccessor world, Direction dir, boolean hasItem) {
      if (state.getBlock() instanceof PedestalBlock) {
         if (dir == Direction.DOWN) {
            return !((ModBlockProperties.DisplayStatus)state.getValue(ITEM_STATUS)).hasTile();
         }

         if (dir == Direction.UP) {
            return !hasItem;
         }
      }

      return false;
   }

   public static boolean canHaveItemAbove(LevelAccessor level, BlockPos pos) {
      BlockState above = level.getBlockState(pos.above());
      return !above.is(ModRegistry.PEDESTAL.get()) && !above.isRedstoneConductor(level, pos.above());
   }

   public static ModBlockProperties.DisplayStatus getStatus(LevelAccessor level, BlockPos pos, boolean hasItem) {
      if (hasItem) {
         return ModBlockProperties.DisplayStatus.FULL;
      } else {
         return canHaveItemAbove(level, pos) ? ModBlockProperties.DisplayStatus.EMPTY : ModBlockProperties.DisplayStatus.NONE;
      }
   }

   public float getEnchantPowerBonus(BlockState state, LevelReader world, BlockPos pos) {
      double power = CommonConfigs.Building.CRYSTAL_ENCHANTING.get();
      return power != 0.0 && world.getBlockEntity(pos) instanceof PedestalBlockTile te && te.getDisplayType() == PedestalBlockTile.DisplayType.CRYSTAL
         ? (float)power
         : 0.0F;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{UP, DOWN, WATERLOGGED, ITEM_STATUS, AXIS});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      boolean flag = level.getFluidState(pos).getType() == Fluids.WATER;
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, flag))
                  .setValue(AXIS, context.getHorizontalDirection().getAxis()))
               .setValue(ITEM_STATUS, getStatus(level, pos, false)))
            .setValue(UP, canConnectTo(level.getBlockState(pos.above()), pos, level, Direction.UP, false)))
         .setValue(DOWN, canConnectTo(level.getBlockState(pos.below()), pos, level, Direction.DOWN, false));
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      super.updateShape(stateIn, facing, facingState, level, currentPos, facingPos);
      if (facing == Direction.UP) {
         boolean hasItem = ((ModBlockProperties.DisplayStatus)stateIn.getValue(ITEM_STATUS)).hasItem();
         return (BlockState)((BlockState)stateIn.setValue(ITEM_STATUS, getStatus(level, currentPos, hasItem)))
            .setValue(UP, canConnectTo(facingState, currentPos, level, facing, hasItem));
      } else {
         return facing == Direction.DOWN
            ? (BlockState)stateIn.setValue(
               DOWN, canConnectTo(facingState, currentPos, level, facing, ((ModBlockProperties.DisplayStatus)stateIn.getValue(ITEM_STATUS)).hasItem())
            )
            : stateIn;
      }
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader world, BlockPos pos, Player player) {
      if (target.getLocation().y() > pos.getY() + 1 - 0.1875 && world.getBlockEntity(pos) instanceof ItemDisplayTile tile) {
         ItemStack i = tile.getDisplayedItem();
         if (!i.isEmpty()) {
            return i;
         }
      }

      return super.getCloneItemStack(world, pos, state);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      ItemInteractionResult resultType = ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      if (((ModBlockProperties.DisplayStatus)state.getValue(ITEM_STATUS)).hasTile() && level.getBlockEntity(pos) instanceof PedestalBlockTile tile) {
         if (stack.getItem() instanceof SackItem) {
            ItemStack it = stack.copy();
            it.setCount(1);
            ItemStack removed = tile.removeItemNoUpdate(0);
            tile.setDisplayedItem(it);
            stack.consume(1, player);
            if (!level.isClientSide()) {
               player.setItemInHand(hand, removed);
               level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.95F);
               tile.setChanged();
            } else {
               tile.clientSideUpdateWhenChanged(level.registryAccess());
            }

            resultType = ItemInteractionResult.sidedSuccess(level.isClientSide);
         } else {
            resultType = tile.interactWithPlayerItem(player, hand, stack);
         }
      }

      return resultType;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      boolean up = (Boolean)state.getValue(UP);
      boolean down = (Boolean)state.getValue(DOWN);
      if (!up) {
         return !down ? SHAPE : SHAPE_DOWN;
      } else {
         return !down ? SHAPE_UP : SHAPE_UP_DOWN;
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public boolean shouldHaveBlockEntity(BlockStateBase state) {
      return ((ModBlockProperties.DisplayStatus)state.getValue(ITEM_STATUS)).hasTile();
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return this.shouldHaveBlockEntity(pState) ? new PedestalBlockTile(pPos, pState) : null;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos) {
      if (world.getBlockEntity(pos) instanceof PedestalBlockTile tile) {
         return tile.isEmpty() ? 0 : 15;
      } else {
         return 0;
      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      if (rotation == Rotation.CLOCKWISE_180) {
         return state;
      }

      return switch ((Axis)state.getValue(AXIS)) {
         case Z -> (BlockState)state.setValue(AXIS, Axis.X);
         case X -> (BlockState)state.setValue(AXIS, Axis.Z);
         default -> state;
      };
   }

   public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos pos) {
      return (WorldlyContainer)(((ModBlockProperties.DisplayStatus)state.getValue(ITEM_STATUS)).hasTile()
         ? (PedestalBlockTile)level.getBlockEntity(pos)
         : new PedestalBlock.OptionalTileContainer(state, level, pos));
   }

   @Deprecated(forRemoval = true)
   static class OptionalTileContainer extends SimpleContainer implements WorldlyContainer {
      private final BlockState state;
      private final LevelAccessor level;
      private final BlockPos pos;
      private WorldlyContainer tileReference = null;

      public OptionalTileContainer(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos) {
         super(1);
         this.state = blockState;
         this.level = levelAccessor;
         this.pos = blockPos;
      }

      public boolean stillValid(Player player) {
         return this.tileReference == null;
      }

      public ItemStack getItem(int slot) {
         return this.tileReference != null ? this.tileReference.getItem(slot) : super.getItem(slot);
      }

      public ItemStack removeItem(int slot, int amount) {
         return this.tileReference != null ? this.tileReference.removeItem(slot, amount) : super.removeItem(slot, amount);
      }

      public boolean isEmpty() {
         return this.tileReference != null ? this.tileReference.isEmpty() : super.isEmpty();
      }

      public ItemStack removeItemNoUpdate(int slot) {
         return this.tileReference != null ? this.tileReference.removeItemNoUpdate(slot) : super.removeItemNoUpdate(slot);
      }

      public void clearContent() {
         if (this.tileReference != null) {
            this.tileReference.clearContent();
         } else {
            super.clearContent();
         }
      }

      public boolean canPlaceItem(int index, ItemStack stack) {
         return this.tileReference != null ? this.tileReference.canPlaceItem(index, stack) : super.canPlaceItem(index, stack);
      }

      public int getMaxStackSize() {
         return this.tileReference != null ? this.tileReference.getMaxStackSize() : 1;
      }

      public int[] getSlotsForFace(Direction side) {
         return this.tileReference != null ? this.tileReference.getSlotsForFace(side) : new int[]{0};
      }

      public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
         return this.tileReference != null ? this.canTakeItemThroughFace(index, itemStack, direction) : true;
      }

      public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
         return this.tileReference != null ? this.tileReference.canTakeItemThroughFace(index, stack, direction) : !this.isEmpty();
      }

      public void setChanged() {
         if (!this.isEmpty()) {
            ItemStack item = this.getItem(0);
            if (!item.isEmpty()) {
               this.level.setBlock(this.pos, (BlockState)this.state.setValue(PedestalBlock.ITEM_STATUS, ModBlockProperties.DisplayStatus.EMPTY), 3);
            }

            if (this.level.getBlockEntity(this.pos) instanceof WorldlyContainer c) {
               this.tileReference = c;
               c.setItem(0, item);
            }
         }
      }
   }
}
