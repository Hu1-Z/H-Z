package net.geforcemods.securitycraft.blockentities;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.NamedBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.RiftStabilizerBlock;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.server.SyncRiftStabilizer;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.IToggleableEntries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent.ChorusFruit;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent.SpreadPlayersCommand;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand;
import net.neoforged.neoforge.network.PacketDistributor;

public class RiftStabilizerBlockEntity
   extends DisguisableBlockEntity
   implements ITickingBlockEntity,
   ILockable,
   IToggleableEntries<RiftStabilizerBlockEntity.TeleportationType> {
   private final Option.IntOption signalLength = new Option.IntOption("signalLength", 60, 0, 400, 5);
   private final Option.IntOption range = new Option.IntOption("range", 5, 1, 15, 1);
   private final Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private final Map<RiftStabilizerBlockEntity.TeleportationType, Boolean> teleportationFilter = new EnumMap<>(
      RiftStabilizerBlockEntity.TeleportationType.class
   );
   private double lastTeleportDistance;
   private RiftStabilizerBlockEntity.TeleportationType lastTeleportationType;
   private boolean tracked = false;

   public RiftStabilizerBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.RIFT_STABILIZER_BLOCK_ENTITY.get(), pos, state);
      this.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.CHORUS_FRUIT, true);
      this.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.ENDER_PEARL, true);
      this.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.ENDERMAN, false);
      this.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.SHULKER, false);
      this.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.MODDED, false);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!this.tracked) {
         BlockEntityTracker.RIFT_STABILIZER.track(this);
         this.tracked = true;
      }
   }

   @Override
   public void setRemoved() {
      super.setRemoved();
      BlockEntityTracker.RIFT_STABILIZER.stopTracking(this);
   }

   public void setFilter(RiftStabilizerBlockEntity.TeleportationType teleportationType, boolean allowed) {
      if (this.teleportationFilter.containsKey(teleportationType)) {
         this.teleportationFilter.put(teleportationType, allowed);
         this.setChanged();
         if (this.level.isClientSide) {
            PacketDistributor.sendToServer(new SyncRiftStabilizer(this.worldPosition, teleportationType, allowed), new CustomPacketPayload[0]);
         }

         RiftStabilizerBlockEntity connectedBlockEntity = RiftStabilizerBlock.getConnectedBlockEntity(this.level, this.worldPosition);
         if (connectedBlockEntity != null) {
            connectedBlockEntity.teleportationFilter.put(teleportationType, allowed);
            connectedBlockEntity.setChanged();
         }
      }
   }

   public boolean getFilter(RiftStabilizerBlockEntity.TeleportationType teleportationType) {
      return this.teleportationFilter.containsKey(teleportationType) && this.teleportationFilter.get(teleportationType);
   }

   @Override
   public ToIntFunction<RiftStabilizerBlockEntity.TeleportationType> getComparatorOutputFunction() {
      return t -> t.ordinal() + 1;
   }

   @Override
   public Map<RiftStabilizerBlockEntity.TeleportationType, Boolean> getFilters() {
      return this.teleportationFilter;
   }

   public RiftStabilizerBlockEntity.TeleportationType getDefaultType() {
      return RiftStabilizerBlockEntity.TeleportationType.MODDED;
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      CompoundTag teleportationNBT = new CompoundTag();
      int i = 0;

      for (boolean b : this.teleportationFilter.values()) {
         teleportationNBT.putBoolean("teleportationType" + i, b);
         i++;
      }

      tag.put("teleportationTypes", teleportationNBT);
      tag.putDouble("lastTeleportDistance", this.lastTeleportDistance);
      if (this.lastTeleportationType != null) {
         tag.putInt("lastTeleportationType", this.lastTeleportationType.ordinal());
      }
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      if (tag.contains("teleportationTypes", 10)) {
         CompoundTag teleportationNBT = tag.getCompound("teleportationTypes");
         int i = 0;

         for (RiftStabilizerBlockEntity.TeleportationType teleportationType : this.teleportationFilter.keySet()) {
            this.teleportationFilter.put(teleportationType, teleportationNBT.getBoolean("teleportationType" + i));
            i++;
         }
      }

      this.lastTeleportDistance = tag.getDouble("lastTeleportDistance");
      if (tag.contains("lastTeleportationType")) {
         this.lastTeleportationType = RiftStabilizerBlockEntity.TeleportationType.values()[tag.getInt("lastTeleportationType")];
      }
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      RiftStabilizerBlockEntity connectedBlockEntity = RiftStabilizerBlock.getConnectedBlockEntity(this.level, this.worldPosition);
      if (connectedBlockEntity != null && (toggled ? !connectedBlockEntity.isModuleEnabled(module) : !connectedBlockEntity.hasModule(module))) {
         connectedBlockEntity.insertModule(stack, toggled);
      }

      if (module == ModuleType.DISGUISE) {
         this.onInsertDisguiseModule(this, stack);
         if (connectedBlockEntity != null) {
            this.onInsertDisguiseModule(connectedBlockEntity, stack);
         }
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      RiftStabilizerBlockEntity connectedBlockEntity = RiftStabilizerBlock.getConnectedBlockEntity(this.level, this.worldPosition);
      if (connectedBlockEntity != null && (toggled ? connectedBlockEntity.isModuleEnabled(module) : connectedBlockEntity.hasModule(module))) {
         connectedBlockEntity.removeModule(module, toggled);
      }

      if (module == ModuleType.DISGUISE) {
         this.onRemoveDisguiseModule(this);
         if (connectedBlockEntity != null) {
            this.onRemoveDisguiseModule(connectedBlockEntity);
         }
      } else if (module == ModuleType.SMART) {
         this.onRemoveSmartModule(this);
         if (connectedBlockEntity != null) {
            this.onRemoveSmartModule(connectedBlockEntity);
         }
      }
   }

   private void onInsertDisguiseModule(BlockEntity be, ItemStack stack) {
      if (!be.getLevel().isClientSide) {
         be.getLevel().sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
      } else {
         ClientHandler.putDisguisedBeRenderer(be, stack);
      }
   }

   private void onRemoveDisguiseModule(BlockEntity be) {
      if (!be.getLevel().isClientSide) {
         be.getLevel().sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
      } else {
         ClientHandler.DISGUISED_BLOCK_RENDER_DELEGATE.removeDelegateOf(be);
      }
   }

   private void onRemoveSmartModule(RiftStabilizerBlockEntity be) {
      be.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.CHORUS_FRUIT, true);
      be.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.ENDER_PEARL, true);
      be.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.ENDERMAN, false);
      be.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.SHULKER, false);
      be.teleportationFilter.put(RiftStabilizerBlockEntity.TeleportationType.MODDED, false);
   }

   public void setLastTeleport(double teleportDistance, RiftStabilizerBlockEntity.TeleportationType type) {
      this.lastTeleportDistance = teleportDistance;
      this.lastTeleportationType = type;
   }

   public double getLastTeleportDistance() {
      return this.lastTeleportDistance;
   }

   public RiftStabilizerBlockEntity.TeleportationType getLastTeleportationType() {
      return this.lastTeleportationType;
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.DISGUISE, ModuleType.REDSTONE, ModuleType.HARMING, ModuleType.SMART};
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      RiftStabilizerBlockEntity connectedBlockEntity = RiftStabilizerBlock.getConnectedBlockEntity(this.level, this.worldPosition);
      if (connectedBlockEntity != null) {
         switch (option) {
            case Option.IntOption io when option == this.signalLength:
               connectedBlockEntity.setSignalLength((Integer)io.get());
               break;
            case Option.IntOption io when option == this.range:
               connectedBlockEntity.setRange((Integer)io.get());
               break;
            case Option.BooleanOption bo when option == this.disabled:
               connectedBlockEntity.setDisabled((Boolean)bo.get());
               break;
            case Option.BooleanOption bo when option == this.ignoreOwner:
               connectedBlockEntity.setIgnoresOwner((Boolean)bo.get());
               break;
            default:
               throw new UnsupportedOperationException("Unhandled option synchronization in rift stabilizer! " + option.getName());
         }
      }

      super.onOptionChanged(option);
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.signalLength, this.range, this.disabled, this.ignoreOwner};
   }

   @Override
   public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
      RiftStabilizerBlockEntity be = RiftStabilizerBlock.getConnectedBlockEntity(level, pos);
      if (be != null) {
         be.setOwner(this.getOwner().getUUID(), this.getOwner().getName());
         if (!level.isClientSide) {
            level.getServer().getPlayerList().broadcastAll(be.getUpdatePacket());
         }
      }

      super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
   }

   public void setSignalLength(int signalLength) {
      if (this.getSignalLength() != signalLength) {
         this.signalLength.setValue(signalLength);
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(BlockStateProperties.POWERED, false));
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   public int getSignalLength() {
      return (Integer)this.signalLength.get();
   }

   public void setRange(int range) {
      if (this.getRange() != range) {
         this.range.setValue(range);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   public int getRange() {
      return (Integer)this.range.get();
   }

   public void setDisabled(boolean disabled) {
      if (this.isDisabled() != disabled) {
         this.disabled.setValue(disabled);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   public void setIgnoresOwner(boolean ignoresOwner) {
      if (this.ignoresOwner() != ignoresOwner) {
         this.ignoreOwner.setValue(ignoresOwner);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   @Override
   public void setCustomName(Component customName) {
      super.setCustomName(customName);
      if (this.getBlockState().getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER) {
         ((NamedBlockEntity)this.level.getBlockEntity(this.worldPosition.above())).setCustomName(customName);
      }
   }

   public enum TeleportationType {
      CHORUS_FRUIT(Items.CHORUS_FRUIT.getDescriptionId()),
      ENDER_PEARL(Items.ENDER_PEARL.getDescriptionId()),
      ENDERMAN(EntityType.ENDERMAN.getDescriptionId()),
      SHULKER(EntityType.SHULKER.getDescriptionId()),
      MODDED("gui.securitycraft:rift_stabilizer.modded");

      public final String label;

      TeleportationType(String label) {
         this.label = label;
      }

      public static RiftStabilizerBlockEntity.TeleportationType getTypeFromEvent(EntityTeleportEvent event) {
         return switch (event) {
            case ChorusFruit fruit -> CHORUS_FRUIT;
            case EnderPearl pearl -> ENDER_PEARL;
            case EnderEntity ender when ender.getEntityLiving() instanceof EnderMan -> ENDERMAN;
            case EnderEntity ender when ender.getEntityLiving() instanceof Shulker -> SHULKER;
            case EnderEntity ender -> MODDED;
            case TeleportCommand teleport -> null;
            case SpreadPlayersCommand spreadPlayers -> null;
            default -> MODDED;
         };
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
