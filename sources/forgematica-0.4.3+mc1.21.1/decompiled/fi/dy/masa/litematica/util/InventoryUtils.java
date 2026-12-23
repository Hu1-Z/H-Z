package fi.dy.masa.litematica.util;

import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.EntitiesDataStorage;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.render.InventoryOverlay;
import fi.dy.masa.malilib.render.InventoryOverlay.Context;
import fi.dy.masa.malilib.util.InfoUtils;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class InventoryUtils {
   private static final List<Integer> PICK_BLOCKABLE_SLOTS = new ArrayList<>();
   private static int nextPickSlotIndex;
   private static Pair<BlockPos, Context> lastBlockEntityContext = null;

   public static void setPickBlockableSlots(String configStr) {
      PICK_BLOCKABLE_SLOTS.clear();
      String[] parts = configStr.split(",");

      for (String str : parts) {
         try {
            int slotNum = Integer.parseInt(str) - 1;
            if (Inventory.isHotbarSlot(slotNum) && !PICK_BLOCKABLE_SLOTS.contains(slotNum)) {
               PICK_BLOCKABLE_SLOTS.add(slotNum);
            }
         } catch (NumberFormatException var7) {
         }
      }
   }

   public static void setPickedItemToHand(ItemStack stack, Minecraft mc) {
      if (mc.player != null) {
         int slotNum = mc.player.getInventory().findSlotMatchingItem(stack);
         setPickedItemToHand(slotNum, stack, mc);
      }
   }

   public static void setPickedItemToHand(int sourceSlot, ItemStack stack, Minecraft mc) {
      if (mc.player != null) {
         Player player = mc.player;
         Inventory inventory = player.getInventory();
         if (Inventory.isHotbarSlot(sourceSlot)) {
            inventory.selected = sourceSlot;
         } else {
            if (PICK_BLOCKABLE_SLOTS.size() == 0) {
               InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, "litematica.message.warn.pickblock.no_valid_slots_configured", new Object[0]);
               return;
            }

            int hotbarSlot = sourceSlot;
            if (sourceSlot == -1 || !Inventory.isHotbarSlot(sourceSlot)) {
               hotbarSlot = getEmptyPickBlockableHotbarSlot(inventory);
            }

            if (hotbarSlot == -1) {
               hotbarSlot = getPickBlockTargetSlot(player);
            }

            if (hotbarSlot != -1) {
               inventory.selected = hotbarSlot;
               if (EntityUtils.isCreativeMode(player)) {
                  inventory.items.set(hotbarSlot, stack.copy());
               } else {
                  fi.dy.masa.malilib.util.InventoryUtils.swapItemToMainHand(stack.copy(), mc);
               }

               EasyPlaceUtils.setEasyPlaceLastPickBlockTime();
            } else {
               InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, "litematica.message.warn.pickblock.no_suitable_slot_found", new Object[0]);
            }
         }
      }
   }

   public static int getPickedItemHandSlotNoSwap(ItemStack stack, Minecraft mc) {
      if (mc.player == null) {
         return -1;
      }

      int slotNum = mc.player.getInventory().findSlotMatchingItem(stack);
      return getPickedItemHandSlotNoSwap(slotNum, stack, mc);
   }

   public static int getPickedItemHandSlotNoSwap(int sourceSlot, ItemStack stack, Minecraft mc) {
      if (mc.player == null) {
         return -1;
      }

      Player player = mc.player;
      Inventory inventory = player.getInventory();
      if (Inventory.isHotbarSlot(sourceSlot)) {
         inventory.selected = sourceSlot;
      } else {
         if (PICK_BLOCKABLE_SLOTS.size() == 0) {
            InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, "litematica.message.warn.pickblock.no_valid_slots_configured", new Object[0]);
            return -1;
         }

         int hotbarSlot = sourceSlot;
         if (sourceSlot == -1 || !Inventory.isHotbarSlot(sourceSlot)) {
            hotbarSlot = getEmptyPickBlockableHotbarSlot(inventory);
         }

         if (hotbarSlot == -1) {
            hotbarSlot = getPickBlockTargetSlot(player);
         }

         if (hotbarSlot != -1) {
            int resultSlot = -1;
            inventory.selected = hotbarSlot;
            if (EntityUtils.isCreativeMode(player)) {
               resultSlot = hotbarSlot;
            } else {
               resultSlot = getMainHandSlotForItem(stack.copy(), mc);
            }

            if (resultSlot != -1) {
               EasyPlaceUtils.setEasyPlaceLastPickBlockTime();
            }

            return resultSlot;
         }

         InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, "litematica.message.warn.pickblock.no_suitable_slot_found", new Object[0]);
      }

      return -1;
   }

   private static int getMainHandSlotForItem(ItemStack stackReference, Minecraft mc) {
      Player player = mc.player;
      if (mc.player == null) {
         return -1;
      } else {
         boolean isCreative = player.hasInfiniteMaterials();
         if (fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreNbt(stackReference, player.getMainHandItem())) {
            return -1;
         } else if (isCreative) {
            player.getInventory().selected = player.getInventory().getSuitableHotbarSlot();
            return 36 + player.getInventory().selected;
         } else {
            return fi.dy.masa.malilib.util.InventoryUtils.findSlotWithItem(player.inventoryMenu, stackReference, true);
         }
      }
   }

   public static void schematicWorldPickBlock(ItemStack stack, BlockPos pos, Level schematicWorld, Minecraft mc) {
      if (mc.player != null && mc.gameMode != null && mc.level != null) {
         if (!stack.isEmpty()) {
            Inventory inv = mc.player.getInventory();
            stack = stack.copy();
            if (EntityUtils.isCreativeMode(mc.player)) {
               BlockEntity te = schematicWorld.getBlockEntity(pos);
               if (GuiBase.isCtrlDown() && te != null && mc.level.isEmptyBlock(pos)) {
                  te.saveToItem(stack, schematicWorld.registryAccess());
               }

               setPickedItemToHand(stack, mc);
               mc.gameMode.handleCreativeModeItemAdd(mc.player.getItemInHand(InteractionHand.MAIN_HAND), 36 + inv.selected);
            } else {
               int slot = inv.findSlotMatchingItem(stack);
               boolean shouldPick = inv.selected != slot;
               if (shouldPick && slot != -1) {
                  setPickedItemToHand(stack, mc);
               } else if (slot == -1 && Configs.Generic.PICK_BLOCK_SHULKERS.getBooleanValue()) {
                  slot = findSlotWithBoxWithItem(mc.player.inventoryMenu, stack, false);
                  if (slot != -1) {
                     ItemStack boxStack = ((Slot)mc.player.inventoryMenu.slots.get(slot)).getItem();
                     setPickedItemToHand(boxStack, mc);
                  }
               }
            }
         }
      }
   }

   private static boolean canPickToSlot(Inventory inventory, int slotNum) {
      if (!PICK_BLOCKABLE_SLOTS.contains(slotNum)) {
         return false;
      }

      ItemStack stack = inventory.getItem(slotNum);
      return stack.isEmpty()
         ? true
         : (!Configs.Generic.PICK_BLOCK_AVOID_DAMAGEABLE.getBooleanValue() || !stack.isDamageableItem())
            && (!Configs.Generic.PICK_BLOCK_AVOID_TOOLS.getBooleanValue() || !(stack.getItem() instanceof TieredItem));
   }

   private static int getPickBlockTargetSlot(Player player) {
      if (PICK_BLOCKABLE_SLOTS.isEmpty()) {
         return -1;
      }

      int slotNum = player.getInventory().selected;
      if (canPickToSlot(player.getInventory(), slotNum)) {
         return slotNum;
      }

      if (nextPickSlotIndex >= PICK_BLOCKABLE_SLOTS.size()) {
         nextPickSlotIndex = 0;
      }

      for (int i = 0; i < PICK_BLOCKABLE_SLOTS.size(); i++) {
         slotNum = PICK_BLOCKABLE_SLOTS.get(nextPickSlotIndex);
         if (++nextPickSlotIndex >= PICK_BLOCKABLE_SLOTS.size()) {
            nextPickSlotIndex = 0;
         }

         if (canPickToSlot(player.getInventory(), slotNum)) {
            return slotNum;
         }
      }

      return -1;
   }

   private static int getEmptyPickBlockableHotbarSlot(Inventory inventory) {
      for (int i = 0; i < PICK_BLOCKABLE_SLOTS.size(); i++) {
         int slotNum = PICK_BLOCKABLE_SLOTS.get(i);
         if (Inventory.isHotbarSlot(slotNum)) {
            ItemStack stack = inventory.getItem(slotNum);
            if (stack.isEmpty()) {
               return slotNum;
            }
         }
      }

      return -1;
   }

   public static boolean doesShulkerBoxContainItem(ItemStack stack, ItemStack referenceItem) {
      NonNullList<ItemStack> items = fi.dy.masa.malilib.util.InventoryUtils.getStoredItems(stack);
      return doesListContainItem(items, referenceItem);
   }

   public static boolean doesBundleContainItem(ItemStack stack, ItemStack referenceItem) {
      NonNullList<ItemStack> items = fi.dy.masa.malilib.util.InventoryUtils.getBundleItems(stack);
      return doesListContainItem(items, referenceItem);
   }

   private static boolean doesListContainItem(NonNullList<ItemStack> items, ItemStack referenceItem) {
      if (items.size() > 0) {
         for (ItemStack item : items) {
            if (fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreNbt(item, referenceItem)) {
               return true;
            }
         }
      }

      return false;
   }

   public static int findSlotWithBoxWithItem(AbstractContainerMenu container, ItemStack stackReference, boolean reverse) {
      int startSlot = reverse ? container.slots.size() - 1 : 0;
      int endSlot = reverse ? -1 : container.slots.size();
      int increment = reverse ? -1 : 1;
      boolean isPlayerInv = container instanceof InventoryMenu;

      for (int slotNum = startSlot; slotNum != endSlot; slotNum += increment) {
         Slot slot = (Slot)container.slots.get(slotNum);
         if ((!isPlayerInv || fi.dy.masa.malilib.util.InventoryUtils.isRegularInventorySlot(slot.index, false))
            && doesShulkerBoxContainItem(slot.getItem(), stackReference)) {
            return slot.index;
         }
      }

      return -1;
   }

   @Nullable
   public static Context getTargetInventory(Level world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      Block blockTmp = state.getBlock();
      CompoundTag nbt = new CompoundTag();
      BlockEntity be = null;
      if (blockTmp instanceof EntityBlock) {
         if (!(world instanceof ServerLevel) && !(world instanceof WorldSchematic)) {
            Pair<BlockEntity, CompoundTag> pair = EntitiesDataStorage.getInstance().requestBlockEntity(world, pos);
            if (pair != null) {
               nbt = (CompoundTag)pair.getRight();
            }
         } else {
            be = world.getChunkAt(pos).getBlockEntity(pos);
            if (be != null) {
               nbt = be.saveWithFullMetadata(world.registryAccess());
            }
         }

         Context ctx = getTargetInventoryFromBlock(world, pos, be, nbt);
         if (world instanceof WorldSchematic) {
            return ctx;
         }

         if (lastBlockEntityContext != null && !((BlockPos)lastBlockEntityContext.getLeft()).equals(pos)) {
            lastBlockEntityContext = null;
         }

         if (ctx != null && ctx.inv() != null) {
            lastBlockEntityContext = Pair.of(pos, ctx);
            return ctx;
         }

         if (lastBlockEntityContext != null && ((BlockPos)lastBlockEntityContext.getLeft()).equals(pos)) {
            return (Context)lastBlockEntityContext.getRight();
         }
      }

      return null;
   }

   @Nullable
   private static Context getTargetInventoryFromBlock(Level world, BlockPos pos, @Nullable BlockEntity be, CompoundTag nbt) {
      Container inv;
      if (be != null) {
         if (nbt.isEmpty()) {
            nbt = be.saveWithFullMetadata(world.registryAccess());
         }

         inv = fi.dy.masa.malilib.util.InventoryUtils.getInventory(world, pos);
      } else {
         if (nbt.isEmpty()) {
            Pair<BlockEntity, CompoundTag> pair = EntitiesDataStorage.getInstance().requestBlockEntity(world, pos);
            if (pair != null) {
               nbt = (CompoundTag)pair.getRight();
            }
         }

         inv = EntitiesDataStorage.getInstance().getBlockInventory(world, pos, false);
      }

      if (nbt != null && !nbt.isEmpty()) {
         Container inv2 = fi.dy.masa.malilib.util.InventoryUtils.getNbtInventory(nbt, inv != null ? inv.getContainerSize() : -1, world.registryAccess());
         if (inv == null) {
            inv = inv2;
         }
      }

      return inv != null && nbt != null
         ? new Context(
            InventoryOverlay.getBestInventoryType(inv, nbt), inv, be != null ? be : world.getBlockEntity(pos), null, nbt, new InventoryUtils.Refresher()
         )
         : null;
   }

   @Nullable
   public static String convertItemNbtToString(CompoundTag nbt) {
      StringBuilder result = new StringBuilder();
      if (nbt.isEmpty()) {
         return null;
      }

      if (!nbt.contains("id")) {
         return null;
      }

      result.append(nbt.getString("id"));
      if (nbt.contains("components")) {
         CompoundTag components = nbt.getCompound("components");
         int count = 0;
         result.append("[");

         for (String key : components.getAllKeys()) {
            if (count > 0) {
               result.append(", ");
            }

            result.append(key);
            result.append("=");
            result.append(components.get(key));
            count++;
         }

         result.append("]");
      }

      if (nbt.contains("count")) {
         int count = nbt.getInt("count");
         if (count > 1) {
            result.append(" ");
            result.append(count);
         }
      }

      return result.toString();
   }

   @Experimental
   public static void preRestockHand(Player player, InteractionHand hand, int threshold, boolean allowHotbar) {
      if (player != null) {
         Inventory container = player.getInventory();
         ItemStack handStack = player.getItemInHand(hand);
         int count = handStack.getCount();
         int max = handStack.getMaxStackSize();
         if (!handStack.isEmpty() && getCursorStack().isEmpty() && count <= threshold && count < max) {
            int endSlot = allowHotbar ? 44 : 35;
            int currentMainHandSlot = getSelectedHotbarSlot() + 36;
            int currentSlot = hand == InteractionHand.MAIN_HAND ? currentMainHandSlot : 45;

            for (int slotNum = 9; slotNum <= endSlot; slotNum++) {
               if (slotNum != currentMainHandSlot) {
                  Minecraft mc = Minecraft.getInstance();
                  AbstractContainerMenu handler = player.inventoryMenu;
                  Slot slot = (Slot)handler.slots.get(slotNum);
                  ItemStack stackSlot = container.getItem(slotNum);
                  if (fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreDurability(stackSlot, handStack)) {
                     int button = stackSlot.getCount() + count <= max ? 0 : 1;
                     mc.gameMode.handleInventoryMouseClick(handler.containerId, slot.index, button, ClickType.PICKUP, player);
                     mc.gameMode.handleInventoryMouseClick(handler.containerId, currentSlot, 0, ClickType.PICKUP, player);
                     break;
                  }
               }
            }
         }
      }
   }

   @Experimental
   public static ItemStack getCursorStack() {
      Player player = Minecraft.getInstance().player;
      if (player == null) {
         return ItemStack.EMPTY;
      }

      Inventory inv = player.getInventory();
      return inv != null ? inv.getSelected() : ItemStack.EMPTY;
   }

   @Experimental
   public static int getSelectedHotbarSlot() {
      Player player = Minecraft.getInstance().player;
      if (player == null) {
         return 0;
      }

      Inventory inv = player.getInventory();
      return inv != null ? inv.selected : 0;
   }

   public static class Refresher implements fi.dy.masa.malilib.render.InventoryOverlay.Refresher {
      public Context onContextRefresh(Context data, Level world) {
         if (data.be() != null) {
            InventoryUtils.getTargetInventory(world, data.be().getBlockPos());
            data = InventoryUtils.getTargetInventoryFromBlock(data.be().getLevel(), data.be().getBlockPos(), data.be(), data.nbt());
         }

         return data;
      }
   }
}
