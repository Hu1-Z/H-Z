package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.Collections;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.block.IColored;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.AbstractPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PresentBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractPresentBlock extends WaterBlock implements EntityBlock, IColored {
   public static final VoxelShape SHAPE_LID = Block.box(1.0, 10.0, 1.0, 15.0, 14.0, 15.0);
   public static final VoxelShape SHAPE_OPEN = Block.box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);
   public static final VoxelShape SHAPE_CLOSED = Shapes.or(SHAPE_OPEN, SHAPE_LID);
   public static final BooleanProperty PACKED = ModBlockProperties.PACKED;
   private final DyeColor color;

   protected AbstractPresentBlock(DyeColor color, Properties properties) {
      super(properties);
      this.color = color;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(PACKED, false));
   }

   public boolean canBeReplaced(BlockState state, Fluid fluid) {
      return false;
   }

   @Nullable
   public DyeColor getColor() {
      return this.color;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{WATERLOGGED, PACKED});
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return level.getBlockEntity(pos) instanceof AbstractPresentBlockTile tile ? tile.interact(level, pos, state, player) : InteractionResult.PASS;
   }

   public BlockState playerWillDestroy(Level worldIn, BlockPos pos, BlockState state, Player player) {
      if (worldIn.getBlockEntity(pos) instanceof AbstractPresentBlockTile tile) {
         Utils.spawnItemWithTileData(player, tile);
      }

      return super.playerWillDestroy(worldIn, pos, state, player);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof AbstractPresentBlockTile tile) {
         ItemStack itemstack = Utils.saveTileToItem(tile);
         return Collections.singletonList(itemstack);
      } else {
         return super.getDrops(state, builder);
      }
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      ItemStack itemstack = super.getCloneItemStack(level, pos, state);
      return level.getBlockEntity(pos) instanceof AbstractPresentBlockTile tile ? Utils.saveTileToItem(tile) : itemstack;
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return state.getValue(PACKED) ? SHAPE_CLOSED : SHAPE_OPEN;
   }

   public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         worldIn.updateNeighbourForOutputSignal(pos, state.getBlock());
      }

      super.onRemove(state, worldIn, pos, newState, isMoving);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(worldIn.getBlockEntity(pos));
   }

   public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof MenuProvider menuProvider ? menuProvider : null;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return (BlockState)state.setValue(PACKED, context.getItemInHand().has(DataComponents.CONTAINER));
   }

   public void tick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource rand) {
      if (serverLevel.getBlockEntity(pos) instanceof PresentBlockTile tile) {
         tile.recheckOpen();
      }
   }
}
