package ru.liko.warbornrenewed.platform;

import net.minecraft.world.item.ItemStack;

public interface IItemDataHelper {
   boolean isNvgDown(ItemStack var1);

   void setNvgDown(ItemStack var1, boolean var2);

   boolean isHelmetOpen(ItemStack var1);

   void setHelmetOpen(ItemStack var1, boolean var2);

   String getArmorVariant(ItemStack var1);

   void setArmorVariant(ItemStack var1, String var2);

   int getArmorColor(ItemStack var1);

   void setArmorColor(ItemStack var1, int var2);

   boolean hasArmorColor(ItemStack var1);

   boolean isRebEnabled(ItemStack var1);

   void setRebEnabled(ItemStack var1, boolean var2);

   String getArmorPackId(ItemStack var1);

   void setArmorPackId(ItemStack var1, String var2);
}
