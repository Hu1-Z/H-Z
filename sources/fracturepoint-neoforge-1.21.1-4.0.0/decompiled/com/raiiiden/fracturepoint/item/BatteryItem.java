package com.raiiiden.fracturepoint.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class BatteryItem extends Item {
   public static final int CAPACITY = 50000;
   private static final String ENERGY = "BatteryEnergy";

   public BatteryItem() {
      super(new Properties().stacksTo(1));
   }

   public static int energy(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.contains("BatteryEnergy") ? Math.max(0, Math.min(50000, tag.getInt("BatteryEnergy"))) : 50000;
   }

   public static void setEnergy(ItemStack stack, int energy) {
      StackData.edit(stack, tag -> tag.putInt("BatteryEnergy", Math.max(0, Math.min(50000, energy))));
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event, Item battery) {
      event.registerItem(EnergyStorage.ITEM, (stack, context) -> new BatteryItem.Storage(stack), new ItemLike[]{battery});
   }

   public boolean canFitInsideContainerItems() {
      return false;
   }

   public boolean isBarVisible(ItemStack stack) {
      return energy(stack) < 50000;
   }

   public int getBarWidth(ItemStack stack) {
      return Math.round(13.0F * energy(stack) / 50000.0F);
   }

   public int getBarColor(ItemStack stack) {
      float charge = energy(stack) / 50000.0F;
      int red = (int)(255.0F * Math.min(1.0F, 2.0F * (1.0F - charge)));
      int green = (int)(255.0F * Math.min(1.0F, 2.0F * charge));
      return red << 16 | green << 8;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      int energy = energy(stack);
      tooltip.add(Component.literal(energy + " / 50000 FE").withStyle(energy > 12500 ? ChatFormatting.GREEN : ChatFormatting.RED));
   }

   private record Storage(ItemStack stack) implements IEnergyStorage {
      public int receiveEnergy(int max, boolean simulate) {
         int received = Math.min(max, 50000 - BatteryItem.energy(this.stack));
         if (received > 0 && !simulate) {
            BatteryItem.setEnergy(this.stack, BatteryItem.energy(this.stack) + received);
         }

         return received;
      }

      public int extractEnergy(int max, boolean simulate) {
         return 0;
      }

      public int getEnergyStored() {
         return BatteryItem.energy(this.stack);
      }

      public int getMaxEnergyStored() {
         return 50000;
      }

      public boolean canExtract() {
         return false;
      }

      public boolean canReceive() {
         return true;
      }
   }
}
