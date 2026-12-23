package net.geforcemods.securitycraft.blockentities;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.SecureTradingStationBlock;
import net.geforcemods.securitycraft.inventory.InsertOnlySidedInvWrapper;
import net.geforcemods.securitycraft.inventory.SecureTradingStationMenu;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.InventoryUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

public class SecureTradingStationBlockEntity extends DisguisableBlockEntity implements WorldlyContainer, MenuProvider, ITickingBlockEntity {
   private static final int[] SLOTS_FOR_UP_AND_SIDES = new int[]{12, 13, 14, 15, 16, 17, 18, 19};
   private static final int[] SLOTS_FOR_DOWN = new int[]{4, 5, 6, 7, 8, 9, 10, 11};
   private Option.IntOption signalLength = new Option.SignalLengthOption(60);
   private final Option.DisabledOption disabled = new Option.DisabledOption(false);
   private final NonNullList<ItemStack> inventoryContents = NonNullList.withSize(20, ItemStack.EMPTY);
   private int paymentDisplayIndex = -1;
   private int rewardDisplayIndex = -1;
   public int rewardLimitedTransactions = 0;

   public SecureTradingStationBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.SECURE_TRADING_STATION_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (level.getGameTime() % 40L == 0L) {
         if ((this.paymentDisplayIndex == 1 || this.paymentDisplayIndex == -1) && !((ItemStack)this.inventoryContents.get(0)).isEmpty()) {
            this.paymentDisplayIndex = 0;
         } else if ((this.paymentDisplayIndex == 0 || this.paymentDisplayIndex == -1) && !((ItemStack)this.inventoryContents.get(1)).isEmpty()) {
            this.paymentDisplayIndex = 1;
         }

         if ((this.rewardDisplayIndex == 3 || this.rewardDisplayIndex == -1) && !((ItemStack)this.inventoryContents.get(2)).isEmpty()) {
            this.rewardDisplayIndex = 2;
         } else if ((this.rewardDisplayIndex == 2 || this.rewardDisplayIndex == -1) && !((ItemStack)this.inventoryContents.get(3)).isEmpty()) {
            this.rewardDisplayIndex = 3;
         }
      }
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      ContainerHelper.loadAllItems(tag, this.inventoryContents, lookupProvider);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      ContainerHelper.saveAllItems(tag, this.inventoryContents, lookupProvider);
   }

   public void setChanged() {
      boolean hasSmartModule = this.isModuleEnabled(ModuleType.SMART);
      boolean hasReward = this.hasRewardReferenceStacks();
      this.rewardLimitedTransactions = this.getReferenceLimitedTransactions(
         this, 12, this.getContainerSize() - 1, this.getRewardPerTransaction(hasSmartModule), hasSmartModule
      );
      if (hasReward != (Boolean)this.getBlockState().getValue(SecureTradingStationBlock.HAS_REWARD)) {
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(SecureTradingStationBlock.HAS_REWARD, hasReward));
      }

      super.setChanged();
   }

   public void doTransaction(Player player, int requestedTransactions) {
      if (player instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof SecureTradingStationMenu menu) {
         int signalLengthOption = (Integer)this.signalLength.get();
         boolean skipPaymentCheck = this.isOwnedBy(player) || this.isAllowed(player);
         boolean hasSmartModule = this.isModuleEnabled(ModuleType.SMART);
         int transactions = skipPaymentCheck ? requestedTransactions : Math.min(menu.paymentLimitedTransactions, requestedTransactions);
         if (transactions == 0) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(this.getBlockState().getBlock().getDescriptionId()),
               Utils.localize("messages.securitycraft:secure_trading_station.transaction_failed"),
               ChatFormatting.RED
            );
            return;
         }

         Map<ItemStack, Integer> unifiedPaymentRequestItems = this.getPaymentPerTransaction(hasSmartModule);

         for (Entry<ItemStack, Integer> paymentRequest : unifiedPaymentRequestItems.entrySet()) {
            ItemStack paymentStackToMatch = paymentRequest.getKey();
            int quantityPerTransaction = paymentRequest.getValue();
            int totalQuantity = quantityPerTransaction * transactions;
            InventoryUtils.checkInventoryForItem(
               InventoryUtils.ItemAccess.forList(menu.paymentInput.items),
               paymentStackToMatch,
               totalQuantity,
               hasSmartModule,
               true,
               this::handleConsumedPaymentItem,
               menu.paymentInput::setItem
            );
         }

         if (this.hasRewardReferenceStacks()) {
            Map<ItemStack, Integer> rewardItems = this.getRewardPerTransaction(hasSmartModule);
            Vec3 itemSpawningPos = this.getBaseItemSpawnPos().relative((Direction)this.getBlockState().getValue(SecureTradingStationBlock.FACING), 0.7);

            for (Entry<ItemStack, Integer> rewardEntry : rewardItems.entrySet()) {
               ItemStack rewardStackToMatch = rewardEntry.getKey();
               int quantityPerTransaction = rewardEntry.getValue();
               int totalQuantity = quantityPerTransaction * transactions;
               InventoryUtils.checkInventoryForItem(
                  InventoryUtils.ItemAccess.forList(this.inventoryContents),
                  12,
                  19,
                  rewardStackToMatch,
                  totalQuantity,
                  hasSmartModule,
                  true,
                  stack -> DefaultDispenseItemBehavior.spawnItem(this.level, stack, 0, Direction.DOWN, itemSpawningPos),
                  this.inventoryContents::set
               );
            }
         }

         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().cycle(SecureTradingStationBlock.POWERED));
         BlockUtils.updateIndirectNeighbors(this.level, this.worldPosition, (Block)SCContent.SECURE_TRADING_STATION.get());
         if (signalLengthOption > 0) {
            this.level.scheduleTick(this.worldPosition, (Block)SCContent.SECURE_TRADING_STATION.get(), signalLengthOption);
         }
      }
   }

   private Vec3 getBaseItemSpawnPos() {
      return Vec3.atCenterOf(this.getBlockPos()).subtract(0.0, 0.3, 0.0);
   }

   private void handleConsumedPaymentItem(ItemStack paymentStack) {
      ItemStack remainder = paymentStack;
      if (this.isModuleEnabled(ModuleType.STORAGE)) {
         remainder = InventoryUtils.addItemToStorage(InventoryUtils.ItemAccess.forContainer(this), 4, 11, paymentStack);
      }

      if (!remainder.isEmpty()) {
         DefaultDispenseItemBehavior.spawnItem(
            this.level,
            remainder,
            0,
            Direction.DOWN,
            this.getBaseItemSpawnPos().relative(((Direction)this.getBlockState().getValue(SecureTradingStationBlock.FACING)).getOpposite(), 0.7)
         );
      }
   }

   public int getReferenceLimitedTransactions(
      Container slotsToSearch, int start, int endInclusive, Map<ItemStack, Integer> itemReference, boolean hasSmartModule
   ) {
      int possibleTransactions = -1;
      if (itemReference.isEmpty()) {
         return 1;
      }

      for (Entry<ItemStack, Integer> paymentRequest : itemReference.entrySet()) {
         ItemStack paymentStackToMatch = paymentRequest.getKey();
         int quantityPerTransaction = paymentRequest.getValue();
         int paymentItemsInInputSlots = InventoryUtils.countItemsInSlotRange(slotsToSearch, paymentStackToMatch, start, endInclusive, hasSmartModule);
         int transactions = paymentItemsInInputSlots / quantityPerTransaction;
         if (possibleTransactions == -1 || possibleTransactions > transactions) {
            possibleTransactions = transactions;
         }
      }

      return Math.max(possibleTransactions, 0);
   }

   public NonNullList<ItemStack> getContents() {
      return this.inventoryContents;
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.DENYLIST, ModuleType.DISGUISE, ModuleType.STORAGE, ModuleType.SMART};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.signalLength, this.disabled};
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

   public int getContainerSize() {
      return this.inventoryContents.size();
   }

   public ItemStack removeItem(int index, int count) {
      if (!((ItemStack)this.inventoryContents.get(index)).isEmpty()) {
         ItemStack stack;
         if (((ItemStack)this.inventoryContents.get(index)).getCount() <= count) {
            stack = (ItemStack)this.inventoryContents.get(index);
            this.inventoryContents.set(index, ItemStack.EMPTY);
         } else {
            stack = ((ItemStack)this.inventoryContents.get(index)).split(count);
            if (((ItemStack)this.inventoryContents.get(index)).getCount() == 0) {
               this.inventoryContents.set(index, ItemStack.EMPTY);
            }
         }

         this.setChanged();
         return stack;
      } else {
         return ItemStack.EMPTY;
      }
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

   public void setItem(int index, ItemStack stack) {
      this.inventoryContents.set(index, stack);
      if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public Map<ItemStack, Integer> getPaymentPerTransaction(boolean exactComponentCheck) {
      return this.getReferencePerTransaction(0, 1, exactComponentCheck);
   }

   public Map<ItemStack, Integer> getRewardPerTransaction(boolean exactComponentCheck) {
      return this.getReferencePerTransaction(2, 3, exactComponentCheck);
   }

   private Map<ItemStack, Integer> getReferencePerTransaction(int start, int endInclusive, boolean exactComponentCheck) {
      Map<ItemStack, Integer> payment = new HashMap<>();
      ItemStack firstPaymentReference = this.getItem(start);
      ItemStack secondPaymentReference = this.getItem(endInclusive);
      if (BlockUtils.areItemsEqual(firstPaymentReference, secondPaymentReference, exactComponentCheck)) {
         if (!firstPaymentReference.isEmpty()) {
            payment.put(firstPaymentReference.copyWithCount(1), firstPaymentReference.getCount() + secondPaymentReference.getCount());
         }
      } else {
         if (!firstPaymentReference.isEmpty()) {
            payment.put(firstPaymentReference.copyWithCount(1), firstPaymentReference.getCount());
         }

         if (!secondPaymentReference.isEmpty()) {
            payment.put(secondPaymentReference.copyWithCount(1), secondPaymentReference.getCount());
         }
      }

      return payment;
   }

   public boolean hasPaymentReferenceStacks() {
      return !this.getItem(0).isEmpty() || !this.getItem(1).isEmpty();
   }

   public boolean hasRewardReferenceStacks() {
      return !this.getItem(2).isEmpty() || !this.getItem(3).isEmpty();
   }

   public ItemStack getPaymentDisplay() {
      return this.paymentDisplayIndex >= 0 ? this.getItem(this.paymentDisplayIndex).copyWithCount(1) : ItemStack.EMPTY;
   }

   public ItemStack getRewardDisplay() {
      return this.rewardDisplayIndex >= 0 ? this.getItem(this.rewardDisplayIndex).copyWithCount(1) : ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return true;
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return this.isModuleEnabled(ModuleType.STORAGE);
   }

   public static IItemHandler getCapability(SecureTradingStationBlockEntity be, Direction side) {
      if (!be.isModuleEnabled(ModuleType.STORAGE)) {
         return null;
      } else {
         return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? new SidedInvWrapper(be, side) : new InsertOnlySidedInvWrapper(be, side);
      }
   }

   public int[] getSlotsForFace(Direction side) {
      return switch (side) {
         case null -> new int[0];
         case UP, NORTH, SOUTH, WEST, EAST -> SLOTS_FOR_UP_AND_SIDES;
         case DOWN -> SLOTS_FOR_DOWN;
         default -> throw new MatchException(null, null);
      };
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, Direction direction) {
      return true;
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.STORAGE) {
         this.dropContents();
         this.inventoryContents.set(2, ItemStack.EMPTY);
         this.inventoryContents.set(3, ItemStack.EMPTY);
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(SecureTradingStationBlock.HAS_REWARD, false));
      }
   }

   @Override
   public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
      super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
      if ((Boolean)state.getValue(SecureTradingStationBlock.POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(SecureTradingStationBlock.POWERED, false));
         BlockUtils.updateIndirectNeighbors(level, pos, state.getBlock());
      }

      this.dropContents();
   }

   public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player player) {
      return new SecureTradingStationMenu(windowId, this.level, this.worldPosition, inv);
   }

   public void dropContents() {
      for (int i = 4; i < this.getContainerSize(); i++) {
         Containers.dropItemStack(
            this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), (ItemStack)this.getContents().get(i)
         );
      }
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

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }
}
