package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ILavaAndWaterLoggable;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SafeBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.components.SafeOwner;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SafeBlock extends Block implements ILavaAndWaterLoggable, EntityBlock {
   public static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty LAVALOGGED = ModBlockProperties.LAVALOGGED;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final ResourceLocation CONTENTS = ResourceLocation.withDefaultNamespace("contents");

   public SafeBlock(Properties properties) {
      super(properties.lightLevel(state -> state.getValue(LAVALOGGED) ? 15 : 0));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(OPEN, false)).setValue(FACING, Direction.NORTH))
               .setValue(WATERLOGGED, false))
            .setValue(LAVALOGGED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{OPEN, FACING, WATERLOGGED, LAVALOGGED});
   }

   public void tick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource rand) {
      if (serverLevel.getBlockEntity(pos) instanceof SafeBlockTile tile) {
         tile.recheckOpen();
      }
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(LAVALOGGED)) {
         level.scheduleTick(currentPos, Fluids.LAVA, Fluids.LAVA.getTickDelay(level));
      } else if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(stateIn, facing, facingState, level, currentPos, facingPos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
      Fluid fluid = fluidState.getType();
      boolean full = fluidState.getAmount() == 8;
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()))
            .setValue(WATERLOGGED, full && fluid == Fluids.WATER))
         .setValue(LAVALOGGED, full && fluid == Fluids.LAVA);
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return true;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SafeBlockTile(pos, state);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      } else if (player.isSpectator()) {
         return ItemInteractionResult.CONSUME;
      } else {
         return level.getBlockEntity(pos) instanceof SafeBlockTile tile && tile.handleAction(player, stack)
            ? ItemInteractionResult.CONSUME
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      SafeOwner owner = (SafeOwner)stack.get(ModComponents.SAFE_OWNER.get());
      if (owner != null) {
         owner.addToTooltip(context, tooltipComponents::add, tooltipFlag);
      }

      ItemsUtil.addShulkerLikeTooltips(stack, tooltipComponents);
      if (MiscUtils.showsHints(tooltipFlag)) {
         tooltipComponents.add(KeyLockableTile.KEY_LOCKABLE_TOOLTIP);
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (level.getBlockEntity(pos) instanceof SafeBlockTile tile) {
         Utils.spawnItemWithTileData(player, tile);
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return CommonConfigs.Functional.SAFE_UNBREAKABLE.get() && level.getBlockEntity(pos) instanceof SafeBlockTile tile && !tile.canPlayerOpen(player, false)
         ? 0.0F
         : super.getDestroyProgress(state, player, level, pos);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof SafeBlockTile tile) {
         builder = builder.withDynamicDrop(CONTENTS, context -> {
            for (int i = 0; i < tile.getContainerSize(); i++) {
               context.accept(tile.getItem(i));
            }
         });
      }

      return super.getDrops(state, builder);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      ItemStack itemstack = super.getCloneItemStack(level, pos, state);
      if (level.getBlockEntity(pos) instanceof SafeBlockTile tile) {
         Utils.saveTileToItem(tile);
      }

      return itemstack;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (level.getBlockEntity(pos) instanceof SafeBlockTile tile && placer instanceof Player && tile.getOwner() == null) {
         tile.setOwner(placer.getUUID());
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         level.updateNeighbourForOutputSignal(pos, state.getBlock());
         super.onRemove(state, level, pos, newState, isMoving);
      }
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof SafeBlockTile tile) {
         return tile.isPublic() ? 0 : 15;
      } else {
         return 0;
      }
   }

   public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof MenuProvider m ? m : null;
   }

   public FluidState getFluidState(BlockState state) {
      if ((Boolean)state.getValue(LAVALOGGED)) {
         return Fluids.LAVA.getSource(false);
      } else {
         return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
      }
   }
}
