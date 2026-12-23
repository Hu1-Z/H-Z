package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookType;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManager;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BookPileBlock extends WaterBlock implements EntityBlock {
   public static final IntegerProperty BOOKS = ModBlockProperties.BOOKS;
   private static final VoxelShape SHAPE_1 = Block.box(3.0, 0.0, 3.0, 13.0, 4.0, 13.0);
   private static final VoxelShape SHAPE_2 = Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);
   private static final VoxelShape SHAPE_3 = Block.box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0);
   private static final VoxelShape SHAPE_4 = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
   private final boolean horizontal;

   public BookPileBlock(Properties properties) {
      this(properties, false);
   }

   public BookPileBlock(Properties properties, boolean horizontal) {
      super(properties);
      this.horizontal = horizontal;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(BOOKS, 1));
   }

   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
      if (player.isCreative()) {
         player.awardStat(Stats.BLOCK_MINED.get(this));
         player.causeFoodExhaustion(0.005F);
      } else {
         super.playerDestroy(level, player, pos, state, blockEntity, tool);
      }
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack) {
      if (world.getBlockEntity(pos) instanceof BookPileBlockTile tile) {
         ItemStack copy = stack.copyWithCount(1);
         tile.setItem((Integer)state.getValue(BOOKS) - 1, copy);
      }
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      if ((Integer)state.getValue(BOOKS) < 4) {
         ItemStack stack = context.getItemInHand();
         BookType type = PlaceableBookManager.get(stack.getItem(), this.horizontal, context.getLevel().registryAccess());
         if (type != null) {
            return true;
         }
      }

      return super.canBeReplaced(state, context);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{BOOKS});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      return blockstate.getBlock() instanceof BookPileBlock
         ? (BlockState)blockstate.setValue(BOOKS, (Integer)blockstate.getValue(BOOKS) + 1)
         : super.getStateForPlacement(context);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.below()).isSolid();
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new BookPileBlockTile(pPos, pState, false);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      if (level.getBlockEntity(pos) instanceof BookPileBlockTile tile) {
         tile.getItem((Integer)state.getValue(BOOKS) - 1);
      }

      return Items.BOOK.getDefaultInstance();
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return level.getBlockEntity(pos) instanceof BookPileBlockTile tile
         ? tile.getItem(this.getBookIndex(state, pos, target.getLocation()))
         : Items.BOOK.getDefaultInstance();
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch (state.getValue(BOOKS)) {
         case 2 -> SHAPE_2;
         case 3 -> SHAPE_3;
         case 4 -> SHAPE_4;
         default -> SHAPE_1;
      };
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public float getEnchantPowerBonus(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockEntity(pos) instanceof BookPileBlockTile tile ? tile.getEnchantPower() : 0.0F;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return Utils.mayPerformBlockAction(player, pos, stack)
            && level.getBlockEntity(pos) instanceof BookPileBlockTile tile
            && stack.isEmpty()
            && player.isSecondaryUseActive()
         ? tile.interactWithPlayerItem(player, hand, stack, this.getBookIndex(state, pos, hitResult.getLocation()))
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   protected int getBookIndex(BlockState state, BlockPos pos, Vec3 location) {
      double f = 5.0 * (location.y - pos.getY()) / SHAPE_4.bounds().maxY;
      return Mth.clamp((int)f, 0, (Integer)state.getValue(BOOKS) - 1);
   }
}
