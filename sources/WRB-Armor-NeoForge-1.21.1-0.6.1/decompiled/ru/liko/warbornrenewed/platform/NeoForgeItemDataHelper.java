package ru.liko.warbornrenewed.platform;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import ru.liko.warbornrenewed.registry.ModDataComponents;

public class NeoForgeItemDataHelper implements IItemDataHelper {
   @Override
   public boolean isNvgDown(ItemStack stack) {
      return (Boolean)stack.getOrDefault((DataComponentType)ModDataComponents.NVG_DOWN.get(), false);
   }

   @Override
   public void setNvgDown(ItemStack stack, boolean down) {
      stack.set((DataComponentType)ModDataComponents.NVG_DOWN.get(), down);
   }

   @Override
   public boolean isHelmetOpen(ItemStack stack) {
      return (Boolean)stack.getOrDefault((DataComponentType)ModDataComponents.HELMET_OPEN.get(), false);
   }

   @Override
   public void setHelmetOpen(ItemStack stack, boolean open) {
      stack.set((DataComponentType)ModDataComponents.HELMET_OPEN.get(), open);
   }

   @Override
   public String getArmorVariant(ItemStack stack) {
      return (String)stack.getOrDefault((DataComponentType)ModDataComponents.ARMOR_VARIANT.get(), "");
   }

   @Override
   public void setArmorVariant(ItemStack stack, String variant) {
      stack.set((DataComponentType)ModDataComponents.ARMOR_VARIANT.get(), variant);
   }

   @Override
   public int getArmorColor(ItemStack stack) {
      return (Integer)stack.getOrDefault((DataComponentType)ModDataComponents.ARMOR_COLOR.get(), 0);
   }

   @Override
   public void setArmorColor(ItemStack stack, int color) {
      stack.set((DataComponentType)ModDataComponents.ARMOR_COLOR.get(), color);
   }

   @Override
   public boolean hasArmorColor(ItemStack stack) {
      return stack.has((DataComponentType)ModDataComponents.ARMOR_COLOR.get());
   }

   @Override
   public boolean isRebEnabled(ItemStack stack) {
      return (Boolean)stack.getOrDefault((DataComponentType)ModDataComponents.REB_ENABLED.get(), false);
   }

   @Override
   public void setRebEnabled(ItemStack stack, boolean enabled) {
      stack.set((DataComponentType)ModDataComponents.REB_ENABLED.get(), enabled);
   }

   @Override
   public String getArmorPackId(ItemStack stack) {
      return (String)stack.getOrDefault((DataComponentType)ModDataComponents.PACK_ID.get(), "");
   }

   @Override
   public void setArmorPackId(ItemStack stack, String packId) {
      stack.set((DataComponentType)ModDataComponents.PACK_ID.get(), packId);
   }
}
