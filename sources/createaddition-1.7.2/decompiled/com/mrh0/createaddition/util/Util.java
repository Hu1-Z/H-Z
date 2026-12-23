package com.mrh0.createaddition.util;

import com.mrh0.createaddition.energy.WireType;
import com.mrh0.createaddition.item.WireSpool;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class Util {
   public static int max(int... v) {
      int m = Integer.MIN_VALUE;

      for (int i : v) {
         if (i > m) {
            m = i;
         }
      }

      return m;
   }

   public static int min(int... v) {
      int m = Integer.MAX_VALUE;

      for (int i : v) {
         if (i < m) {
            m = i;
         }
      }

      return m;
   }

   public static int minIndex(int... v) {
      int m = 0;

      for (int i = 0; i < v.length; i++) {
         if (v[i] < v[m]) {
            m = i;
         }
      }

      return m;
   }

   public static ItemStack findStack(Item item, Inventory inv) {
      for (int i = 0; i < inv.getContainerSize(); i++) {
         ItemStack stack = inv.getItem(i);
         if (stack.getItem() == item) {
            return stack;
         }
      }

      return ItemStack.EMPTY;
   }

   public static boolean canStack(ItemStack add, ItemStack to) {
      return add.getCount() + to.getCount() <= to.getMaxStackSize() && add.getItem() == to.getItem() || to.isEmpty();
   }

   public static int getMergeRest(ItemStack add, ItemStack to) {
      return Math.max(add.getCount() + to.getCount() - to.getMaxStackSize(), 0);
   }

   public static int getSkyLight(Level world, BlockPos pos) {
      return Math.max(world.getBrightness(LightLayer.SKY, pos) - world.getSkyDarken(), 0);
   }

   public static ItemStack mergeStack(ItemStack add, ItemStack to) {
      return new ItemStack(to.isEmpty() ? add.getItem() : to.getItem(), to.getCount() + add.getCount());
   }

   public static String format(int n) {
      if (n >= 1000000000) {
         return Math.round(n / 1.0E8) / 10.0 + "G";
      } else if (n >= 1000000) {
         return Math.round(n / 100000.0) / 10.0 + "M";
      } else {
         return n >= 1000 ? Math.round(n / 100.0) / 10.0 + "K" : n + "";
      }
   }

   public static MutableComponent getTextComponent(IEnergyStorage ies, String nan, String unit) {
      return ies == null
         ? Component.literal(nan)
         : getTextComponent(ies.getEnergyStored(), unit)
            .withStyle(ChatFormatting.AQUA)
            .append(Component.literal(" / ").withStyle(ChatFormatting.GRAY))
            .append(getTextComponent(ies.getMaxEnergyStored(), unit));
   }

   public static MutableComponent getTextComponent(IEnergyStorage ies) {
      return getTextComponent(ies, "NaN", "⚡");
   }

   public static MutableComponent getTextComponent(int value, String unit) {
      return Component.literal(format(value) + unit);
   }

   public static Util.Triple<BlockPos, Integer, WireType> getWireNodeOfSpools(ItemStack... stacks) {
      for (ItemStack stack : stacks) {
         if (!stack.isEmpty()) {
            CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag()))).copyTag();
            if (WireSpool.hasPos(tag)) {
               return Util.Triple.of(WireSpool.getPos(tag), WireSpool.getNode(tag), WireType.of(stack.getItem()));
            }
         }
      }

      return null;
   }

   public static String formatTime(int ticks) {
      if (ticks > 1200) {
         return ticks / 1200 + "m";
      } else {
         return ticks > 20 ? ticks / 20 + "s" : ticks + "t";
      }
   }

   public static class Triple<A, B, C> {
      public final A a;
      public final B b;
      public final C c;

      private Triple(A a, B b, C c) {
         this.a = a;
         this.b = b;
         this.c = c;
      }

      public static <A, B, C> Util.Triple<A, B, C> of(A a, B b, C c) {
         return new Util.Triple<>(a, b, c);
      }
   }
}
