package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.Collections;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.LunchBoxBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.VariableSizeContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LunchBoxBlock extends WaterBlock implements EntityBlock, IWashable {
   public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty DYED = ModBlockProperties.DYED;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   private static final VoxelShape SHAPE = box(2.0, 0.0, 2.0, 14.0, 7.0, 14.0);
   private static final VoxelShape SHAPE_HANGING = box(2.0, 4.0, 2.0, 14.0, 11.0, 14.0);

   public LunchBoxBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(DYED, false))
               .setValue(OPEN, false))
            .setValue(HANGING, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{HANGING, FACING, OPEN, DYED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      ItemStack item = context.getItemInHand();
      boolean dyed = item.has(DataComponents.DYED_COLOR);
      return (BlockState)((BlockState)((BlockState)super.getStateForPlacement(context).setValue(DYED, dyed)).setValue(FACING, context.getHorizontalDirection()))
         .setValue(HANGING, context.getClickedFace() == Direction.DOWN);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(HANGING) ? SHAPE_HANGING : SHAPE;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new LunchBoxBlockTile(pPos, pState);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (player.isSpectator()) {
         return InteractionResult.CONSUME;
      } else if (level.getBlockEntity(pos) instanceof var tile && player instanceof ServerPlayer sp) {
         VariableSizeContainerMenu.openTileMenu(sp, tile);
         PiglinAi.angerNearbyPiglins(player, true);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.PASS;
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (level.getBlockEntity(pos) instanceof LunchBoxBlockTile tile) {
         Utils.spawnItemWithTileData(player, tile);
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof LunchBoxBlockTile tile) {
         ItemStack lunchBox = Utils.saveTileToItem(tile);
         return Collections.singletonList(lunchBox);
      } else {
         return super.getDrops(state, builder);
      }
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return level.getBlockEntity(pos) instanceof LunchBoxBlockTile tile ? Utils.saveTileToItem(tile) : super.getCloneItemStack(level, pos, state);
   }

   public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         worldIn.updateNeighbourForOutputSignal(pos, state.getBlock());
         super.onRemove(state, worldIn, pos, newState, isMoving);
      }
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof Container tile ? AbstractContainerMenu.getRedstoneSignalFromContainer(tile) : 0;
   }

   public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof MenuProvider menuProvider ? menuProvider : null;
   }

   public boolean tryWash(Level level, BlockPos blockPos, BlockState blockState, Vec3 vec3) {
      if ((Boolean)blockState.getValue(DYED)) {
         if (level.getBlockEntity(blockPos) instanceof LunchBoxBlockTile te) {
            te.setDyedColor(null);
         }

         level.setBlockAndUpdate(blockPos, (BlockState)blockState.setValue(DYED, false));
         return true;
      } else {
         return false;
      }
   }
}
