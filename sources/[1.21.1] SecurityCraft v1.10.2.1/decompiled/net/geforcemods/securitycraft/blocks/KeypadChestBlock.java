package net.geforcemods.securitycraft.blocks;

import java.util.Optional;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IPasscodeConvertible;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.blockentities.KeypadChestBlockEntity;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.DoubleBlockCombiner.Combiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags.Blocks;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

public class KeypadChestBlock extends ChestBlock implements IOverlayDisplay, IDisguisable {
   private static final Combiner<ChestBlockEntity, Optional<MenuProvider>> CONTAINER_MERGER = new Combiner<ChestBlockEntity, Optional<MenuProvider>>() {
      public Optional<MenuProvider> acceptDouble(final ChestBlockEntity chest1, final ChestBlockEntity chest2) {
         final Container chestInventory = new CompoundContainer(chest1, chest2);
         return Optional.of(new MenuProvider() {
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
               if (chest1.canOpen(player) && chest2.canOpen(player)) {
                  chest1.unpackLootTable(inventory.player);
                  chest2.unpackLootTable(inventory.player);
                  return ChestMenu.sixRows(id, inventory, chestInventory);
               } else {
                  return null;
               }
            }

            public Component getDisplayName() {
               if (((KeypadChestBlockEntity)chest1).isModuleEnabled(ModuleType.DISGUISE)) {
                  return Utils.localize(IDisguisable.getDisguisedBlockState(chest1).orElse(chest1.getBlockState()).getBlock().getDescriptionId());
               } else if (chest1.hasCustomName()) {
                  return chest1.getDisplayName();
               } else {
                  return (Component)(chest2.hasCustomName() ? chest2.getDisplayName() : Utils.localize("block.securitycraft.keypad_chest_double"));
               }
            }
         });
      }

      public Optional<MenuProvider> acceptSingle(ChestBlockEntity be) {
         return Optional.of(be);
      }

