package net.geforcemods.securitycraft.util;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public class InventoryUtils {
   public static ItemStack addItemToStorage(InventoryUtils.ItemAccess container, int start, int endInclusive, ItemStack stack) {
      ItemStack remainder = stack;

      for (int i = start; i <= endInclusive; i++) {
         remainder = insertItem(container, i, remainder);
         if (remainder.isEmpty()) {
            break;
         }
      }

      return remainder;
   }

   public static ItemStack insertItem(InventoryUtils.ItemAccess container, int slot, ItemStack stackToInsert) {
      if (stackToInsert.isEmpty()) {
         return stackToInsert;
      } else {
         ItemStack slotStack = container.getItem(slot);
         int limit = stackToInsert.getItem().getMaxStackSize(stackToInsert);
         if (slotStack.isEmpty()) {
            container.set(slot, stackToInsert);
            container.setChanged();
            return ItemStack.EMPTY;
         } else if (!InventoryScannerFieldBlock.areItemStacksEqual(slotStack, stackToInsert) || slotStack.getCount() >= limit) {
            return stackToInsert;
         } else if (limit - slotStack.getCount() >= stackToInsert.getCount()) {
            slotStack.setCount(slotStack.getCount() + stackToInsert.getCount());
            container.setChanged();
            return ItemStack.EMPTY;
         } else {
            ItemStack toInsert = stackToInsert.copy();
            ItemStack toReturn = toInsert.split(slotStack.getCount() + stackToInsert.getCount() - limit);
            slotStack.setCount(slotStack.getCount() + toInsert.getCount());
            container.setChanged();
            return toReturn;
         }
      }
   }

   public static int checkInventoryForItem(
      InventoryUtils.ItemAccess inventory,
      ItemStack stackToMatch,
      int itemsLeftToFind,
      boolean exactStackCheck,
      boolean shouldRemoveItems,
      Consumer<ItemStack> handleRemovedItem,
      BiConsumer<Integer, ItemStack> handleRemainingItemInSlot
   ) {
      return checkInventoryForItem(
         inventory, 0, inventory.size() - 1, stackToMatch, itemsLeftToFind, exactStackCheck, shouldRemoveItems, handleRemovedItem, handleRemainingItemInSlot
      );
   }

   public static int checkInventoryForItem(
      InventoryUtils.ItemAccess inventory,
      int startSlot,
      int endSlotInclusive,
      ItemStack stackToMatch,
      int itemsLeftToFind,
      boolean exactStackCheck,
      boolean shouldRemoveItems,
      Consumer<ItemStack> handleRemovedItem,
      BiConsumer<Integer, ItemStack> handleRemainingItemInSlot
   ) {
      if (itemsLeftToFind > 0) {
         for (int i = endSlotInclusive; i >= startSlot; i--) {
            itemsLeftToFind = checkItemsInInventorySlot(
               inventory.getItem(i), i, stackToMatch, itemsLeftToFind, exactStackCheck, shouldRemoveItems, handleRemovedItem, handleRemainingItemInSlot
            );
            if (itemsLeftToFind == 0) {
               break;
            }
         }
      }

      return itemsLeftToFind;
   }

   public static int checkItemsInInventorySlot(
      ItemStack stackInSlot,
      int positionInInv,
      ItemStack stackToMatch,
      int itemsLeftToFind,
      boolean exactStackCheck,
      boolean shouldRemoveItems,
      Consumer<ItemStack> handleRemovedItem,
      BiConsumer<Integer, ItemStack> handleRemainingItemInSlot
   ) {
      if (itemsLeftToFind > 0) {
         if (BlockUtils.areItemsEqual(stackInSlot, stackToMatch, exactStackCheck)) {
            if (shouldRemoveItems) {
               ItemStack splitStack = stackInSlot.split(itemsLeftToFind);
               itemsLeftToFind -= splitStack.getCount();
               handleRemovedItem.accept(splitStack);
               handleRemainingItemInSlot.accept(positionInInv, stackInSlot);
            } else {
               itemsLeftToFind = Math.max(itemsLeftToFind - stackInSlot.getCount(), 0);
            }

            if (itemsLeftToFind == 0) {
               return 0;
            }
         }

         itemsLeftToFind = checkItemsInItemContainer(stackInSlot, stackToMatch, itemsLeftToFind, exactStackCheck, shouldRemoveItems, handleRemovedItem);
         itemsLeftToFind = checkItemsInBundle(stackInSlot, stackToMatch, itemsLeftToFind, exactStackCheck, shouldRemoveItems, handleRemovedItem);
      }

      return itemsLeftToFind;
   }

   public static int checkItemsInItemContainer(
      ItemStack itemContainer,
      ItemStack stackToMatch,
      int itemsLeftToFind,
      boolean exactStackCheck,
      boolean shouldRemoveItems,
      Consumer<ItemStack> handleRemovedItem
   ) {
      if (itemsLeftToFind > 0 && itemContainer != null && itemContainer.has(DataComponents.CONTAINER)) {
         ItemContainerContents contents = (ItemContainerContents)itemContainer.get(DataComponents.CONTAINER);
         NonNullList<ItemStack> containerItems = NonNullList.withSize(contents.getSlots(), ItemStack.EMPTY);
         contents.copyInto(containerItems);
         itemsLeftToFind = checkInventoryForItem(
            InventoryUtils.ItemAccess.forList(containerItems),
            stackToMatch,
            itemsLeftToFind,
            exactStackCheck,
            shouldRemoveItems,
            handleRemovedItem,
            containerItems::set
         );
         if (shouldRemoveItems) {
            itemContainer.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(containerItems));
         }
      }

      return itemsLeftToFind;
   }

   public static int checkItemsInBundle(
      ItemStack bundle, ItemStack stackToMatch, int itemsLeftToFind, boolean exactStackCheck, boolean shouldRemoveItems, Consumer<ItemStack> handleRemovedItem
   ) {
      if (itemsLeftToFind > 0 && bundle != null && bundle.has(DataComponents.BUNDLE_CONTENTS)) {
         List<ItemStack> bundleItems = ((BundleContents)bundle.get(DataComponents.BUNDLE_CONTENTS)).itemCopyStream().collect(Collectors.toList());
         itemsLeftToFind = checkInventoryForItem(
            InventoryUtils.ItemAccess.forList(bundleItems),
            stackToMatch,
            itemsLeftToFind,
            exactStackCheck,
            shouldRemoveItems,
            handleRemovedItem,
            (i, stack) -> {
               if (stack.isEmpty()) {
                  bundleItems.remove(i.intValue());
               } else {
                  bundleItems.set(i, stack);
               }
            }
         );
         if (shouldRemoveItems) {
            bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(bundleItems));
         }
      }

      return itemsLeftToFind;
   }

   public static int countItemsInSlotRange(Container container, ItemStack stackToMatch, int start, int endInclusive, boolean hasSmartModule) {
      int itemsLeftToFind = Integer.MAX_VALUE;

      for (int i = start; i <= endInclusive; i++) {
         itemsLeftToFind = checkItemsInInventorySlot(
            container.getItem(i), i, stackToMatch, itemsLeftToFind, hasSmartModule, false, stack -> {}, (slot, stack) -> {}
         );
      }

      return Integer.MAX_VALUE - itemsLeftToFind;
   }

   public interface ItemAccess {
      int size();

      ItemStack getItem(int var1);

      void set(int var1, ItemStack var2);

      default void setChanged() {
      }

      static InventoryUtils.ItemAccess forContainer(final Container container) {
         return new InventoryUtils.ItemAccess() {
            @Override
            public int size() {
               return container.getContainerSize();
            }

            @Override
            public ItemStack getItem(int slot) {
               return container.getItem(slot);
            }

            @Override
            public void set(int slot, ItemStack stack) {
               container.setItem(slot, stack);
            }

            @Override
            public void setChanged() {
               container.setChanged();
            }
         };
      }

      static InventoryUtils.ItemAccess forList(final List<ItemStack> list) {
         return new InventoryUtils.ItemAccess() {
            @Override
            public int size() {
               return list.size();
            }

            @Override
            public ItemStack getItem(int slot) {
               return list.get(slot);
            }

            @Override
            public void set(int slot, ItemStack stack) {
               list.set(slot, stack);
            }
         };
      }

      static InventoryUtils.ItemAccess forEntityEquipment(final LivingEntity entity) {
         return new InventoryUtils.ItemAccess() {
            @Override
            public int size() {
               return EquipmentSlot.values().length;
            }

            @Override
            public ItemStack getItem(int slot) {
               int size = this.size();
               return slot >= 0 && slot < size ? entity.getItemBySlot(EquipmentSlot.values()[slot]) : ItemStack.EMPTY;
            }

            @Override
            public void set(int slot, ItemStack stack) {
               int size = this.size();
               if (slot >= 0 || slot < size) {
                  entity.setItemSlot(EquipmentSlot.values()[slot], stack);
               }
            }
         };
      }
   }
}
