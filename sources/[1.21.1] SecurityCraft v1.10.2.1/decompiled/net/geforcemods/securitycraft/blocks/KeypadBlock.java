package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeConvertible;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.geforcemods.securitycraft.blockentities.KeypadBlockEntity;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.BlockHitResult;

public class KeypadBlock extends DisguisableBlock {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final DirectionProperty ROTATION = DirectionProperty.create("rotation", Plane.HORIZONTAL);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public KeypadBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(ROTATION, Direction.NORTH))
               .setValue(POWERED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      KeypadBlockEntity be = (KeypadBlockEntity)level.getBlockEntity(pos);
      if ((Boolean)state.getValue(POWERED) && be.getSignalLength() > 0) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         if (be.isDisabled()) {
            player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         } else if (be.verifyPasscodeSet(level, pos, be, player)) {
            if (be.isDenied(player)) {
               if (be.sendsDenylistMessage()) {
                  PlayerUtils.sendMessageToPlayer(
                     player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED
                  );
               }
            } else if (be.isAllowed(player)) {
               if (be.sendsAllowlistMessage()) {
                  PlayerUtils.sendMessageToPlayer(
                     player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onAllowlist"), ChatFormatting.GREEN
                  );
               }

               this.activate(state, level, pos, be.getSignalLength());
            } else {
               be.openPasscodeGUI(level, pos, player);
            }
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void activate(BlockState state, Level level, BlockPos pos, int signalLength) {
      level.setBlockAndUpdate(pos, (BlockState)state.cycle(POWERED));
      BlockUtils.updateIndirectNeighbors(level, pos, (Block)SCContent.KEYPAD.get());
      if (signalLength > 0) {
         level.scheduleTick(pos, this, signalLength);
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, false));
         BlockUtils.updateIndirectNeighbors(level, pos, (Block)SCContent.KEYPAD.get());
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if ((Boolean)state.getValue(POWERED)) {
            BlockUtils.updateIndirectNeighbors(level, pos, this);
         }

         if (level.getBlockEntity(pos) instanceof IPasscodeProtected be) {
            SaltData.removeSalt(be.getSaltKey());
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
      return false;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getNearestLookingDirection().getOpposite();
      BlockState state = (BlockState)super.getStateForPlacement(ctx).setValue(FACING, facing);
      return facing != Direction.UP && facing != Direction.DOWN
         ? (BlockState)state.setValue(ROTATION, facing)
         : (BlockState)state.setValue(ROTATION, ctx.getHorizontalDirection().getOpposite());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, ROTATION, POWERED, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KeypadBlockEntity(pos, state);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)((BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING))))
         .setValue(ROTATION, rot.rotate((Direction)state.getValue(ROTATION)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public static class Convertible implements IPasscodeConvertible {
      @Override
      public boolean isUnprotectedBlock(BlockState state) {
         return state.is((Block)SCContent.FRAME.get());
      }

      @Override
      public boolean isProtectedBlock(BlockState state) {
         return state.is((Block)SCContent.KEYPAD.get());
      }

      @Override
      public boolean protect(Player player, Level level, BlockPos pos) {
         FrameBlockEntity be = (FrameBlockEntity)level.getBlockEntity(pos);
         if (be.getCurrentCamera() != null) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:frame.cannotConvert"),
               ChatFormatting.RED
            );
            return false;
         } else {
            Owner owner = be.getOwner();
            be.dropAllModules();
            level.setBlockAndUpdate(
               pos,
               (BlockState)((BlockState)((KeypadBlock)SCContent.KEYPAD.get())
                     .defaultBlockState()
                     .setValue(KeypadBlock.FACING, (Direction)level.getBlockState(pos).getValue(FrameBlock.FACING)))
                  .setValue(KeypadBlock.POWERED, false)
            );
            ((IOwnable)level.getBlockEntity(pos)).setOwner(owner.getUUID(), owner.getName());
            return true;
         }
      }

      @Override
      public boolean unprotect(Player player, Level level, BlockPos pos) {
         Owner owner = ((IOwnable)level.getBlockEntity(pos)).getOwner();
         ((IModuleInventory)level.getBlockEntity(pos)).dropAllModules();
         level.setBlockAndUpdate(
            pos,
            (BlockState)((FrameBlock)SCContent.FRAME.get())
               .defaultBlockState()
               .setValue(FrameBlock.FACING, (Direction)level.getBlockState(pos).getValue(KeypadBlock.FACING))
         );
         ((IOwnable)level.getBlockEntity(pos)).setOwner(owner.getUUID(), owner.getName());
         return true;
      }
   }
}
