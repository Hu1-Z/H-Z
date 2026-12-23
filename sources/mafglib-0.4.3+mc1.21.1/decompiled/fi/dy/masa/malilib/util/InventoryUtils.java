package fi.dy.masa.malilib.util;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.mixin.entity.IMixinPlayerEntity;
import fi.dy.masa.malilib.util.nbt.NbtEntityUtils;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.commands.arguments.item.ItemParser.ItemResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.apache.commons.lang3.math.Fraction;

public class InventoryUtils {
   public static final Pattern PATTERN_ITEM_BASE = Pattern.compile("^(?<name>(?:[a-z0-9\\._-]+:)[a-z0-9\\._-]+)$");

   public static boolean areStacksEqual(ItemStack stack1, ItemStack stack2) {
      return areStacksAndNbtEqual(stack1, stack2);
   }

   public static boolean areStacksAndNbtEqual(ItemStack stack1, ItemStack stack2) {
      return ItemStack.isSameItemSameComponents(stack1, stack2);
   }

   public static boolean areStacksEqualIgnoreNbt(ItemStack stack1, ItemStack stack2) {
      return ItemStack.isSameItem(stack1, stack2);
   }

   public static boolean areStacksEqualIgnoreDurability(ItemStack stack1, ItemStack stack2) {
      ItemStack ref = stack1.copy();
      ItemStack check = stack2.copy();
      ref.setCount(1);
      check.setCount(1);
      if (ref.isDamageableItem() && ref.isDamaged()) {
         ref.setDamageValue(0);
      }

      if (check.isDamageableItem() && check.isDamaged()) {
         check.setDamageValue(0);
      }

      return ItemStack.isSameItemSameComponents(ref, check);
   }

   public static <T> boolean areNbtEqualIgnoreKeys(
      @Nonnull DataComponentMap tag1, @Nonnull DataComponentMap tag2, @Nullable DataComponentType<T> type, @Nullable Set<DataComponentType<T>> ignoredKeys
   ) {
      Set<DataComponentType<?>> keys1 = tag1.keySet();
      Set<DataComponentType<?>> keys2 = tag2.keySet();
      if (ignoredKeys != null) {
         keys1.removeAll(ignoredKeys);
         keys2.removeAll(ignoredKeys);
      }

      if (!Objects.equals(keys1, keys2)) {
         return false;
      }

      if (type == null) {
         for (DataComponentType<?> key : keys1) {
            if (!Objects.equals(tag1.get(key), tag2.get(key))) {
               return false;
            }
         }

         return true;
      } else {
         return Objects.equals(tag1.get(type), tag2.get(type));
      }
   }

   public static boolean areNbtEqualIgnoreKeys(@Nonnull CompoundTag tag1, @Nonnull CompoundTag tag2, @Nullable Set<String> ignoredKeys) {
      Set<String> keys1 = tag1.getAllKeys();
      Set<String> keys2 = tag2.getAllKeys();
      if (ignoredKeys != null) {
         keys1.removeAll(ignoredKeys);
         keys2.removeAll(ignoredKeys);
      }

      if (!Objects.equals(keys1, keys2)) {
         return false;
      }

      for (String key : keys1) {
         if (!Objects.equals(tag1.get(key), tag2.get(key))) {
            return false;
         }
      }

      return true;
   }

   public static void swapSlots(AbstractContainerMenu container, int slotNum, int hotbarSlot) {
      Minecraft mc = Minecraft.getInstance();
      mc.gameMode.handleInventoryMouseClick(container.containerId, slotNum, hotbarSlot, ClickType.SWAP, mc.player);
   }

   public static boolean isRegularInventorySlot(int slotNumber, boolean allowOffhand) {
      return slotNumber > 8 && (allowOffhand || slotNumber < 45);
   }

   public static int findEmptySlotInPlayerInventory(AbstractContainerMenu containerPlayer, boolean allowOffhand, boolean reverse) {
      int startSlot = reverse ? containerPlayer.slots.size() - 1 : 0;
      int endSlot = reverse ? -1 : containerPlayer.slots.size();
      int increment = reverse ? -1 : 1;

      for (int slotNum = startSlot; slotNum != endSlot; slotNum += increment) {
         Slot slot = (Slot)containerPlayer.slots.get(slotNum);
         ItemStack stackSlot = slot.getItem();
         if (stackSlot.isEmpty() && isRegularInventorySlot(slot.index, allowOffhand)) {
            return slot.index;
         }
      }

      return -1;
   }

