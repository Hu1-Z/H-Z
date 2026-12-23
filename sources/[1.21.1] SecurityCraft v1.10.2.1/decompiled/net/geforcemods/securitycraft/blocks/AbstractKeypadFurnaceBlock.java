package net.geforcemods.securitycraft.blocks;

import java.util.stream.Stream;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeConvertible;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.blockentities.AbstractKeypadFurnaceBlockEntity;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;

public abstract class AbstractKeypadFurnaceBlock extends DisguisableBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   private static final VoxelShape NORTH_OPEN = Stream.of(
         Block.box(11.0, 1.0, 1.0, 12.0, 2.0, 2.0),
         Block.box(0.0, 0.0, 2.0, 16.0, 16.0, 16.0),
         Block.box(4.0, 1.0, 0.0, 12.0, 2.0, 1.0),
         Block.box(4.0, 1.0, 1.0, 5.0, 2.0, 2.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape NORTH_CLOSED = Stream.of(
         Block.box(4.0, 14.0, 1.0, 5.0, 15.0, 2.0),
         Block.box(11.0, 14.0, 1.0, 12.0, 15.0, 2.0),
         Block.box(0.0, 0.0, 2.0, 16.0, 16.0, 16.0),
         Block.box(4.0, 14.0, 0.0, 12.0, 15.0, 1.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape EAST_OPEN = Stream.of(
         Block.box(14.0, 1.0, 11.0, 15.0, 2.0, 12.0),
         Block.box(0.0, 0.0, 0.0, 14.0, 16.0, 16.0),
         Block.box(15.0, 1.0, 4.0, 16.0, 2.0, 12.0),
         Block.box(14.0, 1.0, 4.0, 15.0, 2.0, 5.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape EAST_CLOSED = Stream.of(
         Block.box(14.0, 14.0, 4.0, 15.0, 15.0, 5.0),
         Block.box(14.0, 14.0, 11.0, 15.0, 15.0, 12.0),
         Block.box(0.0, 0.0, 0.0, 14.0, 16.0, 16.0),
         Block.box(15.0, 14.0, 4.0, 16.0, 15.0, 12.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape SOUTH_OPEN = Stream.of(
         Block.box(4.0, 1.0, 14.0, 5.0, 2.0, 15.0),
         Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 14.0),
         Block.box(4.0, 1.0, 15.0, 12.0, 2.0, 16.0),
         Block.box(11.0, 1.0, 14.0, 12.0, 2.0, 15.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape SOUTH_CLOSED = Stream.of(
         Block.box(11.0, 14.0, 14.0, 12.0, 15.0, 15.0),
         Block.box(4.0, 14.0, 14.0, 5.0, 15.0, 15.0),
         Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 14.0),
         Block.box(4.0, 14.0, 15.0, 12.0, 15.0, 16.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape WEST_OPEN = Stream.of(
         Block.box(1.0, 1.0, 4.0, 2.0, 2.0, 5.0),
         Block.box(2.0, 0.0, 0.0, 16.0, 16.0, 16.0),
         Block.box(0.0, 1.0, 4.0, 1.0, 2.0, 12.0),
         Block.box(1.0, 1.0, 11.0, 2.0, 2.0, 12.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape WEST_CLOSED = Stream.of(
         Block.box(1.0, 14.0, 11.0, 2.0, 15.0, 12.0),
         Block.box(1.0, 14.0, 4.0, 2.0, 15.0, 5.0),
         Block.box(2.0, 0.0, 0.0, 16.0, 16.0, 16.0),
         Block.box(0.0, 14.0, 4.0, 1.0, 15.0, 12.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape NORTH_COLLISION = Block.box(0.0, 0.0, 2.0, 16.0, 16.0, 16.0);
   private static final VoxelShape EAST_COLLISION = Block.box(0.0, 0.0, 0.0, 14.0, 16.0, 16.0);
   private static final VoxelShape SOUTH_COLLISION = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 14.0);
   private static final VoxelShape WEST_COLLISION = Block.box(2.0, 0.0, 0.0, 16.0, 16.0, 16.0);

   protected AbstractKeypadFurnaceBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(OPEN, false))
               .setValue(LIT, false))
            .setValue(WATERLOGGED, false)
      );
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      if (disguisedState.getBlock() != this) {
         return disguisedState.getShape(level, pos, ctx);
      }

      return switch ((Direction)disguisedState.getValue(FACING)) {
         case NORTH -> disguisedState.getValue(OPEN) ? NORTH_OPEN : NORTH_CLOSED;
         case EAST -> disguisedState.getValue(OPEN) ? EAST_OPEN : EAST_CLOSED;
         case SOUTH -> disguisedState.getValue(OPEN) ? SOUTH_OPEN : SOUTH_CLOSED;
         case WEST -> disguisedState.getValue(OPEN) ? WEST_OPEN : WEST_CLOSED;
         default -> Shapes.block();
      };
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      if (disguisedState.getBlock() != this) {
         return disguisedState.getShape(level, pos, ctx);
      }

      return switch ((Direction)disguisedState.getValue(FACING)) {
         case NORTH -> NORTH_COLLISION;
         case EAST -> EAST_COLLISION;
         case SOUTH -> SOUTH_COLLISION;
         case WEST -> WEST_COLLISION;
         default -> Shapes.block();
      };
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if (level.getBlockEntity(pos) instanceof Container container) {
            Containers.dropContents(level, pos, container);
            level.updateNeighbourForOutputSignal(pos, this);
         }

         if (level.getBlockEntity(pos) instanceof IPasscodeProtected be) {
            SaltData.removeSalt(be.getSaltKey());
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide) {
         AbstractKeypadFurnaceBlockEntity be = (AbstractKeypadFurnaceBlockEntity)level.getBlockEntity(pos);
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

               this.activate(be, level, pos, player);
            } else {
               be.openPasscodeGUI(level, pos, player);
            }
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void activate(AbstractKeypadFurnaceBlockEntity be, Level level, BlockPos pos, Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         level.gameEvent(player, GameEvent.CONTAINER_OPEN, pos);
         serverPlayer.openMenu(be);
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof AbstractKeypadFurnaceBlockEntity be) {
         be.recheckOpen();
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)((BlockState)((BlockState)super.getStateForPlacement(ctx).setValue(FACING, ctx.getHorizontalDirection().getOpposite()))
            .setValue(OPEN, false))
         .setValue(LIT, false);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, OPEN, LIT, WATERLOGGED});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public static class Convertible implements IPasscodeConvertible {
      private final Block unprotectedBlock;
      private final Block protectedBlock;

      public Convertible(Block unprotectedBlock, Block protectedBlock) {
         this.unprotectedBlock = unprotectedBlock;
         this.protectedBlock = protectedBlock;
      }

      @Override
      public boolean isUnprotectedBlock(BlockState state) {
         return state.is(this.unprotectedBlock);
      }

      @Override
      public boolean isProtectedBlock(BlockState state) {
         return state.is(this.protectedBlock);
      }

      @Override
      public boolean protect(Player player, Level level, BlockPos pos) {
         return this.convert(player, level, pos, this.protectedBlock, true);
      }

      @Override
      public boolean unprotect(Player player, Level level, BlockPos pos) {
         return this.convert(player, level, pos, this.unprotectedBlock, false);
      }

      public boolean convert(Player player, Level level, BlockPos pos, Block convertedBlock, boolean protect) {
         BlockState state = level.getBlockState(pos);
         Direction facing = (Direction)state.getValue(AbstractKeypadFurnaceBlock.FACING);
         boolean lit = (Boolean)state.getValue(AbstractKeypadFurnaceBlock.LIT);
         AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity)level.getBlockEntity(pos);
         BlockState convertedState = (BlockState)((BlockState)convertedBlock.defaultBlockState().setValue(AbstractKeypadFurnaceBlock.FACING, facing))
            .setValue(AbstractKeypadFurnaceBlock.LIT, lit);
         if (protect) {
            convertedState = (BlockState)convertedState.setValue(AbstractKeypadFurnaceBlock.OPEN, false);
         } else {
            ((IModuleInventory)furnace).dropAllModules();
         }

         CompoundTag tag = furnace.saveWithFullMetadata(level.registryAccess());
         furnace.clearContent();
         level.setBlockAndUpdate(pos, convertedState);
         furnace = (AbstractFurnaceBlockEntity)level.getBlockEntity(pos);
         furnace.loadWithComponents(tag, level.registryAccess());
         if (protect && player != null) {
            ((IOwnable)furnace).setOwner(player.getUUID().toString(), player.getName().getString());
         }

         return true;
      }
   }
}
