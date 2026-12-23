package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.blockentities.DisplayCaseBlockEntity;
import net.geforcemods.securitycraft.blockentities.GlowDisplayCaseBlockEntity;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DisplayCaseBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<AttachFace> ATTACH_FACE = BlockStateProperties.ATTACH_FACE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape FLOOR = Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);
   public static final VoxelShape CEILING = Block.box(2.0, 10.0, 2.0, 14.0, 16.0, 14.0);
   public static final VoxelShape WALL_N = Block.box(2.0, 2.0, 10.0, 14.0, 14.0, 16.0);
   public static final VoxelShape WALL_E = Block.box(0.0, 2.0, 2.0, 6.0, 14.0, 14.0);
   public static final VoxelShape WALL_S = Block.box(2.0, 2.0, 0.0, 14.0, 14.0, 6.0);
   public static final VoxelShape WALL_W = Block.box(10.0, 2.0, 2.0, 16.0, 14.0, 14.0);
   private final boolean glowing;

   public DisplayCaseBlock(Properties properties, boolean glowing) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
               .setValue(ATTACH_FACE, AttachFace.WALL))
            .setValue(WATERLOGGED, false)
      );
      this.glowing = glowing;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((AttachFace)state.getValue(ATTACH_FACE)) {
         case FLOOR -> FLOOR;
         case CEILING -> CEILING;
         case WALL -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
                  yield WALL_N;
               case EAST:
                  yield WALL_E;
               case SOUTH:
                  yield WALL_S;
               case WEST:
                  yield WALL_W;
               default:
                  yield Shapes.empty();
            }
         }
         default -> throw new MatchException(null, null);
      };
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();

      for (Direction direction : ctx.getNearestLookingDirections()) {
         BlockState state;
         if (direction.getAxis() == Axis.Y) {
            state = (BlockState)((BlockState)this.defaultBlockState().setValue(ATTACH_FACE, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR))
               .setValue(FACING, ctx.getHorizontalDirection().getOpposite());
         } else {
            state = (BlockState)((BlockState)this.defaultBlockState().setValue(ATTACH_FACE, AttachFace.WALL)).setValue(FACING, direction.getOpposite());
         }

         if (state.canSurvive(level, pos)) {
            return (BlockState)state.setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
         }
      }

      return null;
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction direction = this.getConnectedDirection(state).getOpposite();
      BlockPos relativePos = pos.relative(direction);
      return level.getBlockState(relativePos).isFaceSturdy(level, relativePos, direction.getOpposite());
   }

   public ItemInteractionResult useItemOn(
      ItemStack heldStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (!level.isClientSide && !heldStack.isEmpty() && level.getBlockEntity(pos) instanceof DisplayCaseBlockEntity be && be.isOpen()) {
         ItemStack displayedStack = be.getDisplayedStack();
         if (displayedStack.isEmpty()) {
            ItemStack toAdd;
            if (player.isCreative()) {
               toAdd = heldStack.copy();
               toAdd.setCount(1);
            } else {
               toAdd = heldStack.split(1);
            }

            be.setDisplayedStack(toAdd);
            level.playSound(null, pos, this.glowing ? SoundEvents.GLOW_ITEM_FRAME_ADD_ITEM : SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof DisplayCaseBlockEntity be) {
         if (be.isLockedBySSS() && be.disableInteractionWhenLocked(level, pos, player)) {
            MutableComponent blockName = Utils.localize(this.getDescriptionId());
            PlayerUtils.sendMessageToPlayer(
               player, blockName, Utils.localize("messages.securitycraft:sonic_security_system.locked", blockName), ChatFormatting.DARK_RED, false
            );
            return InteractionResult.SUCCESS;
         }

         if (be.isOpen()) {
            ItemStack displayedStack = be.getDisplayedStack();
            if (!displayedStack.isEmpty() && player.isShiftKeyDown()) {
               player.addItem(displayedStack);
               level.playSound(
                  null, pos, this.glowing ? SoundEvents.GLOW_ITEM_FRAME_REMOVE_ITEM : SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F
               );
               be.setDisplayedStack(ItemStack.EMPTY);
               return InteractionResult.SUCCESS;
            }

            be.setOpen(false);
         } else if (be.isDisabled()) {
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

               this.activate(be);
            } else {
               be.openPasscodeGUI(level, pos, player);
            }
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void activate(DisplayCaseBlockEntity be) {
      be.setOpen(true);
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         BlockEntity be = level.getBlockEntity(pos);
         if (be instanceof DisplayCaseBlockEntity displayCase) {
            Block.popResource(level, pos, displayCase.getDisplayedStack());
         }

         if (!(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get() && be instanceof IModuleInventory inv) {
            inv.dropAllModules();
         }

         if (be instanceof IPasscodeProtected passcodeProtected) {
            SaltData.removeSalt(passcodeProtected.getSaltKey());
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return this.getConnectedDirection(state).getOpposite() == facing && !state.canSurvive(level, pos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, facing, facingState, level, pos, facingPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      if (level.getBlockEntity(pos) instanceof DisplayCaseBlockEntity be) {
         ItemStack displayedStack = be.getDisplayedStack();
         if (!displayedStack.isEmpty() && be.isOpen() && !Screen.hasControlDown()) {
            return displayedStack;
         }
      }

      return super.getCloneItemStack(state, target, level, pos, player);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return this.glowing ? new GlowDisplayCaseBlockEntity(pos, state) : new DisplayCaseBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      if (level.isClientSide) {
         return this.glowing
            ? createTickerHelper(type, (BlockEntityType)SCContent.GLOW_DISPLAY_CASE_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker)
            : createTickerHelper(type, (BlockEntityType)SCContent.DISPLAY_CASE_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
      } else {
         return null;
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, ATTACH_FACE, WATERLOGGED});
   }

   private Direction getConnectedDirection(BlockState state) {
      return switch ((AttachFace)state.getValue(ATTACH_FACE)) {
         case FLOOR -> Direction.UP;
         case CEILING -> Direction.DOWN;
         default -> (Direction)state.getValue(FACING);
      };
   }
}
