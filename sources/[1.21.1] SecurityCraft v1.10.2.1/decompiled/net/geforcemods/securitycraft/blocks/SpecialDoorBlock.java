package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.LinkableBlockEntity;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

public abstract class SpecialDoorBlock extends DoorBlock implements EntityBlock, IDisguisable, IOverlayDisplay {
   private final float destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();

   protected SpecialDoorBlock(Properties properties, BlockSetType blockSetType) {
      super(blockSetType, OwnableBlock.withReinforcedDestroyTime(properties));
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getShape(level, pos, ctx) : super.getShape(state, level, pos, ctx);
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      if (disguisedState.getBlock() != this) {
         return state.getValue(OPEN) ? Shapes.empty() : disguisedState.getShape(level, pos, ctx);
      } else {
         return super.getShape(state, level, pos, ctx);
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (level.getBlockEntity(pos) instanceof LinkableBlockEntity lowerBe && level.getBlockEntity(pos.above()) instanceof LinkableBlockEntity upperBe) {
         if (placer instanceof Player player) {
            lowerBe.setOwner(player.getGameProfile().getId().toString(), player.getName().getString());
            upperBe.setOwner(player.getGameProfile().getId().toString(), player.getName().getString());
         }

         if (lowerBe.hasCustomName()) {
            upperBe.setCustomName(lowerBe.getCustomName());
         }
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos upperPos, RandomSource rand) {
      BlockState upperState = level.getBlockState(upperPos);
      if ((Boolean)upperState.getValue(DoorBlock.OPEN)) {
         BlockPos lowerPos;
         BlockState lowerState;
         if (upperState.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
            lowerPos = upperPos;
            lowerState = upperState;
            upperPos = upperPos.above();
            upperState = level.getBlockState(upperPos);
         } else {
            lowerPos = upperPos.below();
            lowerState = level.getBlockState(lowerPos);
         }

         level.setBlockAndUpdate(upperPos, (BlockState)upperState.setValue(DoorBlock.OPEN, false));
         level.setBlockAndUpdate(lowerPos, (BlockState)lowerState.setValue(DoorBlock.OPEN, false));
         this.playSound(null, level, upperPos, false);
         level.gameEvent(null, GameEvent.BLOCK_CLOSE, upperPos);
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockState state = super.getStateForPlacement(ctx);
      return state == null ? null : (BlockState)((BlockState)state.setValue(OPEN, false)).setValue(POWERED, false);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         BlockEntity be = level.getBlockEntity(pos);
         if (!(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get()
            && be instanceof IModuleInventory inv
            && state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            inv.dropAllModules();
         }

         if (be instanceof IPasscodeProtected passcodeProtected) {
            SaltData.removeSalt(passcodeProtected.getSaltKey());
         }

         if (be instanceof LinkableBlockEntity linkable) {
            LinkableBlockEntity.unlinkFromAllLinked(linkable);
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
      BlockEntity be = level.getBlockEntity(pos);
      return be != null && be.triggerEvent(id, param);
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return IDisguisable.shouldPickBlockDisguise(level, pos, player)
         ? this.getDisguisedStack(level, pos)
         : super.getCloneItemStack(state, target, level, pos, player);
   }

   @Override
   public ItemStack getDefaultStack() {
      return new ItemStack(this.getDoorItem());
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

   public boolean hasDynamicLightEmission(BlockState state) {
      return true;
   }

   public abstract Item getDoorItem();
}
