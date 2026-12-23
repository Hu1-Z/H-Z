package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.init.MdmModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FurniturePartBlock extends Block implements SimpleWaterloggedBlock {
   public static final IntegerProperty X = IntegerProperty.create("offset_x", 0, 8);
   public static final IntegerProperty Y = IntegerProperty.create("offset_y", 0, 8);
   public static final IntegerProperty Z = IntegerProperty.create("offset_z", 0, 8);
   public static final BooleanProperty EXTENDED = BooleanProperty.create("extended");
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public FurniturePartBlock() {
      super(
         Properties.of()
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .dynamicShape()
            .pushReaction(FurnitureFootprint.IMMOVABLE)
            .isRedstoneConductor((state, level, pos) -> false)
      );
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(X, 1)).setValue(Y, 1))
                  .setValue(Z, 1))
               .setValue(WATERLOGGED, false))
            .setValue(EXTENDED, false)
      );
   }

   public static BlockState forOffset(BlockPos offset, BlockState replaced) {
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((Block)MdmModBlocks.FURNITURE_PART.get())
                     .defaultBlockState()
                     .setValue(EXTENDED, true))
                  .setValue(X, offset.getX() + 4))
               .setValue(Y, offset.getY() + 4))
            .setValue(Z, offset.getZ() + 4))
         .setValue(WATERLOGGED, replaced.getFluidState().getType() == Fluids.WATER);
   }

   public static BlockPos parentPos(BlockState state, BlockPos pos) {
      int center = state.getValue(EXTENDED) ? 4 : 1;
      return pos.offset(center - (Integer)state.getValue(X), center - (Integer)state.getValue(Y), center - (Integer)state.getValue(Z));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{X, Y, Z, WATERLOGGED, EXTENDED});
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return FurnitureFootprint.partShape(level, pos, state);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return FurnitureFootprint.partCollisionShape(level, pos, state);
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      int center = state.getValue(EXTENDED) ? 4 : 1;
      BlockPos offset = new BlockPos((Integer)state.getValue(X) - center, (Integer)state.getValue(Y) - center, (Integer)state.getValue(Z) - center)
         .rotate(rotation);
      return (BlockState)((BlockState)state.setValue(X, offset.getX() + center)).setValue(Z, offset.getZ() + center);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      int center = state.getValue(EXTENDED) ? 4 : 1;

      return switch (mirror) {
         case LEFT_RIGHT -> (BlockState)state.setValue(Z, 2 * center - (Integer)state.getValue(Z));
         case FRONT_BACK -> (BlockState)state.setValue(X, 2 * center - (Integer)state.getValue(X));
         default -> state;
      };
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      if (context.getItemInHand().getItem() instanceof BlockItem item) {
         BlockPos var6 = parentPos(state, context.getClickedPos());
         BlockState candidate = item.getBlock().defaultBlockState();
         if (candidate.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            candidate = (BlockState)candidate.setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
         }

         return FurnitureFootprint.compatible(candidate, context.getClickedPos(), context.getLevel().getBlockState(var6), var6);
      } else {
         return false;
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide && player.isCreative() && FurnitureFootprint.validPart(level, pos, state)) {
         FurnitureFootprint.destroyParents(level, pos, state, false);
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      BlockPos parent = parentPos(state, pos);
      if (level.hasChunkAt(parent) && !FurnitureFootprint.validPart(level, pos, state)) {
         level.setBlock(pos, state.getFluidState().createLegacyBlock(), 3);
      }
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      if (!FurnitureFootprint.validPart(level, pos, state)) {
         return ItemStack.EMPTY;
      }

      BlockPos parent = parentPos(state, pos);
      BlockState owner = level.getBlockState(parent);
      return owner.getBlock().getCloneItemStack(level, parent, owner);
   }

   private static InteractionResult useParent(Level level, BlockPos parent, Player player, BlockHitResult hit) {
      BlockState owner = level.getBlockState(parent);
      InteractionResult result = SeatBlock.use(owner, level, parent, player);
      return result.consumesAction() ? result : owner.useWithoutItem(level, player, parentHit(hit, parent));
   }

   private static BlockHitResult parentHit(BlockHitResult hit, BlockPos parent) {
      return new BlockHitResult(hit.getLocation(), hit.getDirection(), parent, hit.isInside());
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      BlockPos parent = parentPos(state, pos);
      return FurnitureFootprint.validPart(level, pos, state) ? useParent(level, parent, player, hit) : InteractionResult.PASS;
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      BlockPos parent = parentPos(state, pos);
      return FurnitureFootprint.validPart(level, pos, state)
         ? level.getBlockState(parent).useItemOn(stack, level, player, hand, parentHit(hit, parent))
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
      if (!state.is(replacement.getBlock())) {
         FurnitureFootprint.partRemoved(level, pos, state, replacement);
      }

      super.onRemove(state, level, pos, replacement, moving);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      level.scheduleTick(pos, this, 1);
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return state;
   }
}
