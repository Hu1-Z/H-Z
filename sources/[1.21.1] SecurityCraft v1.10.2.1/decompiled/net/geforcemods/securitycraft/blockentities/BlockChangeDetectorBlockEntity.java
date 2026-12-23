package net.geforcemods.securitycraft.blockentities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.AbstractPanelBlock;
import net.geforcemods.securitycraft.blocks.BlockChangeDetectorBlock;
import net.geforcemods.securitycraft.inventory.BlockChangeDetectorMenu;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BlockChangeDetectorBlockEntity extends DisguisableBlockEntity implements Container, MenuProvider, ILockable, ITickingBlockEntity {
   private Option.IntOption signalLength = new Option.IntOption("signalLength", 60, 0, 400, 5);
   private Option.IntOption range = new Option.IntOption("range", 5, 1, 15, 1);
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private BlockChangeDetectorBlockEntity.DetectionMode mode = BlockChangeDetectorBlockEntity.DetectionMode.BOTH;
   private boolean tracked = false;
   private List<BlockChangeDetectorBlockEntity.ChangeEntry> entries = new ArrayList<>();
   private final List<BlockChangeDetectorBlockEntity.ChangeEntry> filteredEntries = new ArrayList<>();
   private ItemStack filter = ItemStack.EMPTY;
   private boolean showHighlights = false;
   private int color = -16776961;

   public BlockChangeDetectorBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.BLOCK_CHANGE_DETECTOR_BLOCK_ENTITY.get(), pos, state);
   }

   public void log(Player player, BlockChangeDetectorBlockEntity.DetectionMode action, BlockPos pos, BlockState state) {
      if (!this.isDisabled()) {
         if (this.mode == BlockChangeDetectorBlockEntity.DetectionMode.BOTH || action == this.mode) {
            if ((!this.isOwnedBy(player) || !this.ignoresOwner()) && !this.isAllowed(player)) {
               if (!pos.equals(this.getBlockPos())) {
                  if (!this.isModuleEnabled(ModuleType.SMART) || !(this.filter.getItem() instanceof BlockItem item && item.getBlock() != state.getBlock())) {
                     if (this.isModuleEnabled(ModuleType.REDSTONE)) {
                        int signalLength = this.getSignalLength();
                        this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().cycle(BlockChangeDetectorBlock.POWERED));
                        BlockUtils.updateIndirectNeighbors(
                           this.level,
                           this.worldPosition,
                           (Block)SCContent.BLOCK_CHANGE_DETECTOR.get(),
                           AbstractPanelBlock.getConnectedDirection(this.getBlockState()).getOpposite()
                        );
                        if (signalLength > 0) {
                           this.level.scheduleTick(this.worldPosition, (Block)SCContent.BLOCK_CHANGE_DETECTOR.get(), signalLength);
                        }
                     }

                     this.entries
                        .add(
                           new BlockChangeDetectorBlockEntity.ChangeEntry(
                              player.getDisplayName().getString(), player.getUUID(), System.currentTimeMillis(), action, pos, state
                           )
                        );
                     this.setChanged();
                     this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
                  }
               }
            }
         }
      }
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!this.tracked) {
         BlockEntityTracker.BLOCK_CHANGE_DETECTOR.track(this);
         this.tracked = true;
      }
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      ListTag entryList = new ListTag();
      this.entries.stream().map(BlockChangeDetectorBlockEntity.ChangeEntry::save).forEach(entryList::add);
      tag.putInt("mode", this.mode.ordinal());
      tag.put("entries", entryList);
      if (!this.filter.isEmpty()) {
         tag.put("filter", this.filter.saveOptional(lookupProvider));
      }

      tag.putBoolean("ShowHighlights", this.showHighlights);
      tag.putInt("Color", this.color);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      int modeOrdinal = tag.getInt("mode");
      if (modeOrdinal < 0 || modeOrdinal >= BlockChangeDetectorBlockEntity.DetectionMode.values().length) {
         modeOrdinal = 0;
      }

      this.mode = BlockChangeDetectorBlockEntity.DetectionMode.values()[modeOrdinal];
      this.entries = new ArrayList<>();
      tag.getList("entries", 10)
         .stream()
         .map(element -> BlockChangeDetectorBlockEntity.ChangeEntry.load(this.level, (CompoundTag)element))
         .forEach(this.entries::add);
      this.filter = Utils.parseOptional(lookupProvider, tag.getCompound("filter"));
      this.showHighlights = tag.getBoolean("ShowHighlights");
      this.setColor(tag.getInt("Color"));
      this.updateFilteredEntries();
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      if (option == this.signalLength) {
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(BlockStateProperties.POWERED, false));
         BlockUtils.updateIndirectNeighbors(this.level, this.worldPosition, this.getBlockState().getBlock());
      }

      super.onOptionChanged(option);
   }

   @Override
   public void setRemoved() {
      super.setRemoved();
      BlockEntityTracker.BLOCK_CHANGE_DETECTOR.stopTracking(this);
   }

   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new BlockChangeDetectorMenu(id, this.level, this.worldPosition, inventory);
   }

   public Component getDisplayName() {
      return super.getDisplayName();
   }

   public void setMode(BlockChangeDetectorBlockEntity.DetectionMode mode) {
      this.mode = mode;
      if (!this.level.isClientSide) {
         this.setChanged();
      }
   }

   public BlockChangeDetectorBlockEntity.DetectionMode getMode() {
      return this.mode;
   }

   public int getSignalLength() {
      return (Integer)this.signalLength.get();
   }

   public int getRange() {
      return (Integer)this.range.get();
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   public List<BlockChangeDetectorBlockEntity.ChangeEntry> getEntries() {
      return this.entries;
   }

   public List<BlockChangeDetectorBlockEntity.ChangeEntry> getFilteredEntries() {
      return this.filteredEntries;
   }

   public void updateFilteredEntries() {
      this.filteredEntries.clear();
      this.entries.stream().filter(this::isEntryShown).forEach(this.filteredEntries::add);
   }

   public boolean isEntryShown(BlockChangeDetectorBlockEntity.ChangeEntry entry) {
      BlockChangeDetectorBlockEntity.DetectionMode currentMode = this.getMode();
      return (currentMode == BlockChangeDetectorBlockEntity.DetectionMode.BOTH || currentMode == entry.action())
         && (this.filter.isEmpty() || ((BlockItem)this.filter.getItem()).getBlock() == entry.state.getBlock());
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.DISGUISE, ModuleType.ALLOWLIST, ModuleType.SMART, ModuleType.REDSTONE};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.signalLength, this.range, this.disabled, this.ignoreOwner};
   }

   public void clearContent() {
      this.filter = ItemStack.EMPTY;
      this.setChanged();
   }

   public int getContainerSize() {
      return 1;
   }

   public int getMaxStackSize() {
      return 1;
   }

   public boolean isEmpty() {
      return this.filter.isEmpty();
   }

   public ItemStack getItem(int index) {
      return this.getStackInSlot(index);
   }

   public ItemStack removeItem(int index, int count) {
      ItemStack stack = this.filter;
      if (count >= 1) {
         this.filter = ItemStack.EMPTY;
         this.setChanged();
         return stack;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ItemStack removeItemNoUpdate(int index) {
      ItemStack stack = this.filter;
      this.filter = ItemStack.EMPTY;
      this.setChanged();
      return stack;
   }

   public void setItem(int index, ItemStack stack) {
      if (stack.getItem() instanceof BlockItem) {
         if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack = new ItemStack(stack.getItem(), this.getMaxStackSize());
         }

         this.filter = stack;
         this.setChanged();
      }
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }

   public boolean stillValid(Player player) {
      return true;
   }

   @Override
   public boolean enableHack() {
      return true;
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      if (slot >= 100) {
         return this.getModuleInSlot(slot);
      } else {
         return slot == 36 ? this.filter : ItemStack.EMPTY;
      }
   }

   public void showHighlights(boolean showHighlights) {
      this.showHighlights = showHighlights;
   }

   public boolean isShowingHighlights() {
      return this.showHighlights;
   }

   public void setColor(int color) {
      this.color = Mth.clamp(color | 0xFF000000, -16777216, -1);
   }

   public int getColor() {
      return this.color;
   }

   public record ChangeEntry(String player, UUID uuid, long timestamp, BlockChangeDetectorBlockEntity.DetectionMode action, BlockPos pos, BlockState state) {
      public CompoundTag save() {
         CompoundTag tag = new CompoundTag();
         tag.putString("player", this.player);
         tag.putUUID("uuid", this.uuid);
         tag.putLong("timestamp", this.timestamp);
         tag.putInt("action", this.action.ordinal());
         tag.putLong("pos", this.pos.asLong());
         tag.put("state", NbtUtils.writeBlockState(this.state));
         return tag;
      }

      public static BlockChangeDetectorBlockEntity.ChangeEntry load(Level level, CompoundTag tag) {
         HolderGetter<Block> holderGetter = (HolderGetter<Block>)(level != null ? level.holderLookup(Registries.BLOCK) : BuiltInRegistries.BLOCK.asLookup());
         int actionOrdinal = tag.getInt("action");
         if (actionOrdinal < 0 || actionOrdinal >= BlockChangeDetectorBlockEntity.DetectionMode.values().length) {
            actionOrdinal = 0;
         }

         return new BlockChangeDetectorBlockEntity.ChangeEntry(
            tag.getString("player"),
            tag.getUUID("uuid"),
            tag.getLong("timestamp"),
            BlockChangeDetectorBlockEntity.DetectionMode.values()[actionOrdinal],
            BlockPos.of(tag.getLong("pos")),
            NbtUtils.readBlockState(holderGetter, tag.getCompound("state"))
         );
      }
   }

   public enum DetectionMode {
      BREAK("gui.securitycraft:block_change_detector.mode.break"),
      PLACE("gui.securitycraft:block_change_detector.mode.place"),
      BOTH("gui.securitycraft:block_change_detector.mode.both");

      private String descriptionId;

      DetectionMode(String desciptionId) {
         this.descriptionId = desciptionId;
      }

      public String getDescriptionId() {
         return this.descriptionId;
      }
   }
}
