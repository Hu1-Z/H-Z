package com.tacz.guns.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public final class VariantHelper {
   private static final String VARIANT_TAG = "Variant";

   private VariantHelper() {
   }

   public static void setVariant(ItemStack attachment, ResourceLocation variantId) {
      if (!attachment.isEmpty() && variantId != null) {
         attachment.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putString("Variant", variantId.toString())));
      }
   }

   @Nullable
   public static ResourceLocation getVariant(ItemStack attachment) {
      if (attachment.isEmpty()) {
         return null;
      }

      CompoundTag tag = ((CustomData)attachment.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      return tag != null && tag.contains("Variant", 8) ? ResourceLocation.tryParse(tag.getString("Variant")) : null;
   }

   public static boolean hasVariant(ItemStack attachment) {
      return getVariant(attachment) != null;
   }

   public static void removeVariant(ItemStack attachment) {
      if (!attachment.isEmpty()) {
         attachment.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.remove("Variant")));
      }
   }
}