   public static int findSlotWithItem(AbstractContainerMenu container, ItemStack stackReference, boolean reverse) {
      int startSlot = reverse ? container.slots.size() - 1 : 0;
      int endSlot = reverse ? -1 : container.slots.size();
      int increment = reverse ? -1 : 1;
      boolean isPlayerInv = container instanceof InventoryMenu;

      for (int slotNum = startSlot; slotNum != endSlot; slotNum += increment) {
         Slot slot = (Slot)container.slots.get(slotNum);
         if ((!isPlayerInv || isRegularInventorySlot(slot.index, false)) && areStacksEqualIgnoreDurability(slot.getItem(), stackReference)) {
            return slot.index;
         }
      }

      return -1;
   }

   public static boolean swapItemToMainHand(ItemStack stackReference, Minecraft mc) {
      Player player = mc.player;
      boolean isCreative = player.isCreative();
      if (areStacksEqualIgnoreNbt(stackReference, player.getMainHandItem())) {
         return false;
      } else if (isCreative) {
         player.getInventory().setPickedItem(stackReference);
         mc.gameMode.handleCreativeModeItemAdd(player.getMainHandItem(), 36 + player.getInventory().selected);
         return true;
      } else {
         int slot = findSlotWithItem(player.inventoryMenu, stackReference, true);
         if (slot != -1) {
            int currentHotbarSlot = player.getInventory().selected;
            mc.gameMode.handleInventoryMouseClick(player.inventoryMenu.containerId, slot, currentHotbarSlot, ClickType.SWAP, mc.player);
            return true;
         } else {
            return false;
         }
      }
   }

