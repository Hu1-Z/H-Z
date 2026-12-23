package net.geforcemods.securitycraft.blockentities;

import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.InventoryScannerBlock;
import net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock;
import net.geforcemods.securitycraft.inventory.ExtractOnlyItemStackHandler;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.inventory.LensContainer;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

public class InventoryScannerBlockEntity extends DisguisableBlockEntity implements Container, MenuProvider, ITickingBlockEntity, ILockable, ContainerListener {
   private Option.BooleanOption horizontal = new Option.BooleanOption("horizontal", false);
   private Option.BooleanOption solidifyField = new Option.BooleanOption("solidifyField", false);
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.IntOption signalLength = new Option.SignalLengthOption(60);
   private Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();
   private NonNullList<ItemStack> inventoryContents = NonNullList.withSize(37, ItemStack.EMPTY);
   private boolean providePower;
   private int signalCooldown;
   private int togglePowerCooldown;
   private LensContainer lens = new LensContainer(1);

   public InventoryScannerBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.INVENTORY_SCANNER_BLOCK_ENTITY.get(), pos, state);
      this.lens.addListener(this);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (this.togglePowerCooldown > 0) {
         this.togglePowerCooldown--;
      }

      if (this.signalCooldown > 0) {
         this.signalCooldown--;
      } else if (this.providePower && (Integer)this.signalLength.get() > 0) {
         this.togglePowerOutput();
      }
   }

   @Override
   public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
      InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(
         level, pos, this.getBlockState(), be -> be.setOwner(this.getOwner().getUUID(), this.getOwner().getName())
      );
      if (connectedScanner != null) {
         connectedScanner.setOwner(this.getOwner().getUUID(), this.getOwner().getName());
         if (!level.isClientSide) {
            level.getServer().getPlayerList().broadcastAll(connectedScanner.getUpdatePacket());
         }
      }

      super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      ContainerHelper.loadAllItems(tag, this.inventoryContents, lookupProvider);
      this.signalCooldown = tag.getInt("cooldown");
      this.providePower = tag.getBoolean("is_providing_power");
      this.lens.fromTag(tag.getList("lens", 10), lookupProvider);
      this.lens.setChanged();
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      ContainerHelper.saveAllItems(tag, this.inventoryContents, lookupProvider);
      tag.putInt("cooldown", this.signalCooldown);
      tag.putBoolean("is_providing_power", this.providePower);
      tag.put("lens", this.lens.createTag(lookupProvider));
   }

   public int getContainerSize() {
      return 37;
   }

   public ItemStack removeItem(int index, int count) {
      if (!((ItemStack)this.inventoryContents.get(index)).isEmpty()) {
         if (((ItemStack)this.inventoryContents.get(index)).getCount() <= count) {
            ItemStack stack = (ItemStack)this.inventoryContents.get(index);
            this.inventoryContents.set(index, ItemStack.EMPTY);
            this.setChanged();
            return stack;
         }

         ItemStack stack = ((ItemStack)this.inventoryContents.get(index)).split(count);
         if (((ItemStack)this.inventoryContents.get(index)).getCount() == 0) {
            this.inventoryContents.set(index, ItemStack.EMPTY);
         }

         this.setChanged();
         return stack;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }

   @Override
   public boolean enableHack() {
      return true;
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      return slot >= 100 ? this.getModuleInSlot(slot) : (ItemStack)this.inventoryContents.get(slot);
   }

   public ItemStack getItem(int slot) {
      return this.getStackInSlot(slot);
   }

   public ItemStack getStackInSlotCopy(int index) {
      return (ItemStack)this.inventoryContents.get(index);
   }

   public List<ItemStack> getAllProhibitedItems() {
      List<ItemStack> stacks = new ArrayList<>();

      for (int i = 0; i < 10; i++) {
         if (!((ItemStack)this.inventoryContents.get(i)).isEmpty()) {
            stacks.add((ItemStack)this.inventoryContents.get(i));
         }
      }

      return stacks;
   }

   public void setItem(int index, ItemStack stack) {
      this.inventoryContents.set(index, stack);
      if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public LensContainer getLensContainer() {
      return this.lens;
   }

   public void containerChanged(Container container) {
      if (this.level != null) {
         InventoryScannerBlockEntity otherScanner = InventoryScannerBlock.getConnectedInventoryScanner(
            this.level, this.worldPosition, this.getBlockState(), be -> {
               if (be.getLevel().isClientSide) {
                  ClientHandler.updateBlockColorAroundPosition(be.getBlockPos());
               }
            }
         );
         if (otherScanner != null) {
            otherScanner.getLensContainer().setItemExclusively(0, this.lens.getItem(0));
         }
      }
   }

   public static IItemHandler getCapability(InventoryScannerBlockEntity be, Direction side) {
      return (IItemHandler)(BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? new ExtractOnlyItemStackHandler(be.inventoryContents) {
         public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < 10 ? ItemStack.EMPTY : super.extractItem(slot, amount, simulate);
         }
      } : EmptyItemHandler.INSTANCE);
   }

   public boolean stillValid(Player player) {
      return true;
   }

   public void startOpen(Player player) {
   }

   public void stopOpen(Player player) {
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return false;
   }

   public boolean isProvidingPower() {
      return this.isModuleEnabled(ModuleType.REDSTONE) && this.providePower;
   }

   public boolean wantsToProvidePower() {
      return this.providePower;
   }

   public void togglePowerOutput() {
      int signalLength = (Integer)this.signalLength.get();
      boolean shouldTurnOffAgain = signalLength > 0;
      if (!shouldTurnOffAgain && this.togglePowerCooldown > 0) {
         this.togglePowerCooldown = 5;
      } else {
         if (!shouldTurnOffAgain || this.signalCooldown <= 0) {
            this.togglePowerCooldown = 5;
            this.providePower = !this.providePower;
            BlockUtils.updateIndirectNeighbors(this.level, this.worldPosition, (Block)SCContent.INVENTORY_SCANNER.get());
            this.setChanged();
         }

         if (this.providePower && shouldTurnOffAgain) {
            this.signalCooldown = signalLength;
         }
      }
   }

   public NonNullList<ItemStack> getContents() {
      return this.inventoryContents;
   }

   public void setContents(NonNullList<ItemStack> contents) {
      this.inventoryContents = contents;
      this.setChanged();
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition);
      if (connectedScanner != null && (toggled ? !connectedScanner.isModuleEnabled(module) : !connectedScanner.hasModule(module))) {
         connectedScanner.insertModule(stack, toggled);
      }

      if (module == ModuleType.DISGUISE) {
         this.onInsertDisguiseModule(this, stack);
         if (connectedScanner != null) {
            this.onInsertDisguiseModule(connectedScanner, stack);
         }
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition);
      if (connectedScanner != null && (toggled ? connectedScanner.isModuleEnabled(module) : connectedScanner.hasModule(module))) {
         connectedScanner.removeModule(module, toggled);
      }

      if (module == ModuleType.STORAGE) {
         for (int i = 10; i < this.getContainerSize(); i++) {
            Containers.dropItemStack(
               this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), (ItemStack)this.getContents().get(i)
            );
         }

         if (connectedScanner != null) {
            for (int i = 10; i < connectedScanner.getContainerSize(); i++) {
               connectedScanner.getContents().set(i, ItemStack.EMPTY);
            }
         }
      } else if (module == ModuleType.DISGUISE) {
         this.onRemoveDisguiseModule(this);
         if (connectedScanner != null) {
            this.onRemoveDisguiseModule(connectedScanner);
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

   @Override
   public boolean shouldDropModules() {
      return InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition) == null;
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.SMART, ModuleType.STORAGE, ModuleType.DISGUISE, ModuleType.REDSTONE};
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      Option var2 = option;
      byte var3 = 0;

      while (true) {
         switch (SwitchBootstraps.typeSwitch<"typeSwitch",Option.BooleanOption,Option.BooleanOption,Option.BooleanOption,Option.BooleanOption,Option.IntOption>(
            var2, var3
         )) {
            case 0:
               Option.BooleanOption bo = (Option.BooleanOption)var2;
               if (option != this.horizontal) {
                  var3 = 1;
                  continue;
               }

               this.modifyFields(
                  (offsetPos, state) -> this.level
                     .setBlockAndUpdate(offsetPos, (BlockState)state.setValue(InventoryScannerFieldBlock.HORIZONTAL, (Boolean)bo.get())),
                  connectedScannerx -> connectedScannerx.setHorizontal((Boolean)bo.get())
               );
               this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(InventoryScannerBlock.HORIZONTAL, (Boolean)bo.get()));
               break;
            case 1:
               Option.BooleanOption bo = (Option.BooleanOption)var2;
               if (option != this.solidifyField) {
                  var3 = 2;
                  continue;
               }

               InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition);
               if (connectedScanner != null) {
                  connectedScanner.setSolidifyField((Boolean)bo.get());
               }
               break;
            case 2:
               Option.BooleanOption bo = (Option.BooleanOption)var2;
               if (option != this.disabled) {
                  var3 = 3;
                  continue;
               }

               if (!(Boolean)bo.get()) {
                  InventoryScannerBlock.checkAndPlaceAppropriately(this.level, this.worldPosition, true);
               } else {
                  this.modifyFields((offsetPos, state) -> this.level.destroyBlock(offsetPos, false), connectedScannerx -> connectedScannerx.setDisabled(true));
               }
               break;
            case 3:
               Option.BooleanOption bo = (Option.BooleanOption)var2;
               if (option != this.ignoreOwner) {
                  var3 = 4;
                  continue;
               }

               InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition);
               if (connectedScanner != null) {
                  connectedScanner.setIgnoresOwner((Boolean)bo.get());
               }
               break;
            case 4:
               Option.IntOption io = (Option.IntOption)var2;
               if (option != this.signalLength) {
                  var3 = 5;
                  continue;
               }

               InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition);
               if (connectedScanner != null) {
                  connectedScanner.setSignalLength((Integer)io.get());
               }
               break;
            default:
               throw new UnsupportedOperationException("Unhandled option synchronization in inventory scanner! " + option.getName());
         }

         super.onOptionChanged(option);
         return;
      }
   }

   private void modifyFields(BiConsumer<BlockPos, BlockState> blockSetter, Consumer<InventoryScannerBlockEntity> connectedScannerModifier) {
      InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(this.level, this.worldPosition);
      if (connectedScanner != null) {
         Direction facing = (Direction)this.getBlockState().getValue(InventoryScannerBlock.FACING);
         connectedScannerModifier.accept(connectedScanner);

         for (int i = 0; i <= ConfigHandler.SERVER.inventoryScannerRange.get(); i++) {
            BlockPos offsetPos = this.worldPosition.relative(facing, i);
            BlockState state = this.level.getBlockState(offsetPos);
            Block block = state.getBlock();
            if (block == SCContent.INVENTORY_SCANNER_FIELD.get()) {
               blockSetter.accept(offsetPos, state);
            } else if (!state.isAir() && block != SCContent.INVENTORY_SCANNER_FIELD.get() && block != SCContent.INVENTORY_SCANNER.get()
               || block == SCContent.INVENTORY_SCANNER.get() && state.getValue(InventoryScannerBlock.FACING) == facing.getOpposite()) {
               break;
            }
         }
      }
   }

   public void setHorizontal(boolean isHorizontal) {
      if ((Boolean)this.horizontal.get() != isHorizontal) {
         this.horizontal.setValue(isHorizontal);
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(InventoryScannerBlock.HORIZONTAL, isHorizontal));
         this.setChanged();
      }
   }

   public boolean isHorizontal() {
      return (Boolean)this.horizontal.get();
   }

   public boolean doesFieldSolidify() {
      return (Boolean)this.solidifyField.get();
   }

   public void setSolidifyField(boolean shouldSolidify) {
      if (this.doesFieldSolidify() != shouldSolidify) {
         this.solidifyField.setValue(shouldSolidify);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   public void setDisabled(boolean disabled) {
      if (this.isDisabled() != disabled) {
         this.disabled.setValue(disabled);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   public void setIgnoresOwner(boolean ignoresOwner) {
      if (this.ignoresOwner() != ignoresOwner) {
         this.ignoreOwner.setValue(ignoresOwner);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.setChanged();
      }
   }

   public void setSignalLength(int signalLength) {
      this.signalLength.setValue(signalLength);
      this.togglePowerCooldown = 5;
      this.providePower = false;
      this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      this.setChanged();
   }

   public int getSignalLength() {
      return (Integer)this.signalLength.get();
   }

   public boolean isConsideredInvisible(LivingEntity entity) {
      return this.respectInvisibility.isConsideredInvisible(entity);
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.horizontal, this.solidifyField, this.disabled, this.ignoreOwner, this.signalLength, this.respectInvisibility};
   }

   public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player player) {
      return new InventoryScannerMenu(windowId, this.level, this.worldPosition, inv);
   }

   public Component getDisplayName() {
      return super.getDisplayName();
   }

   public void clearContent() {
      this.inventoryContents.clear();
   }

   public boolean isEmpty() {
      return this.inventoryContents.isEmpty();
   }

   public ItemStack removeItemNoUpdate(int index) {
      return (ItemStack)this.inventoryContents.remove(index);
   }
}
