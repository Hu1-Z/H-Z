package com.concorddeco.platform;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ItemData {
   private ItemData() {
   }

   @Nullable
   public static CompoundTag read(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return data == null ? null : data.copyTag();
   }

   public static void edit(ItemStack stack, Consumer<CompoundTag> change) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
   }
}