   @Nullable
   public static Container getInventory(Level world, BlockPos pos) {
      boolean isLoaded = world.hasChunkAt(pos);
      if (!isLoaded) {
         return null;
      }

      BlockEntity te = world.getChunkAt(pos).getBlockEntity(pos);
      if (te instanceof Container inv) {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() instanceof ChestBlock && te instanceof ChestBlockEntity) {
            ChestType type = (ChestType)state.getValue(ChestBlock.TYPE);
            if (type != ChestType.SINGLE) {
               BlockPos posAdj = pos.relative(ChestBlock.getConnectedDirection(state));
               boolean isLoadedAdj = world.hasChunkAt(posAdj);
               if (isLoadedAdj) {
                  BlockState stateAdj = world.getBlockState(posAdj);
                  BlockEntity te2 = world.getChunkAt(posAdj).getBlockEntity(posAdj);
                  if (stateAdj.getBlock() == state.getBlock()
                     && te2 instanceof ChestBlockEntity
                     && stateAdj.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                     && stateAdj.getValue(ChestBlock.FACING) == state.getValue(ChestBlock.FACING)) {
                     Container invRight = type == ChestType.RIGHT ? inv : (Container)te2;
                     Container invLeft = type == ChestType.RIGHT ? (Container)te2 : inv;
                     inv = new CompoundContainer(invRight, invLeft);
                  }
               }
            }
         }

         return inv;
      } else {
         return null;
      }
   }

   public static boolean shulkerBoxHasItems(ItemStack stack) {
      ItemContainerContents container = (ItemContainerContents)stack.getComponents().get(DataComponents.CONTAINER);
      return container != null ? container.nonEmptyItems().iterator().hasNext() : false;
   }

   @Nullable
   public static CompoundTag stackHasNbtItems(ItemStack stack, @Nonnull RegistryAccess registry) {
      if (!stack.isEmpty()) {
         CompoundTag nbt = (CompoundTag)stack.save(registry);
         if (hasNbtItems(nbt)) {
            return nbt;
         }
      }

      return null;
   }

   public static boolean hasNbtItems(CompoundTag nbt) {
      if (nbt.contains("Items", 10)) {
         ListTag tagList = nbt.getList("Items", 10);
         return !tagList.isEmpty();
      } else if (nbt.contains("Inventory", 9)) {
         ListTag tagList = nbt.getList("Inventory", 10);
         return !tagList.isEmpty();
      } else if (nbt.contains("EnderItems", 9)) {
         ListTag tagList = nbt.getList("EnderItems", 10);
         return !tagList.isEmpty();
      } else if (nbt.contains("item")) {
         return true;
      } else if (nbt.contains("Item")) {
         return true;
      } else {
         return nbt.contains("Book") ? true : nbt.contains("RecordItem");
      }
   }

   public static NonNullList<ItemStack> getNbtItems(@Nonnull CompoundTag tag) {
      return Minecraft.getInstance().level == null ? NonNullList.create() : getNbtItems(tag, -1, Minecraft.getInstance().level.registryAccess());
   }

   public static NonNullList<ItemStack> getNbtItems(@Nonnull CompoundTag nbt, int slotCount, @Nonnull Provider registry) {
      if (slotCount > 256) {
         slotCount = 256;
      }

      if (nbt.contains("Items", 10)) {
         ListTag list = nbt.getList("Items", 10);
         if (slotCount < 0) {
            slotCount = list.size();
         }

         NonNullList<ItemStack> items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
         ContainerHelper.loadAllItems(nbt, items, registry);
         return items;
      } else if (!nbt.contains("Inventory", 9)) {
         if (nbt.contains("EnderItems", 9)) {
            ListTag list = nbt.getList("EnderItems", 10);
            if (slotCount < 0) {
               slotCount = 27;
            }

            NonNullList<ItemStack> items = NonNullList.withSize(slotCount, ItemStack.EMPTY);

            for (int i = 0; i < list.size(); i++) {
               CompoundTag entry = list.getCompound(i);
               int slot = entry.getByte("Slot") & 255;
               if (slot < items.size()) {
                  items.set(slot, ItemStack.parse(registry, entry).orElse(ItemStack.EMPTY));
               }
            }

            return items;
         } else if (nbt.contains("item")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("item"));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.add(0, entry);
            return items;
         } else if (nbt.contains("Item")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("Item"));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.add(0, entry);
            return items;
         } else if (nbt.contains("Book")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("Book"));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.add(0, entry);
            return items;
         } else if (nbt.contains("RecordItem")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("RecordItem"));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.add(0, entry);
            return items;
         } else {
            return NonNullList.create();
         }
      } else {
         ListTag list = nbt.getList("Inventory", 10);
         if (slotCount < 0) {
            slotCount = list.size();
         }

         NonNullList<ItemStack> items = NonNullList.withSize(slotCount, ItemStack.EMPTY);

         for (int i = 0; i < list.size(); i++) {
            int index = i;
            ItemStack.parse(registry, list.getCompound(i)).ifPresent(itemStack -> items.set(index, itemStack));
         }

         return items;
      }
   }

   public static Container getNbtInventory(@Nonnull CompoundTag nbt) {
      return Minecraft.getInstance().level == null ? null : getNbtInventory(nbt, -1, Minecraft.getInstance().level.registryAccess());
   }

   public static Container getNbtInventory(@Nonnull CompoundTag nbt, int slotCount, @Nonnull Provider registry) {
      if (slotCount > 256) {
         slotCount = 256;
      }

      if (!nbt.contains("Items")) {
         if (nbt.contains("Inventory")) {
            if (slotCount < 0) {
               ListTag list = nbt.getList("Inventory", 10);
               slotCount = list.size();
            }

            SimpleContainer inv = new SimpleContainer(slotCount);
            inv.fromTag(nbt.getList("Inventory", 10), registry);
            return inv.isEmpty() ? null : inv;
         } else if (nbt.contains("EnderItems")) {
            if (slotCount < 0) {
               ListTag list = nbt.getList("EnderItems", 10);
               slotCount = list.size();
            }

            SimpleContainer inv = new SimpleContainer(slotCount);
            inv.fromTag(nbt.getList("EnderItems", 10), registry);
            return inv.isEmpty() ? null : inv;
         } else if (nbt.contains("item")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("item"));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());
            return inv;
         } else if (nbt.contains("Item")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("Item"));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());
            return inv;
         } else if (nbt.contains("Book")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("Book"));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());
            return inv;
         } else if (nbt.contains("RecordItem")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("RecordItem"));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());
            return inv;
         } else {
            return null;
         }
      } else {
         if (slotCount < 0) {
            ListTag list = nbt.getList("Items", 10);
            slotCount = list.size();
         }

         SimpleContainer inv = new SimpleContainer(slotCount);
         NonNullList<ItemStack> items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
         ContainerHelper.loadAllItems(nbt, items, registry);
         if (items.isEmpty()) {
            return null;
         }

         for (int i = 0; i < slotCount; i++) {
            inv.setItem(i, ((ItemStack)items.get(i)).copy());
         }

         return inv;
      }
   }

   public static Container getNbtInventoryHorseFix(@Nonnull CompoundTag nbt, int slotCount, @Nonnull Provider registry) {
      ItemStack saddle = ItemStack.EMPTY;
      if (slotCount > 256) {
         slotCount = 256;
      }

      if (nbt.contains("SaddleItem")) {
         saddle = ItemStack.parseOptional(registry, nbt.getCompound("SaddleItem"));
      }

      if (!nbt.contains("Items")) {
         if (!saddle.isEmpty()) {
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, saddle.copy());
            return inv;
         }

         if (nbt.contains("item")) {
            ItemStack entry = ItemStack.parseOptional(registry, nbt.getCompound("item"));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());
         }

         return null;
      } else {
         if (slotCount < 0) {
            ListTag list = nbt.getList("Items", 10);
            slotCount = list.size();
         }

         SimpleContainer inv = new SimpleContainer(slotCount + 1);
         NonNullList<ItemStack> items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
         ContainerHelper.loadAllItems(nbt, items, registry);
         if (items.isEmpty()) {
            return null;
         }

         inv.setItem(0, saddle.copy());

         for (int i = 0; i < slotCount; i++) {
            inv.setItem(i + 1, (ItemStack)items.get(i));
         }

         return inv;
      }
   }

   @Nullable
   public static PlayerEnderChestContainer getPlayerEnderItems(Player player) {
      return player != null ? ((IMixinPlayerEntity)player).malilib_getEnderItems() : null;
   }

   @Nullable
   public static PlayerEnderChestContainer getPlayerEnderItemsFromNbt(@Nonnull CompoundTag nbt, @Nonnull Provider registry) {
      if (nbt.contains("EnderItems", 9)) {
         PlayerEnderChestContainer inv = new PlayerEnderChestContainer();
         inv.fromTag(nbt.getList("EnderItems", 10), registry);
         return inv;
      } else {
         return null;
      }
   }

   public static NonNullList<ItemStack> getSellingItemsFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      MerchantOffers offers = NbtEntityUtils.getTradeOffersFromNbt(nbt, registry);
      return offers != null ? getSellingItems(offers) : NonNullList.create();
   }

   public static NonNullList<ItemStack> getSellingItems(@Nonnull MerchantOffers offers) {
      if (!offers.isEmpty()) {
         NonNullList<ItemStack> result = NonNullList.create();

         for (int i = 0; i < offers.size(); i++) {
            MerchantOffer entry = (MerchantOffer)offers.get(i);
            if (entry != null) {
               ItemStack sellItem = entry.getResult();
               result.add(sellItem.copy());
            }
         }

         return result;
      } else {
         return NonNullList.create();
      }
   }

   public static NonNullList<ItemStack> getStoredItems(ItemStack stackIn) {
      ItemContainerContents container = (ItemContainerContents)stackIn.getComponents().get(DataComponents.CONTAINER);
      if (container == null) {
         return NonNullList.create();
      }

      Iterator<ItemStack> iter = container.nonEmptyStream().iterator();
      NonNullList<ItemStack> items = NonNullList.createWithCapacity((int)container.nonEmptyStream().count());

      for (int i = 0; iter.hasNext(); i++) {
         items.add(iter.next().copy());
      }

      return items;
   }

   public static NonNullList<ItemStack> getStoredItems(ItemStack stackIn, int slotCount) {
      ItemContainerContents itemContainer = (ItemContainerContents)stackIn.getComponents().get(DataComponents.CONTAINER);
      if (itemContainer != null) {
         long defSlotCount = itemContainer.stream().count();
         if (slotCount < 1) {
            slotCount = defSlotCount < 256L ? (int)defSlotCount : 256;
         } else {
            slotCount = Math.min(slotCount, 256);
         }

         NonNullList<ItemStack> items = NonNullList.createWithCapacity(slotCount);
         Iterator<ItemStack> iter = itemContainer.stream().iterator();

         for (int i = 0; i < slotCount; i++) {
            ItemStack entry;
            if (iter.hasNext()) {
               entry = iter.next();
            } else {
               entry = ItemStack.EMPTY;
            }

            items.add(entry.copy());
         }

         return items;
      } else {
         return NonNullList.create();
      }
   }

   public static boolean bundleHasItems(ItemStack stack) {
      BundleContents bundleContainer = (BundleContents)stack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
      return bundleContainer != null ? !bundleContainer.isEmpty() : false;
   }

   public static Fraction bundleOccupancy(ItemStack stack) {
      BundleContents bundleContainer = (BundleContents)stack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
      return bundleContainer != null ? bundleContainer.weight() : Fraction.ZERO;
   }

   public static int bundleCountItems(ItemStack stack) {
      BundleContents bundleContainer = (BundleContents)stack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
      return bundleContainer != null ? bundleContainer.size() : -1;
   }

   public static NonNullList<ItemStack> getBundleItems(ItemStack stackIn) {
      BundleContents bundleContainer = (BundleContents)stackIn.getComponents().getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      if (bundleContainer != null && !bundleContainer.equals(BundleContents.EMPTY)) {
         int maxSlots = bundleContainer.size();
         NonNullList<ItemStack> items = NonNullList.createWithCapacity(maxSlots);
         Iterator<ItemStack> iter = bundleContainer.itemCopyStream().iterator();

         while (iter.hasNext()) {
            ItemStack slot = iter.next();
            if (!slot.isEmpty()) {
               items.add(slot.copy());
            }
         }

         return items;
      } else {
         return NonNullList.create();
      }
   }

   public static NonNullList<ItemStack> getBundleItems(ItemStack stackIn, int maxSlots) {
      BundleContents bundleContainer = (BundleContents)stackIn.getComponents().getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      if (bundleContainer != null && !bundleContainer.equals(BundleContents.EMPTY)) {
         int defMaxSlots = bundleContainer.size();
         if (maxSlots < 1) {
            maxSlots = defMaxSlots;
         } else {
            maxSlots = maxSlots < 64 ? maxSlots : defMaxSlots;
         }

         NonNullList<ItemStack> items = NonNullList.createWithCapacity(maxSlots);
         Iterator<ItemStack> iter = bundleContainer.itemCopyStream().iterator();

         for (int limit = 0; iter.hasNext() && limit < maxSlots; limit++) {
            items.add(iter.next().copy());
         }

         return items;
      } else {
         return NonNullList.create();
      }
   }

   public static Object2IntOpenHashMap<ItemType> getStoredItemCounts(ItemStack stackShulkerBox) {
      Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap();

      for (ItemStack stack : getStoredItems(stackShulkerBox)) {
         if (!stack.isEmpty()) {
            map.addTo(new ItemType(stack), stack.getCount());
         }
      }

      return map;
   }

   public static Object2IntOpenHashMap<ItemType> getInventoryItemCounts(Container inv) {
      Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap();
      int slots = inv.getContainerSize();

      for (int slot = 0; slot < slots; slot++) {
         ItemStack stack = inv.getItem(slot);
         if (!stack.isEmpty()) {
            map.addTo(new ItemType(stack, false, true), stack.getCount());
            if (stack.getItem() instanceof BlockItem && ((BlockItem)stack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
               Object2IntOpenHashMap<ItemType> boxCounts = getStoredItemCounts(stack);
               ObjectIterator var6 = boxCounts.keySet().iterator();

               while (var6.hasNext()) {
                  ItemType type = (ItemType)var6.next();
                  map.addTo(type, boxCounts.getInt(type));
               }
            }
         }
      }

      return map;
   }

   public static NonNullList<ItemStack> getAsItemList(Container inv) {
      if (inv != null && !inv.isEmpty()) {
         int size = inv.getContainerSize();
         NonNullList<ItemStack> list = NonNullList.withSize(size, ItemStack.EMPTY);

         for (int i = 0; i < size; i++) {
            ItemStack entry = inv.getItem(i);
            if (!entry.isEmpty()) {
               list.set(i, entry.copy());
            }
         }

         return list;
      } else {
         return NonNullList.create();
      }
   }

   @Nullable
   public static Container getAsInventory(NonNullList<ItemStack> items) {
      if (items != null && !items.isEmpty()) {
         SimpleContainer inv = new SimpleContainer(items.size());

         for (int slot = 0; slot < items.size(); slot++) {
            inv.setItem(slot, ((ItemStack)items.get(slot)).copy());
         }

         return inv;
      } else {
         return null;
      }
   }

   @Nullable
   public static ItemStack getItemStackFromString(String itemNameIn) {
      return getItemStackFromString(itemNameIn, -1, DataComponentMap.EMPTY);
   }

   @Nullable
   public static ItemStack getItemStackFromString(String itemNameIn, DataComponentMap data) {
      return getItemStackFromString(itemNameIn, -1, data);
   }

   @Nullable
   public static ItemStack getItemStackFromString(String itemNameIn, int count) {
      return getItemStackFromString(itemNameIn, count, DataComponentMap.EMPTY);
   }

   @Nullable
   public static ItemStack getItemStackFromString(String itemNameIn, int count, @Nonnull DataComponentMap data) {
      if (!itemNameIn.isEmpty() && !itemNameIn.equals("empty") && !itemNameIn.equals("minecraft:air") && !itemNameIn.equals("air")) {
         Matcher matcherBase = PATTERN_ITEM_BASE.matcher(itemNameIn);
         if (matcherBase.matches()) {
            String itemName = matcherBase.group("name");
            if (itemName != null) {
               ResourceLocation itemId = ResourceLocation.tryParse(itemName);
               Holder<Item> itemEntry = (Holder<Item>)BuiltInRegistries.ITEM.getHolder(itemId).orElse(null);
               if (itemEntry != null && itemEntry.isBound()) {
                  ItemStack stackOut;
                  if (count < 0) {
                     stackOut = new ItemStack(itemEntry);
                  } else {
                     stackOut = new ItemStack(itemEntry, count);
                  }

                  if (!data.isEmpty() && !data.equals(DataComponentMap.EMPTY)) {
                     stackOut.applyComponents(data);
                  }

                  return stackOut;
               }

               MaLiLib.LOGGER.warn(StringUtils.translate("malilib.error.invalid_item_stack_entry.string", itemName));
            }
         }

         return null;
      } else {
         return ItemStack.EMPTY;
      }
   }

   @Nullable
   public static ItemStack getItemStackFromString(String stringIn, @Nonnull RegistryAccess registry) {
      ItemParser itemStringReader = new ItemParser(registry);

      ItemResult results;
      try {
         results = itemStringReader.parse(new StringReader(stringIn));
      } catch (CommandSyntaxException e) {
         MaLiLib.LOGGER.warn(StringUtils.translate("malilib.error.invalid_item_stack_entry.nbt_syntax", stringIn));
         return null;
      }

      ItemStack stackOut = new ItemStack(results.item());
      stackOut.applyComponentsAndValidate(results.components());
      return stackOut;
   }

   public static Holder<Item> getItemEntry(ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<Item>)((Registry)registry.registry(BuiltInRegistries.ITEM.key()).get()).getHolder(id).orElse(null);
      } catch (Exception e) {
         return null;
      }
   }

   public static boolean hasStoredBlockEntityData(ItemStack stack) {
      return stack.has(DataComponents.BLOCK_ENTITY_DATA);
   }

   public static CompoundTag getStoredBlockEntityNbt(ItemStack stack) {
      if (stack.has(DataComponents.BLOCK_ENTITY_DATA)) {
         CustomData component = (CustomData)stack.get(DataComponents.BLOCK_ENTITY_DATA);
         if (component != null) {
            return component.copyTag();
         }
      }

      return new CompoundTag();
   }
}
