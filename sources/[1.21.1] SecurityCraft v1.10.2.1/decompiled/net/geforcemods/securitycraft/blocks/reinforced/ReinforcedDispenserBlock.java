package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.ReinforcedDispenserBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

public class ReinforcedDispenserBlock extends DispenserBlock implements IReinforcedBlock, SimpleWaterloggedBlock, IOverlayDisplay, IDisguisable {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private final float destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();

   public ReinforcedDispenserBlock(Properties properties) {
      super(OwnableBlock.withReinforcedDestroyTime(properties));
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }

      super.setPlacedBy(level, pos, state, placer, stack);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof ReinforcedDispenserBlockEntity be && (be.isOwnedBy(player) || be.isAllowed(player))) {
         player.openMenu(be);
      }

      return InteractionResult.SUCCESS;
   }

   protected void dispenseFrom(ServerLevel level, BlockState state, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof ReinforcedDispenserBlockEntity be) {
         BlockSource source = new BlockSource(level, pos, state, be);
         int randomSlot = be.getRandomSlot(level.random);
         if (randomSlot < 0) {
            level.levelEvent(1001, pos, 0);
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, Context.of(be.getBlockState()));
         } else {
            ItemStack dispenseStack = be.getItem(randomSlot);
            DispenseItemBehavior dispenseBehavior = this.getDispenseMethod(level, dispenseStack);
            if (dispenseBehavior != DispenseItemBehavior.NOOP) {
               be.setItem(randomSlot, dispenseBehavior.dispense(source, dispenseStack));
            }
         }
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ReinforcedDispenserBlockEntity be) {
         if (isMoving) {
            be.clearContent();
         }

         level.updateNeighbourForOutputSignal(pos, this);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ReinforcedDispenserBlockEntity(pos, state);
   }

   @Override
   public Block getVanillaBlock() {
      return Blocks.DISPENSER;
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)super.getStateForPlacement(ctx).setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getShape(level, pos, ctx) : super.getShape(state, level, pos, ctx);
   }

   public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
      int lightValue = 0;
      if (lightManager != null) {
         lightValue = lightManager.getLightAt(pos);
      }

      return lightValue > 0 ? lightValue : super.getLightEmission(state, level, pos);
   }

   public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getSoundType(level, pos, entity) : super.getSoundType(state, level, pos, entity);
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getShadeBrightness(level, pos) : super.getShadeBrightness(state, level, pos);
   }

   public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getLightBlock(level, pos) : super.getLightBlock(state, level, pos);
   }

   public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos) {
      return IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
   }

   @Override
   public ItemStack getDisplayStack(Level level, BlockState state, BlockPos pos) {
      return this.getDisguisedStack(level, pos);
   }

   @Override
   public boolean shouldShowSCInfo(Level level, BlockState state, BlockPos pos) {
      return this.getDisguisedStack(level, pos).getItem() == this.asItem();
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return IDisguisable.shouldPickBlockDisguise(level, pos, player)
         ? this.getDisguisedStack(level, pos)
         : super.getCloneItemStack(state, target, level, pos, player);
   }

   public boolean hasDynamicLightEmission(BlockState state) {
      return true;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{WATERLOGGED});
   }
}