      public Optional<MenuProvider> acceptNone() {
         return Optional.empty();
      }
   };
   private final float destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();

   public KeypadChestBlock(Properties properties) {
      super(OwnableBlock.withReinforcedDestroyTime(properties), SCContent.KEYPAD_CHEST_BLOCK_ENTITY);
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && !isBlocked(level, pos)) {
         KeypadChestBlockEntity be = (KeypadChestBlockEntity)level.getBlockEntity(pos);
         if (be.verifyPasscodeSet(level, pos, be, player)) {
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

               this.activate(state, level, pos, player);
            } else {
               be.openPasscodeGUI(level, pos, player);
            }
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void activate(BlockState state, Level level, BlockPos pos, Player player) {
      if (!level.isClientSide) {
         KeypadChestBlock block = (KeypadChestBlock)state.getBlock();
         MenuProvider menuProvider = block.getMenuProvider(state, level, pos);
         if (menuProvider != null) {
            player.openMenu(menuProvider);
            player.awardStat(Stats.CUSTOM.get(Stats.OPEN_CHEST));
         }
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack stack) {
      super.setPlacedBy(level, pos, state, entity, stack);
      if (entity instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
         if (state.getValue(TYPE) != ChestType.SINGLE) {
            KeypadChestBlockEntity thisBe = (KeypadChestBlockEntity)level.getBlockEntity(pos);
            if (level.getBlockEntity(pos.relative(getConnectedDirection(state))) instanceof KeypadChestBlockEntity be && thisBe.getOwner().owns(be)) {
               for (ModuleType type : be.getInsertedModules()) {
                  thisBe.insertModule(be.getModule(type), false);
               }

               thisBe.readOptions(be.writeOptions(new CompoundTag()));
               if (be.getSaltKey() != null) {
                  thisBe.setSaltKey(SaltData.copySaltToNewKey(be.getSaltKey()));
               }

               thisBe.setPasscode(be.getPasscode());
            }
         }
      }
   }

   public Direction candidatePartnerFacing(BlockPlaceContext ctx, Direction dir) {
      Direction returnValue = super.candidatePartnerFacing(ctx, dir);
      return returnValue != null
            && ctx.getLevel().getBlockEntity(ctx.getClickedPos().relative(dir)) instanceof IOwnable ownable
            && ownable.isOwnedBy(ctx.getPlayer())
         ? returnValue
         : null;
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      if (level.getBlockEntity(pos) instanceof KeypadChestBlockEntity be) {
         return be.isModuleEnabled(ModuleType.REDSTONE) ? Mth.clamp(be.getNumPlayersUsing(), 0, 15) : 0;
      } else {
         return 0;
      }
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return side == Direction.UP ? state.getSignal(level, pos, side) : 0;
   }

   public void onNeighborChange(BlockState state, LevelReader level, BlockPos pos, BlockPos neighbor) {
      super.onNeighborChange(state, level, pos, neighbor);
      if (level.getBlockEntity(pos) instanceof KeypadChestBlockEntity be) {
         be.setBlockState(state);
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof IPasscodeProtected be) {
         SaltData.removeSalt(be.getSaltKey());
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
      return (MenuProvider)((Optional)this.combine(state, level, pos, false).apply(CONTAINER_MERGER)).orElse(null);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KeypadChestBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide ? createTickerHelper(type, (BlockEntityType)SCContent.KEYPAD_CHEST_BLOCK_ENTITY.get(), ChestBlockEntity::lidAnimateTick) : null;
   }

   public static boolean isBlocked(Level level, BlockPos pos) {
      return isBelowSolidBlock(level, pos);
   }

   private static boolean isBelowSolidBlock(Level level, BlockPos pos) {
      return level.getBlockState(pos.above()).isRedstoneConductor(level, pos.above());
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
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

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public boolean hasDynamicLightEmission(BlockState state) {
      return true;
   }

   public static class Convertible implements IPasscodeConvertible {
      @Override
      public boolean isUnprotectedBlock(BlockState state) {
         return state.is(Blocks.CHESTS_WOODEN);
      }

      @Override
      public boolean isProtectedBlock(BlockState state) {
         return state.is((Block)SCContent.KEYPAD_CHEST.get());
      }

      @Override
      public boolean protect(Player player, Level level, BlockPos pos) {
         this.convert(player, level, pos, true);
         return true;
      }

      @Override
      public boolean unprotect(Player player, Level level, BlockPos pos) {
         this.convert(player, level, pos, false);
         return true;
      }

      @Override
      public int getRequiredKeyPanels(BlockState state) {
         return state.getValue(ChestBlock.TYPE) != ChestType.SINGLE ? 2 : 1;
      }

      private void convert(Player player, Level level, BlockPos pos, boolean protect) {
         BlockState state = level.getBlockState(pos);
         Direction facing = (Direction)state.getValue(ChestBlock.FACING);
         ChestType type = (ChestType)state.getValue(ChestBlock.TYPE);
         ChestBlockEntity chest = (ChestBlockEntity)level.getBlockEntity(pos);
         if (!protect) {
            ((IModuleInventory)chest).dropAllModules();
         }

         this.convertSingleChest(chest, player, level, pos, state, facing, type, protect);
         if (type != ChestType.SINGLE) {
            BlockPos newPos = pos.relative(ChestBlock.getConnectedDirection(state));
            BlockState newState = level.getBlockState(newPos);
            this.convertSingleChest((ChestBlockEntity)level.getBlockEntity(newPos), player, level, newPos, newState, facing, type.getOpposite(), protect);
         }
      }

      private void convertSingleChest(
         ChestBlockEntity chest, Player player, Level level, BlockPos pos, BlockState oldChestState, Direction facing, ChestType type, boolean protect
      ) {
         Block convertedBlock;
         if (protect) {
            convertedBlock = (Block)SCContent.KEYPAD_CHEST.get();
         } else {
            convertedBlock = (Block)BuiltInRegistries.BLOCK.get(((KeypadChestBlockEntity)chest).getPreviousChest());
            if (convertedBlock == net.minecraft.world.level.block.Blocks.AIR) {
               convertedBlock = net.minecraft.world.level.block.Blocks.CHEST;
            }
         }

         chest.unpackLootTable(player);
         CompoundTag tag = chest.saveWithFullMetadata(level.registryAccess());
         chest.clearContent();
         level.setBlockAndUpdate(
            pos, (BlockState)((BlockState)convertedBlock.defaultBlockState().setValue(ChestBlock.FACING, facing)).setValue(ChestBlock.TYPE, type)
         );
         chest = (ChestBlockEntity)level.getBlockEntity(pos);
         chest.loadWithComponents(tag, level.registryAccess());
         if (protect) {
            if (player != null) {
               ((IOwnable)chest).setOwner(player.getUUID().toString(), player.getName().getString());
            }

            ((KeypadChestBlockEntity)chest).setPreviousChest(oldChestState.getBlock());
         }
      }
   }
}
