package com.mrh0.createaddition.item;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.util.Util;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class CapacitorItem extends Item {
   private static final String ENERGY_KEY = "energy";

   public CapacitorItem(Properties props) {
      super(props.stacksTo(16));
   }

   public static int getEnergy(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return data == null ? 0 : data.copyTag().getInt("energy");
   }

   public static void setEnergy(ItemStack stack, int energy) {
      if (energy <= 0) {
         CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
         tag.remove("energy");
         if (tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
         } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
         }
      } else {
         CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
         tag.putInt("energy", Math.min(energy, (Integer)CommonConfig.CAPACITOR_CAPACITY.get()));
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      IEnergyStorage es = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
      if (es != null) {
         tooltip.add(Util.getTextComponent(es));
      }
   }

   public int getMaxStackSize(ItemStack stack) {
      return getEnergy(stack) > 0 ? 1 : 16;
   }

   public boolean isBarVisible(ItemStack stack) {
      return getEnergy(stack) > 0;
   }

   public int getBarWidth(ItemStack stack) {
      return Math.round((float)getEnergy(stack) / ((Integer)CommonConfig.CAPACITOR_CAPACITY.get()).intValue() * 13.0F);
   }

   public int getBarColor(ItemStack stack) {
      return 49151;
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerItem(EnergyStorage.ITEM, (stack, ctx) -> new CapacitorItem.CapacitorEnergyStorage(stack), new ItemLike[]{(ItemLike)CAItems.CAPACITOR.get()});
   }

   public static class CapacitorEnergyStorage implements IEnergyStorage {
      private final ItemStack stack;

      public CapacitorEnergyStorage(ItemStack stack) {
         this.stack = stack;
      }

      public int receiveEnergy(int maxReceive, boolean simulate) {
         int capacity = (Integer)CommonConfig.CAPACITOR_CAPACITY.get();
         int stored = CapacitorItem.getEnergy(this.stack);
         int accepted = Math.min(maxReceive, Math.min((Integer)CommonConfig.CAPACITOR_CHARGE_RATE.get(), capacity - stored));
         if (accepted <= 0) {
            return 0;
         }

         if (!simulate) {
            CapacitorItem.setEnergy(this.stack, stored + accepted);
         }

         return accepted;
      }

      public int extractEnergy(int maxExtract, boolean simulate) {
         int stored = CapacitorItem.getEnergy(this.stack);
         int extracted = Math.min(maxExtract, Math.min((Integer)CommonConfig.CAPACITOR_CHARGE_RATE.get(), stored));
         if (extracted <= 0) {
            return 0;
         }

         if (!simulate) {
            CapacitorItem.setEnergy(this.stack, stored - extracted);
         }

         return extracted;
      }

      public int getEnergyStored() {
         return CapacitorItem.getEnergy(this.stack);
      }

      public int getMaxEnergyStored() {
         return (Integer)CommonConfig.CAPACITOR_CAPACITY.get();
      }

      public boolean canExtract() {
         return true;
      }

      public boolean canReceive() {
         return true;
      }
   }
}
