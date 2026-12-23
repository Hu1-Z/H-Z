package com.tacz.guns.item;

import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.inventory.tooltip.AmmoStorageTooltip;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

public class AmmoStorageBlockItem extends BlockItem {
   private static final int MAX_TOOLTIP_ITEMS = 5;
   private static final String ENTRIES_TAG = "Entries";
   private static final String STACK_TAG = "Stack";
   private static final String COUNT_TAG = "Count";

   public AmmoStorageBlockItem(Block block) {
      super(block, new Properties().stacksTo(1));
   }

   public boolean canFitInsideContainerItems() {
      return false;
   }

   public Component getName(ItemStack stack) {
      Component name = super.getName(stack);
      if (this.getBlock() == ModBlocks.AMMO_STORAGE_GOLD.get()) {
         return name.copy().withStyle(ChatFormatting.YELLOW);
      } else {
         return (Component)(this.getBlock() == ModBlocks.AMMO_STORAGE_DIAMOND.get() ? name.copy().withStyle(ChatFormatting.AQUA) : name);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> components, TooltipFlag flag) {
      super.appendHoverText(stack, context, components, flag);
      components.add(Component.translatable("tooltip.tacz.ammo_storage.description").withStyle(ChatFormatting.GRAY));
      components.add(Component.translatable("tooltip.tacz.ammo_storage.description.extra").withStyle(ChatFormatting.GRAY));
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
      CompoundTag blockEntityTag = ((CustomData)stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY)).copyTag();
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return Optional.empty();
      }

      if (blockEntityTag != null && blockEntityTag.contains("Entries", 9)) {
         ListTag entries = blockEntityTag.getList("Entries", 10);
         List<AmmoStorageTooltip.Entry> mergedEntries = new ArrayList<>();

         for (int i = 0; i < entries.size(); i++) {
            CompoundTag entryTag = entries.getCompound(i);
            if (entryTag.contains("Stack", 10)) {
               ItemStack entryStack = ItemStack.parseOptional(level.registryAccess(), entryTag.getCompound("Stack"));
               long count = entryTag.getLong("Count");
               if (!entryStack.isEmpty() && count > 0L) {
                  mergeTooltipEntry(mergedEntries, entryStack, count);
               }
            }
         }

         if (mergedEntries.isEmpty()) {
            return Optional.empty();
         }

         int displayed = Math.min(5, mergedEntries.size());
         List<AmmoStorageTooltip.Entry> tooltipEntries = new ArrayList<>(mergedEntries.subList(0, displayed));
         return Optional.of(new AmmoStorageTooltip(tooltipEntries, mergedEntries.size() - displayed));
      } else {
         return Optional.empty();
      }
   }

   private static void mergeTooltipEntry(List<AmmoStorageTooltip.Entry> entries, ItemStack stack, long count) {
      for (int i = 0; i < entries.size(); i++) {
         AmmoStorageTooltip.Entry entry = entries.get(i);
         if (ItemStack.isSameItemSameComponents(entry.ammo(), stack)) {
            long mergedCount = saturatedAdd(entry.count(), count);
            entries.set(i, new AmmoStorageTooltip.Entry(entry.ammo(), mergedCount));
            return;
         }
      }

      ItemStack sample = stack.copy();
      sample.setCount(1);
      entries.add(new AmmoStorageTooltip.Entry(sample, count));
   }

   private static long saturatedAdd(long left, long right) {
      return left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right;
   }
}
